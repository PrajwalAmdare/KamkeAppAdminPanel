$(document).ready(function () {
    // 🔹 Save Qualification
    $("#savebtn").click(function (event) {
        event.preventDefault();
        var formData = {
            qualificationName: $("#qualificationName").val(),
        };

        if (!formData.qualificationName) {
            alert("Qualification name cannot be empty!");
            return;
        }

        ajaxPost("/KAMKEAPP/api/admin/saveQualification", formData, "Qualification saved successfully!");
    });

    // 🔹 View Qualifications
    $("#viewbtn").click(function () {
        fetchData("/KAMKEAPP/api/admin/getQualification", "#tableBody", function (data, tableBodySelector) {
            var tableBody = $(tableBodySelector);
            tableBody.empty();
            $.each(data, function (index, qualification) {
                var row = `<tr>
                    <th scope="row">${qualification.id}</th>
                    <td>${qualification.qualificationName}</td>
                    <td class="action-button">
                        <button class="action-btns delete-btn" data-id="${qualification.id}">
                            <i class="fa-solid fa-trash" style="color: red;"></i>
                        </button>
                    </td>
                </tr>`;
                tableBody.append(row);
            });
        });
    });

    // 🔹 Delete Qualification
    $(document).on("click", ".delete-btn", function () {
        var qualificationId = $(this).data("id");
        if (confirm("Are you sure you want to delete this qualification?")) {
            ajaxDelete(
                "/KAMKEAPP/api/admin/deleteQualification/" + qualificationId,
                "Qualification deleted successfully!",
                function () {
                    $("#viewbtn").click(); // Refresh the table
                }
            );
        }
    });

    // 🔹 Save Membership
    $("#memberservice").click(function (event) {
        event.preventDefault();
        var formData = {
            membershipType: $("#membershipType").val(),
        };

        if (!formData.membershipType) {
            alert("Membership type cannot be empty!");
            return;
        }

        ajaxPost("/KAMKEAPP/api/admin/saveSpecificRegistrationMaster", formData, "Membership saved successfully!");
    });

    // 🔹 View Memberships
    $("#memberserviceview").click(function () {
        fetchData("/KAMKEAPP/api/admin/getSpecificRegistrationMaster", "#tableBody1", function (data, tableBodySelector) {
            var tableBody = $(tableBodySelector);
            tableBody.empty();
            $.each(data, function (index, membership) {
                var row = `<tr>
                    <th scope="row">${membership.id}</th>
                    <td>${membership.membershipType}</td>
                    <td class="action-button">
                        <button class="action-btns delete-btn1" data-id="${membership.id}">
                            <i class="fa-solid fa-trash" style="color: red;"></i>
                        </button>
                    </td>
                </tr>`;
                tableBody.append(row);
            });
        });
    });

    // 🔹 Delete Membership
    $(document).on("click", ".delete-btn1", function () {
        var membershipId = $(this).data("id");
        if (confirm("Are you sure you want to delete this membership?")) {
            ajaxDelete(
                "/KAMKEAPP/api/admin/deleteSpecificRegistrationMaster/" + membershipId,
                "Membership deleted successfully!",
                function () {
                    $("#memberserviceview").click(); // Refresh the table
                }
            );
        }
    });

    // 🔹 Save Seller Type
    $("#sellersave").click(function (event) {
        event.preventDefault();
        var formData = {
            sellerType: $("#sellerType").val(),
        };

        if (!formData.sellerType) {
            alert("Seller type cannot be empty!");
            return;
        }

        ajaxPost("/KAMKEAPP/api/admin/saveSellerType", formData, "Seller type saved successfully!");
    });

    // 🔹 View Seller Types
    $("#sellerview").click(function () {
        fetchData("/KAMKEAPP/api/admin/getSellerType", "#tableBody2", function (data, tableBodySelector) {
            var tableBody = $(tableBodySelector);
            tableBody.empty();
            $.each(data, function (index, sellerType) {
                var row = `<tr>
                    <th scope="row">${sellerType.id}</th>
                    <td>${sellerType.sellerType}</td>
                    <td class="action-button">
                        <button class="action-btns delete-btn2" data-id="${sellerType.id}">
                            <i class="fa-solid fa-trash" style="color: red;"></i>
                        </button>
                    </td>
                </tr>`;
                tableBody.append(row);
            });
        });
    });

    // 🔹 Delete Seller Type
    $(document).on("click", ".delete-btn2", function () {
        var sellerId = $(this).data("id");
        if (confirm("Are you sure you want to delete this seller type?")) {
            ajaxDelete(
                "/KAMKEAPP/api/admin/deleteSellerType/" + sellerId,
                "Seller type deleted successfully!",
                function () {
                    $("#sellerview").click(); // Refresh the table
                }
            );
        }
    });

    // 🔹 Reusable AJAX POST Function
    function ajaxPost(url, formData, successMessage) {
        $.ajax({
            type: "POST",
            contentType: "application/json",
            url: url,
            data: JSON.stringify(formData),
            datatype: "application/json",
            success: function (data) {
                if (data) {
                    alert(successMessage);
                    location.reload();
                }
                console.log(data);
            },
            error: function (error) {
                console.log("Error:", error);
                alert("Something went wrong! Please try again.");
            }
        });
    }

    // 🔹 Reusable AJAX GET Function
    function fetchData(url, tableBodySelector, successCallback) {
        $.ajax({
            type: "GET",
            url: url,
            dataType: "json",
            success: function (response) {
                if (response.status === "success") {
                    console.log(response);
                    successCallback(response.data, tableBodySelector);
                } else {
                    alert("Error: " + response.message);
                }
            },
            error: function () {
                alert("Failed to load data.");
            }
        });
    }

    // 🔹 Reusable AJAX DELETE Function
    function ajaxDelete(url, successMessage, refreshCallback) {
        $.ajax({
            type: "DELETE",
            url: url,
            success: function (response) {
                if (response.status === "success") {
                    alert(successMessage);
                    refreshCallback();
                } else {
                    alert("Error: " + response.message);
                }
            },
            error: function () {
                alert("Failed to delete.");
            }
        });
    }
});