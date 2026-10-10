<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Service Provider</title>
<link rel="stylesheet"
	href="https://cdn.jsdelivr.net/npm/bootstrap@4.5.3/dist/css/bootstrap.min.css"
	integrity="sha384-TX8t27EcRE3e/ihU7zmQxVncDAy5uIKz4rEkgIXeMed4M0jlfIDPvg6uqKI2xXr2"
	crossorigin="anonymous">
<script src="https://code.jquery.com/jquery-3.5.1.min.js"></script>
<script
	src="https://cdn.jsdelivr.net/npm/bootstrap@4.5.3/dist/js/bootstrap.bundle.min.js"
	integrity="sha384-ho+j7jyWK8fNQe+A12Hb8AhRq26LrZ/JpcUGGOn+Y7RsweNrtN/tE3MoK7ZeZDyx"
	crossorigin="anonymous"></script>
<script
	src="https://cdn.jsdelivr.net/npm/popper.js@1.16.1/dist/umd/popper.min.js"
	integrity="sha384-9/reFTGAW83EW2RDu2S0VKaIzap3H66lZH81PoYlFhbGU+6BZp6G7niu735Sk7lN"
	crossorigin="anonymous"></script>
<script
	src="https://cdn.jsdelivr.net/npm/bootstrap@4.5.3/dist/js/bootstrap.min.js"
	integrity="sha384-w1Q4orYjBQndcko6MimVbzY0tgp4pWB4lZ7lr30WKz0vr/aWKhXdBNmNb5D92v7s"
	crossorigin="anonymous"></script>
<style>


.action-button {
	display: flex;
	gap: 10px;
}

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
}
</style>
<link rel="stylesheet"
	href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
	<link rel="stylesheet" href="css/admin.css">
</head>
<body>
	<jsp:include page="sidenav.jsp"></jsp:include>
	<jsp:include page="header.jsp"></jsp:include>
	<main id="main" class="main">
		<div class="pagetitle">

			<h1>List of Service Provider</h1>
			<nav>
				<ol class="breadcrumb">
					<li class="breadcrumb-item"><a href="index"> <i
							class="fa-brands fa-servicestack" style="font-size: 25px;"></i>
					</a></li>
					<li class="breadcrumb-item action">List of Service Provider</li>
				</ol>
			</nav>

			<div class="dashboard mt-1">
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
											<th>Type Of Profession</th>
											<th>Username</th>
											<th>Provider name</th>
											<th>Mobile No</th>
											<th>Email</th>
											<th>Address</th>
											<th>Date Joined</th>
											<th>Partner Status</th>
											<th>Referral Code</th>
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
									<label>Type Of Profession:</label><input type="text" id="typeOfProfession"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Mode Of Service:</label><input type="text" id="modeOfService"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Team Of:</label><input type="text" id="teamOf"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Availability:</label><input type="text" id="availibility"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Provider Name:</label><input type="text" id="providerName"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Provider For:</label><input type="text" id="providerFor"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Provider Range (km):</label><input type="text" id="providerRange"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Visit Charge:</label><input type="text" id="visitCharge"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Experience:</label><input type="text" id="experience"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Work Photo (Optional):</label><input type="text" id="rateList"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Professional Registration:</label><input type="text" id="spRegMembership"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Membership Plan:</label><input type="text" id="membershipType"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Membership Status:</label><input type="text" id="membershipStatus"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Membership End Date:</label><input type="text" id="membershipEndDate"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Referral Code:</label><input type="text" id="referralCode"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Referred By:</label><input type="text" id="referredByCode"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Qualification:</label><input type="text" id="qualification"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Skills:</label><input type="text" id="skills"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Expertise:</label><input type="text" id="expertise"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Facebook:</label><input type="text" id="facebook"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>Instagram:</label><input type="text" id="instagram"
										class="form-control" disabled>
								</div>
								<div class="col-md-6">
									<label>LinkedIn:</label><input type="text" id="linkedin"
										class="form-control" disabled>
								</div>
								<div class="col-md-12">
									<label>Address:</label>
									<textarea id="address" class="form-control" rows="2" disabled></textarea>
								</div>
							</div>
						</div>
						<div class="modal-footer">
							<button id="rejectBtn" class="btn btn-danger">Delete</button>
							<button class="btn btn-secondary" onclick="closeModal()">Close</button>
						</div>
					</div>
				</div>
			</div>

		</div>
	</main>

	<!-- JS Scripts -->
	<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
	<script
		src="https://cdn.jsdelivr.net/npm/bootstrap@4.5.3/dist/js/bootstrap.bundle.min.js"></script>
	<!-- Modal for Viewing Referrals -->
	<div class="modal fade" id="referralsModal" tabindex="-1" role="dialog">
		<div class="modal-dialog modal-lg" role="document">
			<div class="modal-content">
				<div class="modal-header">
					<h5 class="modal-title" id="referralModalTitle">Referrals</h5>
					<button type="button" class="close" data-dismiss="modal" onclick="closeReferralsModal()">&times;</button>
				</div>
				<div class="modal-body data-container p-0">
					<table class="table table-striped datatable">
						<thead class="table-light tableheading">
							<tr>
								<th>Sr. No</th>
								<th>Role</th>
								<th>Name</th>
								<th>Mobile No</th>
								<th>Email</th>
							</tr>
						</thead>
						<tbody id="referralsTableBody">
							<!-- Referrals dynamically loaded -->
						</tbody>
					</table>
				</div>
				<div class="modal-footer">
					<button type="button" class="btn btn-secondary" data-dismiss="modal" onclick="closeReferralsModal()">Close</button>
				</div>
			</div>
		</div>
	</div>

	<script src="js/Admin/listOfServiceProvider.js"></script>
</body>
</html>