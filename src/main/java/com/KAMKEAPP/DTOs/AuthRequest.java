/*
 * Decompiled with CFR 0.152.
 */
package com.KAMKEAPP.DTOs;

import com.KAMKEAPP.model.Role;

public class AuthRequest {
    private String username;
    private String password;
    private String mobileNo;
    private String otp;
    private Role role;

    public String toString() {
        return "AuthRequest{username='" + this.username + '\'' + ", password='*****', mobileNo='" + this.mobileNo + '\'' + ", otp='" + this.otp + '\'' + ", role=" + (this.role) + '}';
    }

    public String getOtp() {
        return this.otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }

    public String getMobileNo() {
        return this.mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public String getUsername() {
        return this.username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return this.password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return this.role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}


