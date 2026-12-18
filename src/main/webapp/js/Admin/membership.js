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

       function setSelectValue($select, rawValue) {
    const target = rawValue == null ? "" : String(rawValue).trim();
    if (!target) {
        $select.val("");
        return;
    }
    const matchingOption = $select.find("option").filter(function () {
        return $(this).val().trim().toLowerCase() === target.toLowerCase();
    }).first();
    if (matchingOption.length) {
        $select.val(matchingOption.val());
        return;
    }
    $select.append($("<option></option>").attr("value", target).text(target));
    $select.val(target);
}

       function resetMembershipForm() {
    $("#membershipForm")[0].reset();
    $("#planId").val("");
    $("#membershipFormTitle").text("Create New Plan");
    $("#savePlanBtn").html('<i class="bi bi-save me-2"></i> Save Plan');
    $("#cancelEditBtn").hide();
}

       function saveMembershipPlan() {
    let planId = $("#planId").val(); // Get hidden field ID

    let plan = {
        id: planId ? parseInt(planId, 10) : null, // Null for new entry, else update
        planFor: ($("#planFor").val() || "").trim(),
        planName: ($("#planName").val() || "").trim(),
        description: ($("#description").val() || "").trim(),
        price: parseFloat($("#price").val()), // Ensure price is a float
        durationInDays: parseInt($("#durationInDays").val(), 10) // Ensure it's an integer
    };

    // Validation check
    if (!plan.planFor || !plan.planName || isNaN(plan.price) || plan.price < 0
            || isNaN(plan.durationInDays) || plan.durationInDays < 0) {
        alert("Please select Plan For, Plan Name, Price, and Duration correctly.");
        return;
    }

    $.ajax({
        type: "POST",
        url: "api/admin/saveOrUpdateMembershipPlan",
        contentType: "application/json",
        data: JSON.stringify(plan),
        success: function (response) {
            if (response && response.status && response.status !== "success") {
                alert(response.message || "Failed to save plan.");
                return;
            }
            alert((response && response.message) || "Plan saved successfully!");
            resetMembershipForm();
            loadMembershipPlans(); // Reload table
        },
        error: function (xhr) {
            const message = xhr.responseJSON && xhr.responseJSON.message;
            alert(message || `Failed to save plan (HTTP ${xhr.status}).`);
        }
    });
}

        
     // Populate form for editing
       function editPlan(id) {
    $.get(`api/admin/getMembershipPlanById/${id}`, function (response) {
        if (response.status === "success" && response.data) {
            let plan = response.data;
            $("#planId").val(plan.id);
            setSelectValue($("#planFor"), plan.planFor);
            setSelectValue($("#planName"), plan.planName);
            $("#description").val(plan.description || "");
            $("#price").val(plan.price);
            $("#durationInDays").val(plan.durationInDays);
            $("#membershipFormTitle").text(`Edit Plan #${plan.id}`);
            $("#savePlanBtn").html('<i class="bi bi-save me-2"></i> Update Plan');
            $("#cancelEditBtn").show();
            const formEl = document.getElementById("membershipForm");
            if (formEl && formEl.scrollIntoView) {
                formEl.scrollIntoView({ behavior: "smooth", block: "start" });
            }
        } else {
            alert((response && response.message) || "Membership plan not found.");
        }
    }).fail(function (xhr) {
        const message = xhr.responseJSON && xhr.responseJSON.message;
        alert(message || `Failed to fetch membership plan (HTTP ${xhr.status}).`);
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
                    },
                    error: function (xhr) {
                        const message = xhr.responseJSON && xhr.responseJSON.message;
                        alert(message || `Failed to delete plan (HTTP ${xhr.status}).`);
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