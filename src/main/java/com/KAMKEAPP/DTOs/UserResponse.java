package com.KAMKEAPP.DTOs;

import com.KAMKEAPP.model.Role;

public class UserResponse {
    private Long id;
    private String username;
    private String mobileNo;
    private Role role;
    private String token;

    public UserResponse(Long id, String username, String mobileNo, Role role, String token) {
        this.id = id;
        this.username = username;
        this.mobileNo = mobileNo;
        this.role = role;
        this.token = token;
    }

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getMobileNo() {
		return mobileNo;
	}

	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

    // Getters and Setters
    
    
    
}

