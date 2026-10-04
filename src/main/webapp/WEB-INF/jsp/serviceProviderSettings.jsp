<!-- JSP Page -->
<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>

<!DOCTYPE html>
<html>
<head>
<title>Services Setting</title>
<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
<link rel="stylesheet" type="text/css" href="css/admin.css">
<link rel="stylesheet"
	href="https://cdn.jsdelivr.net/npm/bootstrap@4.5.3/dist/css/bootstrap.min.css"
	integrity="sha384-TX8t27EcRE3e/ihU7zmQxVncDAy5uIKz4rEkgIXeMed4M0jlfIDPvg6uqKI2xXr2"
	crossorigin="anonymous">
<script src="https://code.jquery.com/jquery-3.5.1.slim.min.js"
	integrity="sha384-DfXdz2htPH0lsSSs5nCTpuj/zy4C+OGpamoFVy38MVBnE+IbbVYUew+OrCXaRkfj"
	crossorigin="anonymous"></script>
<script
	src="https://cdn.jsdelivr.net/npm/bootstrap@4.5.3/dist/js/bootstrap.bundle.min.js"
	integrity="sha384-ho+j7jyWK8fNQe+A12Hb8AhRq26LrZ/JpcUGGOn+Y7RsweNrtN/tE3MoK7ZeZDyx"
	crossorigin="anonymous"></script>
<script src="https://code.jquery.com/jquery-3.5.1.slim.min.js"
	integrity="sha384-DfXdz2htPH0lsSSs5nCTpuj/zy4C+OGpamoFVy38MVBnE+IbbVYUew+OrCXaRkfj"
	crossorigin="anonymous"></script>
<script
	src="https://cdn.jsdelivr.net/npm/popper.js@1.16.1/dist/umd/popper.min.js"
	integrity="sha384-9/reFTGAW83EW2RDu2S0VKaIzap3H66lZH81PoYlFhbGU+6BZp6G7niu735Sk7lN"
	crossorigin="anonymous"></script>
<script
	src="https://cdn.jsdelivr.net/npm/bootstrap@4.5.3/dist/js/bootstrap.min.js"
	integrity="sha384-w1Q4orYjBQndcko6MimVbzY0tgp4pWB4lZ7lr30WKz0vr/aWKhXdBNmNb5D92v7s"
	crossorigin="anonymous"></script>
<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>

<style type="text/css">
.file-upload-label {
	cursor: pointer;
	display: block;
	font-weight: 500;
	color: #495057;
}

.image-container {
	position: relative;
	width: 120px;
	height: 120px;
	border: 2px dashed #dee2e6;
	border-radius: 8px;
	background: #f8f9fa;
	display: flex;
	align-items: center;
	justify-content: center;
	transition: all 0.3s ease;
	overflow: hidden;
	margin-bottom: 5px;
}

.image-container:hover {
	border-color: #007bff;
	background: #e3f2fd;
}

.preview-image {
	width: 100%;
	height: 100%;
	object-fit: cover;
	border-radius: 6px;
	display: block;
}

.upload-icon {
	position: absolute;
	font-size: 24px;
	color: #6c757d;
	font-weight: bold;
	display: none;
	align-items: center;
	justify-content: center;
}

.image-container:hover .upload-icon {
	display: flex;
}

.form-text {
	font-size: 0.875em;
	color: #6c757d !important;
}

/* Default image styling */
.preview-image[src="uploads/upload.jpg"] {
	opacity: 0.5;
	filter: grayscale(100%);
}

/* Uploaded image styling */
.image-container.has-image .preview-image {
	opacity: 1 !important;
	filter: none !important;
}

.image-container.has-image .upload-icon {
	display: none !important;
}
</style>
</head>

<style>
.modal-content {
	margin-top: 20px;
}

.data-container {
	height: 500px;
	overflow-y: scroll;
}

.action-btns {
	border: none;
	outline: none;
	background-color: transparent;
	width: 50px;
}
</style>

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

			<!-- Profession Form -->
			<h6 style="font-weight: 700">Type of Profession</h6>
			<div class="row mb-4">
				<div class="col-lg-3">
					<input type="text" id="typeOfProfession" class="form-control"
						placeholder="Enter profession type">
				</div>
				<div class="col-lg-2">
					<button class="btn btn-primary" onclick="saveProfession()">Save</button>
				</div>
				<div class="col-lg-2">
					<button class="btn btn-success view-profession-btn" type="button"
						data-toggle="modal" data-target="#professionModal">View</button>
				</div>
			</div>


			<!-- Modal for Viewing Professions -->
			<div class="modal fade" id="professionModal" tabindex="-1"
				role="dialog" aria-labelledby="professionModalLabel"
				aria-hidden="true">
				<div class="modal-dialog modal-md">
					<div class="modal-content">
						<div class="modal-header">
							<h4>Profession List</h4>
							<button type="button" class="close" data-dismiss="modal">&times;</button>
						</div>
						<div class="modal-body">
							<table class="table">
								<thead>
									<tr>
										<th>Sr.No</th>
										<th>Type</th>
										<th>Actions</th>
									</tr>
								</thead>
								<tbody id="tableBody"></tbody>
							</table>
						</div>
					</div>
				</div>
			</div>

			<!-- Services Form -->
			<h6 style="font-weight: 700">Provider For</h6>
			<div class="row mb-4">
				<div class="col-lg-3">
					<select id="providerProfession" class="form-control">
						<option value="">Select type of profession</option>
					</select>
				</div>
				<div class="col-lg-3">
					<input type="text" id="providerFor" class="form-control"
						placeholder="Provider For">
				</div>
			</div>


			<div class="row mb-4">
				<div class="col-lg-3">
					<label class="file-upload-label" for="bannerImages"> <input
						type="file" accept="image/jpeg,image/png,image/gif,image/webp"
						id="bannerImages" hidden onchange="previewBannerImage();">
						<div id="img-view" class="image-container">
							<img src="uploads/upload.jpg" id="bannerImagesPreview"
								alt="Banner Preview" class="preview-image">
							<div class="upload-icon">+</div>
						</div> <small class="form-text text-muted">Upload image (JPG,
							PNG, GIF, WebP)</small>
					</label>
				</div>
			</div>

			<div class="row plan-header mb-4 mb-sm-4">
				<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
					<button class="btn btn-primary"
						onclick="saveServiceConsultantFor()">Save</button>
				</div>
				<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
					<div class="col-lg-2">
						<button class="btn btn-success view-service-btn" type="button"
							data-toggle="modal" data-target="#serviceModal">View</button>
					</div>
				</div>
			</div>


			<!-- Modal for Viewing Services -->
			<div class="modal fade" id="serviceModal" tabindex="-1" role="dialog"
				aria-labelledby="serviceModalLabel" aria-hidden="true">
				<div class="modal-dialog modal-lg">
					<div class="modal-content">
						<div class="modal-header">
							<h4>Provider For List</h4>
							<input type="text" id="searchProviderFor"
								class="form-control ml-3"
								style="width: 350px; margin-left: 100px;"
								placeholder="Search Provider For..."
								onkeyup="searchProviderFor()">
							<button type="button" class="close" data-dismiss="modal">&times;</button>
						</div>
						<div class="modal-body">
							<table class="table">
								<thead>
									<tr>
										<th>Sr. No</th>
										<th>Type of Profession</th>
										<th>Provider For</th>
										<th>Image</th>
										<th>Actions</th>
									</tr>
								</thead>
								<tbody id="serviceTableBody"></tbody>
							</table>
						</div>
					</div>
				</div>
			</div>

			<!-- Skill Form -->
			<h6 style="font-weight: 700">Skills</h6>
			<div class="row plan-header mb-4 mb-sm-0" style="gap: 20px;">
				<div class="col-lg-3">
					<select id="skillsProfession" class="form-control">
						<option value="">Select type of profession</option>
					</select> <input type="hidden" id="skillsProviderForId"
						name="skillsProviderForId"> <input type="hidden"
						id="skillsProviderForName" name="skillsProviderForName">
				</div>

				<div class="col-lg-3">
					<select id="skillsProviderFor" required
						class="form-control selectField">
						<option value="">Select Provider For</option>

					</select>
				</div>

				<div class="col-lg-3">
					<div class="d-flex flex-column formFields">
						<input type="text" id="skills" placeholder="Skills" required />
					</div>
				</div>
			</div>
			<div class="row plan-header mb-4 mb-sm-4">
				<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
					<button class="btn btn-primary" onclick="saveSkills()">Save</button>
				</div>

				<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
					<div class="col-lg-2">
						<button class="btn btn-success view-skills-btn" type="button"
							data-toggle="modal" data-target="#skillsModal">View</button>
					</div>
				</div>
			</div>


			<!-- Modal for Viewing Skills -->
			<div class="modal fade" id="skillsModal" tabindex="-1" role="dialog"
				aria-labelledby="serviceModalLabel" aria-hidden="true">
				<div class="modal-dialog modal-lg">
					<div class="modal-content">
						<div class="modal-header">
							<h4>Skills List</h4>
							<input type="text" id="searchSkill" class="form-control ml-3"
								placeholder="Search Skills..." onkeyup="searchSkills()">
							<button type="button" class="close" data-dismiss="modal">&times;</button>
						</div>
						<div class="modal-body">
							<table class="table">
								<thead>
									<tr>
										<th>Sr. No</th>
										<th>Type of Profession</th>
										<th>Provider For</th>
										<th>Skill</th>
										<th>Actions</th>
									</tr>
								</thead>
								<tbody id="skillsTableBody"></tbody>
							</table>
						</div>
					</div>
				</div>
			</div>

			<!-- Expertise Form -->
			<h6 style="font-weight: 700">Expertise</h6>
			<div class="row plan-header mb-4 mb-sm-0">
				<div class="col-lg-3">
					<select id="expertiseProfession" class="form-control">
						<option value="">Select type of profession</option>
					</select>
				</div>

				<div class="col-lg-3">
					<select id="expertiseProviderFor" required
						class="form-control selectField">
						<option value="">Select Provider For</option>
					</select> <input type="hidden" id="expertiseProviderForId"
						name="expertiseProviderForId"> <input type="hidden"
						id="expertiseProviderForName" name="expertiseProviderForName">
				</div>

				<div class="col-lg-3">
					<div class="d-flex flex-column formFields">
						<input type="text" id="expertise" placeholder="Expertise" required />
					</div>
				</div>
			</div>
			<div class="row plan-header mb-4 mb-sm-4">
				<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
					<button class="btn btn-primary" onclick="saveExpertise()">Save</button>
				</div>

				<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
					<div class="col-lg-2">
						<button class="btn btn-success view-expertise-btn" type="button"
							data-toggle="modal" data-target="#expertiseModal">View</button>
					</div>
				</div>
			</div>

			<!-- Modal for Viewing Expertise -->
			<div class="modal fade" id="expertiseModal" tabindex="-1"
				role="dialog" aria-labelledby="serviceModalLabel" aria-hidden="true">
				<div class="modal-dialog modal-lg">
					<div class="modal-content">
						<div class="modal-header">
							<h4>Expertise List</h4>
							<input type="text" id="searchExpertise" class="form-control ml-3"
								placeholder="Search Expertise..." onkeyup="searchExpertise()">
							<button type="button" class="close" data-dismiss="modal">&times;</button>
						</div>
						<div class="modal-body">
							<table class="table">
								<thead>
									<tr>
										<th>Sr. No</th>
										<th>Type of Profession</th>
										<th>Provider For</th>
										<th>Expertise</th>
										<th>Actions</th>
									</tr>
								</thead>
								<tbody id="expertiseTableBody"></tbody>
							</table>
						</div>
					</div>
				</div>
			</div>

			<!-- Specific Registration / MemberShip -->
			<h6 style="font-weight: 700">Specific Registration / MemberShip</h6>

			<div class="row plan-header mb-4 mb-sm-0">
				<div class="col-lg-3">
					<select id="memberShipProfession" class="form-control">
						<option value="">Select type of profession</option>
					</select>
				</div>

				<div class="col-lg-3">
					<select id="memberShipProviderFor" required
						class="form-control selectField">
						<option value="">Select Provider For</option>
					</select> <input type="hidden" id="memberShipProviderForId"
						name="memberShipProviderForId"> <input type="hidden"
						id="memberShipProviderForName" name="memberShipProviderForName">
				</div>

				<div class="col-lg-3">
					<div class="d-flex flex-column formFields">
						<input type="text" id="specificRegistration"
							placeholder="Specific Registration" required />
					</div>
				</div>
			</div>

			<div class="row plan-header mb-4 mb-sm-4">
				<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
					<button class="btn btn-primary" onclick="saveMemberShip()">Save</button>
				</div>

				<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
					<div class="col-lg-2">
						<!-- ✅ Corrected data-target -->
						<button class="btn btn-success view-membership-btn" type="button"
							data-toggle="modal" data-target="#memberShipModal">View</button>
					</div>
				</div>
			</div>

			<!-- ✅ Corrected: removed '#' from id -->
			<div class="modal fade" id="memberShipModal" tabindex="-1"
				role="dialog" aria-labelledby="serviceModalLabel" aria-hidden="true">
				<div class="modal-dialog modal-lg">
					<div class="modal-content">
						<div class="modal-header d-flex justify-content-between w-100">
							<h4>Specific Registration List</h4>
							<input type="text" id="searchMemberShip"
								class="form-control ml-3" placeholder="Search MemberShip"
								onkeyup="searchmemberShip()" style="width: 50%;">
							<button type="button" class="close ml-3" data-dismiss="modal">&times;</button>
						</div>
						<div class="modal-body">
							<table class="table">
								<thead>
									<tr>
										<th>Sr. No</th>
										<th>Type of Profession</th>
										<th>Provider For</th>
										<th>MemberShip</th>
										<th>Actions</th>
									</tr>
								</thead>
								<tbody id="memberShipTableBody"></tbody>
							</table>
						</div>
					</div>
				</div>
			</div>
	</main>
	<script src="js/Admin/serviceProviderSettings.js"></script>
</body>
</html>
