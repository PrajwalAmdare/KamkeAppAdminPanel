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
<script src="https://cdn.canvasjs.com/canvasjs.min.js"></script>
<link rel="stylesheet"
	href="https://cdn.jsdelivr.net/npm/bootstrap@4.0.0/dist/css/bootstrap.min.css"
	integrity="sha384-Gn5384xqQ1aoWXA+058RXPxPg6fy4IWvTNh0E263XmFcJlSAwiGgFAW/dAiS6JXm"
	crossorigin="anonymous" />
<link rel="stylesheet"
	href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" />
<title>Admin Dashboard</title>
<link rel="stylesheet" href="css/admin.css" />
</head>
<style>
@charset "ISO-8859-1";

@import
	url("https://fonts.googleapis.com/css2?family=Poppins:wght@200;300;400;500;600;700;800;900&display=swap")
	;

* {
	padding: 0;
	margin: 0;
	box-sizing: border-box;
}

a {
	text-decoration: none;
}

li {
	list-style: none;
}

body {
	/* background-color: rgb(244, 244, 244); */
	font-family: "Poppins", sans-serif;
}

.container1 {
	width: 100%;
	height: 100%;
	background-color: #f5f4f2;
}

.cont2 {
	display: grid;
	grid-template-columns: 1fr 1fr 1fr 1fr;
	grid-gap: 30px;
	background-color: white;
	padding: 10px;
	border-radius: 7px;
	box-shadow: 5px 2px 10px #ccd9d9;
}

.TableContainer {
	margin-top: 20px;
	background: #fff;
	border-radius: 7px;
	border: 1.5px solid #e8e8e8;
	padding: 20px;
	cursor: pointer;
	overflow: scroll;
}

.MainTable {
	border-collapse: collapse;
	text-align: center;
	overflow: auto;
	cursor: pointer;
	width: 100%;
}

.image-gallery {
	display: flex;
	flex-wrap: wrap;
}

.big-image {
	
}

.thumbnail {
	width: 100px;
	margin: 5px;
	cursor: pointer;
}

.thumbnail img {
	width: 100%;
	border: 3px solid transparent;
}

.thumbnail.selected img {
	border-color: #0274be;
	/* Change border color as needed */
}

@media screen and (max-width: 1000px) {
	.container2 {
		grid-template-columns: 100%;
	}
}

.TableContainer::-webkit-scrollbar {
	width: 20px;
}

.TableContainer::-webkit-scrollbar-track {
	background: #f1f1f1;
}

.TableContainer::-webkit-scrollbar-thumb {
	background: #888;
}

.TableContainer::-webkit-scrollbar-thumb:hover {
	background: #555;
}

.tableheading th {
	padding: 1rem;
	text-transform: capitalize;
	letter-spacing: 0.1rem;
	font-size: 0.9rem;
	font-weight: 600;
	color: black;
	background-color: #0274be;
}

.tablebody {
	padding: 1rem 1.8rem;
	font-weight: 500;
	font-size: 13.5px;
}

.cards:active {
	border: 3px solid #0274be;
}

.admin-card {
	width: 300px;
	height: 150px;
	background-color: #086682;
	border-top-right-radius: 30px;
	border-bottom-left-radius: 30px;
	display: flex;
	overflow: hidden;
	margin: auto;
	padding-left: 10px;
	margin-bottom: 20px;
	cursor: pointer;
}

.admin-card:hover {
	background-color: #065269;
}

.admin-card-content {
	width: 60%;
	display: flex;
	flex-direction: column;
	justify-content: center;
	align-items: center;
}

.admin-card-content h2 {
	color: #fff;
	font-weight: 700;
	border-bottom: 1px solid #fff;
	width: 80%;
	text-align: center;
	height: 40%;
	padding-top: 20px;
}

.admin-card-content p {
	color: #fff;
	font-weight: 500;
	font-size: 20px;
	height: 40%;
	text-align: center;
}

.admin-card-icon {
	display: flex;
	width: 40%;
	justify-content: center;
	align-items: center;
}

.admin-card-icon i {
	font-size: 60px;
	color: #fff;
}

@media screen and (max-width: 1000px) {
	.cont2 {
		grid-template-columns: 1fr;
	}
}

/* From Uiverse.io by Yaya12085 */
.plan {
	border-radius: 16px;
	padding: 10px;
	background-color: #fff;
	color: #697e91;
	max-width: 300px;
	margin:auto;
}

.plan strong {
	font-weight: 600;
	color: #425275;
}

.plan .inner {
	align-items: center;
	padding: 20px;
	padding-top: 40px;
	background-color: #ecf0ff;
	border-radius: 12px;
	position: relative;
}

.plan .pricing {
	position: absolute;
	top: 0;
	right: 0;
	background-color: #bed6fb;
	border-radius: 99em 0 0 99em;
	display: flex;
	align-items: center;
	padding: 0.625em 0.75em;
	font-size: 1.25rem;
	font-weight: 600;
	color: #425475;
}

.plan .pricing small {
	color: #707a91;
	font-size: 0.75em;
	margin-left: 0.25em;
}

.plan .title {
	font-weight: 600;
	font-size: 1.25rem;
	color: #425675;
}

.plan .title+* {
	margin-top: 0.75rem;
}

.plan .info+* {
	margin-top: 1rem;
}

.plan .features {
	display: flex;
	flex-direction: column;
}

.plan .features li {
	display: flex;
	align-items: center;
	gap: 0.5rem;
}

.plan .features li+* {
	margin-top: 0.75rem;
}

.plan .features .icon {
	background-color: #1FCAC5;
	display: inline-flex;
	align-items: center;
	justify-content: center;
	color: #fff;
	border-radius: 50%;
	width: 20px;
	height: 20px;
}

.plan .features .icon svg {
	width: 14px;
	height: 14px;
}

.plan .features+* {
	margin-top: 1.25rem;
}

.plan .action {
	width: 100%;
	display: flex;
	align-items: center;
	justify-content: end;
}

.plan .button {
	background-color: #6558d3;
	border-radius: 6px;
	color: #fff;
	font-weight: 500;
	font-size: 1.125rem;
	text-align: center;
	border: 0;
	outline: 0;
	width: 100%;
	padding: 0.625em 0.75em;
	text-decoration: none;
}

.plan .button:hover, .plan .button:focus {
	background-color: #4133B7;
}
</style>
<body>
	<jsp:include page="sidenav.jsp"></jsp:include>
	<jsp:include page="header.jsp"></jsp:include>
	<main id="main" class="main">
		<div class="pagetitle">
			<h1>Dashboard</h1>
			<nav>
				<ol class="breadcrumb">
					<li class="breadcrumb-item"><a href="index"> <i
							class="bi bi-house-door"></i>
					</a></li>
					<li class="breadcrumb-item action">Dashboard</li>
				</ol>
			</nav>
			<div class="container text-center">
				<div class="row">
					<div class="col-12 col-lg-3 col-sm-6">
						<div class="plan">
							<div class="inner">
								<span class="pricing"> <i class="fa-solid fa-users"
									style="font-size: 30px; width: 40px;"></i>
								</span>
								<p class="title"
									style="font-size: 20px; height: 50px; margin-top: 20px">CUSTOMER</p>
								<ul class="features">
									<li><strong>Total:</strong> <span id="totalCustomer"></span></li>
									<li><strong>Active:</strong> <span id="">N/A</span></li>
									<li><strong>Inactive:</strong> <span id="">N/A</span></li>
								</ul>
							</div>
						</div>
					</div>
					<div class="col-12 col-lg-3 col-sm-6">
						<div class="plan">
							<div class="inner">
								<span class="pricing"> <i class="fa-regular fa-user"
									style="font-size: 30px; width: 40px;"></i>
								</span>
								<p class="title"
									style="font-size: 20px; height: 50px; margin-top: 20px">SELLER</p>
								<ul class="features">
									<li><strong>Total:</strong> <span id="totalSellers">-</span></li>
									<li><strong>Active:</strong> <span id="activeSellers"></span></li>
									<li><strong>Inactive:</strong> <span id="inactiveSellers">-</span></li>
								</ul>
							</div>
						</div>
					</div>
					<div class="col-12 col-lg-3 col-sm-6">
						<div class="plan">
							<div class="inner">
								<span class="pricing"> <i class="fa-solid fa-user-tie"
									style="font-size: 30px; width: 40px;"></i>
								</span>
								<p class="title"
									style="font-size: 20px; height: 50px; margin-top: 20px">
									PROVIDER</p>
								<ul class="features">
									<li><strong>Total:</strong> <span
										id="totalServiceProviders">-</span></li>
									<li><strong>Active:</strong> <span
										id="activeServiceProviders">-</span></li>
									<li><strong>Inactive:</strong> <span
										id="inactiveServiceProviders">-</span></li>
								</ul>
							</div>
						</div>
					</div>
					<div class="col-12 col-lg-3 col-sm-6">
						<div class="plan">
							<div class="inner">
								<span class="pricing"> <i class="fa-solid fa-industry"
									style="font-size: 30px; width: 40px;"></i>
								</span>
								<p class="title"
									style="font-size: 20px; height: 50px; margin-top: 20px">MANUFACTURER</p>
								<ul class="features">
									<li><strong>Total:</strong> <span id="totalManufacturers">-</span></li>
									<li><strong>Active:</strong> <span
										id="activeManufacturers">-</span></li>
									<li><strong>Inactive:</strong> <span
										id="inactiveManufacturers">-</span></li>
								</ul>
							</div>
						</div>
					</div>
				</div>
			</div>


			<div style="" class="chart-div" style="width:100%">
				<div id="chartContainer" style="width:100%;"></div>

				<div class="btns-div">
					<div class="float">
						<button class="day-btn" onclick="showWeekly()">Weekly</button>
						<button class="day-btn" onclick="showQuarterly()">Monthly</button>
						<button class="day-btn" onclick="showMonthly()">Yearly</button>
					</div>
				</div>
			</div>

			<!-- Analytics Section -->
			<div class="row mt-4">
				<div class="col-md-6">
					<div class="card">
						<div class="card-body">
							<h5 class="card-title">Providers by Service</h5>
							<table class="table table-bordered">
								<thead>
									<tr>
										<th>Service</th>
										<th>Count</th>
									</tr>
								</thead>
								<tbody id="providerAnalyticsBody">
									<tr><td colspan="2" class="text-center">Loading...</td></tr>
								</tbody>
							</table>
						</div>
					</div>
				</div>
				<div class="col-md-6">
					<div class="card">
						<div class="card-body">
							<h5 class="card-title">Brands and Sellers <span id="totalListedBrands" class="badge badge-primary">0 brands</span></h5>
							<table class="table table-bordered">
								<thead>
									<tr>
										<th>Brand</th>
										<th>Brand Listings</th>
										<th>Active Sellers</th>
									</tr>
								</thead>
								<tbody id="sellerAnalyticsBody">
									<tr><td colspan="3" class="text-center">Loading...</td></tr>
								</tbody>
							</table>
						</div>
					</div>
				</div>
			</div>

		</div>


	</main>
	<script src="js/Admin/chartScript.js"></script>
	<script src="js/Admin/index.js"></script>
	<script src="js/adminscript.js"></script>

</body>
</html>
