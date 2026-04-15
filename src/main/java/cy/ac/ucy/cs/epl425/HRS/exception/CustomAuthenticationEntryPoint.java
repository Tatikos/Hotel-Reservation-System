package cy.ac.ucy.cs.epl425.HRS.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

  private final ObjectMapper objectMapper = new ObjectMapper();

  /**
   * Handles authentication failures by intercepting the request and returning a structured JSON
   * payload with a 401 Unauthorized status, error details, timestamp, and the requested URI path.
   *
   * @param request The HTTP request that resulted in the authentication error.
   * @param response The HTTP response where the custom 401 error JSON payload will be written.
   * @param authException The exception thrown by Spring Security due to missing or invalid
   *     authentication credentials.
   * @throws IOException If an input or output exception occurs while writing the JSON payload to
   *     the response stream.
   */
  @Override
  public void commence(
      HttpServletRequest request,
      HttpServletResponse response,
      AuthenticationException authException)
      throws IOException {

    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    response.setContentType("application/json");

    Map<String, Object> body = new LinkedHashMap<>();
    body.put("timestamp", Instant.now().toString());
    body.put("status", 401);
    body.put("error", "Unauthorized");
    body.put("message", authException.getMessage());
    body.put("path", request.getRequestURI());

    objectMapper.writeValue(response.getOutputStream(), body);
  }
}
