
package farmix.com.spring_core.controller;

import farmix.com.spring_core.facade.GymFacade;
import farmix.com.spring_core.metrics.GymMetrics;
import farmix.com.spring_core.req_dto.ChangeLoginRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final GymFacade facade;
    private final GymMetrics gymMetrics;

    // ------------------------------------------------------------------ //
    //  3. Login
    // ------------------------------------------------------------------ //
    @Operation(summary = "Login — verify username and password",
            description = "Returns 200 OK if credentials match, 401 otherwise")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    @GetMapping("/login")
    public ResponseEntity<Void> login(
            @RequestParam String username,
            @RequestParam String password) {

        log.debug("Login attempt: username={}", username);

        boolean ok = facade.traineeLogin(username, password)
                || facade.trainerLogin(username, password);

        if (!ok) {
            gymMetrics.recordLoginFailure();
            throw new SecurityException("Invalid credentials for: " + username);
        }
        gymMetrics.recordLoginSuccess();
        log.info("Login successful: username={}", username);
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