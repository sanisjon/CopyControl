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
