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

.plan-header {
	margin-bottom: 20px;
}
</style>

<body>
	<jsp:include page="sidenav.jsp"></jsp:include>
	<jsp:include page="header.jsp"></jsp:include>
	<main id="main" class="main">
		<!-- <div class="container1">
				<h1
					style="padding-top: 50px; margin-bottom: 30px; text-align: center; font-weight: 600; font-size: 30px">BRAND
					MASTER</h1>
				<div>
				<form id="formid">
					<div class="mastercont2" style="margin-left: 20px; margin-right: 20px">
						<div style="display: flex; flex-direction: column;">
							<label style="font-size: 13px; margin-bottom: 7px">Enter
								Brand</label> <input id="brand" name="brand" type="text" required="required"
								style="padding: 10px; border-radius: 5px; border: 1px solid #bfb8b8">
						</div>
						<div style="display: flex; flex-direction: column;">
							<label style="font-size: 13px; margin-bottom: 7px">Enter
								Model</label> <input id="model" name="model" type="text" required="required"
								style="padding: 10px; border-radius: 5px; border: 1px solid #bfb8b8">
						</div>
						<div style="display: flex; flex-direction: column;">
							<label style="font-size: 13px; margin-bottom: 7px">Enter
								Variant</label> <input id="veriant" name="veriant" type="text" required="required"
								style="padding: 10px; border-radius: 5px; border: 1px solid #bfb8b8">
						</div>
					</div>
					<div
						style="margin-top: 50px; display: flex; justify-content: center;">
						<button id="saveBtn"
							style="border-radius: 5px; width: 100px; color: #fff; border: none; padding: 10px; background-color: #4c8aed">Save</button>
					</div>
					</form>
				</div>
				<div class='TableContainer'>
					<div class="tablestyle">
						<table class='MainTable'>
							<thead class='tableheading'>
								<tr>
									<th>Sr No</th>
									<th>Brand</th>
									<th>Model</th>
									<th>Variant</th>
									<th>Action</th>
								</tr>
							</thead>
							<tbody class='tablebody' id="tablebodydata">
				
							</tbody>
						</table>
					</div>
				</div>
				
			</div> -->
		<!-- <div class="pagetitle">
        <h1>Brand Master</h1>
        <nav>
          <ol class="breadcrumb">
            <li class="breadcrumb-item">
              <a href="brand">
                <i class="fa-brands fa-bandcamp"></i>
              </a>
            </li>
            <li class="breadcrumb-item action">Brand Master</li>
          </ol>
        </nav>
      </div>
      <form id="formid">
        <div class="row">
          <div class="col-lg-3">
            <div class="d-flex flex-column formFields">
              <label for="">Enter Brand</label>
              <input type="text" name="brand" id="brand" required="required" placeholder="Enter Brand Name" />
            </div>
          </div>
          <div class="col-lg-3">
            <div class="d-flex flex-column formFields">
              <label>Fuel Type</label>
              <select
                class="form-control selectField"
                id="fuelType"
                name="fuelType"
                required="required"
              >
                <option>Select Fuel Type</option>
                <option value="Petrol">Petrol</option>
                <option value="Electric(EV)">Electric (EV)</option>
              </select>
            </div>
          </div>

          <div class="col-lg-3">
            <div class="d-flex flex-column formFields">
              <label>Brand</label>
              <select
                class="form-control selectField"
                
                required="required"
              >
                <option>Select Brand</option>
                <option>Hero</option>
                <option>Honda</option>
              </select>
            </div>
          </div>

          <div class="col-lg-3">
            <div class="d-flex flex-column formFields">
              <label for="">Enter Brand</label>
              <input
                type="text"
                id="brand"
                name="brand"
                required="required"
                placeholder="Enter Brand"
              />
            </div>
          </div>
          <div class="col-lg-3">
              <button id="saveBtn" class="btnStyle bg-primary mt-4">Save</button>
            </div>
        </div>

        <div class="row mt-5">
          <div class="col-lg-3">
            <div class="d-flex flex-column formFields">
              <label for="">Enter Brand</label>
              <input
                type="text"
                name="search" id="search" oninput="filterTable();"
                required="required"
                placeholder="Search..."
              />
            </div>
          </div>
        </div>
        <div class="dashboard">
          <div class="row">
            <div class="col-lg-12">
              <div class="card recent-sales overflow-auto">
                <div
                  class="card-body p-0"
                  style="height: 300px; width: 100%; overflow: auto"
                >
                  <table class="table table-borderless datatable">
                    <thead
                      class="table-light"
                      style="position: sticky; top: 0; left: 0"
                    >
                      <tr style="font-family: 'Poppins', sans-serif">
                        <th scope="col">Sr No</th>
                        <th scope="col">Fuel Type</th>
                        <th scope="col">Brand</th>
                        <th scope="col">Action</th>
                      </tr>
                    </thead>
                    <tbody id="tablebodydata" style="font-family: 'Poppins', sans-serif;">

								</tbody>
                    <tbody id="tablebodydata" style="font-family: 'Poppins', sans-serif"></tbody>
                  </table>
                </div>
              </div>
            </div>
          </div>
        </div>
      </form> 



		<!-- From Uiverse.io by Yaya12085 -->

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
