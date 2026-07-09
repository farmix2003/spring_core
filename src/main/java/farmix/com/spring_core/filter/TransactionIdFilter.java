package farmix.com.spring_core.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;


@Slf4j
@Component
@Order(1) // Ensure this filter runs before others
public class TransactionIdFilter implements Filter {

    public static final String TRANSACTION_ID_HEADER = "X-Transaction-ID";
    public static final String TRANSACTION_ID_MDC_KEY = "transactionId";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String transactionId = httpRequest.getHeader(TRANSACTION_ID_HEADER);
        if (transactionId == null || transactionId.isBlank()) {
            transactionId = UUID.randomUUID().toString();
        }
        MDC.put(TRANSACTION_ID_MDC_KEY, transactionId);

        httpResponse.addHeader(TRANSACTION_ID_HEADER, transactionId);

        log.info("TransactionIdFilter started with transactionId={}", transactionId);

        try{
            chain.doFilter(request, response);
        }finally {
            log.info("TransactionIdFilter finished transactionId={}", transactionId);
            MDC.remove(TRANSACTION_ID_MDC_KEY);
        }

    }
}
