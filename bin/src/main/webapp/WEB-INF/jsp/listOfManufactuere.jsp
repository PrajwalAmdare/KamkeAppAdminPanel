<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>BO/Mfg Form</title>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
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

.data-container {
	height: 500px;
	overflow-y: scroll;
}

.action-btns {
	border: none;
	outline: none;
	background-color: transparent;
}
button:focus {
            outline: none;
            border:none;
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

			<h1>List of Brand Owner / Manufacturer Form</h1>
			<nav>
				<ol class="breadcrumb">
					<li class="breadcrumb-item"><a href="index"> <i
							class="fa-solid fa-industry" style="font-size: 25px;"></i>
					</a></li>
					<li class="breadcrumb-item action">List of BrandOwner /
						Manufacturer Form</li>
				</ol>
			</nav>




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

											<td class="action-button" style="padding-left:30px;">
												<button type="button" data-toggle="modal"
													class="action-btns" data-target=".bd-example-modal-lg" style="focus:none">
													<i class="fa-solid fa-eye" style="color: green;"></i>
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



			<!-- Button trigger modal -->

			<div class="modal fade bd-example-modal-lg" tabindex="-1"
				role="dialog" aria-labelledby="myLargeModalLabel" aria-hidden="true">
				<div class="modal-dialog modal-lg">
					<div class="modal-content">
						<h2 style="margin: auto; margin-top: 20px; margin-bottom: 20px;">List of BO / MF Form</h2>

						<div class="data-container">
							<div class="row plan-header" style="padding: 20px;">
								<div class="col-lg-4">
									<div class="d-flex flex-column formFields">
										<label>Name</label> <input type="text" placeholder="Name"
											disabled />
									</div>
								</div>

								<div class="col-lg-4">
									<div class="d-flex flex-column formFields">
										<label>Middle name</label> <input type="text"
											placeholder="Middle name" disabled/>
									</div>
								</div>

								<div class="col-lg-4">
									<div class="d-flex flex-column formFields">
										<label>Last name</label> <input type="text"
											placeholder="Last name" disabled />
									</div>
								</div>

								<div class="col-lg-4">
									<div class="d-flex flex-column formFields">
										<label>Gender</label> <input type="text"
											placeholder="Gender" disabled />
									</div>
								</div>


								<div class="col-lg-4">
									<div class="d-flex flex-column formFields">
										<label>Contact no</label> <input type="text"
											placeholder="Contact no" disabled />
									</div>
								</div>

								<div class="col-lg-4">
									<div class="d-flex flex-column formFields">
										<label>Email</label> <input type="email" placeholder="Email"
											disabled />
									</div>
								</div>

								<div class="col-lg-4">
									<div class="d-flex flex-column formFields">
										<label>Address</label>
										<textarea type="text" placeholder="Address" disabled> </textarea>
									</div>
								</div>

								<div class="col-lg-4">
									<div class="d-flex flex-column formFields">
										<label>Skills</label> <input type="text"
											placeholder="Skills" disabled />
									</div>
								</div>

								<div class="col-lg-4">
									<div class="d-flex flex-column formFields">
										<label>Qualification</label> <input type="text"
											placeholder="Qualification" disabled />
									</div>
								</div>

							</div>

							<div class="row plan-header"
								style="padding: 20px; margin-top: -5px;">
								<div class="col-lg-4">
									<div class="d-flex flex-column formFields">
										<label>Membership Certification</label> <input type="text"
											placeholder="Membership Certification" disabled />
									</div>
								</div>

								<div class="col-lg-4">
									<div class="d-flex flex-column formFields">
										<label>Range of Service</label> <input type="text"
											placeholder="Range of Service" disabled />
									</div>
								</div>

								<div class="col-lg-4">
									<div class="d-flex flex-column formFields">
										<label>Visit Charge</label> <input type="text"
											placeholder="Visit Charge" disabled />
									</div>
								</div>

								<div class="col-lg-4">
									<div class="d-flex flex-column formFields">
										<label>Your Service</label> <input type="text"
											placeholder="Your service" disabled />
									</div>
								</div>

								<div class="col-lg-4">
									<div class="d-flex flex-column formFields">
										<label>Team of</label> <input type="text"
											placeholder="Team of" disabled />
									</div>
								</div>

								<div class="col-lg-4">
									<div class="d-flex flex-column formFields">
										<label>Consultant for</label> <input type="text"
											placeholder="Consultant for" disabled />
									</div>
								</div>

								<div class="col-lg-4">
									<div class="d-flex flex-column formFields">
										<label>Proprietor name</label> <input type="text"
											placeholder="Proprietor name" disabled />
									</div>
								</div>

								<div class="col-lg-4">
									<div class="d-flex flex-column formFields">
										<label>Expertise in</label> <input type="text"
											placeholder="Expertise in" disabled />
									</div>
								</div>

								<div class="col-lg-4">
									<div class="d-flex flex-column formFields">
										<label>Experience in</label> <input type="text"
											placeholder="Experiencein"disabled />
									</div>
								</div>

							</div>
							<div class="row" style="margin-top: -20px; margin-bottom: 10px;">
								<div class="col-12 text-center">
									<button type="submit" onclick="" class="btnStyle bg-primary">Approve</button>
									<button type="submit" onclick="" class="btnStyle bg-danger">&nbsp; Reject &nbsp;</button>
								</div>
							</div>
						</div>

					</div>
				</div>
			</div>
		</div>
	</main>
</body>
</html>