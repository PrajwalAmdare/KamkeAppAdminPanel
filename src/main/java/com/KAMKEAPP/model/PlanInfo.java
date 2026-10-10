package com.KAMKEAPP.model;

import java.time.LocalDate;

public class PlanInfo {
    private final PlanType plan;
    private final LocalDate expiresAt;

    public PlanInfo(PlanType plan, LocalDate expiresAt) {
        this.plan = plan;
        this.expiresAt = expiresAt;
    }

    public PlanType getPlan() {
        return plan;
    }

    public LocalDate getExpiresAt() {
        return expiresAt;
    }
}
