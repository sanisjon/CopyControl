package cz.cvut.printer_rental.mailSender.mailSender.security;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class ApiKeyAuthFilter extends OncePerRequestFilter {
    private static final Logger logger = LoggerFactory.getLogger(ApiKeyAuthFilter.class);
//    private static final String API_KEY_HEADER = "MAIL-API-KEY";
//    private static final String SECRET_API_KEY = "XYZ"; // Use a secure key

    private final String API_KEY_HEADER;
    private final String SECRET_API_KEY; // Use a secure key

    public ApiKeyAuthFilter(String expectedApiKey, String apiKeyHeader) {
        this.SECRET_API_KEY = expectedApiKey;
        this.API_KEY_HEADER = apiKeyHeader;
    }

    /**
     * Filters incoming HTTP requests to validate the API key provided in the request headers.
     * If the API key matches the expected key, the filter allows the request to proceed.
     * Otherwise, the filter blocks the request and returns a 403 Forbidden response.
     *
     * @param request      The HTTP servlet request containing client request information.
     * @param response     The HTTP servlet response used to send feedback to the client.
     * @param filterChain  The filter chain to pass the request and response objects to the next filter.
     * @throws ServletException If the filter encounters a servlet-specific error during processing.
     * @throws IOException      If an I/O error occurs during the request or response handling.
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String requestApiKey = request.getHeader(API_KEY_HEADER);

        if (SECRET_API_KEY.equals(requestApiKey)) {
            logger.info("API Key is valid. Proceeding...");
            filterChain.doFilter(request, response);  // Continue request processing
        } else {
            logger.warn("API Key is not valid. Blocking request.");
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("Unauthorized: Invalid API Key");
        }
    }


}
