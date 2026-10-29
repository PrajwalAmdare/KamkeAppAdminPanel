<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Revenue Report - Promotional Partner | Kamke Admin</title>

    <!-- Design System CSS -->
    <link rel="stylesheet" href="css/admin.css">
    <link rel="stylesheet" href="css/partnerModule.css">

    <!-- Icons & Fonts -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <link rel="stylesheet" href="https://maxcdn.bootstrapcdn.com/bootstrap/4.5.2/css/bootstrap.min.css">

    <!-- External Utilities & Charting -->
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <script src="https://cdnjs.cloudflare.com/ajax/libs/apexcharts/3.46.0/apexcharts.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
    <script src="https://cdn.jsdelivr.net/npm/xlsx@0.18.5/dist/xlsx.full.min.js"></script>
    <script src="https://cdnjs.cloudflare.com/ajax/libs/jspdf/2.5.1/jspdf.umd.min.js"></script>
    <script src="https://cdnjs.cloudflare.com/ajax/libs/jspdf-autotable/3.5.31/jspdf.plugin.autotable.min.js"></script>
</head>
<body>
    <jsp:include page="sidenav.jsp"></jsp:include>
    <jsp:include page="header.jsp"></jsp:include>

    <main id="main" class="main">
        <!-- Page Title & Breadcrumbs -->
        <div class="pagetitle d-flex justify-content-between align-items-center mb-3">
            <div>
                <h1>Promotional Partner - Revenue Report</h1>
                <nav>
                    <ol class="breadcrumb mb-0">
                        <li class="breadcrumb-item"><a href="index"><i class="bi bi-house-door"></i></a></li>
                        <li class="breadcrumb-item">Promotional Partner</li>
                        <li class="breadcrumb-item active">Revenue Report</li>
                    </ol>
                </nav>
            </div>
            <div class="d-flex gap-2">
                <button type="button" class="btn btn-outline-danger btn-sm px-3" onclick="exportRevenueReport('pdf')">
                    <i class="fa-solid fa-file-pdf mr-1"></i> Export PDF
                </button>
                <button type="button" class="btn btn-outline-success btn-sm px-3 ml-2" onclick="exportRevenueReport('xlsx')">
                    <i class="fa-solid fa-file-excel mr-1"></i> Export Excel
                </button>
                <button type="button" class="btn btn-outline-primary btn-sm px-3 ml-2" onclick="exportRevenueReport('csv')">
                    <i class="fa-solid fa-file-csv mr-1"></i> Export CSV
                </button>
            </div>
        </div>

        <!-- 1. Interactive Filter Bar & Group-By Toggle -->
        <div class="filter-card mb-4">
            <div class="row align-items-center">
                <!-- Preset Period Buttons -->
                <div class="col-xl-7 col-lg-8 mb-3 mb-xl-0">
                    <span class="text-muted mr-2 font-weight-bold" style="font-size: 13px;">Time Period:</span>
                    <div class="btn-group btn-group-sm flex-wrap" role="group" id="periodBtnGroup">
                        <button type="button" class="btn btn-outline-secondary" onclick="selectPeriod('TODAY')">Today</button>
                        <button type="button" class="btn btn-outline-secondary" onclick="selectPeriod('YESTERDAY')">Yesterday</button>
                        <button type="button" class="btn btn-outline-secondary" onclick="selectPeriod('THIS_WEEK')">This Week</button>
                        <button type="button" class="btn btn-primary active" onclick="selectPeriod('THIS_MONTH')">This Month</button>
                        <button type="button" class="btn btn-outline-secondary" onclick="selectPeriod('LAST_MONTH')">Last Month</button>
                        <button type="button" class="btn btn-outline-secondary" onclick="selectPeriod('CUSTOM')">Custom Range</button>
                    </div>

                    <!-- Custom Range Date Pickers (hidden unless CUSTOM is selected) -->
                    <div class="mt-2 d-none align-items-center gap-2" id="customDateRangeBox">
                        <span class="text-muted" style="font-size: 12px;">From:</span>
                        <input type="date" id="revenueStartDate" class="form-control form-control-sm" style="width: 140px;">
                        <span class="text-muted" style="font-size: 12px;">To:</span>
                        <input type="date" id="revenueEndDate" class="form-control form-control-sm" style="width: 140px;">
                        <button type="button" class="btn btn-primary btn-sm ml-2" onclick="applyRevenueCustomRange()">
                            <i class="bi bi-filter"></i> Apply
                        </button>
                    </div>
                </div>

                <!-- Group-By Toggle: Day vs Month -->
                <div class="col-xl-5 col-lg-4 text-xl-right d-flex justify-content-xl-end align-items-center">
                    <span class="text-muted mr-2 font-weight-bold" style="font-size: 13px;">Group By:</span>
                    <div class="btn-group btn-group-sm" role="group">
                        <button type="button" class="btn btn-primary active" id="groupByDayBtn" onclick="toggleGroupBy('DAY')">
                            <i class="bi bi-calendar-day mr-1"></i> Day
                        </button>
                        <button type="button" class="btn btn-outline-secondary" id="groupByMonthBtn" onclick="toggleGroupBy('MONTH')">
                            <i class="bi bi-calendar-month mr-1"></i> Month
                        </button>
                    </div>
                </div>
            </div>
        </div>

        <!-- 2. Revenue Summary Cards Row -->
        <div class="row mb-4">
            <!-- Total Membership Revenue -->
            <div class="col-lg-3 col-sm-6 mb-3">
                <div class="card p-3 shadow-sm border revenue-card-accent h-100">
                    <div class="stat-label">Total Membership Revenue</div>
                    <div class="stat-value text-primary mt-1" id="sumTotalRevenue">
                        <span class="skeleton-box skeleton-text" style="width: 90px;"></span>
                    </div>
                    <div class="text-muted mt-2" style="font-size: 12px;">
                        <i class="fa-solid fa-receipt mr-1"></i> Gross collected fees
                    </div>
                </div>
            </div>

            <!-- Activations vs Renewals -->
            <div class="col-lg-3 col-sm-6 mb-3">
                <div class="card p-3 shadow-sm border revenue-card-accent-purple h-100">
                    <div class="stat-label">Activations vs Renewals</div>
                    <div class="stat-value text-dark mt-1" id="sumActivationsRenewals">
                        <span class="skeleton-box skeleton-text" style="width: 80px;"></span>
                    </div>
                    <div class="text-muted mt-2" style="font-size: 12px;" id="sumActivationsDetail">
                        <i class="fa-solid fa-arrows-rotate mr-1"></i> New vs recurring
                    </div>
                </div>
            </div>

            <!-- Referral Commission Payable -->
            <div class="col-lg-3 col-sm-6 mb-3">
                <div class="card p-3 shadow-sm border revenue-card-accent-warning h-100">
                    <div class="stat-label">Commission Payable</div>
                    <div class="stat-value text-warning mt-1" id="sumCommissionPayable">
                        <span class="skeleton-box skeleton-text" style="width: 90px;"></span>
                    </div>
                    <div class="text-muted mt-2" style="font-size: 12px;" id="commissionPctHint">
                        <i class="fa-solid fa-handshake mr-1"></i> Partner referral payouts
                    </div>
                </div>
            </div>

            <!-- Net Revenue -->
            <div class="col-lg-3 col-sm-6 mb-3">
                <div class="card p-3 shadow-sm border revenue-card-accent-success h-100">
                    <div class="stat-label">Net Platform Revenue</div>
                    <div class="stat-value text-success mt-1" id="sumNetRevenue">
                        <span class="skeleton-box skeleton-text" style="width: 90px;"></span>
                    </div>
                    <div class="text-success mt-2 font-weight-bold" style="font-size: 12px;">
                        <i class="bi bi-shield-check mr-1"></i> Gross revenue - Commission
                    </div>
                </div>
            </div>
        </div>

        <!-- 3. Line/Bar Area Chart Card -->
        <div class="card shadow-sm border mb-4">
            <div class="card-header bg-white py-3 border-bottom d-flex justify-content-between align-items-center">
                <h5 class="mb-0 font-weight-bold text-dark" style="font-size: 16px;">
                    <i class="fa-solid fa-chart-line text-primary mr-2"></i> Revenue & Commission Trends
                </h5>
                <span class="badge badge-light border text-muted" id="chartRangeBadge">This Month</span>
            </div>
            <div class="card-body p-3 p-lg-4">
                <div id="revenueChartContainer" style="min-height: 340px;">
                    <div class="text-center py-5">
                        <div class="spinner-border text-primary" role="status"></div>
                        <p class="text-muted mt-2">Loading revenue chart...</p>
                    </div>
                </div>
            </div>
        </div>

        <!-- 4. Detail Revenue Breakdown Table Card -->
        <div class="pp-table-card">
            <div class="pp-table-header">
                <h5 class="pp-table-title">
                    <i class="fa-solid fa-table-list text-primary"></i> Detailed Revenue Breakdown
                </h5>
                <span class="text-muted" style="font-size: 13px;" id="tablePeriodLabel">Grouped by Date</span>
            </div>

            <div class="pp-table-responsive">
                <table class="pp-table" id="revenueBreakdownTable">
                    <thead>
                        <tr>
                            <th>Period / Date</th>
                            <th class="text-right">Total Revenue</th>
                            <th class="text-center">Activations</th>
                            <th class="text-center">Renewals</th>
                            <th class="text-right">Commission Payable</th>
                            <th class="text-right">Net Platform Revenue</th>
                        </tr>
                    </thead>
                    <tbody id="revenueTableBody">
                        <!-- Loaded dynamically -->
                    </tbody>
                    <tfoot id="revenueTableFoot" style="background: #f8fafc; font-weight: 700; border-top: 2px solid #cbd5e1;">
                        <!-- Cumulative total row -->
                    </tfoot>
                </table>
            </div>
        </div>

    </main>

    <!-- Custom Scripts -->
    <script src="js/adminCsrf.js"></script>
    <script src="js/Admin/partnerCommon.js"></script>
    <script src="js/Admin/partnerRevenue.js"></script>
</body>
</html>
