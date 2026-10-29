<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Code-Based Report - Promotional Partner | Kamke Admin</title>

    <!-- Design System CSS -->
    <link rel="stylesheet" href="css/admin.css">
    <link rel="stylesheet" href="css/partnerModule.css">

    <!-- Icons & Fonts -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <link rel="stylesheet" href="https://maxcdn.bootstrapcdn.com/bootstrap/4.5.2/css/bootstrap.min.css">

    <!-- External Utilities -->
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
    <script src="https://cdn.jsdelivr.net/npm/xlsx@0.18.5/dist/xlsx.full.min.js"></script>
</head>
<body>
    <jsp:include page="sidenav.jsp"></jsp:include>
    <jsp:include page="header.jsp"></jsp:include>

    <main id="main" class="main">
        <!-- Page Title & Actions -->
        <div class="pagetitle d-flex justify-content-between align-items-center mb-3">
            <div>
                <h1>Promotional Partner - Code-Based Report</h1>
                <nav>
                    <ol class="breadcrumb mb-0">
                        <li class="breadcrumb-item"><a href="index"><i class="bi bi-house-door"></i></a></li>
                        <li class="breadcrumb-item">Promotional Partner</li>
                        <li class="breadcrumb-item active">Code-Based Report</li>
                    </ol>
                </nav>
            </div>
            <div class="d-flex gap-2">
                <button type="button" class="btn btn-outline-success btn-sm px-3" onclick="exportCodeReport('xlsx')">
                    <i class="fa-solid fa-file-excel mr-1"></i> Export Excel
                </button>
                <button type="button" class="btn btn-outline-primary btn-sm px-3 ml-2" onclick="exportCodeReport('csv')">
                    <i class="fa-solid fa-file-csv mr-1"></i> Export CSV
                </button>
            </div>
        </div>

        <!-- 1. Code Search Box & Selection Header -->
        <div class="filter-card mb-3">
            <div class="row align-items-center">
                <div class="col-lg-6 col-md-8 mb-2 mb-lg-0">
                    <label class="form-label font-weight-bold text-dark mb-1">
                        <i class="bi bi-upc-scan text-primary mr-1"></i> Enter or Select Unique Referral Code:
                    </label>
                    <div class="input-group">
                        <input type="text" id="codeSearchInput" class="form-control form-control-lg font-weight-bold"
                               placeholder="e.g. KAMKEADMIN or Partner Referral Code" list="codeSuggestionsList" autocomplete="off">
                        <datalist id="codeSuggestionsList">
                            <!-- Populated dynamically -->
                        </datalist>
                        <div class="input-group-append">
                            <button class="btn btn-primary px-4" type="button" onclick="searchByCode()">
                                <i class="bi bi-search mr-1"></i> View Report
                            </button>
                        </div>
                    </div>
                    <small class="text-muted mt-1 d-block">Search any partner's referral code or type <strong>KAMKEADMIN</strong> to view system-wide admin referrals.</small>
                </div>

                <!-- Quick code shortcuts -->
                <div class="col-lg-6 col-md-4 text-lg-right">
                    <span class="text-muted d-block mb-1" style="font-size: 12px;">Quick Action:</span>
                    <button type="button" class="btn btn-outline-secondary btn-sm" onclick="selectAdminCode()">
                        <i class="fa-solid fa-shield-halved text-primary mr-1"></i> KAMKEADMIN Code
                    </button>
                </div>
            </div>
        </div>

        <!-- 2. Code Owner Info Card -->
        <div class="card p-0 shadow-sm border mb-4" id="ownerInfoContainer">
            <div class="card-body p-3 p-lg-4">
                <div class="row align-items-center">
                    <div class="col-lg-8 mb-3 mb-lg-0 d-flex align-items-center">
                        <div class="stat-icon-wrapper stat-icon-primary mr-3" style="width: 58px; height: 58px; font-size: 26px;">
                            <i class="fa-solid fa-user-tag"></i>
                        </div>
                        <div>
                            <div class="d-flex align-items-center gap-2">
                                <h4 class="mb-0 font-weight-bold text-dark" id="ownerName">
                                    <span class="skeleton-box skeleton-text" style="width: 150px;"></span>
                                </h4>
                                <span class="badge badge-info ml-2 px-2 py-1" id="ownerRoleBadge">ADMIN</span>
                            </div>
                            <div class="text-muted mt-1" style="font-size: 13.5px;">
                                <span><i class="bi bi-phone mr-1"></i> <span id="ownerMobile">-</span></span>
                                <span class="mx-2">•</span>
                                <span><i class="bi bi-briefcase mr-1"></i> <span id="ownerService">-</span></span>
                                <span class="mx-2">•</span>
                                <span><i class="bi bi-calendar3 mr-1"></i> Joined: <span id="ownerJoined">-</span></span>
                            </div>
                        </div>
                    </div>

                    <div class="col-lg-4 d-flex justify-content-lg-end gap-3 text-right">
                        <div class="px-3 py-2 bg-light rounded border text-center mr-2">
                            <small class="text-muted font-weight-bold text-uppercase d-block" style="font-size: 11px;">Total Referrals</small>
                            <span class="font-weight-bold text-primary" style="font-size: 20px;" id="ownerTotalReferrals">0</span>
                        </div>
                        <div class="px-3 py-2 bg-light rounded border text-center">
                            <small class="text-muted font-weight-bold text-uppercase d-block" style="font-size: 11px;">Total Commission</small>
                            <span class="font-weight-bold text-success" style="font-size: 20px;" id="ownerTotalIncome">₹ 0.00</span>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- 3. Table Filter Bar -->
        <div class="filter-card mb-3">
            <div class="row align-items-center">
                <!-- Month Filter -->
                <div class="col-lg-4 col-md-5 mb-2 mb-md-0 d-flex align-items-center">
                    <label class="mb-0 text-muted mr-2 font-weight-bold" style="font-size: 13px;">Month:</label>
                    <input type="month" id="monthFilter" class="form-control" onchange="applyFilters()">
                </div>

                <!-- Membership Status Filter -->
                <div class="col-lg-4 col-md-4 mb-2 mb-md-0 d-flex align-items-center">
                    <label class="mb-0 text-muted mr-2 font-weight-bold" style="font-size: 13px;">Status:</label>
                    <select id="statusFilter" class="form-control" onchange="applyFilters()">
                        <option value="ALL">All Status</option>
                        <option value="ACTIVE">Active Members</option>
                        <option value="INACTIVE">Inactive Members</option>
                    </select>
                </div>

                <!-- Reset Button -->
                <div class="col-lg-4 col-md-3 text-md-right">
                    <button type="button" class="btn btn-outline-secondary btn-sm" onclick="resetReportFilters()">
                        <i class="bi bi-arrow-counterclockwise"></i> Reset Filters
                    </button>
                </div>
            </div>
        </div>

        <!-- 4. Referrals Report Table Card -->
        <div class="pp-table-card">
            <div class="pp-table-header">
                <h5 class="pp-table-title">
                    <i class="fa-solid fa-list-check text-primary"></i>
                    People Listed Under Code: <span id="currentCodeDisplay" class="badge-code font-weight-bold ml-1">...</span>
                </h5>
                <div class="d-flex align-items-center">
                    <span class="text-muted mr-2" style="font-size: 13px;">Rows per page:</span>
                    <select id="pageSizeSelect" class="form-control form-control-sm" style="width: 75px;" onchange="changePageSize(this.value)">
                        <option value="10" selected>10</option>
                        <option value="25">25</option>
                        <option value="50">50</option>
                        <option value="100">100</option>
                    </select>
                </div>
            </div>

            <div class="pp-table-responsive">
                <table class="pp-table" id="codeReportTable">
                    <thead>
                        <tr>
                            <th style="width: 50px;">Sr.No</th>
                            <th class="sortable" onclick="sortByCol('name')">Name <i class="bi bi-arrow-down-up text-muted ml-1" id="sort-name"></i></th>
                            <th>Role / Profession</th>
                            <th>Mobile No</th>
                            <th>Membership Status</th>
                            <th>Plan Amount</th>
                            <th class="sortable text-right" onclick="sortByCol('perReferralIncome')">Per-Referral Income <i class="bi bi-arrow-down-up text-muted ml-1" id="sort-perReferralIncome"></i></th>
                            <th>Referral Date</th>
                            <th>Plan Expiry</th>
                        </tr>
                    </thead>
                    <tbody id="codeReportTableBody">
                        <!-- Loaded dynamically -->
                    </tbody>
                    <tfoot id="codeReportTableFoot" style="background: #f8fafc; font-weight: 700; border-top: 2px solid #cbd5e1;">
                        <!-- Cumulative total row -->
                    </tfoot>
                </table>
            </div>

            <!-- Server-Side Pagination Bar -->
            <div class="pp-pagination" id="paginationBar">
                <div class="pp-page-info" id="pageInfoText">Showing 0 of 0 records</div>
                <div class="pp-page-controls" id="pageControls">
                    <!-- Dynamic page controls -->
                </div>
            </div>
        </div>

    </main>

    <!-- Custom Scripts -->
    <script src="js/adminCsrf.js"></script>
    <script src="js/Admin/partnerCommon.js"></script>
    <script src="js/Admin/partnerCodeReport.js"></script>
</body>
</html>
