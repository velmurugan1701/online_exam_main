package com.hcl.online_exam.payload;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import com.hcl.online_exam.entity.Role;

public class SignupRequest {

    @NotBlank
    private String username;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String password;
    
//    private String address;

    private Role role;

    public SignupRequest() {}

    public SignupRequest(String username, String email, String password,  Role role) {
        this.username = username;
        this.email = email;
        this.password = password;
//        this.address = address;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
    
//    public String getAddress() {
//        return address;
//    }
//
//    public void setAddress(String address) {
//        this.address = address;
//    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

	@Override
	public String toString() {
		return "SignupRequest [username=" + username + ", email=" + email + ", password=" + password + ", address=" +  ",  role=" + role
				+ "]";
	}
    
}
