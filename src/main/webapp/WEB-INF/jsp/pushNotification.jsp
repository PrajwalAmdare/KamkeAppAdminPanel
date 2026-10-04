<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="ISO-8859-1" />
<title>Send Push Notification</title>
<link rel="stylesheet" href="css/admin.css" />
<script src="https://kit.fontawesome.com/ae73087723.js" crossorigin="anonymous"></script>
<link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet" />
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.7.2/css/all.min.css" />
<link rel="stylesheet" href="https://maxcdn.bootstrapcdn.com/bootstrap/4.5.2/css/bootstrap.min.css" />
<script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.8/dist/umd/popper.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.min.js"></script>
<script src="https://ajax.googleapis.com/ajax/libs/jquery/3.5.1/jquery.min.js"></script>
</head>

<body>
	<jsp:include page="sidenav.jsp"></jsp:include>
	<jsp:include page="header.jsp"></jsp:include>
	<main id="main" class="main">
		<div class="pagetitle">
			<h1>Push Notifications</h1>
			<nav>
				<ol class="breadcrumb">
					<li class="breadcrumb-item"><a href=""> <i
							class="fa-solid fa-bell"></i>
					</a></li>
					<li class="breadcrumb-item action">Send Push Notification</li>
				</ol>
			</nav>
		</div>

		<div class="card mt-4">
			<div class="card-body">
				<h5 class="card-title">Send Notification</h5>
				<form id="notificationForm" class="mt-3">
					<div class="mb-3">
						<label for="targetAudience" class="form-label">Target Audience</label>
						<select class="form-control" id="targetAudience" required>
							<option value="ALL">All Users</option>
							<option value="CUSTOMER">Customers</option>
							<option value="SERVICE_PROVIDER">Service Providers</option>
							<option value="SELLER">Sellers</option>
							<option value="MANUFACTURER">Manufacturers</option>
						</select>
					</div>
					<div class="mb-3">
						<label for="notificationTitle" class="form-label">Title</label>
						<input type="text" class="form-control" id="notificationTitle" required placeholder="Enter notification title">
					</div>
					<div class="mb-3">
						<label for="notificationMessage" class="form-label">Message</label>
						<textarea class="form-control" id="notificationMessage" rows="4" required placeholder="Enter notification message"></textarea>
					</div>
					<button type="submit" class="btn btn-primary" id="sendBtn">Send Notification</button>
				</form>
				<div id="responseMessage" class="mt-3"></div>
			</div>
		</div>

	</main>

	<script>
		document.getElementById("notificationForm").addEventListener("submit", function(e) {
			e.preventDefault();
			const btn = document.getElementById("sendBtn");
			btn.disabled = true;
			btn.innerText = "Sending...";

			const payload = {
				targetAudience: document.getElementById("targetAudience").value,
				title: document.getElementById("notificationTitle").value,
				message: document.getElementById("notificationMessage").value
			};

			fetch("api/admin/sendPushNotification", {
				method: "POST",
				headers: {
					"Content-Type": "application/json"
				},
				body: JSON.stringify(payload)
			})
			.then(response => response.json())
			.then(data => {
				const msgDiv = document.getElementById("responseMessage");
				if (data.status === "success") {
					msgDiv.innerHTML = `<div class="alert alert-success">${data.message}</div>`;
					document.getElementById("notificationForm").reset();
				} else {
					msgDiv.innerHTML = `<div class="alert alert-danger">${data.message}</div>`;
				}
			})
			.catch(err => {
				document.getElementById("responseMessage").innerHTML = `<div class="alert alert-danger">An error occurred while sending.</div>`;
			})
			.finally(() => {
				btn.disabled = false;
				btn.innerText = "Send Notification";
			});
		});
	</script>
	<script src="js/adminscript.js"></script>
</body>
</html>
