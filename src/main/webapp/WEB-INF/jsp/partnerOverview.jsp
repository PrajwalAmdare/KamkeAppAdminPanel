<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Members Overview - Promotional Partner | Kamke Admin</title>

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
        <!-- Page Title & Breadcrumbs -->
        <div class="pagetitle d-flex justify-content-between align-items-center mb-3">
            <div>
                <h1>Promotional Partner - Members</h1>
                <nav>
                    <ol class="breadcrumb mb-0">
                        <li class="breadcrumb-item"><a href="index"><i class="bi bi-house-door"></i></a></li>
                        <li class="breadcrumb-item">Promotional Partner</li>
                        <li class="breadcrumb-item active">Members</li>
                    </ol>
                </nav>
            </div>
            <div class="d-flex gap-2">
                <button type="button" class="btn btn-outline-success btn-sm px-3" onclick="exportMembers('xlsx')">
                    <i class="fa-solid fa-file-excel mr-1"></i> Export Excel
                </button>
                <button type="button" class="btn btn-outline-primary btn-sm px-3 ml-2" onclick="exportMembers('csv')">
                    <i class="fa-solid fa-file-csv mr-1"></i> Export CSV
                </button>
            </div>
        </div>

        <!-- 1. Stat Cards Row (Total, Active, Inactive, Pending Withdrawals) -->
        <div class="row mb-4">
            <!-- Total Members -->
            <div class="col-xl-3 col-md-6 col-sm-6 mb-3">
                <div class="partner-stat-card" id="cardTotalRegistered" onclick="filterByStat('ALL')" title="Click to view all registered members">
                    <div class="stat-content">
                        <div class="stat-label">Total Members</div>
                        <div class="stat-value" id="statTotalRegistered">
                            <span class="skeleton-box skeleton-text" style="width: 60px;"></span>
                        </div>
                        <div class="stat-hint"><i class="bi bi-arrow-right-short"></i> All members</div>
                    </div>
                    <div class="stat-icon-wrapper stat-icon-primary">
                        <i class="fa-solid fa-users"></i>
                    </div>
                </div>
            </div>

            <!-- Active Members -->
            <div class="col-xl-3 col-md-6 col-sm-6 mb-3">
                <div class="partner-stat-card" id="cardActiveMembers" onclick="filterByStat('ACTIVE')" title="Click to view active members">
                    <div class="stat-content">
                        <div class="stat-label">Active Members</div>
                        <div class="stat-value text-success" id="statActiveMembers">
                            <span class="skeleton-box skeleton-text" style="width: 50px;"></span>
                        </div>
                        <div class="stat-hint text-success"><i class="bi bi-check-circle"></i> Active plan</div>
                    </div>
                    <div class="stat-icon-wrapper stat-icon-success">
                        <i class="fa-solid fa-user-check"></i>
                    </div>
                </div>
            </div>

            <!-- Inactive Members -->
            <div class="col-xl-3 col-md-6 col-sm-6 mb-3">
                <div class="partner-stat-card" id="cardInactiveMembers" onclick="filterByStat('INACTIVE')" title="Click to view inactive/free members">
                    <div class="stat-content">
                        <div class="stat-label">Inactive Members</div>
                        <div class="stat-value text-secondary" id="statInactiveMembers">
                            <span class="skeleton-box skeleton-text" style="width: 50px;"></span>
                        </div>
                        <div class="stat-hint text-muted"><i class="bi bi-clock-history"></i> Free / Expired</div>
                    </div>
                    <div class="stat-icon-wrapper stat-icon-warning">
                        <i class="fa-solid fa-user-clock"></i>
                    </div>
                </div>
            </div>

            <!-- Pending Withdrawals -->
            <div class="col-xl-3 col-md-6 col-sm-6 mb-3">
                <div class="partner-stat-card" id="cardPendingWithdrawals" onclick="window.location.href='partnerWithdrawalsSettings?status=PENDING'" title="Click to manage pending withdrawals">
                    <div class="stat-content">
                        <div class="stat-label">Pending Withdrawals</div>
                        <div class="stat-value text-danger" id="statPendingWithdrawals">
                            <span class="skeleton-box skeleton-text" style="width: 40px;"></span>
                        </div>
                        <div class="stat-hint text-danger" id="statPendingAmountText"><i class="bi bi-exclamation-circle"></i> View requests</div>
                    </div>
                    <div class="stat-icon-wrapper stat-icon-danger">
                        <i class="fa-solid fa-money-bill-transfer"></i>
                    </div>
                </div>
            </div>
        </div>

        <!-- 2. Filters Bar Card -->
        <div class="filter-card mb-3">
            <div class="row align-items-center">
                <!-- Search Box -->
                <div class="col-lg-3 col-md-6 mb-2 mb-lg-0">
                    <div class="input-group">
                        <div class="input-group-prepend">
                            <span class="input-group-text bg-white border-right-0"><i class="bi bi-search text-muted"></i></span>
                        </div>
                        <input type="text" id="searchInput" class="form-control border-left-0" placeholder="Search name, mobile, code...">
                    </div>
                </div>

                <!-- Membership Status Filter -->
                <div class="col-lg-2 col-md-3 col-6 mb-2 mb-lg-0">
                    <select id="statusFilter" class="form-control">
                        <option value="ALL">All Status</option>
                        <option value="ACTIVE">Active Members</option>
                        <option value="INACTIVE">Inactive Members</option>
                    </select>
                </div>

                <!-- Main Service Filter -->
                <div class="col-lg-3 col-md-3 col-6 mb-2 mb-lg-0">
                    <select id="serviceFilter" class="form-control">
                        <option value="ALL">All Services / Professions</option>
                        <!-- Loaded dynamically -->
                    </select>
                </div>

                <!-- Joined Date Filter -->
                <div class="col-lg-3 col-md-8 mb-2 mb-lg-0">
                    <div class="d-flex align-items-center gap-1">
                        <input type="date" id="startDateFilter" class="form-control form-control-sm" title="From Date">
                        <span class="text-muted mx-1">to</span>
                        <input type="date" id="endDateFilter" class="form-control form-control-sm" title="To Date">
                    </div>
                </div>

                <!-- Reset & Refresh Actions -->
                <div class="col-lg-1 col-md-4 text-right">
                    <button type="button" class="btn btn-outline-secondary btn-sm" onclick="resetFilters()" title="Reset Filters">
                        <i class="bi bi-arrow-counterclockwise"></i> Reset
                    </button>
                </div>
            </div>
        </div>

        <!-- 3. Members Table Card -->
        <div class="pp-table-card">
            <div class="pp-table-header">
                <h5 class="pp-table-title">
                    <i class="fa-solid fa-address-book text-primary"></i> Partner Members List
                    <span id="memberCountBadge" class="badge badge-light border ml-2">Loading...</span>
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
                <table class="pp-table" id="membersTable">
                    <thead>
                        <tr>
                            <th style="width: 50px;">#</th>
                            <th class="sortable" onclick="sortByColumn('name')">Name <i class="bi bi-arrow-down-up text-muted ml-1" id="sort-name"></i></th>
                            <th class="sortable" onclick="sortByColumn('mobile')">Mobile <i class="bi bi-arrow-down-up text-muted ml-1" id="sort-mobile"></i></th>
                            <th>Main Service</th>
                            <th class="sortable" onclick="sortByColumn('membershipStatus')">Membership Status <i class="bi bi-arrow-down-up text-muted ml-1" id="sort-membershipStatus"></i></th>
                            <th>Plan Expiry</th>
                            <th>Referral Code</th>
                            <th>Referred By</th>
                            <th>Joined Date</th>
                            <th class="text-center text-center-action" style="width: 90px;">Action</th>
                        </tr>
                    </thead>
                    <tbody id="membersTableBody">
                        <!-- Loaded dynamically or skeleton rows -->
                    </tbody>
                </table>
            </div>

            <!-- Server-Side Pagination Bar -->
            <div class="pp-pagination" id="paginationBar">
                <div class="pp-page-info" id="pageInfoText">Showing 0 of 0 records</div>
                <div class="pp-page-controls" id="pageControls">
                    <!-- Dynamic Page Buttons -->
                </div>
            </div>
        </div>

        <!-- 4. Member Detail Offcanvas Drawer -->
        <div class="pp-drawer-backdrop" id="drawerBackdrop" onclick="closeMemberDrawer()"></div>
        <div class="pp-drawer" id="memberDrawer">
            <div class="pp-drawer-header">
                <h5 class="pp-drawer-title"><i class="fa-solid fa-id-badge text-primary mr-2"></i> Member Details</h5>
                <button type="button" class="pp-drawer-close" onclick="closeMemberDrawer()">&times;</button>
            </div>
            <div class="pp-drawer-body" id="drawerBody">
                <div class="text-center py-5">
                    <div class="spinner-border text-primary" role="status"></div>
                    <p class="text-muted mt-2">Loading member profile...</p>
                </div>
            </div>
        </div>

    </main>

    <!-- Custom Scripts -->
    <script src="js/adminCsrf.js"></script>
    <script src="js/Admin/partnerCommon.js"></script>
    <script src="js/Admin/partnerOverview.js"></script>
</body>
</html>
