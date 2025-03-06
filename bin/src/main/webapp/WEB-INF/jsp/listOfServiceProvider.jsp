<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Service Provider Form</title>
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

.modal-content {
	margin-top: 20px;
}
</style>
<link rel="stylesheet"
	href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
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

			<!-- <div style="width: 100%;">
				<table class="table table-striped">
					<thead>
						<tr>
							<th scope="col">Sr.no</th>
							<th scope="col">Provider name</th>
							<th scope="col">Business type</th>
							<th scope="col">Location</th>
							<th scope="col">Email</th>
							<th scope="col">Services offered</th>
							<th scope="col">Experience</th>
							<th scope="col">Action</th>
						</tr>
					</thead>
					<tbody>
						<tr>
							<th scope="row">1</th>
							<td>Mark</td>
							<td>Otto</td>
							<td>@mdo</td>
							<td>Mark</td>
							<td>Otto</td>
							<td>@mdo</td>
							<td class="action-button"><i class="fa-solid fa-eye"></i> <i
								class="fa-solid fa-pen-to-square"></i> <i
								class="fa-solid fa-trash"></i></td>
						</tr>
						<tr>
							<th scope="row">1</th>
							<td>Mark</td>
							<td>Otto</td>
							<td>@mdo</td>
							<td>Mark</td>
							<td>Otto</td>
							<td>@mdo</td>
							<td class="action-button"><i class="fa-solid fa-eye"></i> <i
								class="fa-solid fa-pen-to-square"></i> <i
								class="fa-solid fa-trash"></i></td>
						</tr>
						<tr>
							<th scope="row">1</th>
							<td>Mark</td>
							<td>Otto</td>
							<td>@mdo</td>
							<td>Mark</td>
							<td>Otto</td>
							<td>@mdo</td>
							<td class="action-button"><i class="fa-solid fa-eye"
								type="button" data-toggle="modal" data-target="#exampleModal"></i>
								<i class="fa-solid fa-pen-to-square"></i> <i
								class="fa-solid fa-trash"></i></td>
						</tr>
					</tbody>
				</table>
			</div> -->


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
											<th>Provider name</th>
											<th>Business type</th>
											<th>Location</th>
											<th>Email</th>
											<th>Services Offered</th>
											<th>Experience</th>
											<th>Actions</th>
										</tr>
									</thead>
									<tbody id="tableBody">
										<tr>
											<th scope="row">1</th>
											<td>Mark</td>
											<td>Otto</td>
											<td>@mdo</td>
											<td>Mark</td>
											<td>Otto</td>
											<td>@mdo</td>

											<td class="action-button"><i
												class="fa-solid fa-pen-to-square" style="color: green;"></i>
												<i class="fa-solid fa-trash" style="color: red;"></i></td>

											<td class="action-button"><i class="fa-solid fa-eye"
												type="button" data-toggle="modal"
												data-target="#exampleModal" style="color:black;"></i> <i
												class="fa-solid fa-pen-to-square"  style="color:green;"></i> <i
												class="fa-solid fa-trash" style="color:red;"></i></td>

										</tr>
										<!-- Data will be loaded dynamically -->
									</tbody>
								</table>
							</div>
						</div>
					</div>
				</div>
			</div>



			<!-- Button trigger modal -->
			<button type="button" class="btn btn-primary" data-toggle="modal"
				data-target=".bd-example-modal-lg">Large modal</button>

			<div class="modal fade bd-example-modal-lg" tabindex="-1"
				role="dialog" aria-labelledby="myLargeModalLabel" aria-hidden="true">
				<div class="modal-dialog modal-lg">
					<div class="modal-content">
						<h2 style="margin: auto; margin-top: 20px; margin-bottom: 20px;">Service
							Provider Form</h2>
						<div class="row plan-header" style="padding: 20px;">
							<div class="col-lg-4">
								<div class="d-flex flex-column formFields">
									<label>Name</label> <input type="text" placeholder="Name"
										required />
								</div>
							</div>

							<div class="col-lg-4">
								<div class="d-flex flex-column formFields">
									<label>Middle name</label> <input type="text"
										placeholder="Middle name" required />
								</div>
							</div>

							<div class="col-lg-4">
								<div class="d-flex flex-column formFields">
									<label>Last name</label> <input type="text"
										placeholder="Last name" required />
								</div>
							</div>

							<div class="col col-lg-4">
								<label style="font-size: 14px">Gender</label> <select
									id="planFor" required class="form-control selectField"
									style="margin-top: -5px;">
									<option value="">Select Gender</option>
									<option value="Male">Male</option>
									<option value="Female">Female</option>
									<option value="Other">Other</option>

								</select>
							</div>


							<div class="col-lg-4">
								<div class="d-flex flex-column formFields">
									<label>Contact no</label> <input type="text"
										placeholder="Contact no" required />
								</div>
							</div>

							<div class="col-lg-4">
								<div class="d-flex flex-column formFields">
									<label>Email</label> <input type="email" placeholder="Email"
										required />
								</div>
							</div>

							<div class="col-lg-4">
								<div class="d-flex flex-column formFields">
									<label>Address</label>
									<textarea type="text" placeholder="Address" required> </textarea>
								</div>
							</div>

							<div class="col col-lg-4">
								<label style="font-size: 14px">Skills</label> <select
									id="planFor" required class="form-control selectField"
									style="margin-top: -5px;">
									<option value="">Select Your Skills</option>
									<option value="Male">Male</option>
									<option value="Female">Female</option>
									<option value="Other">Other</option>

								</select>
							</div>

							<div class="col col-lg-4">
								<label style="font-size: 14px">Qualification</label> <select
									id="planFor" required class="form-control selectField"
									style="margin-top: -5px;">
									<option value="">Select Your Qualification</option>
									<option value="Male">Male</option>
									<option value="Female">Female</option>
									<option value="Other">Other</option>

								</select>
							</div>

						</div>

						<div class="row plan-header"
							style="padding: 20px; margin-top: -5px;">
							<div class="col-lg-4">
								<label style="font-size: 14px">Membership Certification</label>
								<select id="planFor" required class="form-control selectField"
									style="margin-top: -5px;">
									<option value="">Select</option>
									<option value="Male">Male</option>
									<option value="Female">Female</option>
									<option value="Other">Other</option>

								</select>
							</div>

							<div class="col-lg-4">
								<label style="font-size: 14px">Range of Service</label> <select
									id="planFor" required class="form-control selectField"
									style="margin-top: -5px;">
									<option value="">Select</option>
									<option value="Male">Male</option>
									<option value="Female">Female</option>
									<option value="Other">Other</option>
								</select>
							</div>

							<div class="col-lg-4">
								<div class="d-flex flex-column formFields">
									<label>Visit Charge</label> <input type="text"
										placeholder="Visit Charge" required />
								</div>
							</div>

							<div class="col-lg-4">
								<label style="font-size: 14px">Choose Your Service</label> <select
									id="planFor" required class="form-control selectField"
									style="margin-top: -5px;">
									<option value="">Select Your Service</option>
									<option value="Male">Male</option>
									<option value="Female">Female</option>
									<option value="Other">Other</option>
								</select>
							</div>

							<div class="col-lg-4">
								<div class="d-flex flex-column formFields">
									<label>Team of</label> <input type="text" placeholder="Team of"
										required />
								</div>
							</div>

							<div class="col-lg-4">
								<label style="font-size: 14px">Consultant for</label> <select
									id="planFor" required class="form-control selectField"
									style="margin-top: -5px;">
									<option value="">Select Your Service</option>
									<option value="Male">Male</option>
									<option value="Female">Female</option>
									<option value="Other">Other</option>
								</select>
							</div>

							<div class="col-lg-4">
								<div class="d-flex flex-column formFields">
									<label>Proprietor name</label> <input type="text"
										placeholder="Proprietor name" required />
								</div>
							</div>

							<div class="col col-lg-4">
								<label style="font-size: 14px">Expertise in</label> <select
									id="planFor" required class="form-control selectField"
									style="margin-top: -5px;">
									<option value="">Expertise in</option>
									<option value="Male">Male</option>
									<option value="Female">Female</option>
									<option value="Other">Other</option>

								</select>
							</div>

							<div class="col col-lg-4">
								<label style="font-size: 14px">Experience in</label> <select
									id="planFor" required class="form-control selectField"
									style="margin-top: -5px;">
									<option value="">Select Your Skills</option>
									<option value="Male">Male</option>
									<option value="Female">Female</option>
									<option value="Other">Other</option>

								</select>
							</div>


						</div>
					</div>
				</div>
			</div>




		</div>
	</main>


</body>
</html>