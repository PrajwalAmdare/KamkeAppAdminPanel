package com.KAMKEAPP.DTOs;

import java.util.List;
import java.util.Map;

public class RevenueReportDTO {
    private Map<String, Object> summary;
    private Map<String, Object> chartData;
    private List<Map<String, Object>> breakdownTable;

    public RevenueReportDTO() {
    }

    public RevenueReportDTO(Map<String, Object> summary, Map<String, Object> chartData, List<Map<String, Object>> breakdownTable) {
        this.summary = summary;
        this.chartData = chartData;
        this.breakdownTable = breakdownTable;
    }

    public Map<String, Object> getSummary() {
        return summary;
    }

    public void setSummary(Map<String, Object> summary) {
        this.summary = summary;
    }

    public Map<String, Object> getChartData() {
        return chartData;
    }

    public void setChartData(Map<String, Object> chartData) {
        this.chartData = chartData;
    }

    public List<Map<String, Object>> getBreakdownTable() {
        return breakdownTable;
    }

    public void setBreakdownTable(List<Map<String, Object>> breakdownTable) {
        this.breakdownTable = breakdownTable;
    }
}
