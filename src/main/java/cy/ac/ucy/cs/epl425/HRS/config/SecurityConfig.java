package cy.ac.ucy.cs.epl425.HRS.config;

import cy.ac.ucy.cs.epl425.HRS.exception.CustomAccessDeniedHandler;
import cy.ac.ucy.cs.epl425.HRS.exception.CustomAuthenticationEntryPoint;
import cy.ac.ucy.cs.epl425.HRS.service.PersonDetailsService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

  @Autowired private PersonDetailsService personDetailsService;

  @Autowired private CustomAuthenticationEntryPoint authEntryPoint;

  @Autowired private CustomAccessDeniedHandler accessDeniedHandler;

  /**
   * Configures the HTTP security filter chain, defining CORS, stateless session management,
   * role-based endpoint authorization, and custom exception handling.
   *
   * @param http The HttpSecurity object used to build the security configuration and authorization
   *     rules.
   * @return The fully built and configured SecurityFilterChain.
   */
  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http.csrf(AbstractHttpConfigurer::disable)
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(
            auth ->
                auth.requestMatchers(HttpMethod.POST, "/api/persons/roleid/**")
                    .permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/persons")
                    .hasRole("MANAGER")
                    .requestMatchers(HttpMethod.PUT, "/api/persons/**")
                    .hasRole("MANAGER")
                    .requestMatchers(HttpMethod.DELETE, "/api/persons/**")
                    .hasRole("MANAGER")
                    .requestMatchers(HttpMethod.GET, "/api/persons/**")
                    .hasAnyRole("GUEST", "MANAGER")
                    .requestMatchers(HttpMethod.GET, "/api/reservations")
                    .hasRole("MANAGER")
                    .requestMatchers(HttpMethod.DELETE, "/api/reservations/**")
                    .hasRole("MANAGER")
                    .requestMatchers(HttpMethod.GET, "/api/reservations/**")
                    .hasAnyRole("GUEST", "MANAGER")
                    .requestMatchers(HttpMethod.POST, "/api/reservations/**")
                    .hasAnyRole("GUEST", "MANAGER")
                    .requestMatchers(HttpMethod.PUT, "/api/reservations/**")
                    .hasAnyRole("GUEST", "MANAGER")
                    .anyRequest()
                    .authenticated())
        .httpBasic(basic -> basic.authenticationEntryPoint(authEntryPoint))
        .exceptionHandling(
            ex ->
                ex.authenticationEntryPoint(authEntryPoint)
                    .accessDeniedHandler(accessDeniedHandler))

        // Wire our UserDetailsService
        .userDetailsService(personDetailsService);

    return http.build();
  }

  /**
   * Defines the password encoding mechanism used by the application for hashing and verifying user
   * passwords.
   *
   * @return An instance of BCryptPasswordEncoder.
   */
  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  /**
   * Exposes the AuthenticationManager as a Spring Bean so it can be injected and used for
   * programmatic authentication across the application.
   *
   * @param config The exported authentication configuration from Spring Security.
   * @return The application's configured AuthenticationManager instance.
   */
  @Bean
  public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
      throws Exception {
    return config.getAuthenticationManager();
  }

  /**
   * Configures Global CORS (Cross-Origin Resource Sharing) settings to allow requests from any
   * origin, specifying allowed HTTP methods, headers, and credentials.
   *
   * @return A URL-based configuration source applying the CORS settings to all paths ("/**").
   */
  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOriginPatterns(List.of("*"));
    config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "HEAD"));
    config.setAllowedHeaders(List.of("*"));
    config.setAllowCredentials(true);
    config.setMaxAge(3600L);

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);
    return source;
  }
}
