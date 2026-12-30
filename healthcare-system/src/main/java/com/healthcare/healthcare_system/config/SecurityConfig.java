package com.healthcare.healthcare_system.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.healthcare.healthcare_system.security.JwtAuthenticationFilter;

import java.util.List;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

        private final JwtAuthenticationFilter jwtAuthenticationFilter;

        public SecurityConfig(
                        JwtAuthenticationFilter jwtAuthenticationFilter) {

                this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        }

        // =========================================================
        // PASSWORD ENCODER
        // =========================================================

        @Bean
        public PasswordEncoder passwordEncoder() {

                return new BCryptPasswordEncoder();
        }

        @Bean
        public CorsConfigurationSource corsConfigurationSource() {

                CorsConfiguration configuration = new CorsConfiguration();

                configuration.setAllowedOrigins(
                                List.of("http://localhost:5173"));

                configuration.setAllowedMethods(
                                List.of(
                                                "GET",
                                                "POST",
                                                "PUT",
                                                "PATCH",
                                                "DELETE",
                                                "OPTIONS"));

                configuration.setAllowedHeaders(
                                List.of("*"));

                configuration.setAllowCredentials(true);

                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

                source.registerCorsConfiguration(
                                "/**",
                                configuration);

                return source;
        }

        // =========================================================
        // SECURITY FILTER CHAIN
        // =========================================================

        @Bean
        public SecurityFilterChain securityFilterChain(
                        HttpSecurity http) throws Exception {

                http

                                // -------------------------------------------------
                                // CSRF
                                // -------------------------------------------------

                                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                                .csrf(csrf -> csrf.disable())

                                // -------------------------------------------------
                                // STATELESS JWT SESSION
                                // -------------------------------------------------

                                .sessionManagement(session -> session.sessionCreationPolicy(
                                                SessionCreationPolicy.STATELESS))

                                // -------------------------------------------------
                                // ENDPOINT AUTHORIZATION
                                // -------------------------------------------------

                                .authorizeHttpRequests(auth -> auth

                                                .requestMatchers("/error")
                                                .permitAll()

                                                .requestMatchers(
                                                                HttpMethod.OPTIONS,
                                                                "/**")
                                                .permitAll()

                                                // =========================================
                                                // AUTH
                                                // =========================================

                                                .requestMatchers(
                                                                "/api/auth/**")
                                                .permitAll()

                                                // =========================================
                                                // ML HEALTH CHECK
                                                // =========================================

                                                .requestMatchers(
                                                                "/api/ml/health")
                                                .permitAll()

                                                // =========================================
                                                // USERS
                                                // =========================================

                                                .requestMatchers(
                                                                "/api/users")
                                                .hasAnyRole(
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")

                                                // =========================================
                                                // FACILITIES
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/facilities/**")
                                                .hasAnyRole(
                                                                "PHC_NURSE",
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR",
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")

                                                // =========================================
                                                // STAFF
                                                // =========================================

                                                .requestMatchers(
                                                                "/api/staff/**")
                                                .hasAnyRole(
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")

                                                // =========================================
                                                // PATIENT - CREATE
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/patients")
                                                .hasRole(
                                                                "PHC_NURSE")

                                                // =========================================
                                                // PATIENT - VIEW
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/patients/**")
                                                .hasAnyRole(
                                                                "PHC_NURSE",
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR",
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")

                                                // =========================================
                                                // TRIAGE - CREATE
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/triage")
                                                .hasRole(
                                                                "PHC_NURSE")

                                                // =========================================
                                                // TRIAGE - VIEW
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/triage/**")
                                                .hasAnyRole(
                                                                "PHC_NURSE",
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR",
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")

                                                // =========================================
                                                // ML PREDICTION
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/ml/predict")
                                                .hasAnyRole(
                                                                "PHC_NURSE",
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR",
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")

                                                // =========================================
                                                // TRIAGE - ACCEPT
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.PATCH,
                                                                "/api/triage/*/accept")
                                                .hasAnyRole(
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR")

                                                // =========================================
                                                // TRIAGE - DIAGNOSE
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.PATCH,
                                                                "/api/triage/*/diagnose")
                                                .hasAnyRole(
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR")

                                                // =========================================
                                                // TRIAGE - COMPLETE TREATMENT
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.PATCH,
                                                                "/api/triage/*/complete-treatment")
                                                .hasAnyRole(
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR")

                                                // =========================================
                                                // REFERRALS - CREATE
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/referrals")
                                                .hasAnyRole(
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR")

                                                // =========================================
                                                // REFERRALS - VIEW
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/referrals",
                                                                "/api/referrals/**")
                                                .hasAnyRole(
                                                                "PHC_NURSE",
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR",
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")

                                                // =========================================
                                                // REFERRALS - ACCEPT
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.PATCH,
                                                                "/api/referrals/*/accept")
                                                .hasRole(
                                                                "GH_DOCTOR")

                                                // =========================================
                                                // REFERRALS - REJECT
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.PATCH,
                                                                "/api/referrals/*/reject")
                                                .hasRole(
                                                                "GH_DOCTOR")

                                                // =========================================
                                                // REFERRALS - CANCEL
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.PATCH,
                                                                "/api/referrals/*/cancel")
                                                .hasRole(
                                                                "PHC_DOCTOR")

                                                // =========================================
                                                // REFERRALS - IN TRANSIT
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.PATCH,
                                                                "/api/referrals/*/in-transit")
                                                .hasAnyRole(
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR")

                                                // =========================================
                                                // REFERRALS - ARRIVED
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.PATCH,
                                                                "/api/referrals/*/arrived")
                                                .hasRole(
                                                                "GH_DOCTOR")

                                                // =========================================
                                                // REFERRALS - COMPLETE
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.PATCH,
                                                                "/api/referrals/*/complete")
                                                .hasRole(
                                                                "GH_DOCTOR")

                                                // =========================================
                                                // CREATE GH VISIT FROM REFERRAL
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/doctor/referrals/*/create-gh-visit")
                                                .hasRole(
                                                                "GH_DOCTOR")

                                                // =========================================
                                                // DOCTOR - START CONSULTATION
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.PATCH,
                                                                "/api/doctor/visits/*/start-consultation")
                                                .hasAnyRole(
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR")

                                                // =========================================
                                                // DOCTOR - DIAGNOSE
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.PATCH,
                                                                "/api/doctor/visits/*/diagnose")
                                                .hasAnyRole(
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR")

                                                // =========================================
                                                // DOCTOR - COMPLETE TREATMENT
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.PATCH,
                                                                "/api/doctor/visits/*/complete-treatment")
                                                .hasAnyRole(
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR")

                                                // =========================================
                                                // DOCTOR - CLOSE VISIT
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.PATCH,
                                                                "/api/doctor/visits/*/close")
                                                .hasAnyRole(
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR")

                                                // =========================================
                                                // DOCTOR PERFORMANCE - LEADERBOARD
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/doctor-performance/leaderboard",
                                                                "/api/doctor-performance/leaderboard/facility/**")
                                                .hasAnyRole(
                                                                "PHC_DOCTOR",
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")

                                                // =========================================
                                                // DOCTOR PERFORMANCE - VIEW
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/doctor-performance/**")
                                                .hasAnyRole(
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR",
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")

                                                // =========================================
                                                // GH ADMIN DASHBOARD
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/dashboard/gh-admin/**")
                                                .hasAnyRole(
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")

                                                // =========================================
                                                // ASSIGN DOCTOR
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.PATCH,
                                                                "/api/doctor/visits/*/assign-doctor/*")
                                                .hasAnyRole(
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR")

                                                // =========================================
                                                // MEDICINE - CREATE
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/medicines")
                                                .hasAnyRole(
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")

                                                // =========================================
                                                // MEDICINE - VIEW / SEARCH
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/medicines/**")
                                                .hasAnyRole(
                                                                "PHC_NURSE",
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR",
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")

                                                // =========================================
                                                // MEDICINE INVENTORY - STOCK IN
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/medicine-inventory/stock-in")
                                                .hasAnyRole(
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")

                                                // =========================================
                                                // MEDICINE INVENTORY - VIEW
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/medicine-inventory/**")
                                                .hasAnyRole(
                                                                "PHC_NURSE",
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR",
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")

                                                // =========================================
                                                // MEDICINE INVENTORY - STOCK OUT
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/medicine-inventory/stock-out")
                                                .hasAnyRole(
                                                                "PHC_NURSE",
                                                                "GH_ADMIN")

                                                // =========================================
                                                // MEDICINE ADMINISTRATION - CREATE
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/medicine-administrations")
                                                .hasAnyRole(
                                                                "PHC_NURSE",
                                                                "GH_DOCTOR")

                                                // =========================================
                                                // MEDICINE ADMINISTRATION - VIEW
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/medicine-administrations/**")
                                                .hasAnyRole(
                                                                "PHC_NURSE",
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR",
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")

                                                // =========================================
                                                // PRESCRIPTIONS - CREATE
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/prescriptions")
                                                .hasAnyRole(
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR")

                                                // =========================================
                                                // PRESCRIPTIONS - VIEW
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/prescriptions/**")
                                                .hasAnyRole(
                                                                "PHC_NURSE",
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR",
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")

                                                // =========================================
                                                // PRESCRIPTIONS - UPDATE
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.PUT,
                                                                "/api/prescriptions/**")
                                                .hasAnyRole(
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR")

                                                // =========================================
                                                // REGIONAL HEAD DASHBOARD
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/regional-head/dashboard/**")
                                                .hasRole(
                                                                "REGIONAL_HEAD")

                                                // =========================================
                                                // STATE HEAD DASHBOARD
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/state-head/dashboard/**")
                                                .hasRole("STATE_HEAD")

                                                // =========================================
                                                // STAFF DUTY - ASSIGN
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/staff-duties")
                                                .hasAnyRole(
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")

                                                // =========================================
                                                // STAFF DUTY - VIEW
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/staff-duties/**")
                                                .hasAnyRole(
                                                                "PHC_NURSE",
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR",
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")

                                                // =========================================
                                                // STAFF DUTY - CHECK IN
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.PATCH,
                                                                "/api/staff-duties/*/check-in")
                                                .hasAnyRole(
                                                                "PHC_NURSE",
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR",
                                                                "GH_ADMIN")

                                                // =========================================
                                                // STAFF DUTY - CHECK OUT
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.PATCH,
                                                                "/api/staff-duties/*/check-out")
                                                .hasAnyRole(
                                                                "PHC_NURSE",
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR",
                                                                "GH_ADMIN")

                                                // =========================================
                                                // STAFF DUTY - MARK ABSENT
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.PATCH,
                                                                "/api/staff-duties/*/absent")
                                                .hasAnyRole(
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")

                                                // =========================================
                                                // STAFF DUTY - CANCEL
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.PATCH,
                                                                "/api/staff-duties/*/cancel")
                                                .hasAnyRole(
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")
                                                // =========================================
                                                // NOTIFICATIONS - VIEW
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/notifications",
                                                                "/api/notifications/**")
                                                .hasAnyRole(
                                                                "PHC_NURSE",
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR",
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")

                                                // =========================================
                                                // NOTIFICATIONS - MARK AS READ
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.PATCH,
                                                                "/api/notifications/*/read",
                                                                "/api/notifications/read-all")
                                                .hasAnyRole(
                                                                "PHC_NURSE",
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR",
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")

                                                // =========================================
                                                // AUDIT LOGS - VIEW ALL
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/audit-logs")
                                                .hasAnyRole(
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")

                                                // =========================================
                                                // AUDIT LOGS - VIEW MY
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/audit-logs/my")
                                                .hasAnyRole(
                                                                "PHC_NURSE",
                                                                "PHC_DOCTOR",
                                                                "GH_DOCTOR",
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")

                                                // =========================================
                                                // AUDIT LOGS - ENTITY HISTORY
                                                // =========================================

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/audit-logs/*/*")
                                                .hasAnyRole(
                                                                "GH_ADMIN",
                                                                "REGIONAL_HEAD",
                                                                "STATE_HEAD")

                                                // =========================================
                                                // EVERYTHING ELSE REQUIRES LOGIN
                                                // =========================================

                                                .anyRequest()
                                                .authenticated())

                                // -------------------------------------------------
                                // JWT FILTER
                                // -------------------------------------------------

                                .addFilterBefore(
                                                jwtAuthenticationFilter,
                                                UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }
}