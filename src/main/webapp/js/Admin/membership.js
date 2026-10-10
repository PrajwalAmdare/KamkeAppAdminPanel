/**
 * 
 */
 $(document).ready(function () {
            loadMembershipPlans();

            // Handle form submission
            $("#membershipForm").submit(function (event) {
                event.preventDefault();
                saveMembershipPlan();
            });
        });

        function loadMembershipPlans() {
            $.get("api/admin/getAllMembershipPlans", function (response) {
                let tableContent = "";

                // Check if response is valid and contains data
                if (response.data && response.data.length > 0) {
                    response.data.forEach(plan => {
                        tableContent += `
                            <tr>
                                <td class="text-center fw-bold text-secondary">#${plan.id}</td>
                                <td><span class="badge bg-light text-dark border">${plan.planFor}</span></td>
                                <td class="fw-bold">${plan.planName}</td>
                                <td><small>${plan.description}</small></td>
                                <td class="text-success fw-bold">₹${plan.price}</td>
                                <td>${plan.durationInDays === 0 ? "Unlimited" : plan.durationInDays + " Days"}</td>
                                <td class="text-center">
									<button onclick="editPlan(${plan.id})" class="btn btn-sm btn-light text-primary mx-1 rounded-circle" title="Edit">
										<i class="bi bi-pencil-square"></i>
									</button>
									<button onclick="deletePlan(${plan.id})" class="btn btn-sm btn-light text-danger mx-1 rounded-circle" title="Delete">
										<i class="bi bi-trash"></i>
									</button>
                                </td>
                            </tr>`;
                    });
                } else {
                    tableContent = "<tr><td colspan='7'>No membership plans found.</td></tr>";
                }

                // Insert the generated table rows into the table body
                $("#tableBody").html(tableContent);
            }).fail(function () {
                alert("Failed to fetch membership plans. Please try again.");
            });
        }

       function saveMembershipPlan() {
    let planId = $("#planId").val(); // Get hidden field ID

    let plan = {
        id: planId ? parseInt(planId) : null, // Null for new entry, else update
        planFor: $("#planFor").val(), // Fixed selector
        planName: $("#planName").val(),
        description: $("#description").val(),
        price: parseFloat($("#price").val()), // Ensure price is a float
        durationInDays: parseInt($("#durationInDays").val()) // Ensure it's an integer
    };

    // Validation check
    if (!plan.planFor || !plan.planName || !plan.description || isNaN(plan.price) || isNaN(plan.durationInDays)) {
        alert("Please fill in all fields correctly.");
        return;
    }

    $.ajax({
        type: "POST",
        url: "api/admin/saveOrUpdateMembershipPlan",
        contentType: "application/json",
        data: JSON.stringify(plan),
        success: function (response) {
            alert(response.message || "Plan saved successfully!"); // Show success message
            $("#membershipForm")[0].reset(); // Reset form
            $("#planId").val(""); // Clear hidden ID field
            loadMembershipPlans(); // Reload table
        },
        error: function () {
            alert("Failed to save plan. Please try again.");
        }
    });
}

        
     // Populate form for editing
       function editPlan(id) {
    $.get(`api/admin/getMembershipPlanById/${id}`, function (response) {
        if (response.status === "success" && response.data) {
            let plan = response.data;
            $("#planId").val(plan.id);
            $("#planFor").val(plan.planFor); // Set dropdown value
            $("#planName").val(plan.planName);
            $("#description").val(plan.description);
            $("#price").val(plan.price);
            $("#durationInDays").val(plan.durationInDays);
        } else {
            alert("Membership plan not found.");
        }
    }).fail(function () {
        alert("Failed to fetch membership plan.");
    });
}


        function deletePlan(id) {
            if (confirm("Are you sure you want to delete this plan?")) {
                $.ajax({
                    type: "DELETE",
                    url: `api/admin/deleteMembershipPlanById/${id}`,
                    success: function () {
                        alert("Plan deleted successfully!");
                        loadMembershipPlans();
                    }
                });
            }
        }

        function searchTable() {
            let input = document.getElementById("searchBox").value.toLowerCase();
            let rows = document.querySelectorAll("#membershipTable tbody tr");

            rows.forEach(row => {
                let text = row.textContent.toLowerCase();
                row.style.display = text.includes(input) ? "" : "none";
            });
        }