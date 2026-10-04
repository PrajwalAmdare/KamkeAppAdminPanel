document.addEventListener("DOMContentLoaded", function() {
	fetchUnverifiedServiceProviders();
});

// 🔹 Fetch unverified service providers
function fetchUnverifiedServiceProviders() {
	fetch("api/admin/getUnverifiedServiceProviders")
		.then(response => response.json())
		.then(data => {
			if (data.status === "success" && data.data) {
				populateTable(data.data);
			} else {
				document.getElementById("tableBody").innerHTML =
					'<tr><td colspan="7" class="text-center text-danger">No unverified service providers found.</td></tr>';
			}
		})
		.catch(error => console.error("Error fetching data:", error));
}

// 🔹 Store service providers globally
let serviceProviders = [];

// 🔹 Populate Table with Data
function populateTable(providers) {
	let tableBody = document.getElementById("tableBody");
	tableBody.innerHTML = ""; // Clear existing data

	// Store providers globally for later use
	serviceProviders = providers;

	providers.forEach((provider, index) => {
		let createdAt = provider.createdAt || "";
		let date = createdAt.split("T")[0] || ""; // YYYY-MM-DD
		let time = createdAt.split("T")[1]?.split(".")[0] || ""; // HH:MM:SS

		let row = `
            <tr>
			<td>${index + 1}</td>
							<td>${provider.typeOfProfession}</td>
			                <td>${provider.username}</td>
			                <td>${provider.name}</td>
			                <td>${provider.mobileNo}</td>
			                <td>${provider.email}</td>
			                <td>${provider.address}</td>
			                <td>${date +" "+ time}</td>
                <td class="action-button">
                <button type="button" class="action-btns" style="border:none;" onclick="viewProviderDetails(${provider.id})">
                    <i class="fa-solid fa-eye" style="color: green;"></i>
                </button>
				<button type="button" class="action-btns" onclick="deleteProvider(${provider.id})">
				                       <i class="fa-solid fa-trash" style="color: red;"></i>
				                   </button>
                </td>
            </tr>
        `;
		tableBody.innerHTML += row;
	});
}

// Store the selected provider ID globally
let selectedProviderId = null;

// 🔹 Show provider details in modal
function viewProviderDetails(id) {
	let provider = serviceProviders.find(p => p.id === id);

	if (!provider) {
		alert("Provider details not found!");
		return;
	}

	selectedProviderId = provider.id; // Store the ID globally
	console.log("selectedProviderId " + selectedProviderId);
	// Populate modal fields
	let setVal = (id, val) => {
		let el = document.getElementById(id);
		if (el) el.value = val;
	};

	setVal("username", provider.username || "N/A");
	setVal("name", provider.name || "N/A");
	setVal("mobileNo", provider.mobileNo || "N/A");
	setVal("email", provider.email || "N/A");
	setVal("address", provider.address || "N/A");
	setVal("gender", provider.gender || "N/A");
	setVal("qualification", provider.qualification || "N/A");
	setVal("skills", provider.skills || "N/A");
	setVal("experience", provider.experiance || "N/A");
	setVal("expertise", provider.expertise || "N/A");
	setVal("spRegMembership", provider.spRegMembership || "N/A");
	setVal("visitCharge", provider.visitCharge || "N/A");
	setVal("teamOf", provider.teamOf || "N/A");
	setVal("modeOfService", provider.modeOfService || "N/A");
	setVal("providerFor", provider.providerFor || "N/A");
	setVal("providerName", provider.providerName || "N/A");
	setVal("providerRange", provider.providerRange || "N/A");
	setVal("availibility", provider.availibility || "N/A");
	setVal("rateList", provider.rateList || "N/A");
	setVal("typeOfProfession", provider.typeOfProfession || "N/A");
	setVal("facebook", provider.facebook || "N/A");
	setVal("instagram", provider.instagram || "N/A");
	setVal("linkedin", provider.linkedin || "N/A");

	let approveBtn = document.getElementById("approveBtn");
	if (approveBtn) approveBtn.setAttribute("onclick", `approveProvider(${provider.id})`);
	
	let rejectBtn = document.getElementById("rejectBtn");
	if (rejectBtn) rejectBtn.setAttribute("onclick", `rejectProvider(${provider.id})`);

	// Show the modal
	$("#providerModal").modal("show");
}

// Delete Provider
function deleteProvider(id) {
    if (!confirm("Are you sure you want to delete this provider?")) return;

    fetch(`api/admin/deleteProvider/${id}`, {
        method: "DELETE"
    })
        .then(response => response.json())
        .then(data => {
            alert(data.message);
            fetchUnverifiedServiceProviders(); // Refresh
        })
        .catch(error => console.error("Error deleting provider:", error));
}


// 🔹 Approve Provider
function approveProvider(id) {
	 alert("Approving provider with ID: " + id);
	if (!confirm("Are you sure you want to approve this provider?")) return;

	fetch(`api/admin/updateServiceProviderStatus?id=${id}`, {
		method: "POST"
	})
		.then(response => response.json())
		.then(data => {
			alert(data.message);
			fetchUnverifiedServiceProviders(); // Refresh table
		})
		.catch(error => console.error("Error approving provider:", error));
}

// 🔹 Reject Provider
function rejectProvider(id) {
	  alert("Rejecting provider with ID: " + id);
	if (!confirm("Are you sure you want to reject this provider?")) return;

	fetch(`api/admin/deleteProvider/${id}`, {
		method: "DELETE"
	})
		.then(response => response.json())
		.then(data => {
			alert(data.message);
			closeModal();
			fetchUnverifiedServiceProviders(); // Refresh table
		})
		.catch(error => console.error("Error rejecting provider:", error));
}
function searchTable() {
	let input = document.getElementById("searchBox").value.toLowerCase();
	let rows = document.querySelectorAll("#unverifiedProviderTable tbody tr");

	rows.forEach(row => {
		let text = row.textContent.toLowerCase();
		row.style.display = text.includes(input) ? "" : "none";
	});
}

// Close modal function
function closeModal() {
	$("#providerModal").modal("hide"); // Hide modal using Bootstrap
}
