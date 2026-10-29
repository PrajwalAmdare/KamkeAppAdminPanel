/**
 * Promotional Partner - Services Directory JavaScript
 */

let currentPage = 0;
let pageSize = 10;
let searchTimer = null;

$(document).ready(function () {
    loadServices();

    $("#serviceSearchInput").on("input", function () {
        clearTimeout(searchTimer);
        searchTimer = setTimeout(function () {
            currentPage = 0;
            loadServices();
        }, 350);
    });
});

function resetServicesFilter() {
    $("#serviceSearchInput").val("");
    currentPage = 0;
    loadServices();
}

function renderServicesSkeleton(count = 5) {
    let rows = "";
    for (let i = 0; i < count; i++) {
        rows += `
            <tr class="skeleton-row">
                <td><div class="skeleton-box skeleton-text" style="width: 20px;"></div></td>
                <td><div class="skeleton-box" style="width: 36px; height: 36px; border-radius: 8px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 160px;"></div></td>
                <td><div class="skeleton-box skeleton-text" style="width: 120px;"></div></td>
                <td class="text-center"><div class="skeleton-box skeleton-text" style="width: 60px;"></div></td>
                <td class="text-center"><div class="skeleton-box skeleton-text" style="width: 70px;"></div></td>
            </tr>
        `;
    }
    $("#servicesTableBody").html(rows);
}

function loadServices() {
    renderServicesSkeleton(pageSize);

    const params = {
        page: currentPage,
        size: pageSize,
        search: $("#serviceSearchInput").val().trim()
    };

    $.ajax({
        url: "api/admin/partner/services",
        type: "GET",
        data: params,
        success: function (res) {
            if (res.status === "success" && res.data) {
                renderServicesTable(res.data);
            } else {
                renderEmptyServicesTable();
            }
        },
        error: function (xhr) {
            console.error("Failed to load services:", xhr);
            $("#servicesTableBody").html(`
                <tr>
                    <td colspan="6" class="text-center py-5">
                        <div class="text-danger mb-2"><i class="bi bi-exclamation-triangle" style="font-size: 32px;"></i></div>
                        <h6 class="text-danger">Failed to load services directory</h6>
                    </td>
                </tr>
            `);
            $("#serviceCountBadge").text("Error");
        }
    });
}

function renderServicesTable(pageData) {
    const list = pageData.content || [];
    const total = pageData.totalElements || 0;
    $("#serviceCountBadge").text(`${total.toLocaleString("en-IN")} Services`);

    if (list.length === 0) {
        renderEmptyServicesTable();
        renderPagination(0, 0, 0, pageSize);
        return;
    }

    let tbody = "";
    const startIdx = pageData.currentPage * pageData.pageSize;

    list.forEach((s, idx) => {
        const srNo = startIdx + idx + 1;
        const iconHtml = s.imageUrl
            ? `<img src="${s.imageUrl}" alt="" style="width: 38px; height: 38px; border-radius: 8px; object-fit: cover; border: 1px solid #e2e8f0;">`
            : `<div class="stat-icon-wrapper stat-icon-primary" style="width: 38px; height: 38px; border-radius: 8px; font-size: 16px;"><i class="fa-solid fa-wrench"></i></div>`;

        const providerCountBadge = s.providerCount > 0
            ? `<span class="badge badge-primary px-3 py-1 font-weight-bold" style="font-size: 13px;">${s.providerCount} Providers</span>`
            : `<span class="badge badge-light border text-muted px-2 py-1">0 Providers</span>`;

        const statusBadge = s.active
            ? `<span class="badge-status badge-status-active"><i class="fa-solid fa-circle-check"></i> Active</span>`
            : `<span class="badge-status badge-status-inactive"><i class="fa-solid fa-circle-xmark"></i> Inactive</span>`;

        tbody += `
            <tr>
                <td class="font-weight-bold text-muted">${srNo}</td>
                <td>${iconHtml}</td>
                <td class="font-weight-bold text-dark">${escapeHtml(s.serviceName || "N/A")}</td>
                <td><span class="badge badge-light border px-2 py-1 text-secondary">${escapeHtml(s.category || "General")}</span></td>
                <td class="text-center">${providerCountBadge}</td>
                <td class="text-center">${statusBadge}</td>
            </tr>
        `;
    });

    $("#servicesTableBody").html(tbody);
    renderPagination(pageData.currentPage, pageData.totalPages, total, pageData.pageSize);
}

function renderEmptyServicesTable() {
    $("#servicesTableBody").html(`
        <tr>
            <td colspan="6">
                <div class="empty-state">
                    <div class="empty-state-icon"><i class="bi bi-gear-wide-connected"></i></div>
                    <div class="empty-state-title">No services found</div>
                    <div class="empty-state-text">No services match your search query. Try adjusting your search term.</div>
                </div>
            </td>
        </tr>
    `);
}

function renderPagination(current, totalPages, totalElements, size) {
    if (totalElements === 0) {
        $("#pageInfoText").text("Showing 0 of 0 records");
        $("#pageControls").empty();
        return;
    }

    const fromRecord = current * size + 1;
    const toRecord = Math.min((current + 1) * size, totalElements);
    $("#pageInfoText").text(`Showing ${fromRecord} to ${toRecord} of ${totalElements.toLocaleString("en-IN")} services`);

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
    loadServices();
}

function changePageSize(size) {
    pageSize = parseInt(size, 10);
    currentPage = 0;
    loadServices();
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
