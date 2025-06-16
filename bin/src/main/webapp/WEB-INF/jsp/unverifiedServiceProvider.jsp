<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Unverified Service Providers</title>

<!-- Bootstrap CSS -->
<link rel="stylesheet"
	href="https://cdn.jsdelivr.net/npm/bootstrap@4.5.3/dist/css/bootstrap.min.css"
	crossorigin="anonymous">

<!-- FontAwesome Icons -->
<link rel="stylesheet"
	href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">

<style>
body {
	font-family: Arial, sans-serif;
	background-color: #f4f4f4;
	padding: 20px;
}

.action-button {
	display: flex;
	gap: 10px;
}

.data-container {
	height: 500px;
	overflow-y: auto;
}

.btn-action {
	margin-right: 5px;
}
</style>

</head>
<body>

	<jsp:include page="sidenav.jsp"></jsp:include>
	<jsp:include page="header.jsp"></jsp:include>

	<main id="main" class="main">
		<div class="pagetitle">
			<h1>Unverified Service Providers</h1>
			<nav>
				<ol class="breadcrumb">
					<li class="breadcrumb-item"><a href="index"> <i
							class="fa-brands fa-servicestack" style="font-size: 25px;"></i>
					</a></li>
					<li class="breadcrumb-item">Unverified Service Providers</li>
				</ol>
			</nav>
			<div class="row">
				<div class="col-lg-3">
					<div class="d-flex flex-column formFields">
						<input type="text" id="searchBox"
							placeholder="Search in Unverified Provider"
							onkeyup="searchTable()" />
					</div>
				</div>
			</div>

			<div class="dashboard mt-5">
				<div class="row">
					<div class="col-lg-12">
						<div class="card recent-sales overflow-auto">
							<div class="card-body p-0"
								style="height: 500px; width: 100%; overflow: auto">
								<table class="table table-borderless datatable"
									id="unverifiedProviderTable">
									<thead class="thead-light">
										<tr>
											<th>Sr. No</th>
											<th>User Name</th>
											<th>Name</th>
											<th>Mobile No</th>
											<th>Email</th>
											<th>Address</th>
											<th>Actions</th>
										</tr>
									</thead>
									<tbody id="tableBody">
										<tr>
											<td colspan="8" class="text-center">Loading data...</td>
										</tr>
									</tbody>
								</table>
							</div>
						</div>
					</div>
				</div>
			</div>

			<!-- Modal for Viewing Service Provider Details -->
			<div class="modal fade" id="providerModal" tabindex="-1"
				role="dialog">
				<div class="modal-dialog modal-lg" role="document">
					<div class="modal-content">
						<div class="modal-header">
							<h5 class="modal-title">Service Provider Details</h5>
							<button type="button" class="close" data-dismiss="modal"
								onclick="closeModal()">&times;</button>
						</div>
						<div class="modal-body">
							<div class="row">
								<div class="col-md-6">
									<label>Username:</label><input type="text" id="username"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Name:</label><input type="text" id="name"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Mobile No:</label><input type="text" id="mobileNo"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Email:</label><input type="email" id="email"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Gender:</label><input type="text" id="gender"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Qualification:</label><input type="text"
										id="qualification" class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Skills:</label><input type="text" id="skills"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Experience:</label><input type="text" id="experience"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Expertise:</label><input type="text" id="expertise"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>SP Reg Membership:</label><input type="text"
										id="spRegMembership" class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Visit Charge:</label><input type="text" id="visitCharge"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Team Of:</label><input type="text" id="teamOf"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Mode Of Service:</label><input type="text"
										id="modeOfService" class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Provider For:</label><input type="text" id="providerFor"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Provider Name:</label><input type="text"
										id="providerName" class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Provider Range:</label><input type="text"
										id="providerRange" class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Availability:</label><input type="text"
										id="availibility" class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Rate List:</label><input type="text" id="rateList"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Type Of Profession:</label><input type="text"
										id="typeOfProfession" class="form-control" disabled>
								</div>
								<div class="col-md-12">
									<label>Address:</label>
									<textarea id="address" class="form-control" rows="2" disabled></textarea>
								</div>
							</div>
						</div>
						<div class="modal-footer">
							<button id="approveBtn" class="btn btn-success">Approve</button>
							<button id="rejectBtn" class="btn btn-danger">Reject</button>
							<button class="btn btn-secondary" onclick="closeModal()">Close</button>
						</div>

					</div>
				</div>
			</div>


		</div>
	</main>

	<!-- jQuery & Bootstrap JS -->
	<script src="https://code.jquery.com/jquery-3.5.1.min.js"></script>
	<script
		src="https://cdn.jsdelivr.net/npm/bootstrap@4.5.3/dist/js/bootstrap.bundle.min.js"></script>

	<!-- Custom Script -->
	<script src="js/Admin/unverifiedServiceProvider.js"></script>

</body>
</html>
