/**
 * Promotional Partner - Withdrawals & Settings JavaScript
 */

let withdrawalPage = 0;
let withdrawalPageSize = 10;
let withdrawalSearchTimer = null;

$(document).ready(function () {
    // Check if status is passed in query string (e.g. ?status=PENDING)
    const urlParams = new URLSearchParams(window.location.search);
    const statusParam = urlParams.get("status");
    if (statusParam) {
        $("#withdrawalStatusFilter").val(statusParam.toUpperCase());
    }

    // Auto-select tab based on URL path or ?tab= query
    const path = window.location.pathname.toLowerCase();
    const tabParam = (urlParams.get("tab") || "").toLowerCase();
    if (tabParam === "settings" || path.endsWith("/partnersettings") || path.endsWith("/settings")) {
        $('#settings-tab').tab('show');
    } else {
        $('#withdrawals-tab').tab('show');
    }

    loadWithdrawals();
    loadModuleSettings();

    $("#withdrawalSearchInput").on("input", function () {
        clearTimeout(withdrawalSearchTimer);
        withdrawalSearchTimer = setTimeout(function () {
            withdrawalPage = 0;
            loadWithdrawals();
        }, 350);
    });
});

function applyWithdrawalFilters() {
    withdrawalPage = 0;
    loadWithdrawals();
}

function renderWithdrawalsSkeleton(count = 5) {
    let rows = "";
    for (let i = 0; i < count; i++) {
        rows += `
            <tr class="skeleton-row">
                <td><div class="skeleton-box skeleton-text" style="width: 25px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 140px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 100px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 80px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 80px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 110px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 130px;"></div></td>
                <td class="text-center"><div class="skeleton-box skeleton-text" style="width: 90px; height: 28px;"></div></td>
            </tr>
        `;
    }
    $("#withdrawalsTableBody").html(rows);
}

function loadWithdrawals() {
    renderWithdrawalsSkeleton(withdrawalPageSize);

    const params = {
        page: withdrawalPage,
        size: withdrawalPageSize,
        status: $("#withdrawalStatusFilter").val(),
        search: $("#withdrawalSearchInput").val().trim()
    };

    $.ajax({
        url: "api/admin/partner/withdrawals",
        type: "GET",
        data: params,
        success: function (res) {
            if (res.status === "success" && res.data) {
                renderWithdrawalsTable(res.data);
            } else {
                renderEmptyWithdrawalsTable();
            }
        },
        error: function (xhr) {
            console.error("Failed to load withdrawals:", xhr);
            $("#withdrawalsTableBody").html(`
                <tr>
                    <td colspan="8" class="text-center py-5 text-danger">Failed to load withdrawal requests.</td>
                </tr>
            `);
        }
    });
}

function renderWithdrawalsTable(pageData) {
    const list = pageData.content || [];
    const total = pageData.totalElements || 0;
    $("#withdrawalsCountBadge").text(`${total.toLocaleString("en-IN")} Requests`);

    if (list.length === 0) {
        renderEmptyWithdrawalsTable();
        renderWithdrawalPagination(0, 0, 0, withdrawalPageSize);
        return;
    }

    let tbody = "";
    list.forEach(item => {
        let statusBadge = "";
        const st = (item.status || "PENDING").toUpperCase();

        if (st === "SUCCESS" || st === "APPROVED") {
            statusBadge = `<span class="badge-status badge-status-success"><i class="fa-solid fa-circle-check"></i> ${item.status}</span>`;
        } else if (st === "PENDING") {
            statusBadge = `<span class="badge-status badge-status-pending"><i class="fa-solid fa-hourglass-half"></i> Pending</span>`;
        } else if (st === "FAILED") {
            statusBadge = `<span class="badge-status badge-status-failed"><i class="fa-solid fa-triangle-exclamation"></i> Failed</span>`;
        } else {
            statusBadge = `<span class="badge-status badge-status-rejected"><i class="fa-solid fa-ban"></i> ${item.status}</span>`;
        }

        let actionBtns = "";
        if (item.canRetry || st === "FAILED") {
            actionBtns += `
                <button type="button" class="btn btn-sm btn-outline-warning mr-1" onclick="retryPayout(${item.id})" title="Retry Payout">
                    <i class="fa-solid fa-rotate-right"></i> Retry
                </button>
            `;
        }
        if (st === "PENDING" || st === "FAILED") {
            actionBtns += `
                <button type="button" class="btn btn-sm btn-outline-danger mr-1" onclick="rejectAndRefund(${item.id})" title="Reject & Refund to Wallet">
                    <i class="fa-solid fa-ban"></i>
                </button>
                <button type="button" class="btn btn-sm btn-outline-success" onclick="approveWithdrawal(${item.id})" title="Approve / Mark Success">
                    <i class="fa-solid fa-check"></i>
                </button>
            `;
        } else {
            actionBtns = `<span class="text-muted"><small>Processed</small></span>`;
        }

        tbody += `
            <tr>
                <td class="font-weight-bold text-muted">${item.id}</td>
                <td class="font-weight-bold text-dark">${escapeHtml(item.memberName || "User #" + item.userId)}</td>
                <td>${escapeHtml(item.mobile || "-")}</td>
                <td class="font-weight-bold text-primary" style="font-size: 14px;">${formatCurrency(item.amount)}</td>
                <td>${statusBadge}</td>
                <td><small>${item.requestDate || "-"}</small></td>
                <td>
                    <span class="badge badge-light border text-monospace text-secondary">${escapeHtml(item.payoutId || "-")}</span>
                </td>
                <td class="text-center text-center-action">${actionBtns}</td>
            </tr>
        `;
    });

    $("#withdrawalsTableBody").html(tbody);
    renderWithdrawalPagination(pageData.currentPage, pageData.totalPages, total, pageData.pageSize);
}

function renderEmptyWithdrawalsTable() {
    $("#withdrawalsTableBody").html(`
        <tr>
            <td colspan="8">
                <div class="empty-state py-4">
                    <div class="empty-state-icon"><i class="bi bi-wallet2"></i></div>
                    <div class="empty-state-title">No withdrawal requests found</div>
                    <div class="empty-state-text">No withdrawal requests match your search or status filter.</div>
                </div>
            </td>
        </tr>
    `);
}

function renderWithdrawalPagination(current, totalPages, totalElements, size) {
    if (totalElements === 0) {
        $("#withdrawalsPageInfoText").text("Showing 0 of 0 requests");
        $("#withdrawalsPageControls").empty();
        return;
    }

    const fromRecord = current * size + 1;
    const toRecord = Math.min((current + 1) * size, totalElements);
    $("#withdrawalsPageInfoText").text(`Showing ${fromRecord} to ${toRecord} of ${totalElements.toLocaleString("en-IN")} requests`);

    let controls = "";
    controls += `<button class="pp-page-btn" onclick="goToWithdrawalPage(${current - 1})" ${current === 0 ? "disabled" : ""}><i class="bi bi-chevron-left"></i></button>`;

    const maxButtons = 5;
    let startPage = Math.max(0, current - 2);
    let endPage = Math.min(totalPages - 1, startPage + maxButtons - 1);
    if (endPage - startPage < maxButtons - 1) {
        startPage = Math.max(0, endPage - maxButtons + 1);
    }

    for (let i = startPage; i <= endPage; i++) {
        controls += `<button class="pp-page-btn ${i === current ? 'active' : ''}" onclick="goToWithdrawalPage(${i})">${i + 1}</button>`;
    }

    controls += `<button class="pp-page-btn" onclick="goToWithdrawalPage(${current + 1})" ${current >= totalPages - 1 ? "disabled" : ""}><i class="bi bi-chevron-right"></i></button>`;
    $("#withdrawalsPageControls").html(controls);
}

function goToWithdrawalPage(page) {
    withdrawalPage = page;
    loadWithdrawals();
}

function changeWithdrawalPageSize(size) {
    withdrawalPageSize = parseInt(size, 10);
    withdrawalPage = 0;
    loadWithdrawals();
}

// Action: Retry Payout
function retryPayout(id) {
    Swal.fire({
        title: "Retry Payout?",
        text: `Are you sure you want to retry payout for request #${id}?`,
        icon: "question",
        showCancelButton: true,
        confirmButtonColor: "#078ab8",
        confirmButtonText: "Yes, Retry Now"
    }).then((result) => {
        if (result.isConfirmed) {
            $.ajax({
                url: `api/admin/partner/withdrawals/retry?id=${id}`,
                type: "POST",
                success: function (res) {
                    showToast(res.message || "Payout retry initiated successfully.");
                    loadWithdrawals();
                },
                error: function (xhr) {
                    const msg = xhr.responseJSON ? xhr.responseJSON.message : "Failed to retry payout.";
                    showToast(msg, "error");
                }
            });
        }
    });
}

// Action: Reject & Refund
function rejectAndRefund(id) {
    Swal.fire({
        title: "Reject and Refund?",
        text: `This will mark request #${id} as REJECTED and immediately refund the amount back to the member's wallet balance.`,
        icon: "warning",
        showCancelButton: true,
        confirmButtonColor: "#dc2626",
        confirmButtonText: "Yes, Reject & Refund"
    }).then((result) => {
        if (result.isConfirmed) {
            $.ajax({
                url: `api/admin/partner/withdrawals/reject?id=${id}`,
                type: "POST",
                success: function (res) {
                    showToast("Withdrawal rejected and amount refunded to wallet.");
                    loadWithdrawals();
                },
                error: function (xhr) {
                    const msg = xhr.responseJSON ? xhr.responseJSON.message : "Failed to reject withdrawal.";
                    showToast(msg, "error");
                }
            });
        }
    });
}

// Action: Approve
function approveWithdrawal(id) {
    Swal.fire({
        title: "Approve Withdrawal?",
        text: `Mark withdrawal request #${id} as SUCCESS (e.g. for offline bank transfer)?`,
        icon: "question",
        showCancelButton: true,
        confirmButtonColor: "#10b981",
        confirmButtonText: "Yes, Mark Approved"
    }).then((result) => {
        if (result.isConfirmed) {
            $.ajax({
                url: `api/admin/partner/withdrawals/approve?id=${id}`,
                type: "POST",
                success: function (res) {
                    showToast("Withdrawal marked as approved and successful.");
                    loadWithdrawals();
                },
                error: function (xhr) {
                    const msg = xhr.responseJSON ? xhr.responseJSON.message : "Failed to approve withdrawal.";
                    showToast(msg, "error");
                }
            });
        }
    });
}

// ==========================================
// SETTINGS TAB LOGIC
// ==========================================

function loadModuleSettings() {
    $.ajax({
        url: "api/admin/partner/settings",
        type: "GET",
        success: function (res) {
            if (res.status === "success" && res.data) {
                const s = res.data;
                $("#commissionRange").val(s.commissionPercentage);
                $("#commissionInput").val(s.commissionPercentage);
                $("#startDayInput").val(s.withdrawalStartDay);
                $("#endDayInput").val(s.withdrawalEndDay);
                $("#minWithdrawalInput").val(s.minWithdrawalAmount.toFixed(2));
                $("#adminCodeInput").val(s.adminReferralCode);
            }
        },
        error: function (xhr) {
            console.error("Failed to load settings:", xhr);
        }
    });
}

function saveModuleSettings(event) {
    event.preventDefault();

    const commission = parseFloat($("#commissionInput").val());
    const startDay = parseInt($("#startDayInput").val(), 10);
    const endDay = parseInt($("#endDayInput").val(), 10);
    const minAmount = parseFloat($("#minWithdrawalInput").val());
    const adminCode = $("#adminCodeInput").val().trim();

    if (isNaN(commission) || commission < 0 || commission > 100) {
        showToast("Commission must be between 0 and 100%.", "warning");
        return;
    }
    if (isNaN(startDay) || startDay < 1 || startDay > 31) {
        showToast("Start day must be between 1 and 31.", "warning");
        return;
    }
    if (isNaN(endDay) || endDay < startDay || endDay > 31) {
        showToast("End day must be between start day and 31.", "warning");
        return;
    }
    if (isNaN(minAmount) || minAmount < 0) {
        showToast("Minimum withdrawal amount must be a positive number.", "warning");
        return;
    }
    if (!adminCode) {
        showToast("Admin referral code is required.", "warning");
        return;
    }

    const payload = {
        commissionPercentage: commission,
        withdrawalStartDay: startDay,
        withdrawalEndDay: endDay,
        minWithdrawalAmount: minAmount,
        adminReferralCode: adminCode.toUpperCase()
    };

    const btn = $("#saveSettingsBtn");
    const origHtml = btn.html();
    btn.prop("disabled", true).html('<span class="spinner-border spinner-border-sm mr-2"></span> Saving...');

    $.ajax({
        url: "api/admin/partner/settings",
        type: "POST",
        contentType: "application/json",
        data: JSON.stringify(payload),
        success: function (res) {
            btn.prop("disabled", false).html(origHtml);
            showToast("Settings successfully saved!");
            loadModuleSettings();
        },
        error: function (xhr) {
            btn.prop("disabled", false).html(origHtml);
            const err = xhr.responseJSON ? xhr.responseJSON.message : "Failed to save settings.";
            showToast(err, "error");
        }
    });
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

function exportWithdrawals(format) {
    const status = $("#withdrawalStatusFilter").val() || "ALL";
    const search = $("#withdrawalSearchInput").val().trim() || "";
    const url = `api/admin/partner/withdrawals/export?status=${encodeURIComponent(status)}&search=${encodeURIComponent(search)}&format=${format}`;
    window.location.href = url;
}

