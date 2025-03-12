<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>

<!DOCTYPE html>
<html>
<head>
<title>Services Setting</title>
<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
<link rel="stylesheet" type="text/css" href="/css/admin.css">
<link rel="stylesheet"
	href="https://cdn.jsdelivr.net/npm/bootstrap@4.5.3/dist/css/bootstrap.min.css"
	integrity="sha384-TX8t27EcRE3e/ihU7zmQxVncDAy5uIKz4rEkgIXeMed4M0jlfIDPvg6uqKI2xXr2"
	crossorigin="anonymous">
<script src="https://code.jquery.com/jquery-3.5.1.slim.min.js"
	integrity="sha384-DfXdz2htPH0lsSSs5nCTpuj/zy4C+OGpamoFVy38MVBnE+IbbVYUew+OrCXaRkfj"
	crossorigin="anonymous"></script>
<script
	src="https://cdn.jsdelivr.net/npm/bootstrap@4.5.3/dist/js/bootstrap.bundle.min.js"
	integrity="sha384-ho+j7jyWK8fNQe+A12Hb8AhRq26LrZ/JpcUGGOn+Y7RsweNrtN/tE3MoK7ZeZDyx"
	crossorigin="anonymous"></script>
<script src="https://code.jquery.com/jquery-3.5.1.slim.min.js"
	integrity="sha384-DfXdz2htPH0lsSSs5nCTpuj/zy4C+OGpamoFVy38MVBnE+IbbVYUew+OrCXaRkfj"
	crossorigin="anonymous"></script>
<script
	src="https://cdn.jsdelivr.net/npm/popper.js@1.16.1/dist/umd/popper.min.js"
	integrity="sha384-9/reFTGAW83EW2RDu2S0VKaIzap3H66lZH81PoYlFhbGU+6BZp6G7niu735Sk7lN"
	crossorigin="anonymous"></script>
<script
	src="https://cdn.jsdelivr.net/npm/bootstrap@4.5.3/dist/js/bootstrap.min.js"
	integrity="sha384-w1Q4orYjBQndcko6MimVbzY0tgp4pWB4lZ7lr30WKz0vr/aWKhXdBNmNb5D92v7s"
	crossorigin="anonymous"></script>
<style type="text/css">
</style>
</head>

<style>
.modal-content {
	margin-top: 20px;
}

.data-container {
	height: 500px;
	overflow-y: scroll;
}

.action-btns {
	border: none;
	outline: none;
	background-color: transparent;
	width: 50px;
}
</style>

<body>
	<jsp:include page="sidenav.jsp"></jsp:include>
	<jsp:include page="header.jsp"></jsp:include>
	<main id="main" class="main">

		<div class="pagetitle">
			<h1>Services Setting</h1>
			<nav>
				<ol class="breadcrumb">
					<li class="breadcrumb-item"><a href="index"> <i
							class="fa-solid fa-user-gear" style="font-size: 20px;"></i>
					</a></li>
					<li class="breadcrumb-item action">Services Setting</li>
				</ol>
			</nav>

			<form id="membershipForm">

				<p>Type</p>
				<div class="row plan-header mb-4 mb-sm-0">
					<div class="col-lg-3">

						<div class="d-flex flex-column formFields">
							<!-- <label>Proprietor name</label> -->
							<input type="text" id="" placeholder="Type" required />
						</div>
					</div>


					<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4 ">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px">Save</button>
					</div>

					<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4 ">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px; background-color: green;"
							type="button" data-toggle="modal"
							data-target=".bd-example-modal-sm">View</button>
					</div>

					<div class="modal fade bd-example-modal-sm" tabindex="-1"
						role="dialog" aria-labelledby="mySmallModalLabel"
						aria-hidden="true">
						<div class="modal-dialog modal-md">
							<div class="modal-content">
								<h4 style="margin: auto; margin-top: 10px; font-size: 25px;">Service
									Provider</h4>

								<div class="dashboard mt-5" style="padding: 0px 30px;">
									<div class="row">
										<div class="col-lg-12">
											<div class="card recent-sales overflow-auto">

												<div class="card-body p-0"
													style="height: 200px; width: 100%; overflow: auto">
													<table class="table table-borderless datatable"
														id="membershipTable">
														<thead class="table-light"
															style="position: sticky; top: 0; left: 0">
															<tr style="font-family: 'Poppins', sans-serif">
																<th>Sr.no</th>
																<th>Type</th>
																<th>Actions</th>
															</tr>
														</thead>
														<tbody id="tableBody">
															<tr>
																<th scope="row">1</th>
																<td>Mark</td>


																<td class="action-button">
																	<button type="button" data-toggle="modal"
																		class="action-btns" data-target=".bd-example-modal-lg"
																		style="margin-left: 5px;">
																		<i class="fa-solid fa-trash" style="color: red;"></i>
																	</button>

																</td>
															</tr>
															<!-- Data will be loaded dynamically -->
														</tbody>
													</table>
												</div>
											</div>
										</div>
									</div>
								</div>
							</div>
						</div>
					</div>

				</div>


				<p>Mode of</p>
				<div class="row plan-header mb-4 mb-sm-0">
					<div class="col-lg-3">
						<div class="d-flex flex-column formFields">
							<input type="text" id="" placeholder="Mode of " required />
						</div>
					</div>


					<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px">Save</button>
					</div>

					<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px; background-color: green;"
							type="button" data-toggle="modal"
							data-target=".bd-example-modal-sm">View</button>
					</div>

					<div class="modal fade bd-example-modal-sm" tabindex="-1"
						role="dialog" aria-labelledby="mySmallModalLabel"
						aria-hidden="true">
						<div class="modal-dialog modal-md">
							<div class="modal-content">
								<h4 style="margin: auto; margin-top: 10px; font-size: 25px;">Service
									Provider</h4>

								<div class="dashboard mt-5" style="padding: 0px 30px;">
									<div class="row">
										<div class="col-lg-12">
											<div class="card recent-sales overflow-auto">

												<div class="card-body p-0"
													style="height: 200px; width: 100%; overflow: auto">
													<table class="table table-borderless datatable"
														id="membershipTable">
														<thead class="table-light"
															style="position: sticky; top: 0; left: 0">
															<tr style="font-family: 'Poppins', sans-serif">
																<th>Sr.no</th>
																<th>Type</th>
																<th>Actions</th>
															</tr>
														</thead>
														<tbody id="tableBody">
															<tr>
																<th scope="row">1</th>
																<td>Mark</td>


																<td class="action-button">
																	<button type="button" data-toggle="modal"
																		class="action-btns" data-target=".bd-example-modal-lg"
																		style="margin-left: 5px;">
																		<i class="fa-solid fa-trash" style="color: red;"></i>
																	</button>

																</td>
															</tr>
															<!-- Data will be loaded dynamically -->
														</tbody>
													</table>
												</div>
											</div>
										</div>
									</div>
								</div>
							</div>
						</div>
					</div>
				</div>

				<p>Service / Consultant for</p>
				<div class="row plan-header mb-4 mb-sm-0">

					<div class="col-lg-3">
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
					<div class="col-lg-3">
						<div class="d-flex flex-column formFields">
							<input type="text" id="" placeholder="Service Provider Type"
								required />
						</div>
					</div>


				</div>

				<div class="row plan-header mb-4 mb-sm-4">
					<div class="col-lg-3">
						<div id="formid">
							<div style="">
								<div class="mb-5;">
									<label for="bannerImages" id="drop-area"
										style="width: 120px; padding: 12px"> <input
										type="file" accept="image/*" name="bannerImages"
										id="bannerImages" hidden="hidden"
										onchange="bannerImagesPreviews();"
										style="background-size: cover; background-repeat: no-repeat" />
										<div id="img-view" style="height: 100px; width: 100px;">
											<img src="uploads/upload.jpg" alt="upload_icon"
												id="bannerImagesPreview"
												style="width: 60px; height: 60px; margin-bottom: 30px;" />
										</div>
									</label>
								</div>
							</div>
						</div>
					</div>
				</div>

				<div class="row plan-header mb-4 mb-sm-4">
					<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px">Save</button>
					</div>

					<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px; background-color: green;"
							type="button" data-toggle="modal"
							data-target=".bd-example-modal-sm">View</button>
					</div>
				</div>

				<p>Skills</p>

				<div class="row plan-header mb-4 mb-sm-0">
					<div class="col-lg-3">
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

					<div class="col-lg-3">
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

					<div class="col-lg-3">
						<div class="d-flex flex-column formFields">
							<input type="text" id="" placeholder="Skills" required />
						</div>
					</div>
				</div>
				<div class="row plan-header mb-4 mb-sm-4">
					<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px">Save</button>
					</div>

					<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px; background-color: green;"
							type="button" data-toggle="modal"
							data-target=".bd-example-modal-sm">View</button>
					</div>
				</div>

				<p>Expertise</p>

				<div class="row plan-header mb-4 mb-sm-0">
					<div class="col-lg-3">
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

					<div class="col-lg-3">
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

					<div class="col-lg-3">
						<div class="d-flex flex-column formFields">
							<input type="text" id="" placeholder="Skills" required />
						</div>
					</div>
				</div>
				<div class="row plan-header mb-4 mb-sm-4">
					<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px">Save</button>
					</div>

					<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px; background-color: green;"
							type="button" data-toggle="modal"
							data-target=".bd-example-modal-sm">View</button>
					</div>
				</div>
			</form>
			<!-- <form id="membershipForm">
			
			<p >Education Qualification
			</p>
				<div class="row plan-header mb-4 mb-sm-0">
					<div class="col-lg-3">
						<div class="d-flex flex-column formFields">
							<input type="text" id="" placeholder="Type of Profession" required />
						</div>
					</div>

					<div class="col-12 col-lg-4">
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

					<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px">Update</button>
					</div>

					<div class="col-lg-2 col-6 text-center mt-lg-0 mt-4">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px; background-color: green;"
							data-toggle="modal" data-target=".bd-example-modal-sm">View</button>
					</div>

					<div class="modal fade bd-example-modal-sm" tabindex="-1"
						role="dialog" aria-labelledby="mySmallModalLabel"
						aria-hidden="true">
						<div class="modal-dialog modal-md">
							<div class="modal-content">
								<h2 style="margin: auto; margin-top: 10px; font-size:25px;">Service Provider</h2>

								<div class="data-container">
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
																	<th>Sr.no</th>
																	<th>Service Provider type</th>
																	<th>Actions</th>
																</tr>
															</thead>
															<tbody id="tableBody">
																<tr>
																	<th scope="row">1</th>
																	<td>Mark</td>


																	<td class="action-button">
																		<button type="button" class="action-btns"
																			data-toggle="modal"
																			data-target=".bd-example-modal-lg">
																			<i class="fa-solid fa-trash" style="color: red;"></i>
																		</button>
																	</td>

																</tr>
																Data will be loaded dynamically
															</tbody>
														</table>
													</div>
												</div>
											</div>
										</div>
									</div>
								</div>
							</div>
						</div>
					</div>

				</div>
				
				<p >Service Provider Type</p>
				<div class="row plan-header mb-4 mb-sm-0">
					<div class="col-lg-3">
						<div class="d-flex flex-column formFields">
							<input type="text" id="" placeholder="Service Provider Type" required />
						</div>
					</div>

					<div class="col-12 col-lg-4">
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

					<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px">Update</button>
					</div>

					<div class="col-lg-2 col-6 text-center mt-lg-0 mt-4">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px; background-color: green;"
							data-toggle="modal" data-target=".bd-example-modal-sm">View</button>
					</div>

					<div class="modal fade bd-example-modal-sm" tabindex="-1"
						role="dialog" aria-labelledby="mySmallModalLabel"
						aria-hidden="true">
						<div class="modal-dialog modal-md">
							<div class="modal-content">
								<h2 style="margin: auto; margin-top: 10px; font-size:25px;">Service Provider</h2>

								<div class="data-container">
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
																	<th>Sr.no</th>
																	<th>Service Provider type</th>
																	<th>Actions</th>
																</tr>
															</thead>
															<tbody id="tableBody">
																<tr>
																	<th scope="row">1</th>
																	<td>Mark</td>


																	<td class="action-button">
																		<button type="button" class="action-btns"
																			data-toggle="modal"
																			data-target=".bd-example-modal-lg">
																			<i class="fa-solid fa-trash" style="color: red;"></i>
																		</button>
																	</td>

																</tr>
																Data will be loaded dynamically
															</tbody>
														</table>
													</div>
												</div>
											</div>
										</div>
									</div>
								</div>
							</div>
						</div>
					</div>

				</div>
				

				<p >Consultant For</p>
				<div class="row plan-header mb-4 mb-sm-0">
					<div class="col-lg-3">
						<div class="d-flex flex-column formFields">
							<input type="text" id="" placeholder="Consultant For" required />
						</div>
					</div>

					<div class="col-12 col-lg-4">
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

					<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px">Update</button>
					</div>

					<div class="col-lg-2 col-6 text-center mt-lg-0 mt-4">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px; background-color: green;"
							data-toggle="modal" data-target=".bd-example-modal-sm">View</button>
					</div>

					<div class="modal fade bd-example-modal-sm" tabindex="-1"
						role="dialog" aria-labelledby="mySmallModalLabel"
						aria-hidden="true">
						<div class="modal-dialog modal-md">
							<div class="modal-content">
								<h2 style="margin: auto; margin-top: 10px; font-size:25px;">Service Provider</h2>

								<div class="data-container">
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
																	<th>Sr.no</th>
																	<th>Service Provider type</th>
																	<th>Actions</th>
																</tr>
															</thead>
															<tbody id="tableBody">
																<tr>
																	<th scope="row">1</th>
																	<td>Mark</td>


																	<td class="action-button">
																		<button type="button" class="action-btns"
																			data-toggle="modal"
																			data-target=".bd-example-modal-lg">
																			<i class="fa-solid fa-trash" style="color: red;"></i>
																		</button>
																	</td>

																</tr>
																Data will be loaded dynamically
															</tbody>
														</table>
													</div>
												</div>
											</div>
										</div>
									</div>
								</div>
							</div>
						</div>
					</div>

				</div>
				
				<p >Choose Your Service Profession</p>
				<div class="row plan-header mb-4 mb-sm-0">
					<div class="col-lg-3">
						<div class="d-flex flex-column formFields">
							<input type="text" id="" placeholder="Service Provider Type" required />
						</div>
					</div>

					<div class="col-12 col-lg-4">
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

					<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px">Update</button>
					</div>

					<div class="col-lg-2 col-6 text-center mt-lg-0 mt-4">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px; background-color: green;"
							data-toggle="modal" data-target=".bd-example-modal-sm">View</button>
					</div>

					<div class="modal fade bd-example-modal-sm" tabindex="-1"
						role="dialog" aria-labelledby="mySmallModalLabel"
						aria-hidden="true">
						<div class="modal-dialog modal-md">
							<div class="modal-content">
								<h2 style="margin: auto; margin-top: 10px; font-size:25px;">Service Provider</h2>

								<div class="data-container">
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
																	<th>Sr.no</th>
																	<th>Service Provider type</th>
																	<th>Actions</th>
																</tr>
															</thead>
															<tbody id="tableBody">
																<tr>
																	<th scope="row">1</th>
																	<td>Mark</td>


																	<td class="action-button">
																		<button type="button" class="action-btns"
																			data-toggle="modal"
																			data-target=".bd-example-modal-lg">
																			<i class="fa-solid fa-trash" style="color: red;"></i>
																		</button>
																	</td>

																</tr>
																Data will be loaded dynamically
															</tbody>
														</table>
													</div>
												</div>
											</div>
										</div>
									</div>
								</div>
							</div>
						</div>
					</div>

				</div>
				
				<p >Range of Service Area</p>
				<div class="row plan-header mb-4 mb-sm-0">
					<div class="col-lg-3">
						<div class="d-flex flex-column formFields">
							<input type="text" id="" placeholder="Service Provider Type" required />
						</div>
					</div>

					<div class="col-12 col-lg-4">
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

					<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px">Update</button>
					</div>

					<div class="col-lg-2 col-6 text-center mt-lg-0 mt-4">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px; background-color: green;"
							data-toggle="modal" data-target=".bd-example-modal-sm">View</button>
					</div>

					<div class="modal fade bd-example-modal-sm" tabindex="-1"
						role="dialog" aria-labelledby="mySmallModalLabel"
						aria-hidden="true">
						<div class="modal-dialog modal-md">
							<div class="modal-content">
								<h2 style="margin: auto; margin-top: 10px; font-size:25px;">Service Provider</h2>

								<div class="data-container">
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
																	<th>Sr.no</th>
																	<th>Service Provider type</th>
																	<th>Actions</th>
																</tr>
															</thead>
															<tbody id="tableBody">
																<tr>
																	<th scope="row">1</th>
																	<td>Mark</td>


																	<td class="action-button">
																		<button type="button" class="action-btns"
																			data-toggle="modal"
																			data-target=".bd-example-modal-lg">
																			<i class="fa-solid fa-trash" style="color: red;"></i>
																		</button>
																	</td>

																</tr>
																Data will be loaded dynamically
															</tbody>
														</table>
													</div>
												</div>
											</div>
										</div>
									</div>
								</div>
							</div>
						</div>
					</div>

				</div>
			</form> -->

		</div>
	</main>
	<script src="/js/Admin/membership.js"></script>
</body>
</html>
