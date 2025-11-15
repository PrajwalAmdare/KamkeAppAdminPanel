<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>

<!DOCTYPE html>
<html>
<head>
<title>Membership Plans</title>
<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
<link rel="stylesheet" type="text/css" href="/css/admin.css">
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

			<form id="membershipForm">
				<input type="hidden" id="planId">
				<div class="row plan-header">
					<div class="col col-lg-3">
						<select id="planFor" required class="form-control selectField">
							<option value="">Select Plan For</option>
							<option value="Seller">Seller</option>
							<option value="BO/Mfg">BO/MFG</option>
							<option value="Service Provider - Individual">Service
								Provider - Individual</option>
							<option value="Service Provider - Institute/Agency">Service
								Provider - Institute/Agency</option>
							<option value="Consultant - Individual">Consultant -
								Individual</option>
							<option value="Consultant - Institute/Agency">Consultant
								- Institute/Agency</option>
								<option value="MANUFACTURER">Free for BO/MFG</option>
								<option value="SERVICE_PROVIDER">Free for SP/Con</option>
								<option value="SELLER">free for Seller</option>
								
						</select>
					</div>

					<div class="col-lg-3">
						<div class="d-flex flex-column formFields">
							<input type="text" id="planName" placeholder="Plan Name" required />
						</div>
					</div>

					<div class="col-lg-3">
						<div class="d-flex flex-column formFields">
							<input type="number" id="price" step="0.01" placeholder="Price"
								required>
						</div>
					</div>

					<div class="col-lg-3">
						<div class="d-flex flex-column formFields">
							<input type="number" id="durationInDays"
								placeholder="Duration (Days)" required />
						</div>
					</div>
				</div>
				<div class="row plan-header">
					<div class="col-lg-3">
						<div class="d-flex flex-column formFields">
							<!-- <input type="text" name="vehicalNo" id="vehicalNo"
								required="required" placeholder="Price" /> -->
							<textarea id="description" placeholder="Description" required></textarea>
						</div>
					</div>
				</div>
				<!-- <input type="text" id="planName" placeholder="Plan Name" required><br>

				<textarea id="description" placeholder="Description" required></textarea>
				<br> <input type="number" id="price" step="0.01"
					placeholder="Price" required><br> <input type="number"
					id="durationInDays" placeholder="Duration (Days)" required><br> -->


				<div class="row">
					<div class="col-12 text-center">
						<button type="button" onclick="saveMembershipPlan()"
							class="btnStyle bg-primary">Save</button>
					</div>
				</div>


			</form>

			<!-- Middle Section: Universal Search Box -->
			<!-- <h2>Manage Membership Plans</h2> -->

			<div class="row">
				<div class="col-lg-3">
					<div class="d-flex flex-column formFields">
						<input type="text" id="searchBox"
							placeholder="Search by plan Name" onkeyup="searchTable()" />
					</div>
				</div>
			</div>
			<!-- <input type="text" id="searchBox"
					placeholder="Search by plan Name,price,duration.."
					onkeyup="searchTable()">
 -->
			<!-- Bottom Section: Table to Display Membership Plans -->
			<div class="dashboard mt-5">
				<div class="row">
					<div class="col-lg-12">
						<div class="card recent-sales overflow-auto">

							<div class="card-body p-0"
								style="height: 500px; width: 100%; overflow: auto">
								<table class="table table-borderless datatable"
									id="membershipTable">
									<thead class="table-light"
										style="position: sticky; top: 0; left: 0">
										<tr style="font-family: 'Poppins', sans-serif">
											<th>ID</th>
											<th>Plan For</th>
											<th>Plan Name</th>
											<th>Description</th>
											<th>Price</th>
											<th>Duration (Days)</th>
											<th>Actions</th>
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
				<thead>
					<tr>
						<th>ID</th>
						<th>Plan For</th>
						<th>Plan Name</th>
						<th>Description</th>
						<th>Price</th>
						<th>Duration (Days)</th>
						<th>Actions</th>
					</tr>
				</thead>
				<tbody id="tableBody">
					Data will be loaded dynamically
				</tbody>
			</table> -->
						</div>
	</main>
	<script src="js/Admin/membership.js"></script>
</body>
</html>
