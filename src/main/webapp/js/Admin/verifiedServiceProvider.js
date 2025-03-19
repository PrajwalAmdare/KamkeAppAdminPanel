$(document).ready(function () {
    fetchVerifiedProviders();
});

// Fetch verified service providers from API
function fetchVerifiedProviders() {
    $.ajax({
        url: "/api/admin/getVerifiedServiceProviders",
        type: "GET",
        success: function (response) {
            if (response.status === "success" && response.data) {
                populateTable(response.data);
            } else {
                $("#tableBody").html("<tr><td colspan='8' class='text-center'>No Verified Service Providers Found.</td></tr>");
            }
        },
        error: function () {
            $("#tableBody").html("<tr><td colspan='8' class='text-center text-danger'>Error fetching data.</td></tr>");
        }
    });
}

// Populate the table with service provider data
function populateTable(providers) {
    let tableBody = $("#tableBody");
    tableBody.empty(); // Clear previous data

    providers.forEach((provider, index) => {
        let row = `<tr>
             <td>${index + 1}</td>
                <td>${provider.username}</td>
                <td>${provider.name}</td>
                <td>${provider.mobileNo}</td>
                <td>${provider.email}</td>
                <td>${provider.address}</td>
            <td class="action-button">
                <button type="button" class="action-btns" onclick="viewProviderDetails(${provider.id})">
                    <i class="fa-solid fa-eye" style="color: green;"></i>
                </button>
                 <button type="button" class="action-btns" style="border:none;" onclick="deleteProvider(${provider.id})">
                        <i class="fa-solid fa-trash" style="color: red;"></i>
                    </button>
            </td>
        </tr>`;

        tableBody.append(row);
    });
}

// Fetch and show provider details in modal
function viewProviderDetails(providerId) {
    $.ajax({
        url: `/getServiceProviderById/${providerId}`,
        type: "GET",
        success: function (response) {
            if (response.status === "success" && response.data) {
                let provider = response.data;
                $("#username").val(provider.username);
                $("#name").val(provider.name);
                $("#mobileNo").val(provider.mobileNo);
                $("#email").val(provider.email);
                $("#address").val(provider.address);
                $("#skills").val(provider.skills);
                $("#qualification").val(provider.qualification);
                $("#membershipCertification").val(provider.membershipCertification);
                $("#rangeOfService").val(provider.rangeOfService);
                $("#visitCharge").val(provider.visitCharge);
                $("#service").val(provider.service);
                $("#teamOf").val(provider.teamOf);
                $("#consultantFor").val(provider.consultantFor);
                $("#proprietorName").val(provider.proprietorName);
                $("#expertiseIn").val(provider.expertiseIn);
                $("#experienceIn").val(provider.experienceIn);
                
                $("#providerModal").modal("show"); // Show modal
            }
        },
        error: function () {
            alert("Error fetching provider details.");
        }
    });
}

function deleteProvider(id) {
    if (!confirm("Are you sure you want to delete this provider?")) return;

    fetch(`/api/admin/deleteProvider/${id}`, {
        method: "DELETE"
    })
    .then(response => response.json())
    .then(data => {
        alert(data.message);
        fetchUnverifiedServiceProviders(); // Refresh table
    })
    .catch(error => console.error("Error rejecting provider:", error));
}
