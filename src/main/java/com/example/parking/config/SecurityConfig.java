package com.example.parking.config;

import com.example.parking.security.CustomAccessDeniedHandler;
import com.example.parking.security.CustomAuthenticationSuccessHandler;
import com.example.parking.security.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final CustomAuthenticationSuccessHandler authenticationSuccessHandler;
    private final CustomAccessDeniedHandler accessDeniedHandler;

    public SecurityConfig(CustomUserDetailsService userDetailsService,
                          CustomAuthenticationSuccessHandler authenticationSuccessHandler,
                          CustomAccessDeniedHandler accessDeniedHandler) {
        this.userDetailsService = userDetailsService;
        this.authenticationSuccessHandler = authenticationSuccessHandler;
        this.accessDeniedHandler = accessDeniedHandler;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> auth
                // 1. Static Assets & Public Routes
                .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**", "/favicon.ico").permitAll()
                .requestMatchers("/login", "/register", "/access-denied", "/error").permitAll()

                // 2. REST API - Strict RBAC
                // 2.1 Financial revenues: ADMIN and MANAGER only
                .requestMatchers(HttpMethod.GET, "/api/parking/revenue").hasAnyRole("ADMIN", "MANAGER")

                // 2.2 Space Administration (Create, Update, Delete): ADMIN only
                .requestMatchers(HttpMethod.POST, "/api/parking/spaces").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/parking/spaces/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/parking/spaces/**").hasRole("ADMIN")

                // 2.3 Space Status Change: ADMIN, MANAGER, OPERATOR
                .requestMatchers(HttpMethod.PATCH, "/api/parking/spaces/*/status").hasAnyRole("ADMIN", "MANAGER", "OPERATOR")

                // 2.4 Space Consultation & Occupancy stats: Authenticated users (ADMIN, MANAGER, OPERATOR, USER)
                .requestMatchers(HttpMethod.GET, "/api/parking/spaces/**", "/api/parking/occupancy").hasAnyRole("ADMIN", "MANAGER", "OPERATOR", "USER")

                // 2.5 Operational Entry / Exit Barrier: ADMIN and OPERATOR
                .requestMatchers(HttpMethod.POST, "/api/parking/entries", "/api/parking/exits").hasAnyRole("ADMIN", "OPERATOR")
                .requestMatchers(HttpMethod.GET, "/api/parking/records/active").hasAnyRole("ADMIN", "MANAGER", "OPERATOR")
                .requestMatchers(HttpMethod.GET, "/api/parking/records/**").hasAnyRole("ADMIN", "MANAGER", "OPERATOR")

                // 2.6 Subscriptions: ADMIN & MANAGER full control, USER can view & subscribe
                .requestMatchers(HttpMethod.POST, "/api/subscriptions").hasAnyRole("ADMIN", "MANAGER", "USER")
                .requestMatchers(HttpMethod.PATCH, "/api/subscriptions/*/status").hasAnyRole("ADMIN", "MANAGER")
                .requestMatchers(HttpMethod.GET, "/api/subscriptions/**").hasAnyRole("ADMIN", "MANAGER", "OPERATOR", "USER")

                // 2.7 Reservations: All authenticated roles can use reservations
                .requestMatchers("/api/reservations/**").hasAnyRole("ADMIN", "MANAGER", "OPERATOR", "USER")

                // 2.8 Users & Vehicles REST
                .requestMatchers("/api/users/**").hasRole("ADMIN")
                .requestMatchers("/api/vehicles/**").hasAnyRole("ADMIN", "MANAGER", "USER")

                // 3. Web Pages (MVC) - Strict RBAC
                // 3.1 Dashboard & Analytics: ADMIN and MANAGER only
                .requestMatchers("/", "/dashboard").hasAnyRole("ADMIN", "MANAGER")

                // 3.2 Spaces Administration (/spaces): ADMIN & MANAGER (Create/Delete restricted to ADMIN)
                .requestMatchers("/spaces/create", "/spaces/*/delete").hasRole("ADMIN")
                .requestMatchers("/spaces/*/status").hasAnyRole("ADMIN", "MANAGER", "OPERATOR")
                .requestMatchers("/spaces/**").hasAnyRole("ADMIN", "MANAGER")

                // 3.3 Entries and Exits Barrier Desk (/records): ADMIN, MANAGER, OPERATOR (Actions: ADMIN & OPERATOR)
                .requestMatchers("/records/entry", "/records/exit").hasAnyRole("ADMIN", "OPERATOR")
                .requestMatchers("/records/**").hasAnyRole("ADMIN", "MANAGER", "OPERATOR")

                // 3.4 Interactive Parking Map: All authenticated roles
                .requestMatchers("/parking/map/spaces/*/status").hasAnyRole("ADMIN", "MANAGER", "OPERATOR")
                .requestMatchers("/parking/map").hasAnyRole("ADMIN", "MANAGER", "OPERATOR", "USER")

                // 3.5 Reservations & Subscriptions: All authenticated roles
                .requestMatchers("/reservations/subscriptions/*/status").hasAnyRole("ADMIN", "MANAGER")
                .requestMatchers("/reservations/**").hasAnyRole("ADMIN", "MANAGER", "OPERATOR", "USER")

                // Any other request requires authentication
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .successHandler(authenticationSuccessHandler)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .permitAll()
            )
            .exceptionHandling(ex -> ex
                .accessDeniedHandler(accessDeniedHandler)
            );

        http.authenticationProvider(authenticationProvider());

        return http.build();
    }
}
