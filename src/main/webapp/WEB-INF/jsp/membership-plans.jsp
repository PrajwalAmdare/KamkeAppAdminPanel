<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>

<!DOCTYPE html>
<html>
<head>
<title>Membership Plans</title>
<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
<link rel="stylesheet" type="text/css" href="/css/admin.css">
<style type="text/css">
</style>
</head>

<body>
<jsp:include page="sidenav.jsp"></jsp:include>
	<jsp:include page="header.jsp"></jsp:include>
<main id="main" class="main">
	<!-- Top Section: Form to Add Membership Plan -->
	<h2>ADD Membership Plan</h2>
<form id="membershipForm">
    <input type="hidden" id="planId">

    <select id="planFor" required>
        <option value="">Select Plan For</option>
        <option value="Seller">Seller</option>
        <option value="BO/Mfg">BO/Mfg</option>
        <option value="Service Provider - Individual">Service Provider - Individual</option>
        <option value="Service Provider - Institute/Agency">Service Provider - Institute/Agency</option>
        <option value="Consultant - Individual">Consultant - Individual</option>
        <option value="Consultant - Institute/Agency">Consultant - Institute/Agency</option>
    </select><br>

    <input type="text" id="planName" placeholder="Plan Name" required><br>

    <textarea id="description" placeholder="Description" required></textarea><br>

    <input type="number" id="price" step="0.01" placeholder="Price" required><br>

    <input type="number" id="durationInDays" placeholder="Duration (Days)" required><br>

    <button type="button" onclick="saveMembershipPlan()">Save</button>
</form>

	<!-- Middle Section: Universal Search Box -->
	<h2>Manage Membership Plans</h2>
	<input type="text" id="searchBox" placeholder="Search by plan Name,price,duration.."
		onkeyup="searchTable()">

	<!-- Bottom Section: Table to Display Membership Plans -->
	<table border="1" id="membershipTable">
		<thead>
			<tr>
				<th>ID</th>
				<th>Plan For</th>
				<th>Plan Name</th>
				<th>Description</th>
				<th>Price</th>
				<th>Duration (Days)</th>
				<th>Actions</th>
			</tr>
		</thead>
		<tbody id="tableBody">
			<!-- Data will be loaded dynamically -->
		</tbody>
	</table>
</main>
	<script src="/js/Admin/membership.js"></script>
</body>
</html>
