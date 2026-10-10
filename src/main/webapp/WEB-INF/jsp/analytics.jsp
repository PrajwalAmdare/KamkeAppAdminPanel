<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Admin Analytics & Reports</title>
<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
<link rel="stylesheet" type="text/css" href="css/admin.css">
</head>
<body>
	<jsp:include page="sidenav.jsp"></jsp:include>
	<jsp:include page="header.jsp"></jsp:include>
	<main id="main" class="main">

		<div class="pagetitle">
			<h1>App Analytics & Reports</h1>
			<nav>
				<ol class="breadcrumb">
					<li class="breadcrumb-item"><a href="index"><i class="bi bi-bar-chart" style="font-size: 20px;"></i></a></li>
					<li class="breadcrumb-item action">Analytics</li>
				</ol>
			</nav>
		</div>

		<section class="section dashboard">
			<div class="row">

				<!-- Providers by Service -->
				<div class="col-lg-6">
					<div class="card dashboard-card">
						<div class="card-body">
							<h5 class="card-title pb-3">Providers per Service</h5>
							<div class="data-container p-0">
								<table class="table table-borderless datatable" id="providersAnalyticsTable">
									<thead class="table-light tableheading">
										<tr>
											<th>Service Category</th>
											<th class="text-center">Total Providers</th>
										</tr>
									</thead>
									<tbody id="providersBody">
										<tr><td colspan="2" class="text-center">Loading analytics...</td></tr>
									</tbody>
								</table>
							</div>
						</div>
					</div>
				</div>

				<!-- Sellers by Brand -->
				<div class="col-lg-6">
					<div class="card dashboard-card">
						<div class="card-body">
							<h5 class="card-title pb-3">Brand & Seller Distribution <span id="totalBrandsBadge" class="badge bg-primary ms-2"></span></h5>
							<div class="data-container p-0">
								<table class="table table-borderless datatable" id="brandsAnalyticsTable">
									<thead class="table-light tableheading">
										<tr>
											<th>Brand Name</th>
											<th class="text-center">Listings</th>
											<th class="text-center">Total Sellers</th>
										</tr>
									</thead>
									<tbody id="brandsBody">
										<tr><td colspan="3" class="text-center">Loading analytics...</td></tr>
									</tbody>
								</table>
							</div>
						</div>
					</div>
				</div>

			</div>
		</section>

	</main>
	<script src="js/Admin/analytics.js"></script>
</body>
</html>
