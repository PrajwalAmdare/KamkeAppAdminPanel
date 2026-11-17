/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.persistence.Column
 *  javax.persistence.Entity
 *  javax.persistence.EnumType
 *  javax.persistence.Enumerated
 *  javax.persistence.GeneratedValue
 *  javax.persistence.GenerationType
 *  javax.persistence.Id
 *  javax.persistence.Table
 *  org.springframework.security.core.GrantedAuthority
 *  org.springframework.security.core.userdetails.UserDetails
 */
package com.KAMKEAPP.model;

import com.KAMKEAPP.model.Role;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.Collection;
import java.time.Instant;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Index;
import javax.persistence.Table;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Entity
@Table(
    name = "users",
    indexes = {
        @Index(name = "idx_users_referral_code", columnList = "referral_code"),
        @Index(name = "idx_users_referred_by_user_id", columnList = "referred_by_user_id")
    }
)
public class User
implements UserDetails {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=true)
    private String username;
    @Column(nullable=true)
    @JsonIgnore
    private String password;
    @Column(nullable=true)
    private Boolean enabled = true;
    @Column(nullable=true)
    private String mobileNo;
    @Column(nullable=true)
    @JsonIgnore
    private String otp;
    @Enumerated(value=EnumType.STRING)
    @Column(nullable=true)
    private Role role;
    @Column(name = "referral_code", nullable=true, unique=true)
    private String referralCode;
    @Column(name = "referred_by_code", nullable=true)
    private String referredByCode;
    @Column(name="referred_by_user_id", nullable=true)
    private Long referredByUserId;
    @Column(name="referral_code_used", nullable=true)
    private String referralCodeUsed;
    @Column(nullable=true)
    private Double walletBalance = 0.0;
    @Column(nullable=true)
    private String razorpayContactId;
    @Column(nullable=true)
    private String razorpayFundAccountId;
    private boolean mfaEnabled = false;
    @Column(length=512)
    @JsonIgnore
    private String mfaSecret;
    @Column(length=512)
    @JsonIgnore
    private String pendingMfaSecret;
    @Column(length=1024)
    @JsonIgnore
    private String mfaRecoveryCodeHashes;
    @Column(length=64)
    @JsonIgnore
    private String mfaChallengeHash;
    @JsonIgnore
    private Instant mfaChallengeExpiresAt;
    @Column(nullable=true)
    @JsonIgnore
    private Integer mfaChallengeAttempts = 0;

    public Collection<? extends GrantedAuthority> getAuthorities() {
        return null;
    }

    public String getUsername() {
        return this.username;
    }

    public String getPassword() {
        return this.password;
    }

    public boolean isAccountNonExpired() {
        return true;
    }

    public boolean isAccountNonLocked() {
        return true;
    }

    public boolean isCredentialsNonExpired() {
        return true;
    }

    public boolean isEnabled() {
        return Boolean.TRUE.equals(this.enabled);
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMobileNo() {
        return this.mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public String getOtp() {
        return this.otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }

    public Role getRole() {
        return this.role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public String getReferralCode() {
        return this.referralCode;
    }

    public void setReferralCode(String referralCode) {
        this.referralCode = referralCode;
    }

    public String getReferredByCode() {
        return this.referredByCode;
    }

    public void setReferredByCode(String referredByCode) {
        this.referredByCode = referredByCode;
    }

    public Long getReferredByUserId() {
        return this.referredByUserId;
    }

    public void setReferredByUserId(Long referredByUserId) {
        this.referredByUserId = referredByUserId;
    }

    public String getReferralCodeUsed() {
        return this.referralCodeUsed;
    }

    public void setReferralCodeUsed(String referralCodeUsed) {
        this.referralCodeUsed = referralCodeUsed;
    }

    public Double getWalletBalance() {
        return this.walletBalance;
    }

    public void setWalletBalance(Double walletBalance) {
        this.walletBalance = walletBalance;
    }

    public String getRazorpayContactId() {
        return razorpayContactId;
    }

    public void setRazorpayContactId(String razorpayContactId) {
        this.razorpayContactId = razorpayContactId;
    }

    public String getRazorpayFundAccountId() {
        return razorpayFundAccountId;
    }

    public void setRazorpayFundAccountId(String razorpayFundAccountId) {
        this.razorpayFundAccountId = razorpayFundAccountId;
    }

    public boolean isMfaEnabled() {
        return mfaEnabled;
    }

    public void setMfaEnabled(boolean mfaEnabled) {
        this.mfaEnabled = mfaEnabled;
    }

    public String getMfaSecret() {
        return mfaSecret;
    }

    public void setMfaSecret(String mfaSecret) {
        this.mfaSecret = mfaSecret;
    }

    public String getPendingMfaSecret() {
        return pendingMfaSecret;
    }

    public void setPendingMfaSecret(String pendingMfaSecret) {
        this.pendingMfaSecret = pendingMfaSecret;
    }

    public String getMfaRecoveryCodeHashes() {
        return mfaRecoveryCodeHashes;
    }

    public void setMfaRecoveryCodeHashes(String mfaRecoveryCodeHashes) {
        this.mfaRecoveryCodeHashes = mfaRecoveryCodeHashes;
    }

    public String getMfaChallengeHash() {
        return mfaChallengeHash;
    }

    public void setMfaChallengeHash(String mfaChallengeHash) {
        this.mfaChallengeHash = mfaChallengeHash;
    }

    public Instant getMfaChallengeExpiresAt() {
        return mfaChallengeExpiresAt;
    }

    public void setMfaChallengeExpiresAt(Instant mfaChallengeExpiresAt) {
        this.mfaChallengeExpiresAt = mfaChallengeExpiresAt;
    }

    public Integer getMfaChallengeAttempts() {
        return mfaChallengeAttempts;
    }

    public void setMfaChallengeAttempts(Integer mfaChallengeAttempts) {
        this.mfaChallengeAttempts = mfaChallengeAttempts;
    }
}
