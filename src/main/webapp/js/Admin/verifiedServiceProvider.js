$(document).ready(function() {
	fetchVerifiedProviders();
});

// Fetch verified service providers from API
function fetchVerifiedProviders() {
	$.ajax({
		url: "/api/admin/getVerifiedServiceProviders",
		type: "GET",
		success: function(response) {
			if (response.status === "success" && response.data) {
				populateTable(response.data);
			} else {
				$("#tableBody").html("<tr><td colspan='8' class='text-center'>No Verified Service Providers Found.</td></tr>");
			}
		},
		error: function() {
			$("#tableBody").html("<tr><td colspan='8' class='text-center text-danger'>Error fetching data.</td></tr>");
		}
	});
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
		let row = `
            <tr>
                <td>${index + 1}</td>
                <td>${provider.username}</td>
                <td>${provider.name}</td>
                <td>${provider.mobileNo}</td>
                <td>${provider.email}</td>
                <td>${provider.address}</td>
                <td class="action-button">
                <button type="button" class="action-btns" style="border:none;" onclick="viewProviderDetails(${provider.id})">
                    <i class="fa-solid fa-eye" style="color: green;"></i>
                </button>
                 <button type="button" class="action-btns" style="border:none;" onclick="deleteProvider(${provider.id})">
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
	document.getElementById("username").value = provider.username || "N/A";
	document.getElementById("name").value = provider.name || "N/A";
	document.getElementById("mobileNo").value = provider.mobileNo || "N/A";
	document.getElementById("email").value = provider.email || "N/A";
	document.getElementById("address").value = provider.address || "N/A";
	document.getElementById("gender").value = provider.gender || "N/A";
	document.getElementById("qualification").value = provider.qualification || "N/A";
	document.getElementById("skills").value = provider.skills || "N/A";
	document.getElementById("experience").value = provider.experiance || "N/A";
	document.getElementById("expertise").value = provider.expertise || "N/A";
	document.getElementById("spRegMembership").value = provider.spRegMembership || "N/A";
	document.getElementById("visitCharge").value = provider.visitCharge || "N/A";
	document.getElementById("teamOf").value = provider.teamOf || "N/A";
	document.getElementById("modeOfService").value = provider.modeOfService || "N/A";
	document.getElementById("providerFor").value = provider.providerFor || "N/A";
	document.getElementById("providerName").value = provider.providerName || "N/A";
	document.getElementById("providerRange").value = provider.providerRange || "N/A";
	document.getElementById("availibility").value = provider.availibility || "N/A";
	document.getElementById("rateList").value = provider.rateList || "N/A";
	document.getElementById("typeOfProfession").value = provider.typeOfProfession || "N/A";

	document.getElementById("rejectBtn").setAttribute("onclick", `deleteProvider(${provider.id})`);

	// Show the modal
	$("#providerModal").modal("show");
}


// 🔹 Reject Provider
function deleteProvider(id) {
	alert("Delete provider with ID: " + id);
	if (!confirm("Are you sure you want to delete this provider?")) return;

	fetch(`/api/admin/deleteProvider/${id}`, {
		method: "DELETE"
	})
		.then(response => response.json())
		.then(data => {
			alert(data.message);
			fetchVerifiedProviders(); // Refresh table
		})
		.catch(error => console.error("Error rejecting provider:", error));
}

function searchTable() {
	let input = document.getElementById("searchBox").value.toLowerCase();
	let rows = document.querySelectorAll("#verifiedProvidersTable tbody tr");

	rows.forEach(row => {
		let text = row.textContent.toLowerCase();
		row.style.display = text.includes(input) ? "" : "none";
	});
}

// Close modal function
function closeModal() {
	$("#providerModal").modal("hide"); // Hide modal using Bootstrap
}
