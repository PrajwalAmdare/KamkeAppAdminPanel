<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Customer</title>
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
		
		
		<div class="pagetitle">

			<h1>List Of Customer</h1>
			<nav>
				<ol class="breadcrumb">
					<li class="breadcrumb-item"><a href="index"> <i
							class="fa-brands fa-servicestack" style="font-size: 25px;"></i>
					</a></li>
					<li class="breadcrumb-item action">List Of Customer</li>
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
											<th>Customer Name</th>
											<th>Mobile No.</th>
											<th>Location</th>
											<th>Email</th>
											<th>Actions</th>
										</tr>
									</thead>
									<tbody id="tableBody">
										<tr>
											<th scope="row">1</th>
											<td>Mark Devid</td>
											<td>1234567890</td>
											<td>AT.Nagpur Maharashtra 440024</td>
											<td>mark@gmail.com</td>
											<td class="action-button" style="padding-left:30px;"><i class="fa-solid fa-eye"
												type="button" data-toggle="modal"
												data-target="#exampleModal" style="color:green;"></i></td>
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
	</main>
</body>
</html>