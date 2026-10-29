/**
 * Promotional Partner - Push Notifications JavaScript
 */

let historyPage = 0;
let historyPageSize = 10;
let historySearchTimer = null;

$(document).ready(function () {
    updateLiveClock();
    setupLivePreviewListeners();
    loadNotificationHistory();
    loadReferralCodeSuggestions();

    $("#historySearchInput").on("input", function () {
        clearTimeout(historySearchTimer);
        historySearchTimer = setTimeout(function () {
            historyPage = 0;
            loadNotificationHistory();
        }, 350);
    });
});

function loadReferralCodeSuggestions() {
    $.ajax({
        url: "api/admin/partner/all-codes",
        type: "GET",
        success: function (res) {
            if (res.status === "success" && res.data) {
                const dl = $("#notifCodeSuggestionsList");
                dl.empty();
                res.data.forEach(item => {
                    dl.append(`<option value="${item.code}">${item.label}</option>`);
                });
            }
        }
    });
}

function updateLiveClock() {
    const now = new Date();
    const timeStr = now.toLocaleTimeString("en-IN", { hour: "2-digit", minute: "2-digit", hour12: false });
    $("#previewCurrentTime").text(timeStr);
    $("#phoneClockLarge").text(timeStr);
    $("#phoneDateLarge").text(now.toLocaleDateString("en-IN", { weekday: "long", day: "numeric", month: "long" }));
}

function setupLivePreviewListeners() {
    $("#notificationTitle").on("input", function () {
        const val = $(this).val().trim();
        $("#previewTitle").text(val.length > 0 ? val : "Notification Title Preview");
    });

    $("#notificationMessage").on("input", function () {
        const val = $(this).val();
        $("#charCount").text(`${val.length} / 300`);
        $("#previewMessage").text(val.trim().length > 0 ? val : "Your composed notification message will appear here live as you type.");
    });

    $("#notificationImage").on("input", function () {
        const val = $(this).val().trim();
        const imgEl = document.getElementById("previewImage");
        if (val.length > 0) {
            imgEl.src = val;
            imgEl.style.display = "block";
            imgEl.onerror = function () {
                imgEl.style.display = "none";
            };
        } else {
            imgEl.style.display = "none";
        }
    });
}

function handleAudienceChange() {
    const val = $("#targetAudienceSelect").val();
    const group = $("#targetValueGroup");
    const label = $("#targetValueLabel");
    const input = $("#targetValueInput");
    const hint = $("#targetValueHint");

    if (val === "REFERRAL_CODE") {
        group.show();
        label.html('Unique Referral Code <span class="text-danger">*</span>');
        input.attr("placeholder", "e.g. KAMKEADMIN or Partner Code").attr("required", true).attr("list", "notifCodeSuggestionsList").val("");
        hint.text("Notification will only be sent to users who joined under this referral code.");
    } else if (val === "SINGLE_USER") {
        group.show();
        label.html('Recipient Mobile No or User ID <span class="text-danger">*</span>');
        input.attr("placeholder", "e.g. 9876543210 or User ID").attr("required", true).removeAttr("list").val("");
        hint.text("Enter the registered 10-digit mobile number or unique ID of the recipient.");
    } else {
        group.hide();
        input.removeAttr("required").removeAttr("list").val("");
    }
}

function handleScheduleToggle() {
    const option = $("input[name='sendOption']:checked").val();
    const container = $("#scheduleDateTimeContainer");
    const dtInput = $("#scheduledDateTime");
    const btn = $("#submitBtn");

    if (option === "SCHEDULE") {
        container.slideDown(200);
        dtInput.attr("required", true);
        btn.html('<i class="fa-solid fa-calendar-check mr-2"></i> Schedule Notification');

        // Set minimum schedule datetime to 5 minutes from now
        const minDate = new Date(Date.now() + 5 * 60000);
        const isoStr = minDate.toISOString().slice(0, 16);
        dtInput.attr("min", isoStr);
    } else {
        container.slideUp(200);
        dtInput.removeAttr("required").val("");
        btn.html('<i class="fa-solid fa-paper-plane mr-2"></i> Send Notification');
    }
}

function submitNotification(event) {
    event.preventDefault();

    const title = $("#notificationTitle").val().trim();
    const message = $("#notificationMessage").val().trim();
    const audience = $("#targetAudienceSelect").val();
    const targetValue = $("#targetValueInput").val().trim();
    const imageUrl = $("#notificationImage").val().trim();
    const deepLink = $("#notificationDeepLink").val().trim();
    const sendOption = $("input[name='sendOption']:checked").val();
    const scheduledDateTime = $("#scheduledDateTime").val();

    if (!title || !message) {
        showToast("Please enter title and message.", "warning");
        return;
    }

    if ((audience === "REFERRAL_CODE" || audience === "SINGLE_USER") && !targetValue) {
        showToast("Please provide the required target code or mobile number.", "warning");
        return;
    }

    if (sendOption === "SCHEDULE" && !scheduledDateTime) {
        showToast("Please select a date and time to schedule.", "warning");
        return;
    }

    const payload = {
        title: title,
        message: message,
        audience: audience,
        targetValue: targetValue,
        imageUrl: imageUrl,
        deepLink: deepLink,
        sendOption: sendOption,
        scheduledDateTime: scheduledDateTime
    };

    const btn = $("#submitBtn");
    const originalText = btn.html();
    btn.prop("disabled", true).html('<span class="spinner-border spinner-border-sm mr-2"></span> Dispatching...');

    $.ajax({
        url: "api/admin/partner/notifications/send",
        type: "POST",
        contentType: "application/json",
        data: JSON.stringify(payload),
        success: function (res) {
            btn.prop("disabled", false).html(originalText);
            if (res.status === "success") {
                showToast(sendOption === "SCHEDULE" ? "Notification successfully scheduled!" : "Notification sent successfully!");
                document.getElementById("composeNotificationForm").reset();
                handleAudienceChange();
                handleScheduleToggle();
                $("#previewTitle").text("Notification Title Preview");
                $("#previewMessage").text("Your composed notification message will appear here live as you type.");
                $("#previewImage").hide();
                $("#charCount").text("0 / 300");

                historyPage = 0;
                loadNotificationHistory();
            } else {
                showToast(res.message || "Failed to process notification.", "error");
            }
        },
        error: function (xhr) {
            btn.prop("disabled", false).html(originalText);
            const err = xhr.responseJSON ? xhr.responseJSON.message : "Error sending notification.";
            showToast(err, "error");
        }
    });
}

// ==========================================
// NOTIFICATION CAMPAIGN HISTORY
// ==========================================

function renderHistorySkeleton(count = 5) {
    let rows = "";
    for (let i = 0; i < count; i++) {
        rows += `
            <tr class="skeleton-row">
                <td><div class="skeleton-box skeleton-text" style="width: 20px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 200px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 120px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 140px;"></div></td>
                <td class="text-center"><div class="skeleton-box skeleton-text" style="width: 60px;"></div></td>
                <td class="text-center"><div class="skeleton-box skeleton-text" style="width: 80px;"></div></td>
            </tr>
        `;
    }
    $("#historyTableBody").html(rows);
}

function loadNotificationHistory() {
    renderHistorySkeleton(historyPageSize);

    const params = {
        page: historyPage,
        size: historyPageSize,
        search: $("#historySearchInput").val().trim()
    };

    $.ajax({
        url: "api/admin/partner/notifications/history",
        type: "GET",
        data: params,
        success: function (res) {
            if (res.status === "success" && res.data) {
                renderHistoryTable(res.data);
            } else {
                renderEmptyHistoryTable();
            }
        },
        error: function (xhr) {
            console.error("Failed to load notification history:", xhr);
            $("#historyTableBody").html(`
                <tr>
                    <td colspan="6" class="text-center py-4 text-danger">Failed to load notification history.</td>
                </tr>
            `);
        }
    });
}

function renderHistoryTable(pageData) {
    const list = pageData.content || [];
    const total = pageData.totalElements || 0;

    if (list.length === 0) {
        renderEmptyHistoryTable();
        renderHistoryPagination(0, 0, 0, historyPageSize);
        return;
    }

    let tbody = "";
    const startIdx = pageData.currentPage * pageData.pageSize;

    list.forEach((item, idx) => {
        const srNo = startIdx + idx + 1;
        let statusBadge = "";
        if (item.status === "DELIVERED") {
            statusBadge = `<span class="badge-status badge-status-success"><i class="fa-solid fa-circle-check"></i> Delivered</span>`;
        } else if (item.status === "SCHEDULED") {
            statusBadge = `<span class="badge-status badge-status-pending"><i class="fa-solid fa-clock"></i> Scheduled</span>`;
        } else {
            statusBadge = `<span class="badge-status badge-status-failed"><i class="fa-solid fa-circle-xmark"></i> Failed</span>`;
        }

        let audienceBadge = `<span class="badge badge-light border text-dark font-weight-bold">${escapeHtml(item.targetAudience)}</span>`;
        if (item.targetValue) {
            audienceBadge += ` <small class="text-primary font-weight-bold ml-1">(${escapeHtml(item.targetValue)})</small>`;
        }

        const timeDisplay = item.status === "SCHEDULED" && item.scheduledTime
            ? `<div class="text-warning font-weight-bold"><i class="bi bi-clock mr-1"></i> ${formatDateTime(item.scheduledTime)}</div>`
            : `<div>${formatDateTime(item.sentTime || item.createdAt)}</div>`;

        tbody += `
            <tr>
                <td class="font-weight-bold text-muted">${srNo}</td>
                <td>
                    <div class="font-weight-bold text-dark">${escapeHtml(item.title)}</div>
                    <div class="text-muted text-truncate" style="max-width: 380px; font-size: 12.5px;">${escapeHtml(item.message)}</div>
                    ${item.deepLink ? `<small class="text-info"><i class="bi bi-link-45deg"></i> ${escapeHtml(item.deepLink)}</small>` : ""}
                </td>
                <td>${audienceBadge}</td>
                <td><small>${timeDisplay}</small></td>
                <td class="text-center font-weight-bold text-primary">${(item.deliveredCount || 0).toLocaleString("en-IN")}</td>
                <td class="text-center">${statusBadge}</td>
            </tr>
        `;
    });

    $("#historyTableBody").html(tbody);
    renderHistoryPagination(pageData.currentPage, pageData.totalPages, total, pageData.pageSize);
}

function renderEmptyHistoryTable() {
    $("#historyTableBody").html(`
        <tr>
            <td colspan="6">
                <div class="empty-state py-4">
                    <div class="empty-state-icon"><i class="bi bi-bell-slash"></i></div>
                    <div class="empty-state-title">No notification history</div>
                    <div class="empty-state-text">Past sent and scheduled push notification campaigns will appear here.</div>
                </div>
            </td>
        </tr>
    `);
}

function renderHistoryPagination(current, totalPages, totalElements, size) {
    if (totalElements === 0) {
        $("#historyPageInfoText").text("Showing 0 of 0 campaigns");
        $("#historyPageControls").empty();
        return;
    }

    const fromRecord = current * size + 1;
    const toRecord = Math.min((current + 1) * size, totalElements);
    $("#historyPageInfoText").text(`Showing ${fromRecord} to ${toRecord} of ${totalElements.toLocaleString("en-IN")} campaigns`);

    let controls = "";
    controls += `<button class="pp-page-btn" onclick="goToHistoryPage(${current - 1})" ${current === 0 ? "disabled" : ""}><i class="bi bi-chevron-left"></i></button>`;

    const maxButtons = 5;
    let startPage = Math.max(0, current - 2);
    let endPage = Math.min(totalPages - 1, startPage + maxButtons - 1);
    if (endPage - startPage < maxButtons - 1) {
        startPage = Math.max(0, endPage - maxButtons + 1);
    }

    for (let i = startPage; i <= endPage; i++) {
        controls += `<button class="pp-page-btn ${i === current ? 'active' : ''}" onclick="goToHistoryPage(${i})">${i + 1}</button>`;
    }

    controls += `<button class="pp-page-btn" onclick="goToHistoryPage(${current + 1})" ${current >= totalPages - 1 ? "disabled" : ""}><i class="bi bi-chevron-right"></i></button>`;
    $("#historyPageControls").html(controls);
}

function goToHistoryPage(page) {
    historyPage = page;
    loadNotificationHistory();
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
