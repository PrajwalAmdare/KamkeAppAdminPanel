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
											<td class="action-button"><i class="fa-solid fa-eye"
												type="button" data-toggle="modal"
												data-target="#exampleModal" style="color:yellow;"></i> <i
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
			<!-- <button type="button" class="btn btn-primary" data-toggle="modal"
				data-target=".bd-example-modal-lg">Large modal</button>

			<div class="modal fade bd-example-modal-lg" tabindex="-1"
				role="dialog" aria-labelledby="myLargeModalLabel" aria-hidden="true">
				<div class="modal-dialog modal-lg">
					<div class="modal-content">...</div>
				</div>
			</div> -->




		</div>
	</main>


</body>
</html>