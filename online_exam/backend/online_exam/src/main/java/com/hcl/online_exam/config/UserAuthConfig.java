package com.hcl.online_exam.config;

import java.util.ArrayList;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.hcl.online_exam.entity.Role;
import com.hcl.online_exam.entity.User;
import com.hcl.online_exam.repository.UserRepository;
import com.hcl.online_exam.util.AuthUtil;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UserAuthConfig implements AuthenticationProvider {

	private static final Logger logger = LoggerFactory.getLogger(UserAuthConfig.class);
	@Autowired
	UserRepository usersRepository;

	@Autowired
	PasswordEncoder passwordEncoder;
	@Autowired
	private AuthUtil authUtil;

	@Override
	public Authentication authenticate(Authentication authentication) throws AuthenticationException {

		String username = authentication.getName();

		String pwd = authentication.getCredentials().toString();
		logger.info("Username's Email ID refered as username :{}", username);

		logger.info("Fetching from DB {}", usersRepository.findByEmail(username));
		User usersObj = authUtil.getUserByEmailOrUsername(username);
		logger.info("User Object is {}", usersObj);
		if (usersObj == null) {
			throw new UsernameNotFoundException("User not found: " + username);
		} else if (passwordEncoder.matches(pwd, usersObj.getPassword())) {
			logger.info(" As password matched, User obj {} is", usersObj);
			List<GrantedAuthority> authorities = new ArrayList<>();
			// authorities.add(new SimpleGrantedAuthority((String)usersObj.getRoles()));
//			for (Role role : usersObj.getRoles()) {
				authorities.add(new SimpleGrantedAuthority("ROLE_" + usersObj.getRole()));
//			}
			return new UsernamePasswordAuthenticationToken(username, pwd, authorities);

		} else {

			logger.info("Bad Credentials Alert");
			throw new BadCredentialsException("Invalid Password");
		}
	}

	@Override
	public boolean supports(Class<?> authentication) {
		return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
	}
}