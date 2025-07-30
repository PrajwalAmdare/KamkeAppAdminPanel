$(document).ready(function () {
    fetchVerifiedProviders();
});

// Fetch verified service providers from API
function fetchVerifiedProviders() {
    $.ajax({
        url: "api/admin/getVerifiedServiceProviders",
        type: "GET",
        success: function (response) {
            if (response.status === "success" && response.data) {
                // Sort data by createdAt in descending order (latest first)
                response.data.sort(function (a, b) {
                    return new Date(b.createdAt) - new Date(a.createdAt);
                });

                populateTable(response.data);
            } else {
                $("#tableBody").html("<tr><td colspan='8' class='text-center'>No Active Service Providers Found.</td></tr>");
            }
        },
        error: function () {
            $("#tableBody").html("<tr><td colspan='8' class='text-center text-danger'>Error fetching data.</td></tr>");
        }
    });
}

// Store service providers globally
let serviceProviders = [];

// Populate table with data
function populateTable(providers) {
    let tableBody = document.getElementById("tableBody");
    tableBody.innerHTML = "";

    serviceProviders = providers;


    providers.forEach((provider, index) => {
		
		let createdAt = provider.createdAt || "";
		let date = createdAt.split("T")[0]; // YYYY-MM-DD
		let time = createdAt.split("T")[1]?.split(".")[0]; // HH:MM:SS
		
        let row = `
            <tr>
                <td>${index + 1}</td>
                <td>${provider.username}</td>
                <td>${provider.name}</td>
                <td>${provider.mobileNo}</td>
                <td>${provider.email}</td>
                <td>${provider.address}</td>
                <td>${date +" "+ time}</td>
                <td class="action-button">
                    <button type="button" class="action-btns" onclick="viewProviderDetails(${provider.id})">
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

// View details in modal
function viewProviderDetails(id) {
    let provider = serviceProviders.find(p => p.id === id);
    if (!provider) {
        alert("Provider details not found!");
        return;
    }

    selectedProviderId = provider.id;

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
            fetchVerifiedProviders(); // Refresh
        })
        .catch(error => console.error("Error deleting provider:", error));
}

// Search filter
function searchTable() {
    let input = document.getElementById("searchBox").value.toLowerCase();
    let rows = document.querySelectorAll("#activeProvidersTable tbody tr");

    rows.forEach(row => {
        let text = row.textContent.toLowerCase();
        row.style.display = text.includes(input) ? "" : "none";
    });
}

// Close modal
function closeModal() {
    $("#providerModal").modal("hide");
}
