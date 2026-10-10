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
import java.util.Collection;
import java.time.Instant;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Entity
@Table(name="users")
public class User
implements UserDetails {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=true)
    private String username;
    @Column(nullable=true)
    private String password;
    @Column(nullable=true)
    private boolean enabled = true;
    @Column(nullable=true)
    private String mobileNo;
    @Column(nullable=true)
    private String otp;
    @Enumerated(value=EnumType.STRING)
    @Column(nullable=true)
    private Role role;
    @Column(nullable=true, unique=true)
    private String referralCode;
    @Column(nullable=true)
    private String referredByCode;
    @Column(nullable=true)
    private Double walletBalance = 0.0;
    @Column(nullable=true)
<<<<<<< HEAD
    private String razorpayFundAccountId;
=======
    private boolean mfaEnabled = false;
    @Column(length=512)
    private String mfaSecret;
    @Column(length=512)
    private String pendingMfaSecret;
    @Column(length=1024)
    private String mfaRecoveryCodeHashes;
    @Column(length=64)
    private String mfaChallengeHash;
    private Instant mfaChallengeExpiresAt;
    @Column(nullable=true)
    private int mfaChallengeAttempts = 0;
>>>>>>> 9b1c4c9600879a30b8fe5d1fa204f9d1d85b5257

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
        return this.enabled;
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

    public void setEnabled(boolean enabled) {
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

    public Double getWalletBalance() {
        return this.walletBalance;
    }

    public void setWalletBalance(Double walletBalance) {
        this.walletBalance = walletBalance;
    }
<<<<<<< HEAD

    public String getRazorpayFundAccountId() {
        return razorpayFundAccountId;
    }

    public void setRazorpayFundAccountId(String razorpayFundAccountId) {
        this.razorpayFundAccountId = razorpayFundAccountId;
    }
}
=======
>>>>>>> 9b1c4c9600879a30b8fe5d1fa204f9d1d85b5257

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

    public int getMfaChallengeAttempts() {
        return mfaChallengeAttempts;
    }

    public void setMfaChallengeAttempts(int mfaChallengeAttempts) {
        this.mfaChallengeAttempts = mfaChallengeAttempts;
    }
}
