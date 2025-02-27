package com.KAMKEAPP.DTOs;

import com.KAMKEAPP.model.Role;

public class AuthResponse {
	private String token;
	private String username;
	private Role role; 

	public AuthResponse(String username,String token,Role role) {
		this.username = username;
		this.token = token;
		this.role = role;
	}
	
	// Getters & Setters
		
	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}


}
