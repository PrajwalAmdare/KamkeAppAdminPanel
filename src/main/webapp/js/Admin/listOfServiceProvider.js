$(document).ready(function () {
    fetchProviders();
});

// Fetch all service providers from API
function fetchProviders() {
    $.ajax({
        url: "api/admin/getAllServiceProviders",
        type: "GET",
        success: function (response) {
            if (response.status === "success" && response.data) {
                // Sort data by createdAt in descending order (latest first)
                response.data.sort(function (a, b) {
                    return new Date(b.createdAt) - new Date(a.createdAt);
                });

                populateTable(response.data);
            } else {
                $("#tableBody").html("<tr><td colspan='11' class='text-center'>No Service Providers Found.</td></tr>");
            }
        },
        error: function () {
            $("#tableBody").html("<tr><td colspan='11' class='text-center text-danger'>Error fetching data.</td></tr>");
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
		
		let createdAt = provider.createdAt;
		let date = "N/A";
		let time = "";
		if (createdAt) {
		    date = createdAt.split("T")[0]; // YYYY-MM-DD
		    let t = createdAt.split("T")[1];
		    if (t) {
		        time = t.split(".")[0]; // HH:MM:SS
		    }
		}
        let isPromotionalPartner = provider.membershipType === "Active Membership"
            && provider.membershipStatus === "ACTIVE";
		let membershipText = isPromotionalPartner
            ? '<span class="badge badge-success">Promotional Partner</span>'
            : `<span class="badge badge-secondary">${provider.membershipType || "Free Membership"}${provider.membershipStatus ? ` (${provider.membershipStatus})` : ""}</span>`;
		
		let refCodeDisplay = isPromotionalPartner && provider.referralCode 
			? `<button type="button" class="btn btn-sm btn-outline-primary" onclick="viewReferrals('${provider.referralCode}')" title="View Referrals">
				<i class="bi bi-diagram-3 me-1"></i> ${provider.referralCode}
			   </button>` 
			: `<span class="text-muted">${provider.referralCode || "-"}</span>`;
			
        let row = `
            <tr>
                <td>${index + 1}</td>
				<td>${provider.typeOfProfession || "N/A"}</td>
                <td>${provider.username || "N/A"}</td>
                <td>${provider.name || "N/A"}</td>
                <td>${provider.mobileNo || "N/A"}</td>
                <td>${provider.email || "N/A"}</td>
                <td>${provider.address || "N/A"}</td>
                <td>${date +" "+ time}</td>
                <td>${membershipText}</td>
                <td class="text-center">${refCodeDisplay}</td>
                <td class="action-button text-center">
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

    let selectedProviderId = provider.id;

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
    setVal("membershipType", provider.membershipType || "Free Membership");
    setVal("membershipStatus", provider.membershipStatus || "ACTIVE");
    setVal("membershipEndDate", provider.membershipEndDate || "Unlimited");
    setVal("referralCode", provider.referralCode || "N/A");
    setVal("referredByCode", provider.referredByCode || "N/A");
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

    let rejectBtn = document.getElementById("rejectBtn");
    if (rejectBtn) rejectBtn.setAttribute("onclick", `deleteProvider(${provider.id})`);
    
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
            fetchProviders(); // Refresh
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

// View Referral Report Modal
function viewReferrals(refCode) {
    if(!refCode) return;
    $.get(`api/admin/referralReport?referralCode=${refCode}`, function(response) {
        if(response.status === "success") {
            let referrals = response.data;
            let tbody = "";
            if(referrals && referrals.length > 0) {
                referrals.forEach((user, index) => {
                    tbody += `<tr>
                        <td>${index + 1}</td>
                        <td>${user.role}</td>
                        <td>${user.name || "N/A"}</td>
                        <td>${user.mobileNo || "N/A"}</td>
                        <td>${user.email || "N/A"}</td>
                    </tr>`;
                });
            } else {
                tbody = "<tr><td colspan='5' class='text-center text-muted'>No users have signed up with this referral code yet.</td></tr>";
            }
            $("#referralModalTitle").text(`Referrals for Code: ${refCode}`);
            $("#referralsTableBody").html(tbody);
            $("#referralsModal").modal("show");
        } else {
            alert("Failed to load referrals: " + response.message);
        }
    }).fail(function() {
        alert("Failed to load referrals from server.");
    });
}

function closeReferralsModal() {
    $("#referralsModal").modal("hide");
}
