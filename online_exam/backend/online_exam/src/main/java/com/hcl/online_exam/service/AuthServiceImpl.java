package com.hcl.online_exam.service;

import com.hcl.online_exam.client.EmailClient;
import com.hcl.online_exam.entity.Role;

import com.hcl.online_exam.entity.User;
import com.hcl.online_exam.payload.*;
import com.hcl.online_exam.repository.UserRepository;
import com.hcl.online_exam.security.SecurityConstants;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class AuthServiceImpl implements AuthService {

	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private UserRepository usersRepository;

	@Autowired
	private PasswordEncoder encoder;
	

	@Autowired
	private EmailClient emailClient;

	
    private final ConcurrentHashMap<String, OtpDetails> otpStore = new ConcurrentHashMap<>();


	@Override
	public AuthenticationResult login(LoginRequest loginRequest) {
	    User userToLogin = usersRepository.findByUsername(loginRequest.getUsername())
//	            .or(() -> usersRepository.findByEmail(loginRequest.get()))
	            .orElseThrow(() -> new RuntimeException("User not found"));

	    // ✅ Use raw password from request, not encoded one
	    Authentication authentication = authenticationManager.authenticate(
	            new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

	    SecurityContextHolder.getContext().setAuthentication(authentication);

	    SecretKey key = Keys.hmacShaKeyFor(SecurityConstants.JWT_KEY.getBytes(StandardCharsets.UTF_8));
	    String jwt = Jwts.builder()
	            .setIssuer("SpringEcomApp")
	            .setSubject("JWT Token")
	            .claim("username", authentication.getName())
//	            .claim("authorities", authentication.getAuthorities().toString())
				.claim("authorities", authentication.getAuthorities().stream()
						.map(auth -> auth.getAuthority())
						.collect(Collectors.joining(",")))
				.setIssuedAt(new Date())
	            .setExpiration(new Date(System.currentTimeMillis() + 3000000))
	            .signWith(key)
	            .compact();

	    ResponseCookie jwtCookie = ResponseCookie.from("jwt", jwt)
	            .httpOnly(true)
	            .path("/")
	            .maxAge(((long)8 * 60) * 60)
	            .build();

	    List<String> roles = authentication.getAuthorities()
	            .stream()
	            .map(auth -> auth.getAuthority())
	            .collect(Collectors.toList());

	    UserInfoResponse response = new UserInfoResponse(
	            userToLogin.getId(),
	            userToLogin.getUsername(),
	            userToLogin.getEmail(),
	            roles,
	            jwt
	    );

	    return new AuthenticationResult(jwtCookie, response);
	}

	@Override
	public ResponseEntity<?> register(SignupRequest signupRequest) {
		if (usersRepository.existsByUsername(signupRequest.getUsername())) {
			return ResponseEntity.badRequest().body(new MessageResponse("Error: Username already taken!"));
		}
		if (usersRepository.existsByEmail(signupRequest.getEmail())) {
			return ResponseEntity.badRequest().body(new MessageResponse("Error: Email already in use!"));
		}

		User user = new User();
		user.setUsername(signupRequest.getUsername());
		user.setEmail(signupRequest.getEmail());
		user.setPassword(encoder.encode(signupRequest.getPassword()));
//		user.setAddress(signupRequest.getAddress());
		
		
		
		user.setRole(signupRequest.getRole());
		
		usersRepository.save(user);
		

		EmailRequest emailRequest = new EmailRequest();
	    emailRequest.setTo(signupRequest.getEmail());
	    emailRequest.setSubject("Welcome to Online Exam");
	    emailRequest.setBody("Hello " + signupRequest.getUsername() + ", your account has been created successfully!");
	
	    // Call email microservice
	    emailClient.sendEmail(emailRequest);


		return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
	}

	@Override
	public ResponseCookie logoutUser() {
		return ResponseCookie.from("jwt", null).path("/").httpOnly(true).maxAge(0).build();
	}

	@Override
	public UserInfoResponse getCurrentUserDetails(Authentication authentication) {
		if (authentication == null)
			return null;
		String identifier = authentication.getName();
		
		 // ✅ Try email first, then username
	    User user = usersRepository.findByEmail(identifier)
	            .or(() -> usersRepository.findByUsername(identifier))
	            .orElseThrow(() -> new RuntimeException("User not found: " + identifier));
	    
		List<String> roles = authentication.getAuthorities()
				.stream()
				.map(auth -> auth.getAuthority())
				.collect(Collectors.toList());

		return new UserInfoResponse(user.getId(), 
				user.getUsername(), 
				user.getEmail(), roles);
	}
	
	public MessageResponse generateOtp(String email) {
        var user = usersRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        int otp = (int)(Math.random() * 9000) + 1000; // 4-digit OTP
        LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(10); // 10 min expiry

        otpStore.put(email, new OtpDetails(otp, expiryTime));

        System.out.println("Generated OTP for " + email + " is: " + otp); // Later send via email
        return new MessageResponse("OTP generated successfully");
    }

    public boolean verifyOtp(String email, int otp) {
        if (!otpStore.containsKey(email)) return false;

        OtpDetails details = otpStore.get(email);
        if (LocalDateTime.now().isAfter(details.getExpiry())) {
            otpStore.remove(email); // Remove expired OTP
            return false;
        }

        return details.getOtp() == otp;
    }

    public boolean resetPassword(String email, String newPassword) {
        var user = usersRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPassword(encoder.encode(newPassword));
        usersRepository.save(user);

        otpStore.remove(email); // Remove OTP after successful reset
        return true;
    }

    // Inner class for OTP details
    private static class OtpDetails {
        private final int otp;
        private final LocalDateTime expiry;

        public OtpDetails(int otp, LocalDateTime expiry) {
            this.otp = otp;
            this.expiry = expiry;
        }

        public int getOtp() { return otp; }
        public LocalDateTime getExpiry() { return expiry; }
    }
}
