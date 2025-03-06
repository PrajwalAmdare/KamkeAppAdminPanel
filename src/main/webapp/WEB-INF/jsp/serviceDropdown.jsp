<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>

<!DOCTYPE html>
<html>
<head>
<title>Services Setting</title>
<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
<link rel="stylesheet" type="text/css" href="/css/admin.css">
<style type="text/css">
</style>
</head>

<body>
	<jsp:include page="sidenav.jsp"></jsp:include>
	<jsp:include page="header.jsp"></jsp:include>
	<main id="main" class="main">

		<div class="pagetitle">
			<h1>Services Setting</h1>
			<nav>
				<ol class="breadcrumb">
					<li class="breadcrumb-item"><a href="index"> <i
							class="fa-solid fa-user-gear" style="font-size: 20px;"></i>
					</a></li>
					<li class="breadcrumb-item action">Services Setting</li>
				</ol>
			</nav>

			<form id="membershipForm">
				<p>Type of profession</p>
				<div class="row plan-header">
					<div class="col-lg-3">
						<div class="d-flex flex-column formFields">
							<input type="text" id="" placeholder="Type of Profession"
								required />
						</div>
					</div>

					<div class="col col-lg-3">
						<select id="planFor" required class="form-control selectField">
							<option value="">Select</option>
							<option value="Seller">Seller</option>
							<option value="BO/Mfg">BO/Mfg</option>
							<option value="Service Provider - Individual">Service
								Provider - Individual</option>
							<option value="Service Provider - Institute/Agency">Service
								Provider - Institute/Agency</option>
							<option value="Consultant - Individual">Consultant -
								Individual</option>
							<option value="Consultant - Institute/Agency">Consultant
								- Institute/Agency</option>
						</select>
					</div>

					<div class="col-lg-2 col text-center">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px">Update</button>
					</div>

				</div>

				<p>Service provider type</p>

				<div class="row plan-header">
					<div class="col-lg-3">
						<div class="d-flex flex-column formFields">
							<input type="text" id="" placeholder="Service Provider Type"
								required />
						</div>
					</div>

					<div class="col col-lg-3">
						<select id="planFor" required class="form-control selectField">
							<option value="">Select</option>
							<option value="Seller">Seller</option>
							<option value="BO/Mfg">BO/Mfg</option>
							<option value="Service Provider - Individual">Service
								Provider - Individual</option>
							<option value="Service Provider - Institute/Agency">Service
								Provider - Institute/Agency</option>
							<option value="Consultant - Individual">Consultant -
								Individual</option>
							<option value="Consultant - Institute/Agency">Consultant
								- Institute/Agency</option>
						</select>
					</div>

					<div class="col-lg-2 col text-center">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px">Update</button>
					</div>

				</div>

				<p>Consultant for</p>
				<div class="row plan-header">
					<div class="col-lg-3">
						<div class="d-flex flex-column formFields">
							<input type="text" id="" placeholder="Consultant For" required />
						</div>
					</div>

					<div class="col col-lg-3">
						<select id="planFor" required class="form-control selectField">
							<option value="">Select</option>
							<option value="Seller">Seller</option>
							<option value="BO/Mfg">BO/Mfg</option>
							<option value="Service Provider - Individual">Service
								Provider - Individual</option>
							<option value="Service Provider - Institute/Agency">Service
								Provider - Institute/Agency</option>
							<option value="Consultant - Individual">Consultant -
								Individual</option>
							<option value="Consultant - Institute/Agency">Consultant
								- Institute/Agency</option>
						</select>
					</div>

					<div class="col-lg-2 col text-center">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px">Update</button>
					</div>

				</div>
				
				<p>Choose Your service profession</p>

				<div class="row plan-header">
					<div class="col-lg-3">
						<div class="d-flex flex-column formFields">
							<input type="text" id=""
								placeholder="Choose Your Service Profession" required />
						</div>
					</div>

					<div class="col col-lg-3">
						<select id="planFor" required class="form-control selectField">
							<option value="">Select</option>
							<option value="Seller">Seller</option>
							<option value="BO/Mfg">BO/Mfg</option>
							<option value="Service Provider - Individual">Service
								Provider - Individual</option>
							<option value="Service Provider - Institute/Agency">Service
								Provider - Institute/Agency</option>
							<option value="Consultant - Individual">Consultant -
								Individual</option>
							<option value="Consultant - Institute/Agency">Consultant
								- Institute/Agency</option>
						</select>
					</div>

					<div class="col-lg-2 col text-center">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px">Update</button>
					</div>

				</div>
				
				<p>Range of service area</p>

				<div class="row plan-header">
					<div class="col-lg-3">
						<div class="d-flex flex-column formFields">
							<input type="text" id="" placeholder="Range of Service Area"
								required />
						</div>
					</div>

					<div class="col col-lg-3">
						<select id="planFor" required class="form-control selectField">
							<option value="">Select</option>
							<option value="Seller">Seller</option>
							<option value="BO/Mfg">BO/Mfg</option>
							<option value="Service Provider - Individual">Service
								Provider - Individual</option>
							<option value="Service Provider - Institute/Agency">Service
								Provider - Institute/Agency</option>
							<option value="Consultant - Individual">Consultant -
								Individual</option>
							<option value="Consultant - Institute/Agency">Consultant
								- Institute/Agency</option>
						</select>
					</div>

					<div class="col-lg-2 col text-center">
						<button class="day-btn" onclick=""
							style="width: 150px; margin-top: -5px; height: 45px">Update</button>
					</div>

				</div>
			</form>

		</div>
	</main>
	<script src="/js/Admin/membership.js"></script>
</body>
</html>
