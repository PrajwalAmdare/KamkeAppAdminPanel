<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>

<!DOCTYPE html>
<html>
<head>
<title>Membership Plans</title>
<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
<link rel="stylesheet" type="text/css" href="css/admin.css">
<style type="text/css">
</style>
</head>

<body>
	<jsp:include page="sidenav.jsp"></jsp:include>
	<jsp:include page="header.jsp"></jsp:include>
	<main id="main" class="main">

		<div class="pagetitle">
			<h1>Add Membership Plan</h1>
			<nav>
				<ol class="breadcrumb">
					<li class="breadcrumb-item"><a href="index"> <i
							class="bi bi-menu-button-wide " style="font-size: 20px;"></i>
					</a></li>
					<li class="breadcrumb-item action">Add Membership Plan</li>
				</ol>
			</nav>
		</div> <!-- End pagetitle -->

		<div class="card dashboard-card">
			<div class="card-body">
					<h5 id="membershipFormTitle" class="card-title pb-3">Create New Plan</h5>
					<form id="membershipForm">
						<input type="hidden" id="planId">
						<div class="row mb-3">
							<div class="col-lg-3">
								<select id="planFor" required class="form-control">
									<option value="">Select Plan For</option>
									<option value="ALL">All Roles</option>
									<option value="SELLER">Seller</option>
									<option value="MANUFACTURER">BO/Mfg (Manufacturer)</option>
									<option value="SERVICE_PROVIDER">Service Provider / Consultant</option>
								</select>
							</div>

							<div class="col-lg-3">
								<select id="planName" required class="form-control">
									<option value="">Select Plan Name</option>
									<option value="Free Membership">Free Membership</option>
									<option value="Active Membership">Active Membership</option>
								</select>
							</div>

							<div class="col-lg-3">
								<input type="number" id="price" step="0.01" class="form-control" placeholder="Price" required>
							</div>

							<div class="col-lg-3">
								<input type="number" id="durationInDays" class="form-control" placeholder="Duration (Days)" required />
							</div>
						</div>
						
						<div class="row mb-3">
							<div class="col-lg-12">
								<textarea id="description" class="form-control" rows="2" placeholder="Plan Description"></textarea>
							</div>
						</div>

						<div class="row mt-4">
							<div class="col-12 text-right">
								<button type="button" id="cancelEditBtn" onclick="resetMembershipForm()" class="btn btn-outline-secondary px-4 py-2 mr-2" style="display: none;">
									Cancel Edit
								</button>
								<button type="button" id="savePlanBtn" onclick="saveMembershipPlan()" class="btn btn-primary px-4 py-2">
									<i class="bi bi-save me-2"></i> Save Plan
								</button>
							</div>
						</div>
					</form>
				</div>
			</div>

			<div class="row mb-3 mt-4">
				<div class="col-lg-4">
					<input type="text" id="searchBox" class="form-control"
						placeholder="Search Plans by Name..." onkeyup="searchTable()" />
				</div>
			</div>
			<!-- <input type="text" id="searchBox"
					placeholder="Search by plan Name,price,duration.."
					onkeyup="searchTable()">
 -->
			<!-- Bottom Section: Table to Display Membership Plans -->
			<div class="dashboard mt-1">
				<div class="row">
					<div class="col-lg-12">
						<div class="card recent-sales overflow-auto">

							<div class="card-body p-0 data-container">
								<table class="table table-borderless datatable"
									id="membershipTable">
									<thead class="table-light tableheading">
										<tr>
											<th class="text-center" style="width: 60px;">ID</th>
											<th>Plan For</th>
											<th>Plan Name</th>
											<th>Description</th>
											<th>Price</th>
											<th>Duration</th>
											<th class="text-center" style="width: 120px;">Actions</th>
										</tr>
									</thead>
									<tbody id="tableBody">
										<!-- Data will be loaded dynamically -->
									</tbody>
								</table>
							</div>
							</div>
							</div>
							</div>
							</div>
			<!-- <table border="1" id="membershipTable">
				...
			</table> -->
	</main>
	<script src="js/Admin/membership.js"></script>
</body>
</html>
