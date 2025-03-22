$(document).ready(function () {
        loadProfessions();
        $(".view-service-btn").on("click", function () {
            fetchServices();
        });
    });

    function saveProfession() {
        let typeOfProfession = $("#typeOfProfession").val().trim();
        if (!typeOfProfession) {
            alert("Please enter a profession type.");
            return;
        }

        $.ajax({
            url: "api/admin/saveTypeOfProfession",
            type: "POST",
            contentType: "application/json",
            data: JSON.stringify({ typeOfProfession }),
            success: function (response) {
                alert(response.message);
                $("#typeOfProfession").val("");
                loadProfessions();
            },
            error: function () {
                alert("Failed to save profession");
            }
        });
    }

    function loadProfessions() {
        $.ajax({
            url: "api/admin/getAllTypeOfProfession",
            type: "GET",
            success: function (response) {
                let tableBody = $("#tableBody").empty();
                response.data.forEach((type, index) => {
                    tableBody.append(`
                        <tr>
                            <td>${index + 1}</td>
                            <td>${type.typeOfProfession}</td>
                            <td>
                                <button class="btn btn-danger btn-sm" onclick="deleteProfession(${type.id})">
                                    <i class="fa fa-trash"></i>
                                </button>
                            </td>
                        </tr>
                    `);
                });
            }
        });
    }

    function deleteProfession(id) {
        if (!confirm("Are you sure?")) return;

        $.ajax({
            url: `api/admin/deleteTypeOfProfessionById/${id}`,
            type: "DELETE",
            success: function () {
                alert("Deleted successfully");
                loadProfessions();
            }
        });
    }

    function fetchServices() {
        $.ajax({
            url: "api/admin/getAllServiceOrConsultantFor",
            method: "GET",
            success: function (response) {
                let tableBody = $("#serviceTableBody").empty();
                response.data.forEach((service, index) => {
                    let imageUrl = service.image ? `<img src="${service.image}" style="width:50px; height:50px;">` : "No Image";
                    tableBody.append(`
                        <tr>
                            <td>${index + 1}</td>
                            <td>${service.typeOfProfession.typeOfProfession}</td>
                            <td>${service.serviceOrConsultantFor}</td>
                            <td>${imageUrl}</td>
                            <td>
                                <button class="btn btn-danger btn-sm" onclick="deleteService(${service.id})">
                                    <i class="fa fa-trash"></i>
                                </button>
                            </td>
                        </tr>
                    `);
                });
            }
        });
    }

    function deleteService(id) {
        if (!confirm("Are you sure?")) return;

        $.ajax({
            url: `api/admin/deleteServiceOrConsultantForById/${id}`,
            method: "DELETE",
            success: function () {
                alert("Deleted successfully");
                fetchServices();
            }
        });
    }

    function previewBannerImage() {
        let file = document.getElementById("bannerImages").files[0];
        if (file) {
            let reader = new FileReader();
            reader.onload = function (e) {
                $("#bannerImagesPreview").attr("src", e.target.result);
            };
            reader.readAsDataURL(file);
        }
    }