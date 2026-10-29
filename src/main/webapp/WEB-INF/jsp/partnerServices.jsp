<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Services - Promotional Partner | Kamke Admin</title>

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
</head>
<body>
    <jsp:include page="sidenav.jsp"></jsp:include>
    <jsp:include page="header.jsp"></jsp:include>

    <main id="main" class="main">
        <!-- Page Title & Breadcrumbs -->
        <div class="pagetitle d-flex justify-content-between align-items-center mb-3">
            <div>
                <h1>Promotional Partner - Services</h1>
                <nav>
                    <ol class="breadcrumb mb-0">
                        <li class="breadcrumb-item"><a href="index"><i class="bi bi-house-door"></i></a></li>
                        <li class="breadcrumb-item">Promotional Partner</li>
                        <li class="breadcrumb-item active">Services</li>
                    </ol>
                </nav>
            </div>
            <div>
                <span class="badge badge-light border px-3 py-2 text-muted" style="font-size: 13px;">
                    <i class="bi bi-eye mr-1"></i> Read-Only Master Directory
                </span>
            </div>
        </div>

        <!-- 1. Filter / Search Bar -->
        <div class="filter-card mb-3">
            <div class="row align-items-center">
                <div class="col-lg-6 col-md-8">
                    <div class="input-group">
                        <div class="input-group-prepend">
                            <span class="input-group-text bg-white border-right-0"><i class="bi bi-search text-muted"></i></span>
                        </div>
                        <input type="text" id="serviceSearchInput" class="form-control border-left-0" placeholder="Search service name or category...">
                    </div>
                </div>
                <div class="col-lg-6 col-md-4 text-md-right mt-2 mt-md-0">
                    <button type="button" class="btn btn-outline-secondary btn-sm" onclick="resetServicesFilter()">
                        <i class="bi bi-arrow-counterclockwise mr-1"></i> Reset Search
                    </button>
                </div>
            </div>
        </div>

        <!-- 2. Services Table Card -->
        <div class="pp-table-card">
            <div class="pp-table-header">
                <h5 class="pp-table-title">
                    <i class="fa-solid fa-layer-group text-primary"></i> Application Services Directory
                    <span id="serviceCountBadge" class="badge badge-light border ml-2">Loading...</span>
                </h5>
                <div class="d-flex align-items-center">
                    <span class="text-muted mr-2" style="font-size: 13px;">Rows per page:</span>
                    <select id="pageSizeSelect" class="form-control form-control-sm" style="width: 75px;" onchange="changePageSize(this.value)">
                        <option value="10" selected>10</option>
                        <option value="25">25</option>
                        <option value="50">50</option>
                    </select>
                </div>
            </div>

            <div class="pp-table-responsive">
                <table class="pp-table" id="servicesTable">
                    <thead>
                        <tr>
                            <th style="width: 50px;">#</th>
                            <th style="width: 70px;">Icon</th>
                            <th>Service Name</th>
                            <th>Category</th>
                            <th class="text-center" style="width: 180px;">Number of Providers</th>
                            <th class="text-center" style="width: 140px;">Status</th>
                        </tr>
                    </thead>
                    <tbody id="servicesTableBody">
                        <!-- Loaded dynamically -->
                    </tbody>
                </table>
            </div>

            <!-- Server-Side Pagination Bar -->
            <div class="pp-pagination" id="paginationBar">
                <div class="pp-page-info" id="pageInfoText">Showing 0 of 0 records</div>
                <div class="pp-page-controls" id="pageControls">
                    <!-- Dynamic page buttons -->
                </div>
            </div>
        </div>

    </main>

    <!-- Custom Scripts -->
    <script src="js/adminCsrf.js"></script>
    <script src="js/Admin/partnerCommon.js"></script>
    <script src="js/Admin/partnerServices.js"></script>
</body>
</html>
