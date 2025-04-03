$(document).ready(function() {
	populateProfessionsDropdown();

	$("#skillsProfession, #expertiseProfession").on("change", function() {
		let selectedProfessionId = $(this).val();
		if (selectedProfessionId) {
			populateServiceDropdown(selectedProfessionId);
		} else {
			clearServiceDropdowns();
		}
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
		success: function(response) {
			alert(response.message);
			$("#typeOfProfession").val("");
			loadProfessions();
		},
		error: function() {
			alert("Failed to save profession");
		}
	});
}

function loadProfessions() {
	$.ajax({
		url: "api/admin/getAllTypeOfProfession",
		type: "GET",
		success: function(response) {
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
	if (!confirm("Are you sure you want to delete this profession?")) return;

	$.ajax({
		url: `api/admin/deleteTypeOfProfessionById/${id}`,
		type: "DELETE",
		success: function() {
			alert("Profession deleted successfully!");
			loadProfessions();
		},
		error: function() {
			alert("Failed to delete profession. Please try again.");
		}
	});
}


function populateProfessionsDropdown() {
	$.ajax({
		url: "api/admin/getAllTypeOfProfession", // Ensure correct API endpoint
		type: "GET",
		success: function(response) {
			console.log("API Response:", response); // Debugging: Check response structure

			let professionList = response.data || []; // Handle missing `data` property

			if (!Array.isArray(professionList)) {
				console.error("Expected an array but got:", professionList);
				return;
			}

			let dropdowns = ["#providerProfession", "#skillsProfession", "#expertiseProfession"];

			dropdowns.forEach(selector => {
				let dropdown = $(selector);
				dropdown.empty().append('<option value="">Select type of profession</option>');

				// Efficiently populate dropdowns
				let options = professionList.map(profession =>
					`<option value="${profession.id}">${profession.typeOfProfession}</option>`
				).join('');

				dropdown.append(options);
			});
		},
		error: function(xhr) {
			console.error("Error loading professions:", xhr.responseText);
			alert("Failed to load professions.");
		}
	});
}

// Ensure proffesion are loaded when the "View" button is clicked
$(document).on("click", ".view-profession-btn", function() {
	loadProfessions();
});

// Function to save the service/consultant details
function saveServiceConsultantFor() {
	let serviceOrConsultantFor = $("#providerFor").val()?.trim(); // Use correct ID and optional chaining
	let typeOfProfessionId = $("#providerProfession").val();
	let fileInput = $("#bannerImages")[0].files[0];

	if (!typeOfProfessionId) {
		alert("Please select a profession type.");
		return;
	}
	if (!serviceOrConsultantFor) {
		alert("Please enter service or consultant details.");
		return;
	}
	if (!fileInput) {
		alert("Please upload an image.");
		return;
	}

	let formData = new FormData();
	formData.append("serviceOrConsultantFor", serviceOrConsultantFor);
	formData.append("typeOfProfessionId", typeOfProfessionId);
	formData.append("image", fileInput);

	$.ajax({
		url: "api/admin/saveServiceOrConsultantFor",
		type: "POST",
		processData: false,
		contentType: false,
		data: formData,
		success: function(response) {
			alert(response.message);
			$("#providerFor").val(""); // Reset input
			$("#bannerImages").val("");
			$("#bannerImagesPreview").attr("src", "uploads/upload.jpg"); // Reset image preview
			populateProfessionsDropdown();
		},
		error: function() {
			alert("Failed to save service or consultant details.");
		}
	});
}



function fetchServices() {
	$.ajax({
		url: "api/admin/getAllServiceOrConsultantFor",
		method: "GET",
		success: function(response) {
			let tableBody = $("#serviceTableBody").empty();

			if (!response.data || response.data.length === 0) {
				tableBody.append(`<tr><td colspan="5" class="text-center">No services found.</td></tr>`);
				return;
			}

			response.data.forEach((service, index) => {
				let typeOfProfession = service.typeOfProfession ? service.typeOfProfession : "N/A";
				let providerFor = service.providerFor ? service.providerFor : "Unknown";
				let imageUrl = service.image ? `<img src="${service.image}" style="width:50px; height:50px;">` : "No Image";

				tableBody.append(`
                    <tr>
                        <td>${index + 1}</td>
                        <td>${typeOfProfession}</td>
                        <td>${providerFor}</td>
                        <td>${imageUrl}</td>
                        <td>
                            <button class="btn btn-danger btn-sm" onclick="deleteService(${service.id})">
                                <i class="fa fa-trash"></i>
                            </button>
                        </td>
                    </tr>
                `);
			});
		},
		error: function(xhr) {
			console.error("Error fetching services:", xhr.responseText);
			alert("Failed to fetch services.");
		}
	});
}


// Ensure services are loaded when the "View" button is clicked
$(document).on("click", ".view-service-btn", function() {
	fetchServices();
});


function deleteService(id) {
	if (!confirm("Are you sure you want to delete this service or consultant?")) return;

	$.ajax({
		url: `api/admin/deleteServiceOrConsultantForById/${id}`,
		method: "DELETE",
		success: function() {
			alert("Service/Consultant deleted successfully!");
			fetchServices();
		},
		error: function() {
			alert("Failed to delete service/consultant. Please try again.");
		}
	});
}


function populateServiceDropdown(selectedProfessionId) {
    $.ajax({
        url: `api/admin/getAllServiceOrConsultantForByProfession/${selectedProfessionId}`, // Ensure this API is correct
        method: "GET",
        success: function(response) {
            let serviceList = response.data;

            if (!Array.isArray(serviceList)) {
                console.error("Expected an array but got:", serviceList);
                return;
            }

            let dropdowns = [
                { selector: "#skillsProviderFor", hiddenId: "#skillsProviderForId", hiddenName: "#skillsProviderForName" },
                { selector: "#expertiseProviderFor", hiddenId: "#expertiseProviderForId", hiddenName: "#expertiseProviderForName" }
            ];

            dropdowns.forEach(({ selector, hiddenId, hiddenName }) => {
                let dropdown = $(selector);
                dropdown.empty();
                dropdown.append('<option value="">Select Provider For</option>');

                serviceList.forEach(service => {
                    dropdown.append(
                        `<option value="${service.id}" data-name="${service.providerFor}">${service.providerFor}</option>`
                    );
                });

                // Capture selection change
                dropdown.off("change").on("change", function() {
                    let selectedOption = $(this).find("option:selected");
                    let selectedId = selectedOption.val();
                    let selectedName = selectedOption.data("name");

                    $(hiddenId).val(selectedId);
                    $(hiddenName).val(selectedName);
                });
            });
        },
        error: function() {
            alert("Failed to load services");
        }
    });
}


function clearServiceDropdowns() {
	let dropdowns = ["#serviceDropdown", "#anotherServiceDropdown"];
	dropdowns.forEach(selector => {
		$(selector).empty().append('<option value="">Select Service / Consultant</option>');
	});
}

function saveSkills() {
	let typeOfProfessionId = $("#skillsProfession").val();
    let providerFor = $("#skillsProviderForName").val();
    let skillName = $("#skills").val();
    let serviceId = $("#skillsProviderForId").val(); // Assuming same dropdown

    // Validation Checks
    if (!typeOfProfessionId) {
        alert("Please select a profession type.");
        return;
    }
    if (!providerFor) {
        alert("Please enter service or consultant details.");
        return;
    }
    if (!skillName) {
        alert("Please enter a Skill.");
        return;
    }

    // Prepare JSON object in the required format
    let requestData = {
        skillName: skillName,
        providerFor: providerFor,
        typeOfProfession: { id: parseInt(typeOfProfessionId) },
        service: { id: parseInt(serviceId) }
    };

    console.log("Sending JSON:", JSON.stringify(requestData)); // Debugging log


	$.ajax({
		url: "api/admin/saveSkills",
		type: "POST",
		contentType: "application/json",
		data: JSON.stringify({ typeOfProfession }),
		success: function(response) {
			alert(response.message);
			$("#typeOfProfession").val("");
			loadProfessions();
		},
		error: function() {
			alert("Failed to save profession");
		}
	});
}


function fetchSkills() {
	$.ajax({
		url: "api/admin/getAllSkills",
		method: "GET",
		success: function(response) {
			let tableBody = $("#skillsTableBody").empty();

			if (!response.data || response.data.length === 0) {
				tableBody.append(`<tr><td colspan="5" class="text-center">No skills found.</td></tr>`);
				return;
			}

			response.data.forEach((skills, index) => {
				let typeOfProfession = skills.typeOfProfession ? skills.typeOfProfession : "N/A";
				let providerFor = skills.providerFor ? skills.providerFor : "Unknown";
				let skill = skills.skillName ? skills.skillName : "Unknown";

				tableBody.append(`
                    <tr>
                        <td>${index + 1}</td>
                        <td>${typeOfProfession}</td>
                        <td>${providerFor}</td>
                        <td>${skill}</td>
                        <td>
                            <button class="btn btn-danger btn-sm" onclick="deleteSkills(${skills.id})">
                                <i class="fa fa-trash"></i>
                            </button>
                        </td>
                    </tr>
                `);
			});
		},
		error: function(xhr) {
			console.error("Error fetching skills:", xhr.responseText);
			alert("Failed to fetch skills.");
		}
	});
}



// Ensure services are loaded when the "View" button is clicked
$(document).on("click", ".view-skills-btn", function() {
	fetchSkills();
});


function deleteSkills(id) {
	if (!confirm("Are you sure you want to delete this skill?")) return;

	$.ajax({
		url: `api/admin/deleteSkillById/${id}`,
		type: "DELETE",
		success: function() {
			alert("Skill deleted successfully!");
			loadProfessions();
		},
		error: function() {
			alert("Failed to delete skill. Please try again.");
		}
	});
}


function saveExpertise() {
	let typeOfProfession = $("#expertiseProfession").val().trim();
	let expertiseProviderFor = $("#expertiseProviderFor").val().trim();
	let expertise = $("#expertise").val();
	if (!typeOfProfession) {
		alert("Please select a profession type.");
		return;
	}
	if (!expertiseProviderFor) {
		alert("Please enter service or consultant details.");
		return;
	}
	if (!expertise) {
		alert("Please entre Expertise.");
		return;
	}

	$.ajax({
		url: "api/admin/saveTypeOfProfession",
		type: "POST",
		contentType: "application/json",
		data: JSON.stringify({ typeOfProfession }),
		success: function(response) {
			alert(response.message);
			$("#typeOfProfession").val("");
			loadProfessions();
		},
		error: function() {
			alert("Failed to save profession");
		}
	});
}


function fetchExpertise() {
	$.ajax({
		url: "api/admin/getAllExpertise",
		method: "GET",
		success: function(response) {
			let tableBody = $("#expertiseTableBody").empty();

			if (!response.data || response.data.length === 0) {
				tableBody.append(`<tr><td colspan="5" class="text-center">No skills found.</td></tr>`);
				return;
			}

			response.data.forEach((expertises, index) => {
				let typeOfProfession = expertises.typeOfProfession ? expertises.typeOfProfession : "N/A";
				let providerFor = expertises.providerFor ? expertises.providerFor : "Unknown";
				let expertise = expertises.expertiseName ? expertises.skillName : "Unknown";

				tableBody.append(`
                    <tr>
                        <td>${index + 1}</td>
                        <td>${typeOfProfession}</td>
                        <td>${providerFor}</td>
                        <td>${expertise}</td>
                        <td>
                            <button class="btn btn-danger btn-sm" onclick="deleteExpertise(${expertises.id})">
                                <i class="fa fa-trash"></i>
                            </button>
                        </td>
                    </tr>
                `);
			});
		},
		error: function(xhr) {
			console.error("Error fetching expertise:", xhr.responseText);
			alert("Failed to fetch expertise.");
		}
	});
}

// Ensure services are loaded when the "View" button is clicked
$(document).on("click", ".view-expertise-btn", function() {
	fetchExpertise();
});


function deleteExpertise(id) {
	if (!confirm("Are you sure you want to delete this expertise?")) return;

	$.ajax({
		url: `api/admin/deleteExpertiseById/${id}`,
		type: "DELETE",
		success: function() {
			alert("Expertise deleted successfully!");
			loadProfessions();
		},
		error: function() {
			alert("Failed to delete expertise. Please try again.");
		}
	});
}

function previewBannerImage() {
	let file = document.getElementById("bannerImages").files[0];
	if (file) {
		let reader = new FileReader();
		reader.onload = function(e) {
			$("#bannerImagesPreview").attr("src", e.target.result);
		};
		reader.readAsDataURL(file);
	}
}