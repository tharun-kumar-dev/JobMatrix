package com.jobmatrix.config;

import com.jobmatrix.service.CustomUserDetailService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

/**
 * Spring Security configuration for the JobMatrix application.
 *
 * <p>Key decisions:
 * <ul>
 *   <li><strong>Stateless JWT authentication:</strong> {@code SessionCreationPolicy.STATELESS}
 *       means no HttpSession is created. The {@code JwtAuthenticationFilter}
 *       populates the SecurityContext on every request.</li>
 *   <li><strong>CSRF disabled:</strong> JWT in headers is not vulnerable to CSRF.
 *       If cookies were used for the token, CSRF protection would be required.</li>
 *   <li><strong>Method-level security ({@code @EnableMethodSecurity}):</strong>
 *       Allows {@code @PreAuthorize} on controller methods for fine-grained
 *       role checks (e.g. {@code hasRole('EMPLOYER')}).</li>
 *   <li><strong>CORS from environment:</strong> Allowed origins are read from
 *       {@code cors.allowed-origins} (comma-separated) so the same binary can
 *       run in dev and prod with different origins.</li>
 *   <li><strong>Static resource handler for uploads:</strong> Resumes are served
 *       directly from the filesystem at {@code /uploads/**} so the frontend
 *       can download them with a simple link.</li>
 * </ul>
 *
 * <p>Request matcher ordering matters: more specific patterns must come before
 * general ones. The chain is evaluated top-to-bottom; the first match wins.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomUserDetailService customUserDetailService;

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          CustomUserDetailService customUserDetailService) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.customUserDetailService = customUserDetailService;
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(customUserDetailService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Serve uploaded resume files as static resources.
     * Resumes are stored under {file.upload-dir}/resumes/ (e.g. ./uploads/resumes/)
     * and referenced by candidates via the relative path "uploads/resumes/<file>".
     * Mapping /uploads/** makes GET http://localhost:8083/uploads/resumes/<file>
     * return the file instead of a "No static Resource" error.
     */
    @Bean
    public WebMvcConfigurer uploadStaticResourceConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addResourceHandlers(ResourceHandlerRegistry registry) {
                // Candidates store resume paths as "uploads/resumes/<file>" relative to uploadDir
                // (file.upload-dir=./uploads). Map /uploads/** to the upload directory itself so
                // GET /uploads/resumes/<file> resolves to <cwd>/uploads/resumes/<file>.
                registry.addResourceHandler("/uploads/**")
                        .addResourceLocations("file:" + Paths.get(uploadDir).toAbsolutePath().normalize().toString() + "/");
            }
        };
    }

    @Value("${cors.allowed-origins:http://localhost:3000,http://localhost:5173,http://127.0.0.1:3000,http://127.0.0.1:5173}")
    private String corsAllowedOrigins;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // Parse comma-separated origins from environment variable
        List<String> allowedOrigins = Arrays.stream(corsAllowedOrigins.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        configuration.setAllowedOrigins(allowedOrigins);
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                // Public read access to job listings - more specific patterns first
                .requestMatchers("/api/jobs/employer/**").authenticated()
                .requestMatchers("/api/jobs", "/api/jobs/search", "/api/jobs/**").permitAll()
                // Ratings: public read, authenticated create
                .requestMatchers("/api/ratings/job/**").permitAll()
                .requestMatchers("/api/ratings").authenticated()
                // Applications: candidates can apply and view their own; employers can manage their jobs' applications
                .requestMatchers("/api/applications/apply").hasRole("CANDIDATE")
                .requestMatchers("/api/applications/candidate/**").hasRole("CANDIDATE")
                .requestMatchers("/api/applications/job/*/candidates").hasRole("EMPLOYER")
                .requestMatchers("/api/applications/*/status").hasRole("EMPLOYER")
                // Profiles: users can only access their own profile
                .requestMatchers("/api/profiles/**").authenticated()
                .requestMatchers("/uploads/**").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.disable()));

        return http.build();
    }
}