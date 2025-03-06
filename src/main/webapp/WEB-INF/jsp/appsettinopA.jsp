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
			<h1>Customer Setting</h1>
			<nav>
				<ol class="breadcrumb">
					<li class="breadcrumb-item"><a href="index"> <i
							class="fa-solid fa-user-gear" style="font-size: 20px;"></i>
					</a></li>
					<li class="breadcrumb-item action">Customer Setting</li>
				</ol>
			</nav>

			<form id="membershipForm">
				<p>Service Provider</p>
				<div class="row plan-header">
					<div class="col-lg-3">
						<div class="d-flex flex-column formFields">
							<input type="text" id="" placeholder="Service Provider" required />
						</div>
					</div>

					<div class="col col-lg-3">
						<select id="planFor" required class="form-control selectField">
							<option value="">Select</option>
							<option value="Seller">Seller</option>
							<option value="BO/Mfg">BO/Mfg</option>
							<option value="Service Provider - Individual">Service
								Provider - Individual</option>
							<option value="Service Provider - Institute/Agency">Service
								Provider - Institute/Agency</option>
							<option value="Consultant - Individual">Consultant -
								Individual</option>
							<option value="Consultant - Institute/Agency">Consultant
								- Institute/Agency</option>
						</select>
					</div>

					<div class="col-lg-2 col text-center">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px">Update</button>
					</div>

				</div>

				<div style="height: 200px; overflow-y: scroll; width:50%;">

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
												<th>Sr.no</th>
												<th>Provider name</th>
												<th>Actions</th>
											</tr>
										</thead>
										<tbody id="tableBody-1">
											<!-- Data will be loaded dynamically -->
										</tbody>
									</table>
								</div>
							</div>
						</div>
					</div>

				</div>



				<p>Consultant</p>
				<div class="row plan-header">
					<div class="col-lg-3">
						<div class="d-flex flex-column formFields">
							<input type="text" id="" placeholder="Consultant" required />
						</div>
					</div>

					<div class="col col-lg-3">
						<select id="planFor" required class="form-control selectField">
							<option value="">Select</option>
							<option value="Seller">Seller</option>
							<option value="BO/Mfg">BO/Mfg</option>
							<option value="Service Provider - Individual">Service
								Provider - Individual</option>
							<option value="Service Provider - Institute/Agency">Service
								Provider - Institute/Agency</option>
							<option value="Consultant - Individual">Consultant -
								Individual</option>
							<option value="Consultant - Institute/Agency">Consultant
								- Institute/Agency</option>
						</select>


					</div>

					<div class="col-lg-2 col text-center">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px">Update</button>
					</div>

				</div>
			</form>

			<!-- Middle Section: Universal Search Box -->
			<!-- <h2>Manage Membership Plans</h2> -->

			<!-- <div class="row">
				<div class="col-lg-3">
					<div class="d-flex flex-column formFields">
						<input type="text" id="searchBox"
							placeholder="Search by plan Name" onkeyup="searchTable()" />
					</div>
				</div>
			</div>
			<input type="text" id="searchBox"
					placeholder="Search by plan Name,price,duration.."
					onkeyup="searchTable()">

			Bottom Section: Table to Display Membership Plans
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
										Data will be loaded dynamically
									</tbody>
								</table>
							</div>
							</div>
							</div>
							</div>
							</div> -->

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
	<script src="/js/Admin/membership.js"></script>
</body>
</html>
