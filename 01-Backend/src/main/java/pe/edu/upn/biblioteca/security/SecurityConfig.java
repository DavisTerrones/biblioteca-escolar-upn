package pe.edu.upn.biblioteca.security;

import java.nio.charset.StandardCharsets;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET, "/api/v1/libros", "/api/v1/libros/**").permitAll()
                .requestMatchers("/api/v1/lectores/**", "/api/v1/prestamos/**",
                    "/api/v1/sanciones/**", "/api/v1/ejemplares/**").hasRole("BIBLIOTECARIO")
                .requestMatchers(HttpMethod.POST, "/api/v1/libros").hasRole("BIBLIOTECARIO")
                .requestMatchers(HttpMethod.PUT, "/api/v1/libros/**").hasRole("BIBLIOTECARIO")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form.disable())
            // Mantenemos HTTP Basic temporal, pero reemplazamos su desafio 401
            // para que Chrome no abra el cuadro nativo de usuario y contraseña.
            .httpBasic(basic -> basic.authenticationEntryPoint((request, response, exception) -> {
                response.setStatus(401);
                response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                response.getWriter().write(
                    "{\"status\":401,\"mensaje\":\"Credenciales incorrectas o ausentes\",\"error\":\"Unauthorized\"}"
                );
            }));
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        String password = System.getenv("BIBLIOTECA_TEST_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new IllegalStateException("Configure BIBLIOTECA_TEST_PASSWORD");
        }
        return new InMemoryUserDetailsManager(
            User.withUsername("bibliotecario")
                .password("{noop}" + password)
                .roles("BIBLIOTECARIO")
                .build()
        );
    }
}
