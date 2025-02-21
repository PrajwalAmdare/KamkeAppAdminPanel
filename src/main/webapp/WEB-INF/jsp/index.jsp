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
			return [
		        { x: new Date(2024, 0, 7), y: 100000, label: "Sunday" },    // Jan 7
		        { x: new Date(2024, 0, 8), y: 120000, label: "Monday" },    // Jan 8
		        { x: new Date(2024, 0, 9), y: 150000, label: "Tuesday" },   // Jan 9
		        { x: new Date(2024, 0, 10), y: 180000, label: "Wednesday" },// Jan 10
		        { x: new Date(2024, 0, 11), y: 130000, label: "Thursday" }, // Jan 11
		        { x: new Date(2024, 0, 12), y: 170000, label: "Friday" },   // Jan 12
		        { x: new Date(2024, 0, 13), y: 160000, label: "Saturday" }  // Jan 13
		    ];
		}

		// Function to return Quarterly Data
		function getQuarterlyData() {
			return [
		        { x: new Date(2024, 0, 1), y: 500000 },  // Jan 1
		        { x: new Date(2024, 0, 2), y: 700000 },  // Jan 2
		        { x: new Date(2024, 0, 3), y: 400000 },  // Jan 3
		        { x: new Date(2024, 0, 4), y: 1100000 }, // Jan 4
		        { x: new Date(2024, 0, 5), y: 1300000 }, // Jan 5
		        { x: new Date(2024, 0, 6), y: 1500000 }, // Jan 6
		        { x: new Date(2024, 0, 7), y: 1700000 }, // Jan 7
		        { x: new Date(2024, 0, 8), y: 1900000 }, // Jan 8
		        { x: new Date(2024, 0, 9), y: 200000 }, // Jan 9
		        { x: new Date(2024, 0, 10), y: 2200000 }, // Jan 10
		        { x: new Date(2024, 0, 11), y: 400000 }, // Jan 11
		        { x: new Date(2024, 0, 12), y: 2600000 }, // Jan 12
		        { x: new Date(2024, 0, 13), y: 2800000 }, // Jan 13
		        { x: new Date(2024, 0, 14), y: 300000 }, // Jan 14
		        { x: new Date(2024, 0, 15), y: 3200000 }, // Jan 15
		        { x: new Date(2024, 0, 16), y: 3400000 }, // Jan 16
		        { x: new Date(2024, 0, 17), y: 600000 }, // Jan 17
		        { x: new Date(2024, 0, 18), y: 3800000 }, // Jan 18
		        { x: new Date(2024, 0, 19), y: 000000 }, // Jan 19
		        { x: new Date(2024, 0, 20), y: 4200000 }, // Jan 20
		        { x: new Date(2024, 0, 21), y: 4400000 }, // Jan 21
		        { x: new Date(2024, 0, 22), y: 600000 }, // Jan 22
		        { x: new Date(2024, 0, 23), y: 4800000 }, // Jan 23
		        { x: new Date(2024, 0, 24), y: 5000000 }, // Jan 24
		        { x: new Date(2024, 0, 25), y: 5200000 }, // Jan 25
		        { x: new Date(2024, 0, 26), y: 5400000 }, // Jan 26
		        { x: new Date(2024, 0, 27), y: 5600000 }, // Jan 27
		        { x: new Date(2024, 0, 28), y: 800000 }, // Jan 28
		        { x: new Date(2024, 0, 29), y: 6000000 }, // Jan 29
		        { x: new Date(2024, 0, 30), y: 6200000 }, // Jan 30
		        { x: new Date(2024, 0, 31), y: 6400000 }  // Jan 31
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

</body>
</html>

