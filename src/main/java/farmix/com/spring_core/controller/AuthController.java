
package farmix.com.spring_core.controller;

import farmix.com.spring_core.config.JwtTokenProvider;
import farmix.com.spring_core.facade.GymFacade;
import farmix.com.spring_core.metrics.GymMetrics;
import farmix.com.spring_core.req_dto.ChangeLoginRequest;
import farmix.com.spring_core.res_dto.AuthResponse;
import farmix.com.spring_core.security.TokenBlacklistService;
import farmix.com.spring_core.service.BruteForceProtectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final GymFacade facade;
    private final GymMetrics gymMetrics;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;
    private final BruteForceProtectionService bruteForceProtectionService;
    private final TokenBlacklistService tokenBlacklistService;

    // ------------------------------------------------------------------ //
    //  3. Login
    // ------------------------------------------------------------------ //
    @Operation(summary = "Login — verify username and password",
            description = "Returns 200 OK if credentials match, 401 otherwise")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    @RequestMapping(value = "/login", method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<AuthResponse> login(
            @RequestParam String username,
            @RequestParam String password) {

        log.debug("Login attempt: username={}", username);

        if (bruteForceProtectionService.isBlocked(username)) {
            long seconds = bruteForceProtectionService.getRemainingLockSeconds(username);
            gymMetrics.recordLoginFailure();
            throw new SecurityException("User is blocked for " + seconds + " seconds: " + username);
        }

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password));
        } catch (AuthenticationException ex) {
            log.warn("Login failed for username={}: {}", username, ex.getClass().getSimpleName());
            bruteForceProtectionService.registerFailedAttempt(username);
            gymMetrics.recordLoginFailure();
            throw new SecurityException("Invalid credentials for: " + username);
        }

        String token = jwtTokenProvider.generateToken(authentication);

        bruteForceProtectionService.registerSuccessfulLogin(username);
        gymMetrics.recordLoginSuccess();
        log.info("Login successful: username={}", username);
        return ResponseEntity.ok(new AuthResponse(token, "Bearer"));
    }

    @Operation(summary = "Logout current JWT token")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Logout successful"),
            @ApiResponse(responseCode = "401", description = "Bearer token is missing or invalid")
    })
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new SecurityException("Bearer token is required");
        }

        tokenBlacklistService.blacklist(authorization.substring(7));
        log.info("Logout successful");
        return ResponseEntity.ok().build();
    }

    // ------------------------------------------------------------------ //
    //  4. Change Login
    // ------------------------------------------------------------------ //
    @Operation(summary = "Change password for a trainee or trainer")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Password changed"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "401", description = "Invalid old password")
    })
    @PutMapping("/change-login")
    public ResponseEntity<Void> changeLogin(
            @Valid @RequestBody ChangeLoginRequest request) {

        log.debug("Change password: username={}", request.getUsername());

        // Try trainee first, then trainer — one of them must match
        boolean changed = false;

        if (facade.traineeLogin(request.getUsername(), request.getOldPassword())) {
            facade.changeTraineePassword(
                    request.getUsername(), request.getOldPassword(), request.getNewPassword());
            changed = true;
        } else if (facade.trainerLogin(request.getUsername(), request.getOldPassword())) {
            facade.changeTrainerPassword(
                    request.getUsername(), request.getOldPassword(), request.getNewPassword());
            changed = true;
        }

        if (!changed) {
            throw new SecurityException("Invalid credentials for: " + request.getUsername());
        }

        log.info("Password changed: username={}", request.getUsername());
        return ResponseEntity.ok().build();
    }
}
