package cy.ac.ucy.cs.epl425.HRS.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

  private final ObjectMapper objectMapper = new ObjectMapper();

  /**
   * Handles access denied exceptions by intercepting the response and returning a structured JSON
   * payload with a 403 Forbidden status, error details, timestamp, and the requested URI path.
   *
   * @param request The HTTP request that resulted in the access denied error.
   * @param response The HTTP response where the custom 403 error JSON payload will be written.
   * @param accessDeniedException The exception thrown by Spring Security due to insufficient
   *     privileges.
   * @throws IOException If an input or output exception occurs while writing the JSON payload to
   *     the response stream.
   */
  @Override
  public void handle(
      HttpServletRequest request,
      HttpServletResponse response,
      AccessDeniedException accessDeniedException)
      throws IOException {

    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
    response.setContentType("application/json");

    Map<String, Object> body = new LinkedHashMap<>();
    body.put("timestamp", Instant.now().toString());
    body.put("status", 403);
    body.put("error", "Forbidden");
    body.put("message", "Forbidden");
    body.put("path", request.getRequestURI());

    objectMapper.writeValue(response.getOutputStream(), body);
  }
}
