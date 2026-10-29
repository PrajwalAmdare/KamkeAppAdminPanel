<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Withdrawals & Settings - Promotional Partner | Kamke Admin</title>

    <!-- Design System CSS -->
    <link rel="stylesheet" href="css/admin.css">
    <link rel="stylesheet" href="css/partnerModule.css">

    <!-- Icons & Fonts -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <link rel="stylesheet" href="https://maxcdn.bootstrapcdn.com/bootstrap/4.5.2/css/bootstrap.min.css">

    <!-- External Utilities -->
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@4.5.2/dist/js/bootstrap.bundle.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
    <script src="https://cdn.jsdelivr.net/npm/xlsx@0.18.5/dist/xlsx.full.min.js"></script>
</head>
<body>
    <jsp:include page="sidenav.jsp"></jsp:include>
    <jsp:include page="header.jsp"></jsp:include>

    <main id="main" class="main">
        <!-- Page Title & Breadcrumbs -->
        <div class="pagetitle mb-3">
            <h1>Promotional Partner - Withdrawals & Settings</h1>
            <nav>
                <ol class="breadcrumb mb-0">
                    <li class="breadcrumb-item"><a href="index"><i class="bi bi-house-door"></i></a></li>
                    <li class="breadcrumb-item">Promotional Partner</li>
                    <li class="breadcrumb-item active">Withdrawals & Settings</li>
                </ol>
            </nav>
        </div>

        <!-- Tab Navigation -->
        <ul class="nav nav-tabs mb-4" id="moduleTabs" role="tablist">
            <li class="nav-item">
                <a class="nav-link active font-weight-bold" id="withdrawals-tab" data-toggle="tab" href="#withdrawalsSection" role="tab">
                    <i class="fa-solid fa-money-bill-transfer mr-1"></i> Withdrawal Requests
                </a>
            </li>
            <li class="nav-item">
                <a class="nav-link font-weight-bold" id="settings-tab" data-toggle="tab" href="#settingsSection" role="tab">
                    <i class="fa-solid fa-sliders mr-1"></i> Partner Module Settings
                </a>
            </li>
        </ul>

        <div class="tab-content" id="moduleTabsContent">

            <!-- ========================================== -->
            <!-- TAB 1: WITHDRAWAL REQUESTS TABLE          -->
            <!-- ========================================== -->
            <div class="tab-pane fade show active" id="withdrawalsSection" role="tabpanel">

                <!-- Filter Bar -->
                <div class="filter-card mb-3">
                    <div class="row align-items-center">
                        <!-- Search Box -->
                        <div class="col-lg-4 col-md-5 mb-2 mb-md-0">
                            <div class="input-group">
                                <div class="input-group-prepend">
                                    <span class="input-group-text bg-white border-right-0"><i class="bi bi-search text-muted"></i></span>
                                </div>
                                <input type="text" id="withdrawalSearchInput" class="form-control border-left-0" placeholder="Search member, mobile, payout ID...">
                            </div>
                        </div>

                        <!-- Status Filter -->
                        <div class="col-lg-3 col-md-4 col-7 mb-2 mb-md-0">
                            <select id="withdrawalStatusFilter" class="form-control" onchange="applyWithdrawalFilters()">
                                <option value="ALL">All Statuses</option>
                                <option value="PENDING">Pending</option>
                                <option value="SUCCESS">Success / Processed</option>
                                <option value="FAILED">Failed</option>
                                <option value="REJECTED">Rejected / Refunded</option>
                            </select>
                        </div>

                        <!-- Export & Reset Actions -->
                        <div class="col-lg-5 col-md-3 col-5 text-right d-flex justify-content-end gap-2">
                            <button type="button" class="btn btn-outline-success btn-sm" onclick="exportWithdrawals('xlsx')" title="Export Excel">
                                <i class="fa-solid fa-file-excel mr-1"></i> Excel
                            </button>
                            <button type="button" class="btn btn-outline-primary btn-sm ml-2" onclick="exportWithdrawals('csv')" title="Export CSV">
                                <i class="fa-solid fa-file-csv mr-1"></i> CSV
                            </button>
                            <button type="button" class="btn btn-outline-secondary btn-sm ml-2" onclick="loadWithdrawals()" title="Refresh">
                                <i class="bi bi-arrow-clockwise"></i>
                            </button>
                        </div>
                    </div>
                </div>

                <!-- Withdrawals Table Card -->
                <div class="pp-table-card">
                    <div class="pp-table-header">
                        <h5 class="pp-table-title">
                            <i class="fa-solid fa-wallet text-primary"></i> Withdrawal Requests
                            <span id="withdrawalsCountBadge" class="badge badge-light border ml-2">Loading...</span>
                        </h5>
                        <div class="d-flex align-items-center">
                            <span class="text-muted mr-2" style="font-size: 13px;">Rows per page:</span>
                            <select id="pageSizeSelect" class="form-control form-control-sm" style="width: 75px;" onchange="changeWithdrawalPageSize(this.value)">
                                <option value="10" selected>10</option>
                                <option value="25">25</option>
                                <option value="50">50</option>
                            </select>
                        </div>
                    </div>

                    <div class="pp-table-responsive">
                        <table class="pp-table" id="withdrawalsTable">
                            <thead>
                                <tr>
                                    <th style="width: 60px;">ID</th>
                                    <th>Member Name</th>
                                    <th>Mobile No</th>
                                    <th>Amount</th>
                                    <th>Status</th>
                                    <th>Request Date</th>
                                    <th>Razorpay Payout ID</th>
                                    <th class="text-center text-center-action" style="width: 140px;">Actions</th>
                                </tr>
                            </thead>
                            <tbody id="withdrawalsTableBody">
                                <!-- Loaded dynamically -->
                            </tbody>
                        </table>
                    </div>

                    <!-- Server-Side Pagination Bar -->
                    <div class="pp-pagination" id="withdrawalsPaginationBar">
                        <div class="pp-page-info" id="withdrawalsPageInfoText">Showing 0 of 0 requests</div>
                        <div class="pp-page-controls" id="withdrawalsPageControls">
                            <!-- Dynamic controls -->
                        </div>
                    </div>
                </div>

            </div>

            <!-- ========================================== -->
            <!-- TAB 2: PARTNER MODULE SETTINGS             -->
            <!-- ========================================== -->
            <div class="tab-pane fade" id="settingsSection" role="tabpanel">
                <div class="row">
                    <div class="col-lg-8">
                        <div class="card shadow-sm border">
                            <div class="card-header bg-white py-3 border-bottom d-flex align-items-center">
                                <i class="fa-solid fa-gear text-primary mr-2" style="font-size: 18px;"></i>
                                <h5 class="mb-0 font-weight-bold text-dark" style="font-size: 16px;">Promotional Partner Global Configuration</h5>
                            </div>
                            <div class="card-body p-4">
                                <form id="settingsForm" onsubmit="saveModuleSettings(event)">

                                    <!-- Commission Percentage -->
                                    <div class="form-group mb-4">
                                        <label class="font-weight-bold text-dark d-block">
                                            Referral Commission Percentage (%) <span class="text-danger">*</span>
                                        </label>
                                        <div class="row align-items-center">
                                            <div class="col-sm-8 mb-2 mb-sm-0">
                                                <input type="range" class="custom-range" id="commissionRange" min="0" max="100" step="1" value="20" oninput="$('#commissionInput').val(this.value)">
                                            </div>
                                            <div class="col-sm-4">
                                                <div class="input-group">
                                                    <input type="number" id="commissionInput" class="form-control font-weight-bold" min="0" max="100" step="0.1" value="20" required oninput="$('#commissionRange').val(this.value)">
                                                    <div class="input-group-append">
                                                        <span class="input-group-text font-weight-bold">%</span>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                        <small class="text-muted mt-1 d-block">Percentage of paid membership fees paid to the referring partner (Default: 20%).</small>
                                    </div>

                                    <hr class="my-3">

                                    <!-- Monthly Withdrawal Window Days -->
                                    <div class="form-group mb-4">
                                        <label class="font-weight-bold text-dark d-block">
                                            Monthly Withdrawal Window Slot (Days of Month) <span class="text-danger">*</span>
                                        </label>
                                        <div class="row">
                                            <div class="col-sm-6 mb-2 mb-sm-0">
                                                <label class="text-muted" style="font-size: 12px;">Start Day of Month (1 - 31):</label>
                                                <div class="input-group">
                                                    <div class="input-group-prepend">
                                                        <span class="input-group-text"><i class="bi bi-calendar-event"></i></span>
                                                    </div>
                                                    <input type="number" id="startDayInput" class="form-control font-weight-bold" min="1" max="31" value="1" required>
                                                </div>
                                            </div>
                                            <div class="col-sm-6">
                                                <label class="text-muted" style="font-size: 12px;">End Day of Month (1 - 31):</label>
                                                <div class="input-group">
                                                    <div class="input-group-prepend">
                                                        <span class="input-group-text"><i class="bi bi-calendar-check"></i></span>
                                                    </div>
                                                    <input type="number" id="endDayInput" class="form-control font-weight-bold" min="1" max="31" value="5" required>
                                                </div>
                                            </div>
                                        </div>
                                        <small class="text-muted mt-1 d-block">Members can only request wallet payouts during these calendar dates each month (Default: 1st to 5th).</small>
                                    </div>

                                    <hr class="my-3">

                                    <!-- Minimum Withdrawal Amount -->
                                    <div class="form-group mb-4">
                                        <label class="font-weight-bold text-dark d-block">
                                            Minimum Withdrawal Amount (₹) <span class="text-danger">*</span>
                                        </label>
                                        <div class="input-group" style="max-width: 320px;">
                                            <div class="input-group-prepend">
                                                <span class="input-group-text font-weight-bold">₹</span>
                                            </div>
                                            <input type="number" id="minWithdrawalInput" class="form-control font-weight-bold" min="1" step="0.01" value="100.00" required>
                                        </div>
                                        <small class="text-muted mt-1 d-block">Minimum wallet balance threshold required before requesting payout (Default: ₹ 100.00).</small>
                                    </div>

                                    <hr class="my-3">

                                    <!-- Admin Default Referral Code -->
                                    <div class="form-group mb-4">
                                        <label class="font-weight-bold text-dark d-block">
                                            Admin Master Referral Code <span class="text-danger">*</span>
                                        </label>
                                        <div class="input-group" style="max-width: 320px;">
                                            <div class="input-group-prepend">
                                                <span class="input-group-text"><i class="bi bi-shield-lock"></i></span>
                                            </div>
                                            <input type="text" id="adminCodeInput" class="form-control font-weight-bold text-uppercase" value="KAMKEADMIN" required maxlength="25">
                                        </div>
                                        <small class="text-muted mt-1 d-block">System-wide default code applied when users join without an individual partner code (Default: KAMKEADMIN).</small>
                                    </div>

                                    <!-- Save Button -->
                                    <button type="submit" class="btn btn-primary px-4 py-2 font-weight-bold" id="saveSettingsBtn">
                                        <i class="bi bi-check-circle mr-1"></i> Save Configuration
                                    </button>
                                </form>
                            </div>
                        </div>
                    </div>

                    <!-- Side Info Card -->
                    <div class="col-lg-4 mt-3 mt-lg-0">
                        <div class="card p-4 shadow-sm border bg-light">
                            <h6 class="font-weight-bold text-dark mb-3"><i class="bi bi-info-circle text-primary mr-1"></i> Module Information</h6>
                            <p class="text-muted" style="font-size: 13px; line-height: 1.6;">
                                Changes to <strong>Commission Percentage</strong> immediately apply to all new membership registrations and renewals across the platform.
                            </p>
                            <p class="text-muted" style="font-size: 13px; line-height: 1.6;">
                                The <strong>Withdrawal Slot</strong> restricts partner payouts to the selected days of each month to streamline automated and manual bank reconciliations.
                            </p>
                            <div class="alert alert-info py-2 px-3 mb-0" style="font-size: 12.5px;">
                                <i class="fa-solid fa-lock mr-1"></i> Configuration is securely persisted to the application settings master table.
                            </div>
                        </div>
                    </div>
                </div>
            </div>

        </div>

    </main>

    <!-- Custom Scripts -->
    <script src="js/adminCsrf.js"></script>
    <script src="js/Admin/partnerCommon.js"></script>
    <script src="js/Admin/partnerWithdrawalsSettings.js"></script>
</body>
</html>
