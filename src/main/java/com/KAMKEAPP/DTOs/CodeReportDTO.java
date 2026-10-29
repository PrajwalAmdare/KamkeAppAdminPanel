package com.KAMKEAPP.DTOs;

import java.util.List;
import java.util.Map;

public class CodeReportDTO {
    private Map<String, Object> ownerInfo;
    private PageResponseDTO<Map<String, Object>> referralsPage;
    private Map<String, Object> summary;

    public CodeReportDTO() {
    }

    public CodeReportDTO(Map<String, Object> ownerInfo, PageResponseDTO<Map<String, Object>> referralsPage,
                         Map<String, Object> summary) {
        this.ownerInfo = ownerInfo;
        this.referralsPage = referralsPage;
        this.summary = summary;
    }

    public Map<String, Object> getOwnerInfo() {
        return ownerInfo;
    }

    public void setOwnerInfo(Map<String, Object> ownerInfo) {
        this.ownerInfo = ownerInfo;
    }

    public PageResponseDTO<Map<String, Object>> getReferralsPage() {
        return referralsPage;
    }

    public void setReferralsPage(PageResponseDTO<Map<String, Object>> referralsPage) {
        this.referralsPage = referralsPage;
    }

    public Map<String, Object> getSummary() {
        return summary;
    }

    public void setSummary(Map<String, Object> summary) {
        this.summary = summary;
    }
}
