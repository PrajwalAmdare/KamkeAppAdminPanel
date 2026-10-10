<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Sellers</title>
<link rel="stylesheet"
	href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
	<link rel="stylesheet" href="css/admin.css">
</head>
<body>
	<jsp:include page="sidenav.jsp"></jsp:include>
	<jsp:include page="header.jsp"></jsp:include>
	<main id="main" class="main">


		<div class="pagetitle">

			<h1>List Of Sellers</h1>
			<nav>
				<ol class="breadcrumb">
					<li class="breadcrumb-item"><a href="index"> <i
							class="fa-solid fa-user-tie" style="font-size: 25px;"></i>
					</a></li>
					<li class="breadcrumb-item action">List Of Sellers</li>
				</ol>
			</nav>

			<div class="row">
				<div class="col-lg-3">
					<div class="d-flex flex-column formFields">
						<input type="text" id="searchBox"
							placeholder="Search in Seller"
							onkeyup="searchTable()" />
					</div>
				</div>
			</div>
			<div class="dashboard mt-3">
				<div class="row">
					<div class="col-lg-12">
						<div class="card recent-sales overflow-auto">

							<div class="card-body p-0"
								style="height: 500px; width: 100%; overflow: auto">
								<table class="table table-borderless datatable"
									id="seller">
									<thead class="table-light"
										style="position: sticky; top: 0; left: 0">
										<tr style="font-family: 'Poppins', sans-serif">
											<th>Sr.no</th>
											<th>User Name</th>
											<th>Name</th>
											<th>Mobile No</th>
											<th>Email</th>
											<th>Address</th>
											<th>Seller Type</th>
											<th>Shop Name</th>
											<th>Shop Open Time</th>
											<th>Shop Close Time</th>
											<th>Action</th>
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

		</div>
	</main>
	<script src="js/Admin/listOfSeller.js"></script>
</body>
</html>