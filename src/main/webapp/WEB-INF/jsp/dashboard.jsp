<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0" />
<script src="https://kit.fontawesome.com/ae73087723.js"
	crossorigin="anonymous"></script>
<link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css"
	rel="stylesheet" />
<script
	src="https://cdnjs.cloudflare.com/ajax/libs/apexcharts/3.46.0/apexcharts.min.js"></script>
<link rel="stylesheet"
	href="https://cdn.jsdelivr.net/npm/bootstrap@4.0.0/dist/css/bootstrap.min.css"
	integrity="sha384-Gn5384xqQ1aoWXA+058RXPxPg6fy4IWvTNh0E263XmFcJlSAwiGgFAW/dAiS6JXm"
	crossorigin="anonymous" />
<link rel="stylesheet"
	href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" />
<title>Admin Dashboard</title>
<link rel="stylesheet" href="css/admin.css" />
</head>



<body>

	<main>
		<jsp:include page="header.jsp"></jsp:include>
		<div class="bottom">
			<jsp:include page="sidenav.jsp"></jsp:include>

			<div class="right" style="width: 100%;">
				<div class="admin-card-div">
					<div class="admin-card">
						<div class="admin-card-content">
							<h2>1000</h2>
							<p>No of Sellers</p>
						</div>
						<div class="admin-card-icon">
							<i class="fa-regular fa-user"></i>
						</div>
					</div>

					<div class="admin-card">
						<div class="admin-card-content">
							<h2>1000</h2>
							<p>No of Service Provider</p>
						</div>
						<div class="admin-card-icon">
							<i class="fa-solid fa-user-tie"></i>
						</div>
					</div>

					<div class="admin-card">
						<div class="admin-card-content">
							<h2>1000</h2>
							<p>No of Services</p>
						</div>
						<div class="admin-card-icon">
							<i class="fa-brands fa-servicestack"></i>
						</div>
					</div>

					<div class="admin-card">
						<div class="admin-card-content">
							<h2>1000</h2>
							<p>No of Manufacturers</p>
						</div>
						<div class="admin-card-icon">
							<i class="fa-solid fa-industry"></i>
						</div>
					</div>

					<div class="admin-card">
						<div class="admin-card-content">
							<h2>1000</h2>
							<p>No of Customers</p>
						</div>
						<div class="admin-card-icon">
							<i class="fa-solid fa-users"></i>
						</div>
					</div>
				</div>

				<div style="" class="chart-div">
					<div id="chartContainer"></div>

					<div class="btns-div">
						<div class="float">
							<button class="day-btn" onclick="showWeekly()">Weekly</button>
							<button class="day-btn" onclick="showQuarterly()">Monthly</button>
							<button class="day-btn" onclick="showMonthly()">Yearly</button>
						</div>
					</div>
				</div>



			</div>
		</div>
	</main>

	<script src="https://canvasjs.com/assets/script/jquery-1.11.1.min.js"></script>
	<script src="https://cdn.canvasjs.com/canvasjs.min.js"></script>
	<script src="js/dashboard.js"></script>

</body>
</html>

