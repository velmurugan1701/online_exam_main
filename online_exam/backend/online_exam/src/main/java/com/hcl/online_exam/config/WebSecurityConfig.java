package com.hcl.online_exam.config;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import com.hcl.online_exam.entity.Role;
import com.hcl.online_exam.entity.User;
import com.hcl.online_exam.repository.UserRepository;
import com.hcl.online_exam.security.JWTTokenGeneratorFilter;
import com.hcl.online_exam.security.JWTValidateFilter;

import static org.springframework.security.config.Customizer.withDefaults;

import java.util.HashSet;
import java.util.Set;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class WebSecurityConfig {

	
	@Autowired
	UserAuthConfig authProvider;
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
	    .csrf(csrf -> csrf.disable())
	    .cors(withDefaults()) // ✅ This enables your CorsFilter bean
	    .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
	    .authorizeHttpRequests(auth -> auth
	        .requestMatchers(
	            "/v3/api-docs/**",
	            "/swagger-ui/**",
	            "/swagger-ui.html",
	            "/actuator/**",
	            "/error",
					"/api/auth/**"
	        ).permitAll()
	        .requestMatchers("/api/admin/**").hasRole("ADMIN")
	        .requestMatchers("/api/teacher/exams/**").hasRole("TEACHER")
	        .requestMatchers("/api/student/exams/**").hasRole("STUDENT")
//	        .requestMatchers("/api/teacher/**").permitAll()
						.anyRequest().authenticated()
	    )
//	    .httpBasic();


	    // ✅ Add filters properly outside of httpBasic
	    .addFilterAfter(new JWTTokenGeneratorFilter(), UsernamePasswordAuthenticationFilter.class)
	    .addFilterBefore(new JWTValidateFilter(),  UsernamePasswordAuthenticationFilter.class);

	    return http.build();
	}

	@Bean
    public CorsFilter corsFilter() {
        final UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        final CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.addAllowedOrigin("http://localhost:3000"); // this allows all origin
        config.addAllowedHeader("*"); // this allows all headers
        config.addAllowedMethod("OPTIONS");
        config.addAllowedMethod("HEAD");
        config.addAllowedMethod("GET");
        config.addAllowedMethod("PUT");
        config.addAllowedMethod("POST");
        config.addAllowedMethod("DELETE");
        config.addAllowedMethod("PATCH");
        config.addExposedHeader("Authorization");

        config.setMaxAge((long) 3600000);
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
	@Bean
	public AuthenticationManager authManager(HttpSecurity http) throws Exception {
		AuthenticationManagerBuilder authenticationManagerBuilder = http
				.getSharedObject(AuthenticationManagerBuilder.class);
		authenticationManagerBuilder.authenticationProvider(authProvider);
		return authenticationManagerBuilder.build();
	}	
	@Bean
	public CommandLineRunner initDefaultAdmin(UserRepository usersRepository, PasswordEncoder passwordEncoder) {
	    return args -> {
	        if (!usersRepository.existsByUsername("admin")) {
	            User admin = new User(
	                "admin",
	                "admin@gmail.com",
	                passwordEncoder.encode("adminPass")
	            );
	            
	            // Assign ADMIN role
	            admin.setRole(Role.ADMIN);

	            usersRepository.save(admin);
	            System.out.println("Default ADMIN user created: admin / adminPass");
	        } else {
	            System.out.println("Admin user already exists. Skipping creation.");
	        }
	    };
	}

}
