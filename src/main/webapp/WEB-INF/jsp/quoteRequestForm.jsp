<!-- JSP Page -->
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
<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>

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
			<h1>Quote Request Form</h1>
			<nav>
				<ol class="breadcrumb">
					<li class="breadcrumb-item"><a href="index"> <i
							class="fa-solid fa-user-gear" style="font-size: 20px;"></i>
					</a></li>
					<li class="breadcrumb-item action">Quote Request Form</li>
				</ol>
			</nav>


		</div>

		<!-- Skill Form -->
		<h6 style="font-weight: 700">Work is For</h6>
		<div class="row plan-header mb-4 mb-sm-0" style="gap: 20px;">
			<div class="col-lg-3">
				<select id="workIsForProfession" class="form-control">
					<option value="">Select type of profession</option>
					<option value="1">Service Provider</option>
				</select> <input type="hidden" id="workIsForProviderForId"
					name="workIsForProviderForId"> <input type="hidden"
					id="workIsForProviderForName" name="workIsForProviderForName">
			</div>


			<div class="col-lg-3">
				<select id="workIsForProviderFor" required
					class="form-control selectField">
					<option value="">Select Provider For</option>

				</select>
			</div>

			<div class="col-lg-3">
				<div class="d-flex flex-column formFields">
					<input type="text" id="workIsFor" placeholder="work Is For"
						required />
				</div>
			</div>
		</div>
		<div class="row plan-header mb-4 mb-sm-4">
			<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
				<button type="button" class="btn btn-primary" onclick="saveWorkIsFor()">Save</button>
			</div>

			<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
				<div class="col-lg-2">
					<button class="btn btn-success view-workisfor-btn" type="button"
						data-toggle="modal" data-target="#workIsForModal">View</button>
				</div>
			</div>
		</div>


		<!-- Modal for Viewing Skills -->
		<div class="modal fade" id="workIsForModal" tabindex="-1"
			role="dialog" aria-labelledby="serviceModalLabel" aria-hidden="true">
			<div class="modal-dialog modal-lg">
				<div class="modal-content">
					<div class="modal-header">
						<h4>Work List</h4>
						<input type="text" id="searchWorkIsFor" class="form-control ml-3"
							placeholder="Search Work" onkeyup="searchWorkIsFor()">
						<button type="button" class="close" data-dismiss="modal">&times;</button>
					</div>
					<div class="modal-body">
						<table class="table">
							<thead>
								<tr>
									<th>Sr. No</th>
									<th>Type of Profession</th>
									<th>Provider For</th>
									<th>Work Is For</th>
									<th>Actions</th>
								</tr>
							</thead>
							<tbody id="workIsForTableBody"></tbody>
						</table>
					</div>
				</div>
			</div>
		</div>

		<!-- Expertise Form -->
		<h6 style="font-weight: 700">Installation Work</h6>
		<div class="row plan-header mb-4 mb-sm-0">
			<div class="col-lg-3">
				<select id="installationWorkProfession" class="form-control">
					<option value="">Select type of profession</option>
					<option value="1">Service Provider</option>
				</select>
			</div>

			<div class="col-lg-3">
				<select id="installationWorkProviderFor" required
					class="form-control selectField">
					<option value="">Select Provider For</option>
				</select> <input type="hidden" id="installationWorkProviderForId"
					name="installationWorkProviderForId"> <input type="hidden"
					id="installationWorkProviderForName"
					name="installationWorkProviderForName">
			</div>

			<div class="col-lg-3">
				<div class="d-flex flex-column formFields">
					<input type="text" id="installationWork"
						placeholder="Installation Work" required />
				</div>
			</div>
		</div>
		<div class="row plan-header mb-4 mb-sm-4">
			<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
				<button class="btn btn-primary" onclick="saveInstallmentWork()">Save</button>
			</div>

			<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
				<div class="col-lg-2">
					<button class="btn btn-success view-installationWork-btn"
						type="button" data-toggle="modal"
						data-target="#installationWorkModal">View</button>
				</div>
			</div>
		</div>

		<!-- Modal for Viewing Expertise -->
		<div class="modal fade" id="installationWorkModal" tabindex="-1"
			role="dialog" aria-labelledby="serviceModalLabel" aria-hidden="true">
			<div class="modal-dialog modal-lg">
				<div class="modal-content">
					<div class="modal-header">
						<h4>Installation List</h4>
						<input type="text" id="searchInstallmentWork" class="form-control ml-3"
							placeholder="Search Expertise..." onkeyup="searchInstallmentWork()">
						<button type="button" class="close" data-dismiss="modal">&times;</button>
					</div>
					<div class="modal-body">
						<table class="table">
							<thead>
								<tr>
									<th>Sr. No</th>
									<th>Type of Profession</th>
									<th>Provider For</th>
									<th>Installment Work</th>
									<th>Actions</th>
								</tr>
							</thead>
							<tbody id="installationWorkTableBody"></tbody>
						</table>
					</div>
				</div>
			</div>
		</div>

		<!-- Specific Registration / MemberShip -->
		<h6 style="font-weight: 700">Repairing / Maintenance Work</h6>

		<div class="row plan-header mb-4 mb-sm-0">
			<div class="col-lg-3">
				<select id="repairingWorkProfession" class="form-control">
					<option value="">Select type of profession</option>
					<option value="1">Service Provider</option>
				</select>
			</div>

			<div class="col-lg-3">
				<select id="repairingWorkProviderFor" required
					class="form-control selectField">
					<option value="">Select Provider For</option>
				</select> <input type="hidden" id="repairingWorkProviderForId"
					name="repairingWorkProviderForId"> <input type="hidden"
					id="repairingWorkProviderForName"
					name="repairingWorkProviderForName">
			</div>

			<div class="col-lg-3">
				<div class="d-flex flex-column formFields">
					<input type="text" id="repairingWork"
						placeholder="Specific Registration" required />
				</div>
			</div>
		</div>

		<div class="row plan-header mb-4 mb-sm-4">
			<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
				<button class="btn btn-primary" onclick="saveRepairingWork()">Save</button>
			</div>

			<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
				<div class="col-lg-2">
					<!-- ✅ Corrected data-target -->
					<button class="btn btn-success view-repairingWork-btn"
						type="button" data-toggle="modal"
						data-target="#repairingWorkModal">View</button>
				</div>
			</div>
		</div>

		<!-- ✅ Corrected: removed '#' from id -->
		<div class="modal fade" id="repairingWorkModal" tabindex="-1"
			role="dialog" aria-labelledby="serviceModalLabel" aria-hidden="true">
			<div class="modal-dialog modal-lg">
				<div class="modal-content">
					<div class="modal-header d-flex justify-content-between w-100">
						<h4>Repairing List</h4>
						<input type="text" id="searchRepairingWork"
							class="form-control ml-3" placeholder="Search Repairing Work"
							onkeyup="searchRepairingWork()" style="width: 50%;">
						<button type="button" class="close ml-3" data-dismiss="modal">&times;</button>
					</div>
					<div class="modal-body">
						<table class="table">
							<thead>
								<tr>
									<th>Sr. No</th>
									<th>Type of Profession</th>
									<th>Provider For</th>
									<th>Repairing Work</th>
									<th>Actions</th>
								</tr>
							</thead>
							<tbody id="repairingWorkTableBody"></tbody>
						</table>
					</div>
				</div>
			</div>
		</div>

		<h6 style="font-weight: 700">Consultancy</h6>

		<div class="row plan-header mb-4 mb-sm-0">
			<div class="col-lg-3">
				<select id="consultancyProfession" class="form-control">
					<option value="">Select type of profession</option>
					<option value="2">Consultant</option>
				</select>
			</div>

			<div class="col-lg-3">
				<select id="consultancyProviderFor" required
					class="form-control selectField">
					<option value="">Select Provider For</option>
				</select> <input type="hidden" id="consultancyProviderForId"
					name="consultancyProviderForId"> <input type="hidden"
					id="consultancyProviderForName" name="consultancyProviderForName">
			</div>

			<div class="col-lg-3">
				<div class="d-flex flex-column formFields">
					<input type="text" id="consultancy" placeholder="Consultancy"
						required />
				</div>
			</div>
		</div>

		<div class="row plan-header mb-4 mb-sm-4">
			<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
				<button class="btn btn-primary" onclick="saveConsultancy()">Save</button>
			</div>

			<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
				<div class="col-lg-2">
					<!-- ✅ Corrected data-target -->
					<button class="btn btn-success view-consultancy-btn" type="button"
						data-toggle="modal" data-target="#consultancyModal">View</button>
				</div>
			</div>
		</div>

		<!-- ✅ Corrected: removed '#' from id -->
		<div class="modal fade" id="consultancyModal" tabindex="-1"
			role="dialog" aria-labelledby="serviceModalLabel" aria-hidden="true">
			<div class="modal-dialog modal-lg">
				<div class="modal-content">
					<div class="modal-header d-flex justify-content-between w-100">
						<h4>Consultancy List</h4>
						<input type="text" id="searchConsultancy" class="form-control ml-3"
							placeholder="Search Consultant" onkeyup="searchConsultancy()"
							style="width: 50%;">
						<button type="button" class="close ml-3" data-dismiss="modal">&times;</button>
					</div>
					<div class="modal-body">
						<table class="table">
							<thead>
								<tr>
									<th>Sr. No</th>
									<th>Type of Profession</th>
									<th>Provider For</th>
									<th>Consultancy</th>
									<th>Actions</th>
								</tr>
							</thead>
							<tbody id="consultancyTableBody"></tbody>
						</table>
					</div>
				</div>
			</div>
		</div>

	</main>
	<script src="js/Admin/quoteRequestForm.js"></script>
</body>
</html>
