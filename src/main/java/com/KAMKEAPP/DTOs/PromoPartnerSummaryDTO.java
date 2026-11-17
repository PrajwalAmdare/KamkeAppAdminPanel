package com.KAMKEAPP.DTOs;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PromoPartnerSummaryDTO {
    private String referralCode;
    private BigDecimal totalIncome;
    private BigDecimal availableBalance;
    private WithdrawalWindowDTO withdrawalWindow;
    private PartnerMembershipStatusDTO membershipStatus;

    public PromoPartnerSummaryDTO() {
    }

    public PromoPartnerSummaryDTO(String referralCode, BigDecimal totalIncome, BigDecimal availableBalance,
                                  WithdrawalWindowDTO withdrawalWindow, PartnerMembershipStatusDTO membershipStatus) {
        this.referralCode = referralCode;
        this.totalIncome = totalIncome;
        this.availableBalance = availableBalance;
        this.withdrawalWindow = withdrawalWindow;
        this.membershipStatus = membershipStatus;
    }

    public String getReferralCode() {
        return referralCode;
    }

    public String getCode() {
        return referralCode;
    }

    public void setReferralCode(String referralCode) {
        this.referralCode = referralCode;
    }

    public void setCode(String code) {
        this.referralCode = code;
    }

    public BigDecimal getTotalIncome() {
        return totalIncome;
    }

    public void setTotalIncome(BigDecimal totalIncome) {
        this.totalIncome = totalIncome;
    }

    public BigDecimal getAvailableBalance() {
        return availableBalance;
    }

    public void setAvailableBalance(BigDecimal availableBalance) {
        this.availableBalance = availableBalance;
    }

    public WithdrawalWindowDTO getWithdrawalWindow() {
        return withdrawalWindow;
    }

    public void setWithdrawalWindow(WithdrawalWindowDTO withdrawalWindow) {
        this.withdrawalWindow = withdrawalWindow;
    }

    public PartnerMembershipStatusDTO getMembershipStatus() {
        return membershipStatus;
    }

    public void setMembershipStatus(PartnerMembershipStatusDTO membershipStatus) {
        this.membershipStatus = membershipStatus;
    }

    public static class WithdrawalWindowDTO {
        private boolean isOpen;
        private int startDay;
        private int endDay;
        private int currentDay;
        private String reason;

        public WithdrawalWindowDTO() {
        }

        public WithdrawalWindowDTO(boolean isOpen, int startDay, int endDay, int currentDay) {
            this(isOpen, startDay, endDay, currentDay, isOpen
                    ? "Withdrawal window is open from day " + startDay + " to day " + endDay + " of this month."
                    : "Withdrawal window is closed. Withdrawals are only allowed from day " + startDay + " to day " + endDay + " of each month.");
        }

        public WithdrawalWindowDTO(boolean isOpen, int startDay, int endDay, int currentDay, String reason) {
            this.isOpen = isOpen;
            this.startDay = startDay;
            this.endDay = endDay;
            this.currentDay = currentDay;
            this.reason = reason;
        }

        public boolean isOpen() {
            return isOpen;
        }

        public boolean getIsOpen() {
            return isOpen;
        }

        public String getOpenDate() {
            return ordinal(startDay);
        }

        public String getCloseDate() {
            return ordinal(endDay);
        }

        public String getMessage() {
            return "Monthly withdrawal window is " + (isOpen ? "open now" : "closed")
                    + " (day " + startDay + " to " + endDay + ").";
        }

        private String ordinal(int day) {
            int lastTwoDigits = day % 100;
            if (lastTwoDigits >= 11 && lastTwoDigits <= 13) {
                return day + "th";
            }
            switch (day % 10) {
                case 1:
                    return day + "st";
                case 2:
                    return day + "nd";
                case 3:
                    return day + "rd";
                default:
                    return day + "th";
            }
        }

        public void setOpen(boolean open) {
            isOpen = open;
        }

        public int getStartDay() {
            return startDay;
        }

        public void setStartDay(int startDay) {
            this.startDay = startDay;
        }

        public int getEndDay() {
            return endDay;
        }

        public void setEndDay(int endDay) {
            this.endDay = endDay;
        }

        public int getCurrentDay() {
            return currentDay;
        }

        public void setCurrentDay(int currentDay) {
            this.currentDay = currentDay;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }
    }

    public static class PartnerMembershipStatusDTO {
        private boolean isActive;
        private String planName;
        private LocalDate expiryDate;
        private Long daysRemaining;

        public PartnerMembershipStatusDTO() {
        }

        public PartnerMembershipStatusDTO(boolean isActive, String planName, LocalDate expiryDate, Long daysRemaining) {
            this.isActive = isActive;
            this.planName = planName;
            this.expiryDate = expiryDate;
            this.daysRemaining = daysRemaining;
        }

        public boolean isActive() {
            return isActive;
        }

        public String getStatus() {
            return isActive ? "ACTIVE" : "INACTIVE";
        }

        public void setActive(boolean active) {
            isActive = active;
        }

        public String getPlanName() {
            return planName;
        }

        public void setPlanName(String planName) {
            this.planName = planName;
        }

        public LocalDate getExpiryDate() {
            return expiryDate;
        }

        public void setExpiryDate(LocalDate expiryDate) {
            this.expiryDate = expiryDate;
        }

        public Long getDaysRemaining() {
            return daysRemaining;
        }

        public void setDaysRemaining(Long daysRemaining) {
            this.daysRemaining = daysRemaining;
        }
    }
}
