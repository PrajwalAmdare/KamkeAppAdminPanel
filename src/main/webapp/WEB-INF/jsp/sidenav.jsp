<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="ISO-8859-1" />
<title>Sidenav</title>
<link rel="stylesheet" href="css/admin.css" />
<script src="https://kit.fontawesome.com/ae73087723.js"
	crossorigin="anonymous"></script>
<link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css"
	rel="stylesheet" />
<script
	src="https://cdnjs.cloudflare.com/ajax/libs/apexcharts/3.46.0/apexcharts.min.js"></script>
<link rel="stylesheet"
	href="https://maxcdn.bootstrapcdn.com/bootstrap/4.5.2/css/bootstrap.min.css" />
<script
	src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.8/dist/umd/popper.min.js"
	integrity="sha384-I7E8VVD/ismYTF4hNIPjVp/Zjvgyol6VFvRkX/vR+Vc4jQkC+hVqc2pM8ODewa9r"
	crossorigin="anonymous"></script>
<script
	src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.min.js"
	integrity="sha384-0pUGZvbkm6XF6gxjEnlmuGrJXVbNuzT9qBBavbLwCsOGabYfZo0T0to5eqruptLy"
	crossorigin="anonymous"></script>
</head>
<style>
@import
	url("https://fonts.googleapis.com/css2?family=Poppins:wght@400;600&display=swap")
	;

@import
	url("https://fonts.googleapis.com/css2?family=Alegreya:ital,wght@0,400..900;1,400..900&display=swap")
	;
</style>
<body>
	<aside id="sidebar" class="sidebar">
		<ul class="sidebar-nav" id="sidebar-nav">
			<li class="nav-item"><a href="index" class="nav-link"
				style="display: block"> <i class="bi bi-house-door"
					class="text-secondary"></i> <span
					style="font-family: 'Poppins', sans-serif">Dash-board</span>
			</a></li>

			<li class="nav-item"><a class="nav-link collapsed"
				data-bs-target="#components-nav" data-bs-toggle="collapse">
					<div class="d-flex">
						<i class="fa-solid fa-screwdriver-wrench"></i></i> <span
							style="font-family: 'Poppins', sans-serif">Apps Settings</span>
					</div> <i class="bi bi-chevron-down"></i>
			</a>

				<ul id="components-nav" class="nav-content collapse"
					data-bs-parent="#sidebar-nav">

					<li><a href="bannerImage"> <i class="bi bi-circle"></i> <span
							style="font-family: 'Poppins', sans-serif">Banner Setting</span>
					</a></li>

					<li><a href="serviceProviderSettings"> <i
							class="bi bi-circle"></i> <span
							style="font-family: 'Poppins', sans-serif">Service Setting</span>
					</a></li>
					<li><a href="otherMasterSetting"> <i class="bi bi-circle"></i>
							<span style="font-family: 'Poppins', sans-serif">Other
								Master Settings</span>

					</a></li>
					<li><a href="quoteRequestForm"> <i class="bi bi-circle"></i>
							<span style="font-family: 'Poppins', sans-serif">Quote
								Request Form </span>

					</a></li>

				</ul></li>

			<li class="nav-item"><a class="nav-link collapsed"
				data-bs-target="#customer-nav" data-bs-toggle="collapse">
					<div class="d-flex">
						<i class="fa-solid fa-users"></i> <span
							style="font-family: 'Poppins', sans-serif">Customer</span>
					</div> <i class="bi bi-chevron-down"></i>
			</a>

				<ul id="customer-nav" class="nav-content collapse"
					data-bs-parent="#customer-nav">
					<li><a href="listOfCustomer"> <i class="bi bi-circle"></i>
							<span style="font-family: 'Poppins', sans-serif">List Of
								Customer</span>
					</a></li>

				</ul></li>

			<li class="nav-item"><a class="nav-link collapsed"
				data-bs-target="#service-nav" data-bs-toggle="collapse">
					<div class="d-flex">
						<i class="fa-brands fa-servicestack"></i> <span
							style="font-family: 'Poppins', sans-serif">Provider</span>
					</div> <i class="bi bi-chevron-down"></i>
			</a>

				<ul id="service-nav" class="nav-content collapse"
					data-bs-parent="#service-nav">




					<li><a href="verifiedServiceProvider"> <i
							class="bi bi-circle"></i> <span
							style="font-family: 'Poppins', sans-serif">Registered
								Service Provider</span>
					</a></li>

					<li><a href="unverifiedServiceProvider"> <i
							class="bi bi-circle"></i> <span
							style="font-family: 'Poppins', sans-serif">Paid
								Service Provider</span>
					</a></li>

				</ul></li>

			<li class="nav-item"><a class="nav-link collapsed"
				data-bs-target="#manufacturer-nav" data-bs-toggle="collapse">
					<div class="d-flex">

						<i class="fa-solid fa-industry"></i> <span
							style="font-family: 'Poppins', sans-serif">BO\MFG</span>
					</div> <i class="bi bi-chevron-down"></i>
			</a>

				<ul id="manufacturer-nav" class="nav-content collapse"
					data-bs-parent="#service-nav">


					<li><a href="verifiedBomfg"> <i class="bi bi-circle"></i>
							<span style="font-family: 'Poppins', sans-serif">Registered
								BO/MFG</span>
					</a></li>
					<li><a href="unverifiedBomfg"> <i class="bi bi-circle"></i>
							<span style="font-family: 'Poppins', sans-serif">Paid
								BO/MFG</span>
					</a></li>


					<!--<li><a href="#"> <i class="bi bi-circle"></i> <span
							style="font-family: 'Poppins', sans-serif">List Of
								Brand\Product</span>
					</a></li> -->
					<!-- <li><a href="unverifiedBomfg"> <i
							class="bi bi-circle"></i> <span
							style="font-family: 'Poppins', sans-serif">Unverfied BO/MFG</span>
					</a></li> -->

					<!-- <li><a href="verifiedBomfg"> <i
							class="bi bi-circle"></i> <span
							style="font-family: 'Poppins', sans-serif">Verified BO/MFG</span>
					</a></li> -->


				</ul></li>

			<li class="nav-item"><a class="nav-link collapsed"
				data-bs-target="#sellerr-nav" data-bs-toggle="collapse">
					<div class="d-flex">

						<i class="fa-solid fa-user-tie"></i> <span
							style="font-family: 'Poppins', sans-serif">Seller</span>
					</div> <i class="bi bi-chevron-down"></i>
			</a>

				<ul id="sellerr-nav" class="nav-content collapse"
					data-bs-parent="#service-nav">
					<li><a href="verifiedSellers"> <i class="bi bi-circle"></i>
							<span style="font-family: 'Poppins', sans-serif">Registered
								Seller</span>
					</a></li>


					<li><a href="unverifiedSellers"> <i class="bi bi-circle"></i>
							<span style="font-family: 'Poppins', sans-serif">Paid
								Seller</span>
					</a></li>


					<!-- <li><a href="#"> <i class="bi bi-circle"></i> <span
							style="font-family: 'Poppins', sans-serif">List Of Brand/Product</span>
					</a></li> -->
					<!-- <li><a href="unverifiedSellers"> <i
								class="bi bi-circle"></i> <span
								style="font-family: 'Poppins', sans-serif">Unverfied Sellers</span>
						</a></li>
						
						<li><a href="verifiedSellers"> <i
								class="bi bi-circle"></i> <span
								style="font-family: 'Poppins', sans-serif">Verfied Sellers
								</span>
						</a></li> -->

				</ul></li>

			<li class="nav-item"><a class="nav-link collapsed"
				data-bs-target="#subscription-plan" data-bs-toggle="collapse">
					<div class="d-flex">
						<i class="bi bi-menu-button-wide text-primary"></i> <span
							style="font-family: 'Poppins', sans-serif">Membership</span>
					</div> <i class="bi bi-chevron-down"></i>
			</a>

				<ul id="subscription-plan" class="nav-content collapse"
					data-bs-parent="#sidebar-nav">
					<li><a href="membership"> <i class="bi bi-circle"></i> <span
							style="font-family: 'Poppins', sans-serif">Manage
								Membership</span>
					</a></li>


				</ul></li>

			<!-- Promotional Partner Nav -->
			<li class="nav-item"><a class="nav-link collapsed"
				data-bs-target="#partner-nav" data-bs-toggle="collapse" href="#">
					<div class="d-flex">
						<i class="fa-solid fa-handshake-angle" style="color: #078ab8;"></i> <span
							style="font-family: 'Poppins', sans-serif">Promotional Partner</span>
					</div> <i class="bi bi-chevron-down"></i>
			</a>

				<ul id="partner-nav" class="nav-content collapse"
					data-bs-parent="#sidebar-nav">
					<li><a href="partnerOverview"> <i class="bi bi-circle"></i> <span
							style="font-family: 'Poppins', sans-serif">Members</span>
					</a></li>
					<li><a href="partnerCodeReport"> <i class="bi bi-circle"></i> <span
							style="font-family: 'Poppins', sans-serif">Code-Based Report</span>
					</a></li>
					<li><a href="partnerServices"> <i class="bi bi-circle"></i> <span
							style="font-family: 'Poppins', sans-serif">Services</span>
					</a></li>
					<li><a href="partnerNotifications"> <i class="bi bi-circle"></i> <span
							style="font-family: 'Poppins', sans-serif">Push Notifications</span>
					</a></li>
					<li><a href="partnerRevenue"> <i class="bi bi-circle"></i> <span
							style="font-family: 'Poppins', sans-serif">Revenue Report</span>
					</a></li>
					<li><a href="partnerWithdrawals"> <i class="bi bi-circle"></i> <span
							style="font-family: 'Poppins', sans-serif">Withdrawals</span>
					</a></li>
					<li><a href="partnerSettings"> <i class="bi bi-circle"></i> <span
							style="font-family: 'Poppins', sans-serif">Settings</span>
					</a></li>
				</ul></li>

			<!-- Analytics Nav -->
			<li class="nav-item"><a class="nav-link collapsed"
				href="analytics">
					<div class="d-flex">
						<i class="bi bi-bar-chart text-success"></i> <span
							style="font-family: 'Poppins', sans-serif">Analytics & Reports</span>
					</div>
			</a></li>

			<li class="nav-item"><a class="nav-link collapsed"
				href="pushNotification">
					<div class="d-flex">
						<i class="fa-solid fa-bell text-primary"></i> <span
							style="font-family: 'Poppins', sans-serif">Push Notifications</span>
					</div>
			</a></li>

			<li class="nav-item"><a href="#" onclick="confirmLogout(event)"
				class="nav-link collapsed d-flex justify-content-start"> <i
					class="fa-solid fa-arrow-right-from-bracket"
					style="color: #002d62;"></i> <span
					style="font-family: 'Poppins', sans-serif">Logout</span>
			</a></li>
			<li class="nav-item">
				<p>Developed by Infosai Software</p>
			</li>
		</ul>
	</aside>
	<script src="js/adminCsrf.js"></script>
	<script>
		function confirmLogout(event) {
			event.preventDefault(); // Stop immediate navigation

			if (confirm("Are you sure you want to logout?")) {
				const appBase = window.location.pathname.startsWith('/KAMKEAPP') ? '/KAMKEAPP' : '';
				window.location.href = (appBase ? appBase : '') + '/logout'; // Redirect to logout endpoint
			}
		}

		// Auto-highlight active nav link & open parent submenu
		document.addEventListener("DOMContentLoaded", function () {
			try {
				const currentPath = window.location.pathname;
				const pageName = currentPath.substring(currentPath.lastIndexOf("/") + 1);
				if (!pageName) return;

				const links = document.querySelectorAll("#sidebar-nav a");
				links.forEach(link => {
					const href = link.getAttribute("href");
					if (href && href === pageName) {
						link.classList.add("active");
						const parentUl = link.closest("ul.nav-content");
						if (parentUl) {
							parentUl.classList.add("show");
							const toggleBtn = document.querySelector('[data-bs-target="#' + parentUl.id + '"]');
							if (toggleBtn) {
								toggleBtn.classList.remove("collapsed");
								toggleBtn.setAttribute("aria-expanded", "true");
							}
						}
					}
				});
			} catch (e) {
				console.error("Sidebar active highlight error:", e);
			}
		});
	</script>
</body>
</html>
