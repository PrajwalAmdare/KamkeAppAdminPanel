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
  box-shadow: 0 30px 30px -25px rgba(0, 38, 255, 0.205);
  padding: 10px;
  background-color: #fff;
  color: #697e91;
  max-width: 300px;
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

.plan .title + * {
  margin-top: 0.75rem;
}

.plan .info + * {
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

.plan .features li + * {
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

.plan .features + * {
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

					<div class="col col-lg-3">
						<div class="plan">
							<div class="inner">
								<span class="pricing"> <span> <i class="fa-regular fa-user" style="font-size:30px; width:40px;"></i>
								</span>
								</span>
								<p class="title" style="font-size:25px;  height:70px;">Sellers</p>
								
								<ul class="features">
									<li><span class="icon"> <svg height="24" width="24"
												viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M0 0h24v24H0z" fill="none"></path>
							<path fill="currentColor"
													d="M10 15.172l9.192-9.193 1.415 1.414L10 18l-6.364-6.364 1.414-1.414z"></path>
						</svg>
									</span> <span><strong>Total:</strong> 30</span></li>
									<li><span class="icon"> <svg height="24" width="24"
												viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M0 0h24v24H0z" fill="none"></path>
							<path fill="currentColor"
													d="M10 15.172l9.192-9.193 1.415 1.414L10 18l-6.364-6.364 1.414-1.414z"></path>
						</svg>
									</span>  <span><strong>Active :</strong> 30</span></li>
									<li><span class="icon"> <svg height="24" width="24"
												viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M0 0h24v24H0z" fill="none"></path>
							<path fill="currentColor"
													d="M10 15.172l9.192-9.193 1.415 1.414L10 18l-6.364-6.364 1.414-1.414z"></path>
						</svg>
									</span>  <span><strong>Inactive:</strong> 30</span></li>
								</ul>
								<!-- <div class="action">
									<a class="button" href="#"> Choose plan </a>
								</div> -->
							</div>
						</div>
					</div>

					<div class="col col-lg-3">
						<div class="plan">
							<div class="inner">
								<span class="pricing"> <span> <i class="fa-solid fa-user-tie" style="font-size:30px; width:40px;"></i>
								</span>
								</span>
								<p class="title" style="font-size:25px;height:70px;">Service Provider</p>
								
								<ul class="features">
									<li><span class="icon"> <svg height="24" width="24"
												viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M0 0h24v24H0z" fill="none"></path>
							<path fill="currentColor"
													d="M10 15.172l9.192-9.193 1.415 1.414L10 18l-6.364-6.364 1.414-1.414z"></path>
						</svg>
									</span> <span><strong>Total:</strong> 30</span></li>
									<li><span class="icon"> <svg height="24" width="24"
												viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M0 0h24v24H0z" fill="none"></path>
							<path fill="currentColor"
													d="M10 15.172l9.192-9.193 1.415 1.414L10 18l-6.364-6.364 1.414-1.414z"></path>
						</svg>
									</span>  <span><strong>Active :</strong> 30</span></li>
									<li><span class="icon"> <svg height="24" width="24"
												viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M0 0h24v24H0z" fill="none"></path>
							<path fill="currentColor"
													d="M10 15.172l9.192-9.193 1.415 1.414L10 18l-6.364-6.364 1.414-1.414z"></path>
						</svg>
									</span>  <span><strong>Inactive:</strong> 30</span></li>
								</ul>
								<!-- <div class="action">
									<a class="button" href="#"> Choose plan </a>
								</div> -->
							</div>
						</div>
					</div>
					<div class="col col-lg-3">
						<div class="plan">
							<div class="inner">
								<span class="pricing"> <span> <i class="fa-solid fa-industry" style="font-size:30px; width:40px;"></i>
								</span>
								</span>
								<p class="title" style="font-size:25px;  height:50px; margin-top:20px;">Manufacturer</p>
								
								<ul class="features">
									<li><span class="icon"> <svg height="24" width="24"
												viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M0 0h24v24H0z" fill="none"></path>
							<path fill="currentColor"
													d="M10 15.172l9.192-9.193 1.415 1.414L10 18l-6.364-6.364 1.414-1.414z"></path>
						</svg>
									</span> <span><strong>Total:</strong> 30</span></li>
									<li><span class="icon"> <svg height="24" width="24"
												viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M0 0h24v24H0z" fill="none"></path>
							<path fill="currentColor"
													d="M10 15.172l9.192-9.193 1.415 1.414L10 18l-6.364-6.364 1.414-1.414z"></path>
						</svg>
									</span>  <span><strong>Active :</strong> 30</span></li>
									<li><span class="icon"> <svg height="24" width="24"
												viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M0 0h24v24H0z" fill="none"></path>
							<path fill="currentColor"
													d="M10 15.172l9.192-9.193 1.415 1.414L10 18l-6.364-6.364 1.414-1.414z"></path>
						</svg>
									</span>  <span><strong>Inactive:</strong> 30</span></li>
								</ul>
								<!-- <div class="action">
									<a class="button" href="#"> Choose plan </a>
								</div> -->
							</div>
						</div>
					</div>
					<div class="col col-lg-3">
						<div class="plan">
							<div class="inner">
								<span class="pricing"> <span> <i class="fa-solid fa-users" style="font-size:30px; width:40px;"></i>
								</span>
								</span>
								<p class="title" style="font-size:25px; height:50px; margin-top:20px;">Customer</p>
								
								<ul class="features">
									<li><span class="icon"> <svg height="24" width="24"
												viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M0 0h24v24H0z" fill="none"></path>
							<path fill="currentColor"
													d="M10 15.172l9.192-9.193 1.415 1.414L10 18l-6.364-6.364 1.414-1.414z"></path>
						</svg>
									</span> <span><strong>Total:</strong> 30</span></li>
									<li><span class="icon"> <svg height="24" width="24"
												viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M0 0h24v24H0z" fill="none"></path>
							<path fill="currentColor"
													d="M10 15.172l9.192-9.193 1.415 1.414L10 18l-6.364-6.364 1.414-1.414z"></path>
						</svg>
									</span>  <span><strong>Active :</strong> 30</span></li>
									<li><span class="icon"> <svg height="24" width="24"
												viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M0 0h24v24H0z" fill="none"></path>
							<path fill="currentColor"
													d="M10 15.172l9.192-9.193 1.415 1.414L10 18l-6.364-6.364 1.414-1.414z"></path>
						</svg>
									</span>  <span><strong>Inactive:</strong> 30</span></li>
								</ul>
								<!-- <div class="action">
									<a class="button" href="#"> Choose plan </a>
								</div> -->
							</div>
						</div>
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


	</main>
	<script src="js/chartScript.js"></script>

	<script src="js/adminscript.js"></script>

	<script>
		window.onload = function() {
			var chart = new CanvasJS.Chart("chartContainer", {
				animationEnabled : true,
				theme : "light2",
				title : {
					text : ""
				},
				axisX : {
					valueFormatString : "MMMM"
				},
				axisY : {
					prefix : "Rs",
					title : ""
				},
				data : [ {
					type : "splineArea",
					color : "#01BF23",
					markerSize : 5,
					xValueFormatString : "MMMM",
					yValueFormatString : "$#,##0.##",
					dataPoints : getMonthlyData()
				} ]
			});

			chart.render();

			// Function to return Monthly Data
			function getMonthlyData() {
				return [ {
					x : new Date(2024, 0),
					y : 3289000
				}, {
					x : new Date(2024, 1),
					y : 3830000
				}, {
					x : new Date(2024, 2),
					y : 2009000
				}, {
					x : new Date(2024, 3),
					y : 2840000
				}, {
					x : new Date(2024, 4),
					y : 2396000
				}, {
					x : new Date(2024, 5),
					y : 1613000
				}, {
					x : new Date(2024, 6),
					y : 2821000
				}, {
					x : new Date(2024, 7),
					y : 2000000
				}, {
					x : new Date(2024, 8),
					y : 1397000
				}, {
					x : new Date(2024, 9),
					y : 2506000
				}, {
					x : new Date(2024, 10),
					y : 2798000
				}, {
					x : new Date(2024, 11),
					y : 3386000
				} ];
			}

			// Function to return Weekly Data
			function getWeeklyData() {
				return [ {
					x : new Date(2024, 0, 7),
					y : 100000,
					label : "Sunday"
				}, // Jan 7
				{
					x : new Date(2024, 0, 8),
					y : 120000,
					label : "Monday"
				}, // Jan 8
				{
					x : new Date(2024, 0, 9),
					y : 150000,
					label : "Tuesday"
				}, // Jan 9
				{
					x : new Date(2024, 0, 10),
					y : 180000,
					label : "Wednesday"
				},// Jan 10
				{
					x : new Date(2024, 0, 11),
					y : 130000,
					label : "Thursday"
				}, // Jan 11
				{
					x : new Date(2024, 0, 12),
					y : 170000,
					label : "Friday"
				}, // Jan 12
				{
					x : new Date(2024, 0, 13),
					y : 160000,
					label : "Saturday"
				} // Jan 13
				];
			}

			// Function to return Quarterly Data
			function getQuarterlyData() {
				return [ {
					x : new Date(2024, 0, 1),
					y : 500000
				}, // Jan 1
				{
					x : new Date(2024, 0, 2),
					y : 700000
				}, // Jan 2
				{
					x : new Date(2024, 0, 3),
					y : 400000
				}, // Jan 3
				{
					x : new Date(2024, 0, 4),
					y : 1100000
				}, // Jan 4
				{
					x : new Date(2024, 0, 5),
					y : 1300000
				}, // Jan 5
				{
					x : new Date(2024, 0, 6),
					y : 1500000
				}, // Jan 6
				{
					x : new Date(2024, 0, 7),
					y : 1700000
				}, // Jan 7
				{
					x : new Date(2024, 0, 8),
					y : 1900000
				}, // Jan 8
				{
					x : new Date(2024, 0, 9),
					y : 200000
				}, // Jan 9
				{
					x : new Date(2024, 0, 10),
					y : 2200000
				}, // Jan 10
				{
					x : new Date(2024, 0, 11),
					y : 400000
				}, // Jan 11
				{
					x : new Date(2024, 0, 12),
					y : 2600000
				}, // Jan 12
				{
					x : new Date(2024, 0, 13),
					y : 2800000
				}, // Jan 13
				{
					x : new Date(2024, 0, 14),
					y : 300000
				}, // Jan 14
				{
					x : new Date(2024, 0, 15),
					y : 3200000
				}, // Jan 15
				{
					x : new Date(2024, 0, 16),
					y : 3400000
				}, // Jan 16
				{
					x : new Date(2024, 0, 17),
					y : 600000
				}, // Jan 17
				{
					x : new Date(2024, 0, 18),
					y : 3800000
				}, // Jan 18
				{
					x : new Date(2024, 0, 19),
					y : 000000
				}, // Jan 19
				{
					x : new Date(2024, 0, 20),
					y : 4200000
				}, // Jan 20
				{
					x : new Date(2024, 0, 21),
					y : 4400000
				}, // Jan 21
				{
					x : new Date(2024, 0, 22),
					y : 600000
				}, // Jan 22
				{
					x : new Date(2024, 0, 23),
					y : 4800000
				}, // Jan 23
				{
					x : new Date(2024, 0, 24),
					y : 5000000
				}, // Jan 24
				{
					x : new Date(2024, 0, 25),
					y : 5200000
				}, // Jan 25
				{
					x : new Date(2024, 0, 26),
					y : 5400000
				}, // Jan 26
				{
					x : new Date(2024, 0, 27),
					y : 5600000
				}, // Jan 27
				{
					x : new Date(2024, 0, 28),
					y : 800000
				}, // Jan 28
				{
					x : new Date(2024, 0, 29),
					y : 6000000
				}, // Jan 29
				{
					x : new Date(2024, 0, 30),
					y : 6200000
				}, // Jan 30
				{
					x : new Date(2024, 0, 31),
					y : 6400000
				} // Jan 31
				];

			}

			// Function to show Weekly Data
			window.showWeekly = function() {
				chart.options.axisX.valueFormatString = "MMM DD";
				chart.options.data[0].dataPoints = getWeeklyData();
				chart.render();
			}

			// Function to show Monthly Data
			window.showMonthly = function() {
				chart.options.axisX.valueFormatString = "MMMM";
				chart.options.data[0].dataPoints = getMonthlyData();
				chart.render();
			}

			// Function to show Quarterly Data
			window.showQuarterly = function() {
				chart.options.axisX.valueFormatString = "DD";
				chart.options.data[0].dataPoints = getQuarterlyData();
				chart.render();
			}
		}
	</script>


</body>
</html>
