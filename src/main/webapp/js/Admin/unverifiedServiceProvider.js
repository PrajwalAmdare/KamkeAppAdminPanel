document.addEventListener("DOMContentLoaded", function () {
    fetchUnverifiedServiceProviders();
});

// 🔹 Fetch unverified service providers
function fetchUnverifiedServiceProviders() {
    fetch("/api/admin/getUnverifiedServiceProviders")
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

// 🔹 Populate Table with Data
function populateTable(providers) {
    let tableBody = document.getElementById("tableBody");
    tableBody.innerHTML = ""; // Clear existing data

    providers.forEach((provider, index) => {
        let row = `
            <tr>
                <td>${index + 1}</td>
                <td>${provider.username}</td>
                <td>${provider.name}</td>
                <td>${provider.mobileNo}</td>
                <td>${provider.email}</td>
                <td>${provider.address}</td>
                <td>
                    <button class="btn btn-info btn-sm" onclick="viewProviderDetails(${index})">
                        <i class="fa fa-eye"></i> View
                    </button>
                    <button class="btn btn-success btn-sm" onclick="approveProvider('${provider.username}')">
                        <i class="fa fa-check"></i> Approve
                    </button>
                    <button class="btn btn-danger btn-sm" onclick="rejectProvider('${provider.username}')">
                        <i class="fa fa-times"></i> Reject
                    </button>
                </td>
            </tr>
        `;
        tableBody.innerHTML += row;
    });

    // Store data for modal view
    window.serviceProviders = providers;
}

// 🔹 Show provider details in modal
function viewProviderDetails(index) {
    let provider = window.serviceProviders[index];

    let fields = [
        "Name", "Middle name", "Last name", "Gender", "Contact no", "Email",
        "Address", "Skills", "Qualification", "Membership Certification",
        "Range of Service", "Visit Charge", "Service", "Team of",
        "Consultant for", "Proprietor name", "Expertise in", "Experience in"
    ];

    let inputs = document.querySelectorAll(".modal-content input, .modal-content textarea");
    
    inputs.forEach((input, i) => {
        input.value = provider[fields[i].toLowerCase().replace(/\s/g, "")] || "N/A";
    });

    $(".modal").modal("show"); // Open modal
}

// 🔹 Approve Provider
function approveProvider(username) {
    if (!confirm("Are you sure you want to approve this provider?")) return;

    fetch(`/api/admin/approveServiceProvider/${username}`, {
        method: "PUT"
    })
    .then(response => response.json())
    .then(data => {
        alert(data.message);
        fetchUnverifiedServiceProviders(); // Refresh table
    })
    .catch(error => console.error("Error approving provider:", error));
}

// 🔹 Reject Provider
function rejectProvider(username) {
    if (!confirm("Are you sure you want to reject this provider?")) return;

    fetch(`/api/admin/rejectServiceProvider/${username}`, {
        method: "DELETE"
    })
    .then(response => response.json())
    .then(data => {
        alert(data.message);
        fetchUnverifiedServiceProviders(); // Refresh table
    })
    .catch(error => console.error("Error rejecting provider:", error));
}
