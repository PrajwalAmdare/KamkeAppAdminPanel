<!-- JSP Page -->
<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>

<!DOCTYPE html>
<html>
<head>
<title>Services Setting</title>
<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
<link rel="stylesheet" type="text/css" href="/css/admin.css">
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
                <input type="text" id="typeOfProfession" class="form-control" placeholder="Enter profession type">
            </div>
            <div class="col-lg-2">
                <button class="btn btn-primary" onclick="saveProfession()">Save</button>
            </div>
            <div class="col-lg-2">
                <button class="btn btn-success view-profession-btn" type="button" data-toggle="modal" data-target="#professionModal">View</button>
            </div>
        </div>

        <!-- Services Form -->
        <h6 style="font-weight: 700">Service / Consultant For</h6>
        <div class="row mb-4">
            <div class="col-lg-3">
                <select id="planFor" class="form-control">
                    <option value="">Select type of profession</option>
                </select>
            </div>
            <div class="col-lg-3">
                <input type="text" id="serviceType" class="form-control" placeholder="Service Provider Type">
            </div>
        </div>

        <div class="row mb-4">
            <div class="col-lg-3">
                <label for="bannerImages">
                    <input type="file" accept="image/*" id="bannerImages" hidden onchange="previewBannerImage();">
                    <div id="img-view">
                        <img src="uploads/upload.jpg" id="bannerImagesPreview" style="width: 60px; height: 60px;">
                    </div>
                </label>
            </div>
        </div>

        <div class="row">
            <div class="col-lg-2">
                <button class="btn btn-primary" onclick="saveServiceConsultantFor()">Save</button>
            </div>
            <div class="col-lg-2">
                <button class="btn btn-success view-service-btn" type="button" data-toggle="modal" data-target="#serviceModal">View</button>
            </div>
        </div>
    </div>

    <!-- Modal for Viewing Professions -->
    <div class="modal fade" id="professionModal" tabindex="-1" role="dialog" aria-labelledby="professionModalLabel" aria-hidden="true">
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

    <!-- Modal for Viewing Services -->
    <div class="modal fade" id="serviceModal" tabindex="-1" role="dialog" aria-labelledby="serviceModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-lg">
            <div class="modal-content">
                <div class="modal-header">
                    <h4>Service / Consultant List</h4>
                    <button type="button" class="close" data-dismiss="modal">&times;</button>
                </div>
                <div class="modal-body">
                    <table class="table">
                        <thead>
                            <tr>
                                <th>Sr. No</th>
                                <th>Type of Profession</th>
                                <th>Service Name</th>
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

			<p>Skills</p>

			<div class="row plan-header mb-4 mb-sm-0" style="gap: 20px;">
				<div class="col-lg-3">
					<select id="planFor" required class="form-control selectField">
						<option value="">Select</option>
					</select>
				</div>

				<div class="col-lg-3">
					<select id="planFor" required class="form-control selectField">
						<option value="">Select</option>

					</select>
				</div>

				<div class="col-lg-3">
					<div class="d-flex flex-column formFields">
						<input type="text" id="" placeholder="Skills" required />
					</div>
				</div>
			</div>
			<div class="row plan-header mb-4 mb-sm-4">
				<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
					<button class="day-btn" onclick="saveSkills()"
						style="width: 150px; margin-top: -5px; height: 45px">Save</button>
				</div>

				<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
					<button class="day-btn" onclick=""
						style="width: 150px; margin-top: -5px; height: 45px; background-color: green;"
						type="button" data-toggle="modal"
						data-target=".bd-example-modal-sm">View</button>
				</div>
			</div>

			<p>Expertise</p>

			<div class="row plan-header mb-4 mb-sm-0">
				<div class="col-lg-3">
					<select id="planFor" required class="form-control selectField">
						<option value="">Select</option>

					</select>
				</div>

				<div class="col-lg-3">
					<select id="planFor" required class="form-control selectField">
						<option value="">Select</option>

					</select>
				</div>

				<div class="col-lg-3">
					<div class="d-flex flex-column formFields">
						<input type="text" id="" placeholder="Skills" required />
					</div>
				</div>
			</div>
			<div class="row plan-header mb-4 mb-sm-4">
				<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
					<button class="day-btn" onclick="saveExpertise()"
						style="width: 150px; margin-top: -5px; height: 45px">Save</button>
				</div>

				<div class="col-lg-2 col-6 text-center mt-sm-0 mt-4">
					<button class="day-btn" onclick=""
						style="width: 150px; margin-top: -5px; height: 45px; background-color: green;"
						type="button" data-toggle="modal"
						data-target=".bd-example-modal-sm">View</button>
				</div>
			</div>
		</div>
	</main>
	<script src="/js/Admin/serviceProviderSettings.js"></script>
</body>
</html>
