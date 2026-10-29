/**
 * Promotional Partner Common Utilities
 * Date & Currency formatting, Toasts, Export CSV/Excel/PDF
 */

// Format currency as Indian Rupees with 2 decimal places (e.g. ₹ 1,500.00)
function formatCurrency(amount) {
    if (amount === null || amount === undefined || isNaN(amount)) {
        return "₹ 0.00";
    }
    const num = Number(amount);
    return "₹ " + num.toLocaleString("en-IN", {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    });
}

// Format date-time to Indian Standard Time readable string (e.g. 26 Oct 2026, 01:15 PM)
function formatDateTime(dateStr) {
    if (!dateStr || dateStr === "N/A" || dateStr === "-") return "-";
    try {
        const d = new Date(dateStr);
        if (isNaN(d.getTime())) return dateStr;
        return d.toLocaleDateString("en-IN", {
            day: "2-digit",
            month: "short",
            year: "numeric"
        }) + ", " + d.toLocaleTimeString("en-IN", {
            hour: "2-digit",
            minute: "2-digit",
            hour12: true
        });
    } catch (e) {
        return dateStr;
    }
}

// Format date only (e.g. 26 Oct 2026)
function formatDate(dateStr) {
    if (!dateStr || dateStr === "N/A" || dateStr === "-") return "-";
    try {
        const d = new Date(dateStr);
        if (isNaN(d.getTime())) return dateStr;
        return d.toLocaleDateString("en-IN", {
            day: "2-digit",
            month: "short",
            year: "numeric"
        });
    } catch (e) {
        return dateStr;
    }
}

// Toast notification using SweetAlert2
function showToast(message, type = "success") {
    if (typeof Swal !== "undefined") {
        const Toast = Swal.mixin({
            toast: true,
            position: "top-end",
            showConfirmButton: false,
            timer: 3500,
            timerProgressBar: true,
            didOpen: (toast) => {
                toast.addEventListener("mouseenter", Swal.stopTimer);
                toast.addEventListener("mouseleave", Swal.resumeTimer);
            }
        });
        Toast.fire({
            icon: type,
            title: message
        });
    } else {
        alert(message);
    }
}

// Export any table to CSV
function exportTableToCSV(tableId, filename = "export.csv") {
    const table = document.getElementById(tableId);
    if (!table) {
        showToast("Table not found for export.", "error");
        return;
    }

    let csv = [];
    const rows = table.querySelectorAll("tr");

    for (let i = 0; i < rows.length; i++) {
        // Skip skeleton rows or empty state rows if present
        if (rows[i].classList.contains("skeleton-row")) continue;

        let row = [];
        const cols = rows[i].querySelectorAll("th, td");

        // If it's a single cell spanning whole table (like empty state)
        if (cols.length === 1 && cols[0].colSpan > 1) continue;

        for (let j = 0; j < cols.length; j++) {
            // Exclude action buttons column
            if (cols[j].classList.contains("text-center-action") || cols[j].querySelector(".btn-action-icon")) {
                continue;
            }
            let data = cols[j].innerText.replace(/(\r\n|\n|\r)/gm, " ").trim();
            data = data.replace(/"/g, '""');
            row.push('"' + data + '"');
        }
        if (row.length > 0) {
            csv.push(row.join(","));
        }
    }

    const csvFile = new Blob(["\uFEFF" + csv.join("\n")], { type: "text/csv;charset=utf-8;" });
    const downloadLink = document.createElement("a");
    downloadLink.download = filename;
    downloadLink.href = window.URL.createObjectURL(csvFile);
    downloadLink.style.display = "none";
    document.body.appendChild(downloadLink);
    downloadLink.click();
    document.body.removeChild(downloadLink);
    showToast("CSV exported successfully!");
}

// Export any table to Excel using SheetJS
function exportTableToExcel(tableId, filename = "export.xlsx", sheetName = "Sheet1") {
    if (typeof XLSX === "undefined") {
        // Fallback to CSV
        exportTableToCSV(tableId, filename.replace(".xlsx", ".csv"));
        return;
    }

    const table = document.getElementById(tableId);
    if (!table) {
        showToast("Table not found for export.", "error");
        return;
    }

    // Clone table to remove action columns
    const cloneTable = table.cloneNode(true);
    cloneTable.querySelectorAll(".text-center-action, .btn-action-icon, button").forEach(el => {
        if (el.tagName === "TH" || el.tagName === "TD") {
            el.remove();
        } else {
            const parentCell = el.closest("td, th");
            if (parentCell && parentCell.children.length === 1) parentCell.remove();
        }
    });

    const wb = XLSX.utils.table_to_book(cloneTable, { sheet: sheetName });
    XLSX.writeFile(wb, filename);
    showToast("Excel spreadsheet exported successfully!");
}

// Export Table to PDF using jsPDF + autoTable
function exportTableToPDF(tableId, title = "Report", filename = "export.pdf") {
    if (typeof jspdf === "undefined" && typeof jsPDF === "undefined") {
        showToast("PDF library not loaded.", "error");
        return;
    }

    const { jsPDF } = window.jspdf || window;
    const doc = new jsPDF("p", "pt", "a4");

    doc.setFontSize(16);
    doc.setTextColor(7, 138, 184); // Primary branding
    doc.text(title, 40, 40);

    doc.setFontSize(10);
    doc.setTextColor(100);
    doc.text("Generated on: " + new Date().toLocaleString("en-IN") + " | Kamke Promotional Partner", 40, 58);

    doc.autoTable({
        html: "#" + tableId,
        startY: 70,
        styles: {
            fontSize: 9,
            cellPadding: 5
        },
        headStyles: {
            fillColor: [7, 138, 184],
            textColor: 255
        },
        alternateRowStyles: {
            fillColor: [248, 250, 252]
        }
    });

    doc.save(filename);
    showToast("PDF report exported successfully!");
}

// Auto-expand Promotional Partner navigation and highlight active link
$(document).ready(function () {
    try {
        const path = window.location.pathname.split("/").pop();
        if (path) {
            $("#partner-nav a").each(function () {
                const href = $(this).attr("href");
                if (href && href === path) {
                    $(this).addClass("active");
                    $("#partner-nav").addClass("show");
                    $("a[data-bs-target='#partner-nav']").removeClass("collapsed");
                }
            });
        }
    } catch (e) {
        // Ignore if DOM elements aren't present
    }
});

