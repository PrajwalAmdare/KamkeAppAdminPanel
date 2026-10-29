/**
 * Promotional Partner - Revenue Report JavaScript
 */

let selectedPeriod = "THIS_MONTH";
let currentGroupBy = "DAY";
let revenueChart = null;

$(document).ready(function () {
    loadRevenueReport();
});

function selectPeriod(period) {
    selectedPeriod = period;

    // Update button active styling
    $("#periodBtnGroup button").removeClass("btn-primary active").addClass("btn-outline-secondary");
    $(`#periodBtnGroup button:contains('${getPeriodBtnText(period)}')`).removeClass("btn-outline-secondary").addClass("btn-primary active");

    if (period === "CUSTOM") {
        $("#customDateRangeBox").removeClass("d-none").addClass("d-flex");
    } else {
        $("#customDateRangeBox").removeClass("d-flex").addClass("d-none");
        loadRevenueReport();
    }
}

function getPeriodBtnText(period) {
    switch (period) {
        case "TODAY": return "Today";
        case "YESTERDAY": return "Yesterday";
        case "THIS_WEEK": return "This Week";
        case "THIS_MONTH": return "This Month";
        case "LAST_MONTH": return "Last Month";
        case "CUSTOM": return "Custom Range";
        default: return "This Month";
    }
}

function applyRevenueCustomRange() {
    const start = $("#revenueStartDate").val();
    const end = $("#revenueEndDate").val();
    if (!start || !end) {
        showToast("Please choose both start and end date.", "warning");
        return;
    }
    loadRevenueReport();
}

function toggleGroupBy(type) {
    currentGroupBy = type;
    if (type === "DAY") {
        $("#groupByDayBtn").addClass("btn-primary active").removeClass("btn-outline-secondary");
        $("#groupByMonthBtn").removeClass("btn-primary active").addClass("btn-outline-secondary");
    } else {
        $("#groupByMonthBtn").addClass("btn-primary active").removeClass("btn-outline-secondary");
        $("#groupByDayBtn").removeClass("btn-primary active").addClass("btn-outline-secondary");
    }
    loadRevenueReport();
}

function loadRevenueReport() {
    $("#chartRangeBadge").text(getPeriodBtnText(selectedPeriod));
    $("#tablePeriodLabel").text("Grouped by " + (currentGroupBy === "DAY" ? "Day" : "Month"));

    const params = {
        period: selectedPeriod,
        groupBy: currentGroupBy,
        startDate: $("#revenueStartDate").val(),
        endDate: $("#revenueEndDate").val()
    };

    $.ajax({
        url: "api/admin/partner/revenue-report",
        type: "GET",
        data: params,
        success: function (res) {
            if (res.status === "success" && res.data) {
                renderSummaryCards(res.data.summary);
                renderRevenueChart(res.data.chartData);
                renderBreakdownTable(res.data.breakdownTable, res.data.summary);
            } else {
                showToast("Failed to load revenue data.", "error");
            }
        },
        error: function (xhr) {
            console.error("Failed to load revenue report:", xhr);
            showToast("Error retrieving revenue report.", "error");
        }
    });
}

function renderSummaryCards(s) {
    if (!s) return;
    $("#sumTotalRevenue").text(formatCurrency(s.totalRevenue));
    $("#sumActivationsRenewals").text(`${s.activationsCount} / ${s.renewalsCount}`);
    $("#sumActivationsDetail").html(`<span class="text-primary font-weight-bold">${s.activationsCount}</span> Activations, <span class="text-info font-weight-bold">${s.renewalsCount}</span> Renewals`);
    $("#sumCommissionPayable").text(formatCurrency(s.referralCommissionPayable));
    $("#commissionPctHint").html(`<i class="fa-solid fa-handshake mr-1"></i> Based on ${s.commissionPercentage || 20}% partner commission`);
    $("#sumNetRevenue").text(formatCurrency(s.netRevenue));
}

function renderRevenueChart(chartData) {
    const container = document.querySelector("#revenueChartContainer");
    if (!container) return;

    if (revenueChart) {
        revenueChart.destroy();
    }

    const categories = (chartData && chartData.categories && chartData.categories.length > 0)
        ? chartData.categories
        : ["No Data"];
    const revenueSeries = (chartData && chartData.revenueSeries && chartData.revenueSeries.length > 0)
        ? chartData.revenueSeries
        : [0];
    const netSeries = (chartData && chartData.netSeries && chartData.netSeries.length > 0)
        ? chartData.netSeries
        : [0];
    const commissionSeries = (chartData && chartData.commissionSeries && chartData.commissionSeries.length > 0)
        ? chartData.commissionSeries
        : [0];

    const options = {
        series: [
            {
                name: "Total Membership Revenue",
                data: revenueSeries
            },
            {
                name: "Net Platform Revenue",
                data: netSeries
            },
            {
                name: "Referral Commission Payable",
                data: commissionSeries
            }
        ],
        chart: {
            type: "area",
            height: 350,
            fontFamily: "Inter, sans-serif",
            toolbar: {
                show: true,
                tools: {
                    download: true,
                    selection: false,
                    zoom: false,
                    zoomin: false,
                    zoomout: false,
                    pan: false,
                    reset: false
                }
            }
        },
        colors: ["#078ab8", "#10b981", "#f59e0b"],
        dataLabels: {
            enabled: false
        },
        stroke: {
            curve: "smooth",
            width: 2.5
        },
        fill: {
            type: "gradient",
            gradient: {
                shadeIntensity: 1,
                opacityFrom: 0.45,
                opacityTo: 0.05,
                stops: [0, 90, 100]
            }
        },
        xaxis: {
            categories: categories,
            labels: {
                style: {
                    colors: "#64748b",
                    fontSize: "12px"
                }
            }
        },
        yaxis: {
            labels: {
                formatter: function (value) {
                    return "₹ " + Number(value).toLocaleString("en-IN");
                },
                style: {
                    colors: "#64748b",
                    fontSize: "12px"
                }
            }
        },
        tooltip: {
            y: {
                formatter: function (val) {
                    return formatCurrency(val);
                }
            }
        },
        legend: {
            position: "top",
            horizontalAlign: "right",
            fontSize: "13px"
        }
    };

    container.innerHTML = "";
    revenueChart = new ApexCharts(container, options);
    revenueChart.render();
}

function renderBreakdownTable(tableRows, summary) {
    if (!tableRows || tableRows.length === 0) {
        $("#revenueTableBody").html(`
            <tr>
                <td colspan="6" class="text-center py-4 text-muted">
                    <i class="bi bi-calendar-x mr-1"></i> No revenue transactions recorded in this period.
                </td>
            </tr>
        `);
        $("#revenueTableFoot").empty();
        return;
    }

    let tbody = "";
    tableRows.forEach(row => {
        tbody += `
            <tr>
                <td class="font-weight-bold text-dark">${escapeHtml(row.periodLabel)}</td>
                <td class="text-right font-weight-bold text-primary">${formatCurrency(row.totalRevenue)}</td>
                <td class="text-center"><span class="badge badge-light border px-2 py-1">${row.activationsCount}</span></td>
                <td class="text-center"><span class="badge badge-light border px-2 py-1">${row.renewalsCount}</span></td>
                <td class="text-right font-weight-bold text-warning">${formatCurrency(row.commissionPayable)}</td>
                <td class="text-right font-weight-bold text-success" style="font-size: 14.5px;">${formatCurrency(row.netRevenue)}</td>
            </tr>
        `;
    });

    $("#revenueTableBody").html(tbody);

    if (summary) {
        $("#revenueTableFoot").html(`
            <tr>
                <td class="text-uppercase py-3 font-weight-bold text-dark">
                    <i class="fa-solid fa-calculator text-primary mr-1"></i> Total
                </td>
                <td class="text-right py-3 text-primary font-weight-bold" style="font-size: 15px;">${formatCurrency(summary.totalRevenue)}</td>
                <td class="text-center py-3"><span class="badge badge-primary px-2 py-1">${summary.activationsCount}</span></td>
                <td class="text-center py-3"><span class="badge badge-info px-2 py-1">${summary.renewalsCount}</span></td>
                <td class="text-right py-3 text-warning font-weight-bold" style="font-size: 15px;">${formatCurrency(summary.referralCommissionPayable)}</td>
                <td class="text-right py-3 text-success font-weight-bold" style="font-size: 16px;">${formatCurrency(summary.netRevenue)}</td>
            </tr>
        `);
    }
}

function escapeHtml(text) {
    if (!text) return "";
    return text.toString()
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#039;");
}

function exportRevenueReport(format) {
    if (format === "pdf") {
        exportTableToPDF('revenueBreakdownTable', 'Kamke Revenue Report', 'Kamke_Revenue_Report.pdf');
        return;
    }
    const start = $("#revenueStartDate").val() || "";
    const end = $("#revenueEndDate").val() || "";
    const url = `api/admin/partner/revenue/export?period=${encodeURIComponent(selectedPeriod)}&startDate=${encodeURIComponent(start)}&endDate=${encodeURIComponent(end)}&groupBy=${encodeURIComponent(currentGroupBy)}&format=${format}`;
    window.location.href = url;
}

