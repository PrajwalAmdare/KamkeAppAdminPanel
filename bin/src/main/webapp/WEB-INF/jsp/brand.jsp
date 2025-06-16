<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="ISO-8859-1" />
<title>Add Brand</title>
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

<script
	src="https://ajax.googleapis.com/ajax/libs/jquery/3.5.1/jquery.min.js"></script>
</head>

<style>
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
	background-color: #086682;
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
	background-color: #065269;
}

.plan-header {
	margin-bottom: 20px;
}
</style>

<body>
	<jsp:include page="sidenav.jsp"></jsp:include>
	<jsp:include page="header.jsp"></jsp:include>
	<main id="main" class="main">
		

		<h2 class="plan-header">Choose Your Plan</h2>

		<div class="row plan-header">
			<div class="col col-lg-3">
				<select class="form-control selectField" id="fuelType"
					name="fuelType" required="required">
					<option>Select</option>
					<option>Seller</option>
					<option>Brand Owner</option>
					<option>Consultant Institution</option>
					<option>Consultant Individual</option>
					<option>Service Provider Institution</option>
					<option>Service Provider Individual</option>
				</select>
			</div>
		</div>

		<div class="row">

			<div class="col col-lg-4">
				<div class="plan">
					<div class="inner">
						<span class="pricing"> <span> $49 <small>/ m</small>
						</span>
						</span>
						<p class="title">Professional</p>
						<p class="info">This plan is for those who have a team already
							and running a large business.</p>
						<ul class="features">
							<li><span class="icon"> <svg height="24" width="24"
										viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M0 0h24v24H0z" fill="none"></path>
							<path fill="currentColor"
											d="M10 15.172l9.192-9.193 1.415 1.414L10 18l-6.364-6.364 1.414-1.414z"></path>
						</svg>
							</span> <span><strong>20</strong> team members</span></li>
							<li><span class="icon"> <svg height="24" width="24"
										viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M0 0h24v24H0z" fill="none"></path>
							<path fill="currentColor"
											d="M10 15.172l9.192-9.193 1.415 1.414L10 18l-6.364-6.364 1.414-1.414z"></path>
						</svg>
							</span> <span>Plan <strong>team meetings</strong></span></li>
							<li><span class="icon"> <svg height="24" width="24"
										viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M0 0h24v24H0z" fill="none"></path>
							<path fill="currentColor"
											d="M10 15.172l9.192-9.193 1.415 1.414L10 18l-6.364-6.364 1.414-1.414z"></path>
						</svg>
							</span> <span>File sharing</span></li>
						</ul>
						<div class="action">
							<a class="button" href="#"> Choose plan </a>
						</div>
					</div>
				</div>
			</div>

			<div class="col col-lg-4">
				<div class="plan">
					<div class="inner">
						<span class="pricing"> <span> $49 <small>/ m</small>
						</span>
						</span>
						<p class="title">Professional</p>
						<p class="info">This plan is for those who have a team already
							and running a large business.</p>
						<ul class="features">
							<li><span class="icon"> <svg height="24" width="24"
										viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M0 0h24v24H0z" fill="none"></path>
							<path fill="currentColor"
											d="M10 15.172l9.192-9.193 1.415 1.414L10 18l-6.364-6.364 1.414-1.414z"></path>
						</svg>
							</span> <span><strong>20</strong> team members</span></li>
							<li><span class="icon"> <svg height="24" width="24"
										viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M0 0h24v24H0z" fill="none"></path>
							<path fill="currentColor"
											d="M10 15.172l9.192-9.193 1.415 1.414L10 18l-6.364-6.364 1.414-1.414z"></path>
						</svg>
							</span> <span>Plan <strong>team meetings</strong></span></li>
							<li><span class="icon"> <svg height="24" width="24"
										viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M0 0h24v24H0z" fill="none"></path>
							<path fill="currentColor"
											d="M10 15.172l9.192-9.193 1.415 1.414L10 18l-6.364-6.364 1.414-1.414z"></path>
						</svg>
							</span> <span>File sharing</span></li>
						</ul>
						<div class="action">
							<a class="button" href="#"> Choose plan </a>
						</div>
					</div>
				</div>
			</div>

			<div class="col col-lg-4">
				<div class="plan">
					<div class="inner">
						<span class="pricing"> <span> $49 <small>/ m</small>
						</span>
						</span>
						<p class="title">Professional</p>
						<p class="info">This plan is for those who have a team already
							and running a large business.</p>
						<ul class="features">
							<li><span class="icon"> <svg height="24" width="24"
										viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M0 0h24v24H0z" fill="none"></path>
							<path fill="currentColor"
											d="M10 15.172l9.192-9.193 1.415 1.414L10 18l-6.364-6.364 1.414-1.414z"></path>
						</svg>
							</span> <span><strong>20</strong> team members</span></li>
							<li><span class="icon"> <svg height="24" width="24"
										viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M0 0h24v24H0z" fill="none"></path>
							<path fill="currentColor"
											d="M10 15.172l9.192-9.193 1.415 1.414L10 18l-6.364-6.364 1.414-1.414z"></path>
						</svg>
							</span> <span>Plan <strong>team meetings</strong></span></li>
							<li><span class="icon"> <svg height="24" width="24"
										viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M0 0h24v24H0z" fill="none"></path>
							<path fill="currentColor"
											d="M10 15.172l9.192-9.193 1.415 1.414L10 18l-6.364-6.364 1.414-1.414z"></path>
						</svg>
							</span> <span>File sharing</span></li>
						</ul>
						<div class="action">
							<a class="button" href="#"> Choose plan </a>
						</div>
					</div>
				</div>
			</div>

			<div class="col col-lg-4">
				<div class="plan">
					<div class="inner">
						<span class="pricing"> <span> $49 <small>/ m</small>
						</span>
						</span>
						<p class="title">Professional</p>
						<p class="info">This plan is for those who have a team already
							and running a large business.</p>
						<ul class="features">
							<li><span class="icon"> <svg height="24" width="24"
										viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M0 0h24v24H0z" fill="none"></path>
							<path fill="currentColor"
											d="M10 15.172l9.192-9.193 1.415 1.414L10 18l-6.364-6.364 1.414-1.414z"></path>
						</svg>
							</span> <span><strong>20</strong> team members</span></li>
							<li><span class="icon"> <svg height="24" width="24"
										viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M0 0h24v24H0z" fill="none"></path>
							<path fill="currentColor"
											d="M10 15.172l9.192-9.193 1.415 1.414L10 18l-6.364-6.364 1.414-1.414z"></path>
						</svg>
							</span> <span>Plan <strong>team meetings</strong></span></li>
							<li><span class="icon"> <svg height="24" width="24"
										viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M0 0h24v24H0z" fill="none"></path>
							<path fill="currentColor"
											d="M10 15.172l9.192-9.193 1.415 1.414L10 18l-6.364-6.364 1.414-1.414z"></path>
						</svg>
							</span> <span>File sharing</span></li>
						</ul>
						<div class="action">
							<a class="button" href="#"> Choose plan </a>
						</div>
					</div>
				</div>
			</div>

		</div>
	</main>
	<script src="js/adminscript.js"></script>
	<script src="js/master.js"></script>
</body>
</html>
