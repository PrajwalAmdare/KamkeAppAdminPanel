package com.KAMKEAPP.DTOs;

import com.KAMKEAPP.model.Role;

public class AuthRequest {
	private String username; // for username-password login
	private String password; // for username-password login

	private String mobileNo; // for mobile-otp login
	private String otp; // for mobile-otp login

	private Role role; // required in both
	
	
	@Override
	public String toString() {
	    return "AuthRequest{" +
	            "username='" + username + '\'' +
	            ", password='*****'" + // Hide password
	            ", mobileNo='" + mobileNo + '\'' +
	            ", otp='" + otp + '\'' +
	            ", role=" + role +
	            '}';
	}


	public String getOtp() {
		return otp;
	}

	public void setOtp(String otp) {
		this.otp = otp;
	}

	public String getMobileNo() {
		return mobileNo;
	}

	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

}
