package com.zahid.retailpos.config;

import com.zahid.retailpos.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//        http
//            .csrf(AbstractHttpConfigurer::disable)
//            .authorizeHttpRequests(auth -> auth
//                .anyRequest().permitAll()
//            );
//        return http.build();
//    }
	
	private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
//                .requestMatchers("/api/auth/**").permitAll()
//                .requestMatchers(HttpMethod.GET, "/api/products/**").hasAnyRole("ADMIN", "CASHIER")
//                .requestMatchers(HttpMethod.POST, "/api/products/**").hasRole("ADMIN")
//                .requestMatchers(HttpMethod.PUT, "/api/products/**").hasRole("ADMIN")
//                .requestMatchers(HttpMethod.DELETE, "/api/products/**").hasRole("ADMIN")
//                .anyRequest().authenticated()
            		
            		// 1. Public & Mobile Guest Endpoints (No JWT required)
//                    .requestMatchers("/api/auth/**").permitAll()
//                    .requestMatchers(HttpMethod.GET, "/api/public/**").permitAll()

//                            .requestMatchers("/api/auth/**").permitAll()
//                            .requestMatchers(HttpMethod.GET, "/api/public/**").permitAll()
//                            .anyRequest().authenticated()
////                        )

                    // 2. Internal Inventory Endpoints (JWT + Role required)
//                    .requestMatchers(HttpMethod.GET, "/api/products/**").hasAnyRole("ADMIN", "CASHIER")
//                    .requestMatchers(HttpMethod.POST, "/api/products/**").hasRole("ADMIN")
//                    .requestMatchers(HttpMethod.PUT, "/api/products/**").hasRole("ADMIN")
//                    .requestMatchers(HttpMethod.DELETE, "/api/products/**").hasRole("ADMIN")
//                    .anyRequest().authenticated()
            		.requestMatchers("/api/auth/**").permitAll()
            		.requestMatchers(HttpMethod.GET, "/api/public/**", "/uploads/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/public/**").permitAll()
                    .anyRequest().authenticated()
                
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}