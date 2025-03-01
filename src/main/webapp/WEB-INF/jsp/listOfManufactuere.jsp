<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>BO/Mfg Form</title>
<style>
/* body {
	font-family: Arial, sans-serif;
	background-color: #f4f4f4;
	padding: 20px;
}

table {
	width: 100%;
	border-collapse: collapse;
	margin: 20px 0;
	background-color: white;
	box-shadow: 0px 0px 10px rgba(0, 0, 0, 0.1);
	border-radius: 8px;
	overflow: hidden;
}

th, td {
	border: 1px solid #ddd;
	padding: 12px;
	text-align: left;
}

th {
	background-color: #007BFF;
	color: white;
}

tr:nth-child(even) {
	background-color: #f9f9f9;
}

tr:hover {
	background-color: #f1f1f1;
}

.action-icons {
	display: flex;
	gap: 10px;
}

.action-icons i {
	cursor: pointer;
	font-size: 18px;
}

.table-heading {
	text-align: center;
	font-size: 20px;
	font-weight: bold;
	padding: 10px;
	background-color: #007BFF;
	color: white;
} */
</style>
<link rel="stylesheet"
	href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
</head>
<body>
	<jsp:include page="sidenav.jsp"></jsp:include>
	<jsp:include page="header.jsp"></jsp:include>
	<main id="main" class="main">
		<!-- <div class="pagetitle">
			<table>
				<thead>
					<tr>
						<th colspan="8" class="table-heading">Brand Owner /
							Manufacturer Form</th>
					</tr>
					<tr>
						<th>Sr No</th>
						<th>Brand Name</th>
						<th>Company Name</th>
						<th>Location</th>
						<th>Email</th>
						<th>Product Categories</th>
						<th>Logo</th>
						<th>Action</th>
					</tr>
				</thead>
				<tbody>
					<tr>
						<td>1</td>
						<td>BrandX</td>
						<td>BrandX Pvt Ltd</td>
						<td>City A</td>
						<td>brandx@example.com</td>
						<td>Clothing, Accessories</td>
						<td><img src="logo1.png" alt="BrandX Logo" width="50"></td>
						<td class="action-icons"><i class="fas fa-eye" title="View"></i><i
							class="fas fa-check-circle" title="Accept"></i><i
							class="fas fa-ban" title="Block"></i></td>
					</tr>
					<tr>
						<td>2</td>
						<td>BrandY</td>
						<td>BrandY Industries</td>
						<td>City B</td>
						<td>brandy@example.com</td>
						<td>Electronics, Gadgets</td>
						<td><img src="logo2.png" alt="BrandY Logo" width="50"></td>
						<td class="action-icons"><i class="fas fa-eye" title="View"></i><i
							class="fas fa-check-circle" title="Accept"></i><i
							class="fas fa-ban" title="Block"></i></td>
					</tr>
					<tr>
						<td>3</td>
						<td>BrandZ</td>
						<td>BrandZ Enterprises</td>
						<td>City C</td>
						<td>brandz@example.com</td>
						<td>Home Decor, Furniture</td>
						<td><img src="logo3.png" alt="BrandZ Logo" width="50"></td>
						<td class="action-icons"><i class="fas fa-eye" title="View"></i><i
							class="fas fa-check-circle" title="Accept"></i><i
							class="fas fa-ban" title="Block"></i></td>
					</tr>
					<tr>
						<td>4</td>
						<td>BrandA</td>
						<td>BrandA Ltd</td>
						<td>City D</td>
						<td>branda@example.com</td>
						<td>Automobile</td>
						<td><img src="logo4.png" alt="BrandA Logo" width="50"></td>
						<td class="action-icons"><i class="fas fa-eye" title="View"></i><i
							class="fas fa-check-circle" title="Accept"></i><i
							class="fas fa-ban" title="Block"></i></td>
					</tr>
					<tr>
						<td>5</td>
						<td>BrandB</td>
						<td>BrandB Corp</td>
						<td>City E</td>
						<td>brandb@example.com</td>
						<td>Sports Equipment</td>
						<td><img src="logo5.png" alt="BrandB Logo" width="50"></td>
						<td class="action-icons"><i class="fas fa-eye" title="View"></i><i
							class="fas fa-check-circle" title="Accept"></i><i
							class="fas fa-ban" title="Block"></i></td>
					</tr>
					<tr>
						<td>6</td>
						<td>BrandC</td>
						<td>BrandC Industries</td>
						<td>City F</td>
						<td>brandc@example.com</td>
						<td>Beauty Products</td>
						<td><img src="logo6.png" alt="BrandC Logo" width="50"></td>
						<td class="action-icons"><i class="fas fa-eye" title="View"></i><i
							class="fas fa-check-circle" title="Accept"></i><i
							class="fas fa-ban" title="Block"></i></td>
					</tr>
					<tr>
						<td>7</td>
						<td>BrandD</td>
						<td>BrandD Pvt Ltd</td>
						<td>City G</td>
						<td>brandd@example.com</td>
						<td>Healthcare</td>
						<td><img src="logo7.png" alt="BrandD Logo" width="50"></td>
						<td class="action-icons"><i class="fas fa-eye" title="View"></i><i
							class="fas fa-check-circle" title="Accept"></i><i
							class="fas fa-ban" title="Block"></i></td>
					</tr>
				</tbody>
			</table>
		</div> -->
		
		<div class="pagetitle">

			<h1>Brand Owner /
							Manufacturer Form</h1>
			<nav>
				<ol class="breadcrumb">
					<li class="breadcrumb-item"><a href="index"> <i
							class="fa-brands fa-servicestack" style="font-size: 25px;"></i>
					</a></li>
					<li class="breadcrumb-item action">Brand Owner /
							Manufacturer Form</li>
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