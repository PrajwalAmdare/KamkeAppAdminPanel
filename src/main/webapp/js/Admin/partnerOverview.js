/**
 * Promotional Partner - Members Overview JavaScript
 */

let currentPage = 0;
let pageSize = 10;
let currentSortBy = "id";
let currentSortDir = "desc";
let searchDebounceTimer = null;

$(document).ready(function () {
    loadOverviewStats();
    loadServicesDropdown();
    loadMembers();

    // Search input debounce
    $("#searchInput").on("input", function () {
        clearTimeout(searchDebounceTimer);
        searchDebounceTimer = setTimeout(function () {
            currentPage = 0;
            loadMembers();
        }, 350);
    });

    // Filters change
    $("#statusFilter, #serviceFilter, #startDateFilter, #endDateFilter").on("change", function () {
        currentPage = 0;
        loadMembers();
    });
});

// Load top Stat Cards
function loadOverviewStats() {
    $.ajax({
        url: "api/admin/partner/overview-stats",
        type: "GET",
        success: function (res) {
            if (res.status === "success" && res.data) {
                const s = res.data;
                $("#statTotalRegistered").text(s.totalRegistered.toLocaleString("en-IN"));
                $("#statActiveMembers").text(s.activeMembers.toLocaleString("en-IN"));
                $("#statInactiveMembers").text(s.inactiveMembers.toLocaleString("en-IN"));
                $("#statTotalIncomePaid").text(formatCurrency(s.totalReferralIncomePaid));
                $("#statPendingWithdrawals").text(s.pendingWithdrawals.toLocaleString("en-IN"));
                if (s.pendingWithdrawalAmount > 0) {
                    $("#statPendingAmountText").html(`<i class="bi bi-exclamation-circle"></i> ${formatCurrency(s.pendingWithdrawalAmount)} pending`);
                }
            }
        },
        error: function (xhr) {
            console.error("Failed to load overview stats:", xhr);
            $("#statTotalRegistered").text("0");
            $("#statActiveMembers").text("0");
            $("#statInactiveMembers").text("0");
            $("#statTotalIncomePaid").text("₹ 0.00");
            $("#statPendingWithdrawals").text("0");
        }
    });
}

// Load Services into Filter Dropdown
function loadServicesDropdown() {
    $.ajax({
        url: "api/admin/partner/services-list",
        type: "GET",
        success: function (res) {
            if (res.status === "success" && res.data) {
                const select = $("#serviceFilter");
                res.data.forEach(service => {
                    select.append(`<option value="${service}">${service}</option>`);
                });
            }
        }
    });
}

// Render skeleton table rows while loading
function renderSkeletonRows(count = 5) {
    let rowsHtml = "";
    for (let i = 0; i < count; i++) {
        rowsHtml += `
            <tr class="skeleton-row">
                <td><div class="skeleton-box skeleton-text" style="width: 20px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 140px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 100px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 120px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 80px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 90px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 70px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 70px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 110px;"></div></td>
                <td class="text-center"><div class="skeleton-box skeleton-text" style="width: 32px; height: 32px; border-radius: 8px;"></div></td>
            </tr>
        `;
    }
    $("#membersTableBody").html(rowsHtml);
}

// Load Members from Server with Pagination & Filters
function loadMembers() {
    renderSkeletonRows(pageSize > 10 ? 10 : pageSize);

    const params = {
        page: currentPage,
        size: pageSize,
        sortBy: currentSortBy,
        sortDir: currentSortDir,
        search: $("#searchInput").val().trim(),
        status: $("#statusFilter").val(),
        service: $("#serviceFilter").val(),
        startDate: $("#startDateFilter").val(),
        endDate: $("#endDateFilter").val()
    };

    $.ajax({
        url: "api/admin/partner/members",
        type: "GET",
        data: params,
        success: function (res) {
            if (res.status === "success" && res.data) {
                renderMembersTable(res.data);
            } else {
                renderEmptyTable();
            }
        },
        error: function (xhr) {
            console.error("Error loading members:", xhr);
            $("#membersTableBody").html(`
                <tr>
                    <td colspan="10" class="text-center py-5">
                        <div class="text-danger mb-2"><i class="bi bi-exclamation-triangle" style="font-size: 32px;"></i></div>
                        <h6 class="text-danger">Failed to load member records</h6>
                        <button class="btn btn-sm btn-outline-primary mt-2" onclick="loadMembers()">Try Again</button>
                    </td>
                </tr>
            `);
            $("#memberCountBadge").text("Error");
        }
    });
}

// Render Members Table Rows
function renderMembersTable(pageData) {
    const actualPage = (pageData && pageData.members) ? pageData.members : pageData;
    const list = actualPage.content || [];
    const total = actualPage.totalElements || 0;
    $("#memberCountBadge").text(`${total.toLocaleString("en-IN")} Members`);

    if (pageData && pageData.totalCount !== undefined && $("#statusFilter").val() === "ALL") {
        $("#statTotalRegistered").text(Number(pageData.totalCount).toLocaleString("en-IN"));
    }
    if (pageData && pageData.activeCount !== undefined && $("#statusFilter").val() === "ALL") {
        $("#statActiveMembers").text(Number(pageData.activeCount).toLocaleString("en-IN"));
    }
    if (pageData && pageData.inactiveCount !== undefined && $("#statusFilter").val() === "ALL") {
        $("#statInactiveMembers").text(Number(pageData.inactiveCount).toLocaleString("en-IN"));
    }

    if (list.length === 0) {
        renderEmptyTable();
        renderPagination(0, 0, 0, pageSize);
        return;
    }

    let tbody = "";
    const startIdx = (actualPage.currentPage || 0) * (actualPage.pageSize || pageSize);

    list.forEach((m, idx) => {
        const srNo = startIdx + idx + 1;
        const isActive = m.membershipStatus === "ACTIVE";
        const statusBadge = isActive
            ? `<span class="badge-status badge-status-active"><i class="fa-solid fa-circle-check"></i> Active</span>`
            : `<span class="badge-status badge-status-inactive"><i class="fa-solid fa-circle-xmark"></i> Inactive</span>`;

        const refCodeBadge = (m.referralCode && m.referralCode !== "-")
            ? `<span class="badge-code">${m.referralCode}</span>`
            : `<span class="text-muted">-</span>`;

        const referredByBadge = (m.referredByCode && m.referredByCode !== "-")
            ? `<span class="badge-code" style="background:#f0fdf4; color:#166534; border-color:#bbf7d0;">${m.referredByCode}</span>`
            : `<span class="text-muted">-</span>`;

        tbody += `
            <tr>
                <td class="text-muted font-weight-bold">${srNo}</td>
                <td>
                    <div class="font-weight-bold text-dark">${escapeHtml(m.name || "N/A")}</div>
                    <small class="text-muted">${escapeHtml(m.role || "")}</small>
                </td>
                <td>${escapeHtml(m.mobile || "N/A")}</td>
                <td><span class="badge badge-light border text-secondary px-2 py-1">${escapeHtml(m.mainService || "N/A")}</span></td>
                <td>${statusBadge}</td>
                <td><span class="${isActive ? 'text-dark font-weight-bold' : 'text-muted'}">${m.membershipExpiry || "N/A"}</span></td>
                <td>${refCodeBadge}</td>
                <td>${referredByBadge}</td>
                <td><small class="text-muted">${m.joinedDate || "N/A"}</small></td>
                <td class="text-center text-center-action">
                    <button type="button" class="btn-action-icon" onclick="openMemberDrawer(${m.userId})" title="View Member Detail Drawer">
                        <i class="fa-solid fa-arrow-right"></i>
                    </button>
                </td>
            </tr>
        `;
    });

    $("#membersTableBody").html(tbody);
    renderPagination(actualPage.currentPage || 0, actualPage.totalPages || 1, total, actualPage.pageSize || pageSize);
}

// Render Empty Table State
function renderEmptyTable() {
    $("#membersTableBody").html(`
        <tr>
            <td colspan="10">
                <div class="empty-state">
                    <div class="empty-state-icon"><i class="bi bi-people"></i></div>
                    <div class="empty-state-title">No members found</div>
                    <div class="empty-state-text">No members match your current filters. Try resetting or adjusting your search parameters.</div>
                </div>
            </td>
        </tr>
    `);
}

// Render Server-Side Pagination
function renderPagination(current, totalPages, totalElements, size) {
    if (totalElements === 0) {
        $("#pageInfoText").text("Showing 0 of 0 records");
        $("#pageControls").empty();
        return;
    }

    const fromRecord = current * size + 1;
    const toRecord = Math.min((current + 1) * size, totalElements);
    $("#pageInfoText").text(`Showing ${fromRecord} to ${toRecord} of ${totalElements.toLocaleString("en-IN")} members`);

    let controls = "";

    // Prev Button
    controls += `<button class="pp-page-btn" onclick="goToPage(${current - 1})" ${current === 0 ? "disabled" : ""} title="Previous page"><i class="bi bi-chevron-left"></i></button>`;

    // Page Numbers (limited to 5 visible)
    const maxButtons = 5;
    let startPage = Math.max(0, current - 2);
    let endPage = Math.min(totalPages - 1, startPage + maxButtons - 1);
    if (endPage - startPage < maxButtons - 1) {
        startPage = Math.max(0, endPage - maxButtons + 1);
    }

    if (startPage > 0) {
        controls += `<button class="pp-page-btn" onclick="goToPage(0)">1</button>`;
        if (startPage > 1) controls += `<span class="text-muted px-1">...</span>`;
    }

    for (let i = startPage; i <= endPage; i++) {
        controls += `<button class="pp-page-btn ${i === current ? 'active' : ''}" onclick="goToPage(${i})">${i + 1}</button>`;
    }

    if (endPage < totalPages - 1) {
        if (endPage < totalPages - 2) controls += `<span class="text-muted px-1">...</span>`;
        controls += `<button class="pp-page-btn" onclick="goToPage(${totalPages - 1})">${totalPages}</button>`;
    }

    // Next Button
    controls += `<button class="pp-page-btn" onclick="goToPage(${current + 1})" ${current >= totalPages - 1 ? "disabled" : ""} title="Next page"><i class="bi bi-chevron-right"></i></button>`;

    $("#pageControls").html(controls);
}

function goToPage(page) {
    currentPage = page;
    loadMembers();
}

function changePageSize(newSize) {
    pageSize = parseInt(newSize, 10);
    currentPage = 0;
    loadMembers();
}

// Column Sorting
function sortByColumn(column) {
    if (currentSortBy === column) {
        currentSortDir = currentSortDir === "asc" ? "desc" : "asc";
    } else {
        currentSortBy = column;
        currentSortDir = "asc";
    }

    // Update icons
    $(".sortable i").attr("class", "bi bi-arrow-down-up text-muted ml-1");
    const iconClass = currentSortDir === "asc" ? "bi bi-arrow-up text-primary ml-1 font-weight-bold" : "bi bi-arrow-down text-primary ml-1 font-weight-bold";
    $(`#sort-${column}`).attr("class", iconClass);

    currentPage = 0;
    loadMembers();
}

// Filter by clicking Stat Card
function filterByStat(statusType) {
    $(".partner-stat-card").removeClass("active-filter");
    if (statusType === "ALL") {
        $("#cardTotalRegistered").addClass("active-filter");
    } else if (statusType === "ACTIVE") {
        $("#cardActiveMembers").addClass("active-filter");
    } else if (statusType === "INACTIVE") {
        $("#cardInactiveMembers").addClass("active-filter");
    }

    $("#statusFilter").val(statusType);
    currentPage = 0;
    loadMembers();
}

function resetFilters() {
    $("#searchInput").val("");
    $("#statusFilter").val("ALL");
    $("#serviceFilter").val("ALL");
    $("#startDateFilter").val("");
    $("#endDateFilter").val("");
    $(".partner-stat-card").removeClass("active-filter");
    currentPage = 0;
    currentSortBy = "id";
    currentSortDir = "desc";
    $(".sortable i").attr("class", "bi bi-arrow-down-up text-muted ml-1");
    loadMembers();
}

// ==========================================
// MEMBER DETAIL DRAWER
// ==========================================

function openMemberDrawer(userId) {
    $("#drawerBackdrop").addClass("show");
    $("#memberDrawer").addClass("show");
    $("body").css("overflow", "hidden");

    $("#drawerBody").html(`
        <div class="text-center py-5">
            <div class="spinner-border text-primary" role="status"></div>
            <p class="text-muted mt-2">Loading member profile & referral records...</p>
        </div>
    `);

    $.ajax({
        url: `api/admin/partner/member-detail/${userId}`,
        type: "GET",
        success: function (res) {
            if (res.status === "success" && res.data) {
                renderDrawerContent(res.data);
            } else {
                $("#drawerBody").html(`<div class="alert alert-danger m-3">Failed to load member details.</div>`);
            }
        },
        error: function (xhr) {
            $("#drawerBody").html(`<div class="alert alert-danger m-3">An error occurred while fetching details.</div>`);
        }
    });
}

function closeMemberDrawer() {
    $("#drawerBackdrop").removeClass("show");
    $("#memberDrawer").removeClass("show");
    $("body").css("overflow", "auto");
}

function renderDrawerContent(data) {
    const p = data.profile || {};
    const w = data.referralBalance || {};
    const memList = data.membershipHistory || [];
    const refList = data.referralList || [];

    const initial = (p.name && p.name.length > 0) ? p.name.charAt(0).toUpperCase() : "U";

    let memHistoryHtml = "";
    if (memList.length === 0) {
        memHistoryHtml = `<tr><td colspan="5" class="text-center text-muted py-3">No membership records found.</td></tr>`;
    } else {
        memList.forEach(m => {
            const isAct = m.status === "ACTIVE";
            memHistoryHtml += `
                <tr>
                    <td class="font-weight-bold">${escapeHtml(m.planName || "Plan")}</td>
                    <td>${formatCurrency(m.amountPaid)}</td>
                    <td><small>${m.startDate} - ${m.endDate}</small></td>
                    <td><span class="badge ${isAct ? 'badge-success' : 'badge-secondary'}">${m.status}</span></td>
                    <td><small class="text-muted">${escapeHtml(m.paymentId || "-")}</small></td>
                </tr>
            `;
        });
    }

    let refListHtml = "";
    if (refList.length === 0) {
        refListHtml = `<tr><td colspan="6" class="text-center text-muted py-3">No members registered under this referral code.</td></tr>`;
    } else {
        refList.forEach(r => {
            refListHtml += `
                <tr>
                    <td>${r.srNo}</td>
                    <td class="font-weight-bold">${escapeHtml(r.name || "N/A")}</td>
                    <td>${escapeHtml(r.mobile || "-")}</td>
                    <td><span class="badge badge-light border">${escapeHtml(r.mainService || "-")}</span></td>
                    <td><span class="badge ${r.membershipStatus === 'ACTIVE' ? 'badge-success' : 'badge-secondary'}">${r.membershipStatus}</span></td>
                    <td class="text-success font-weight-bold">${formatCurrency(r.earningFromUser)}</td>
                </tr>
            `;
        });
    }

    const drawerHtml = `
        <!-- Profile Banner Card -->
        <div class="drawer-profile-card">
            <div class="drawer-avatar">${initial}</div>
            <div class="flex-grow-1">
                <h5 class="mb-1 font-weight-bold text-dark">${escapeHtml(p.name || "N/A")}</h5>
                <div class="text-muted mb-1" style="font-size: 13px;">
                    <i class="bi bi-phone mr-1"></i> ${escapeHtml(p.mobileNo || "-")}
                    ${p.email ? `<span class="mx-2">•</span><i class="bi bi-envelope mr-1"></i> ${escapeHtml(p.email)}` : ""}
                </div>
                <div class="d-flex flex-wrap gap-1 align-items-center mt-2">
                    <span class="badge badge-primary px-2 py-1">${escapeHtml(p.role || "MEMBER")}</span>
                    <span class="badge badge-info px-2 py-1 ml-1">${escapeHtml(p.mainService || "Service")}</span>
                    ${p.address ? `<small class="text-muted ml-2"><i class="bi bi-geo-alt"></i> ${escapeHtml(p.address)}</small>` : ""}
                </div>
            </div>
        </div>

        <!-- Referral & Wallet Stats Cards -->
        <div class="row mb-3">
            <div class="col-6 mb-2">
                <div class="card p-3 border h-100 shadow-none bg-light">
                    <small class="text-muted text-uppercase font-weight-bold">Wallet Balance</small>
                    <h4 class="font-weight-bold text-primary my-1">${formatCurrency(w.walletBalance)}</h4>
                    <small class="text-muted">${w.isWithdrawalWindowOpen ? '<span class="text-success"><i class="bi bi-check-circle"></i> Window open</span>' : '<span class="text-danger"><i class="bi bi-x-circle"></i> Window closed</span>'}</small>
                </div>
            </div>
            <div class="col-6 mb-2">
                <div class="card p-3 border h-100 shadow-none bg-light">
                    <small class="text-muted text-uppercase font-weight-bold">Total Referral Income</small>
                    <h4 class="font-weight-bold text-success my-1">${formatCurrency(w.totalEarned)}</h4>
                    <small class="text-muted">Withdrawn: ${formatCurrency(w.totalWithdrawn)}</small>
                </div>
            </div>
        </div>

        <!-- Referral Codes Info -->
        <div class="alert alert-secondary py-2 px-3 mb-3 d-flex justify-content-between align-items-center">
            <div>
                <small class="text-muted d-block">Member's Referral Code:</small>
                <strong class="badge-code font-weight-bold" style="font-size: 13px;">${escapeHtml(p.referralCode || "-")}</strong>
            </div>
            <div>
                <small class="text-muted d-block">Referred By Code:</small>
                <strong class="badge-code font-weight-bold" style="font-size: 13px; background:#f0fdf4; color:#166534;">${escapeHtml(p.referredByCode || "-")}</strong>
            </div>
            <div>
                <small class="text-muted d-block">Date Joined:</small>
                <small class="font-weight-bold">${escapeHtml(p.joinedDate || "-")}</small>
            </div>
        </div>

        <!-- Navigation Tabs inside Drawer -->
        <ul class="nav nav-pills mb-3" id="drawerTabs" role="tablist">
            <li class="nav-item">
                <a class="nav-link active py-1 px-3" id="tab-memberships-btn" data-toggle="pill" href="#tab-memberships" role="tab">
                    <i class="bi bi-clock-history mr-1"></i> Membership History (${memList.length})
                </a>
            </li>
            <li class="nav-item ml-2">
                <a class="nav-link py-1 px-3" id="tab-referrals-btn" data-toggle="pill" href="#tab-referrals" role="tab">
                    <i class="bi bi-diagram-3 mr-1"></i> Referral List (${refList.length})
                </a>
            </li>
        </ul>

        <div class="tab-content" id="drawerTabContent">
            <!-- Membership History Tab -->
            <div class="tab-pane fade show active" id="tab-memberships" role="tabpanel">
                <div class="table-responsive">
                    <table class="table table-sm table-bordered">
                        <thead class="bg-light">
                            <tr>
                                <th>Plan</th>
                                <th>Amount</th>
                                <th>Validity</th>
                                <th>Status</th>
                                <th>Payment ID</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${memHistoryHtml}
                        </tbody>
                    </table>
                </div>
            </div>

            <!-- Referral List Tab -->
            <div class="tab-pane fade" id="tab-referrals" role="tabpanel">
                <div class="table-responsive">
                    <table class="table table-sm table-bordered">
                        <thead class="bg-light">
                            <tr>
                                <th>#</th>
                                <th>Referred User</th>
                                <th>Mobile</th>
                                <th>Service</th>
                                <th>Status</th>
                                <th>Income Earned</th>
                            </tr>
                        </thead>
                        <tbody>
                            ${refListHtml}
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    `;

    $("#drawerBody").html(drawerHtml);
}

// Utility to escape HTML
function escapeHtml(text) {
    if (!text) return "";
    return text.toString()
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#039;");
}

// Export members via server-side endpoint with client-side fallback
function exportMembers(format = "csv") {
    try {
        const search = $("#searchInput").val().trim();
        const status = $("#statusFilter").val();
        const service = $("#serviceFilter").val();

        let url = `api/admin/partner/members/export?format=${encodeURIComponent(format)}`;
        if (search) url += `&search=${encodeURIComponent(search)}`;
        if (status && status !== "ALL") url += `&status=${encodeURIComponent(status)}`;
        if (service && service !== "ALL") url += `&service=${encodeURIComponent(service)}`;

        window.location.href = url;
        if (typeof showToast === "function") {
            showToast(`Downloading ${format.toUpperCase()} export...`);
        }
    } catch (e) {
        console.error("Export error, fallback to table export:", e);
        if (format === "xlsx" && typeof exportTableToExcel === "function") {
            exportTableToExcel('membersTable', 'Kamke_Members.xlsx');
        } else if (typeof exportTableToCSV === "function") {
            exportTableToCSV('membersTable', 'Kamke_Members.csv');
        }
    }
}
