package com.KAMKEAPP.DTOs;

import java.util.List;
import java.util.Map;

public class MemberDetailDTO {
    private Map<String, Object> profile;
    private List<Map<String, Object>> membershipHistory;
    private Map<String, Object> referralBalance;
    private List<Map<String, Object>> referralList;

    public MemberDetailDTO() {
    }

    public MemberDetailDTO(Map<String, Object> profile, List<Map<String, Object>> membershipHistory,
                          Map<String, Object> referralBalance, List<Map<String, Object>> referralList) {
        this.profile = profile;
        this.membershipHistory = membershipHistory;
        this.referralBalance = referralBalance;
        this.referralList = referralList;
    }

    public Map<String, Object> getProfile() {
        return profile;
    }

    public void setProfile(Map<String, Object> profile) {
        this.profile = profile;
    }

    public List<Map<String, Object>> getMembershipHistory() {
        return membershipHistory;
    }

    public void setMembershipHistory(List<Map<String, Object>> membershipHistory) {
        this.membershipHistory = membershipHistory;
    }

    public Map<String, Object> getReferralBalance() {
        return referralBalance;
    }

    public void setReferralBalance(Map<String, Object> referralBalance) {
        this.referralBalance = referralBalance;
    }

    public List<Map<String, Object>> getReferralList() {
        return referralList;
    }

    public void setReferralList(List<Map<String, Object>> referralList) {
        this.referralList = referralList;
    }
}
