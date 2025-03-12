<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Sellers</title>
<link rel="stylesheet"
	href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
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
											<th>Name</th>
											<th>Proprietor name</th>
											<th>Seller Type</th>
											<th>Email
											<th>Phone no</th>
											<th>Shop open</th>
											<th>Shop close</th>
										</tr>
									</thead>
									<tbody id="tableBody">
										<tr>
											<th scope="row">1</th>
											<td>Mark Devid</td>
											<td>Shubham ghadai</td>
											<td>XYZ</td>
											<td>Shubhamghadai@gmail.com</td>
											<td>9607735051</td>
											<td>10:00 Am</td>
											<td>10:00 Pm</td>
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