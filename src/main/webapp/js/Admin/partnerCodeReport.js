/**
 * Promotional Partner - Code-Based Report JavaScript
 */

let currentCode = "KAMKEADMIN";
let currentPage = 0;
let pageSize = 10;
let currentSortBy = "srNo";
let currentSortDir = "asc";

$(document).ready(function () {
    loadAllReferralCodes();

    // Check if code passed via URL
    const urlParams = new URLSearchParams(window.location.search);
    const codeParam = urlParams.get("code");
    if (codeParam && codeParam.trim().length > 0) {
        currentCode = codeParam.trim();
        $("#codeSearchInput").val(currentCode);
    } else {
        $("#codeSearchInput").val("KAMKEADMIN");
    }

    loadCodeReport();

    // Enter key triggers search
    $("#codeSearchInput").on("keypress", function (e) {
        if (e.which === 13) {
            searchByCode();
        }
    });
});

// Load all referral codes for datalist suggestions
function loadAllReferralCodes() {
    $.ajax({
        url: "api/admin/partner/all-codes",
        type: "GET",
        success: function (res) {
            if (res.status === "success" && res.data) {
                const datalist = $("#codeSuggestionsList");
                datalist.empty();
                res.data.forEach(item => {
                    datalist.append(`<option value="${item.code}">${item.label}</option>`);
                });
            }
        }
    });
}

function selectAdminCode() {
    $("#codeSearchInput").val("KAMKEADMIN");
    searchByCode();
}

function searchByCode() {
    const inputVal = $("#codeSearchInput").val().trim();
    if (!inputVal) {
        showToast("Please enter a referral code.", "warning");
        return;
    }
    currentCode = inputVal.toUpperCase();
    $("#codeSearchInput").val(currentCode);
    currentPage = 0;
    loadCodeReport();
}

function applyFilters() {
    currentPage = 0;
    loadCodeReport();
}

function resetReportFilters() {
    $("#monthFilter").val("");
    $("#statusFilter").val("ALL");
    currentPage = 0;
    loadCodeReport();
}

function renderReportSkeleton(count = 5) {
    let rows = "";
    for (let i = 0; i < count; i++) {
        rows += `
            <tr class="skeleton-row">
                <td><div class="skeleton-box skeleton-text" style="width: 20px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 140px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 110px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 100px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 75px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 80px;"></div></td>
                <td class="text-right"><div class="skeleton-box skeleton-text" style="width: 80px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 90px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 90px;"></div></td>
            </tr>
        `;
    }
    $("#codeReportTableBody").html(rows);
    $("#codeReportTableFoot").empty();
}

// Fetch code report data
function loadCodeReport() {
    renderReportSkeleton(pageSize > 10 ? 10 : pageSize);
    $("#currentCodeDisplay").text(currentCode);

    const params = {
        code: currentCode,
        month: $("#monthFilter").val(),
        status: $("#statusFilter").val(),
        page: currentPage,
        size: pageSize,
        sortBy: currentSortBy,
        sortDir: currentSortDir
    };

    $.ajax({
        url: "api/admin/partner/code-report",
        type: "GET",
        data: params,
        success: function (res) {
            if (res.status === "success" && res.data) {
                renderOwnerInfo(res.data.ownerInfo);
                renderReportTable(res.data.referralsPage, res.data.summary);
            } else {
                renderEmptyReportTable();
            }
        },
        error: function (xhr) {
            console.error("Failed to load code report:", xhr);
            $("#codeReportTableBody").html(`
                <tr>
                    <td colspan="9" class="text-center py-5">
                        <div class="text-danger mb-2"><i class="bi bi-exclamation-triangle" style="font-size: 32px;"></i></div>
                        <h6 class="text-danger">Failed to fetch report for code ${escapeHtml(currentCode)}</h6>
                    </td>
                </tr>
            `);
        }
    });
}

function renderOwnerInfo(owner) {
    if (!owner) return;
    $("#ownerName").text(owner.name || "N/A");
    $("#ownerMobile").text(owner.mobile || "-");
    $("#ownerService").text(owner.mainService || "-");
    $("#ownerJoined").text(owner.joinedDate || "-");
    $("#ownerRoleBadge").text(owner.role || "MEMBER");

    $("#ownerTotalReferrals").text((owner.totalReferrals || 0).toLocaleString("en-IN"));
    $("#ownerTotalIncome").text(formatCurrency(owner.totalIncomeEarned));
}

function renderReportTable(pagedData, summary) {
    const list = pagedData.content || [];
    const totalElements = pagedData.totalElements || 0;

    if (list.length === 0) {
        renderEmptyReportTable();
        renderPaginationControls(0, 0, 0, pageSize);
        return;
    }

    let tbody = "";
    list.forEach(item => {
        const isActive = item.membershipStatus === "ACTIVE";
        const statusBadge = isActive
            ? `<span class="badge-status badge-status-active"><i class="fa-solid fa-circle-check"></i> Active</span>`
            : `<span class="badge-status badge-status-inactive"><i class="fa-solid fa-circle-xmark"></i> Inactive</span>`;

        tbody += `
            <tr>
                <td class="font-weight-bold text-muted">${item.srNo}</td>
                <td class="font-weight-bold text-dark">${escapeHtml(item.name || "N/A")}</td>
                <td><span class="badge badge-light border">${escapeHtml(item.mainService || item.role || "N/A")}</span></td>
                <td>${escapeHtml(item.mobile || "N/A")}</td>
                <td>${statusBadge}</td>
                <td>${formatCurrency(item.planPrice)}</td>
                <td class="text-right font-weight-bold text-success">${formatCurrency(item.perReferralIncome)}</td>
                <td><small class="text-muted">${item.joinedDate || "-"}</small></td>
                <td><small class="${isActive ? 'text-dark font-weight-bold' : 'text-muted'}">${item.membershipEndDate || "-"}</small></td>
            </tr>
        `;
    });

    $("#codeReportTableBody").html(tbody);

    // Cumulative Total Row at Bottom
    const totalPlan = summary ? summary.totalPlanAmount : 0;
    const totalIncome = summary ? summary.totalIncome : 0;
    const totalMembers = summary ? summary.totalCount : totalElements;

    $("#codeReportTableFoot").html(`
        <tr>
            <td colspan="5" class="text-uppercase font-weight-bold text-dark py-3">
                <i class="fa-solid fa-calculator text-primary mr-1"></i> Total (${totalMembers.toLocaleString("en-IN")} Referred Members)
            </td>
            <td class="py-3 text-dark font-weight-bold">${formatCurrency(totalPlan)}</td>
            <td class="py-3 text-right text-success font-weight-bold" style="font-size: 15px;">${formatCurrency(totalIncome)}</td>
            <td colspan="2" class="py-3 text-muted"><small>Net Income Paid</small></td>
        </tr>
    `);

    renderPaginationControls(pagedData.currentPage, pagedData.totalPages, totalElements, pagedData.pageSize);
}

function renderEmptyReportTable() {
    $("#codeReportTableBody").html(`
        <tr>
            <td colspan="9">
                <div class="empty-state">
                    <div class="empty-state-icon"><i class="bi bi-upc"></i></div>
                    <div class="empty-state-title">No referrals found</div>
                    <div class="empty-state-text">No registered members were found under code <strong>${escapeHtml(currentCode)}</strong> with the selected filters.</div>
                </div>
            </td>
        </tr>
    `);
    $("#codeReportTableFoot").empty();
}

function renderPaginationControls(current, totalPages, totalElements, size) {
    if (totalElements === 0) {
        $("#pageInfoText").text("Showing 0 of 0 records");
        $("#pageControls").empty();
        return;
    }

    const fromRecord = current * size + 1;
    const toRecord = Math.min((current + 1) * size, totalElements);
    $("#pageInfoText").text(`Showing ${fromRecord} to ${toRecord} of ${totalElements.toLocaleString("en-IN")} referrals`);

    let controls = "";
    controls += `<button class="pp-page-btn" onclick="goToPage(${current - 1})" ${current === 0 ? "disabled" : ""}><i class="bi bi-chevron-left"></i></button>`;

    const maxButtons = 5;
    let startPage = Math.max(0, current - 2);
    let endPage = Math.min(totalPages - 1, startPage + maxButtons - 1);
    if (endPage - startPage < maxButtons - 1) {
        startPage = Math.max(0, endPage - maxButtons + 1);
    }

    for (let i = startPage; i <= endPage; i++) {
        controls += `<button class="pp-page-btn ${i === current ? 'active' : ''}" onclick="goToPage(${i})">${i + 1}</button>`;
    }

    controls += `<button class="pp-page-btn" onclick="goToPage(${current + 1})" ${current >= totalPages - 1 ? "disabled" : ""}><i class="bi bi-chevron-right"></i></button>`;
    $("#pageControls").html(controls);
}

function goToPage(page) {
    currentPage = page;
    loadCodeReport();
}

function changePageSize(size) {
    pageSize = parseInt(size, 10);
    currentPage = 0;
    loadCodeReport();
}

function sortByCol(column) {
    if (currentSortBy === column) {
        currentSortDir = currentSortDir === "asc" ? "desc" : "asc";
    } else {
        currentSortBy = column;
        currentSortDir = "asc";
    }

    $(".sortable i").attr("class", "bi bi-arrow-down-up text-muted ml-1");
    const iconClass = currentSortDir === "asc" ? "bi bi-arrow-up text-primary ml-1" : "bi bi-arrow-down text-primary ml-1";
    $(`#sort-${column}`).attr("class", iconClass);

    currentPage = 0;
    loadCodeReport();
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

function exportCodeReport(format) {
    const code = currentCode || "KAMKEADMIN";
    const month = $("#monthFilter").val() || "";
    const status = $("#statusFilter").val() || "ALL";
    const exportUrl = `api/admin/partner/code-report/export?code=${encodeURIComponent(code)}&month=${encodeURIComponent(month)}&status=${encodeURIComponent(status)}&format=${format}`;
    window.location.href = exportUrl;
}

