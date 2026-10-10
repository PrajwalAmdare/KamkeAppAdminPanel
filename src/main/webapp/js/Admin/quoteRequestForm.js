//Ayush
$(document).ready(function() {
	// Fetch professions dynamically to ensure correct DB IDs are used
	$.ajax({
		url: "api/admin/getAllTypeOfProfession",
		type: "GET",
		success: function(response) {
			if (response.status === "success" && response.data) {
				let serviceProviderId = null;
				let consultantId = null;
				response.data.forEach(p => {
					if (p.typeOfProfession === "Service Provider") serviceProviderId = p.id;
					if (p.typeOfProfession === "Consultant") consultantId = p.id;
				});
				
				if (serviceProviderId) {
					$("#workIsForProfession").html(`<option value="${serviceProviderId}">Service Provider</option>`);
					$("#installationWorkProfession").html(`<option value="${serviceProviderId}">Service Provider</option>`);
					$("#repairingWorkProfession").html(`<option value="${serviceProviderId}">Service Provider</option>`);
				}
				if (consultantId) {
					$("#consultancyProfession").html(`<option value="${consultantId}">Consultant</option>`);
				}

				let selectedProfessionId = $("#workIsForProfession").val();
				let consultancyProfessionId = $("#consultancyProfession").val();
				
				if (selectedProfessionId) {
					populateServiceWorkIsFor(selectedProfessionId);
					populateServiceInstallationWork(selectedProfessionId);
					populateServiceRepairingWork(selectedProfessionId);
				}
				if (consultancyProfessionId) {
					populateServiceConsultancy(consultancyProfessionId);
				}
			}
		},
		error: function() {
			console.error("Failed to load professions");
		}
	});
});

//Ayush
function populateServiceWorkIsFor(selectedProfessionId) {
	$.ajax({
		url: `api/admin/getAllServiceOrConsultantForByProfession/${selectedProfessionId}`, // Ensure this API is correct
		type: "GET",
		success: function(response) {
			let serviceList = response.data;

			if (!Array.isArray(serviceList)) {
				console.error("Expected an array but got:", serviceList);
				return;
			}

			let dropdowns = [
				{ selector: "#workIsForProviderFor", hiddenId: "#workIsForProviderForId", hiddenName: "#workIsForProviderForName" }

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

//Ayush
function populateServiceInstallationWork(selectedProfessionId) {
	$.ajax({
		url: `api/admin/getAllServiceOrConsultantForByProfession/${selectedProfessionId}`, // Ensure this API is correct
		type: "GET",
		success: function(response) {
			let serviceList = response.data;

			if (!Array.isArray(serviceList)) {
				console.error("Expected an array but got:", serviceList);
				return;
			}

			let dropdowns = [
				{ selector: "#installationWorkProviderFor", hiddenId: "#installationWorkProviderForId", hiddenName: "#installationWorkProviderForName" }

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

function populateServiceRepairingWork(selectedProfessionId) {
	$.ajax({
		url: `api/admin/getAllServiceOrConsultantForByProfession/${selectedProfessionId}`, // Ensure this API is correct
		type: "GET",
		success: function(response) {
			let serviceList = response.data;

			if (!Array.isArray(serviceList)) {
				console.error("Expected an array but got:", serviceList);
				return;
			}

			let dropdowns = [
				{ selector: "#repairingWorkProviderFor", hiddenId: "#repairingWorkProviderForId", hiddenName: "#repairingWorkProviderForName" }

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

function populateServiceConsultancy(selectedProfessionId) {
	$.ajax({
		url: `api/admin/getAllServiceOrConsultantForByProfession/${selectedProfessionId}`, // Ensure this API is correct
		type: "GET",
		success: function(response) {
			let serviceList = response.data;

			if (!Array.isArray(serviceList)) {
				console.error("Expected an array but got:", serviceList);
				return;
			}

			let dropdowns = [
				{ selector: "#consultancyProviderFor", hiddenId: "#consultancyProviderForId", hiddenName: "#consultancyProviderForName" }

			];

			dropdowns.forEach(({ selector, hiddenId, hiddenName }) => {
				let dropdown = $(selector);
				dropdown.empty();
				dropdown.append('<option value="">Select Consultant For</option>');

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

function clearServiceWorkIsFor() {
	$("#workIsForProfession")
		.empty()
		.append('<option value="">Select type of profession</option><option value="1">Service Provider</option>');

	$("#workIsForProviderForId").val("");
	$("#workIsForProviderForName").val("");
}

function saveWorkIsFor() {
	let typeOfProfession = $("#workIsForProfession").val().trim();
	let providerFor = $("#workIsForProviderForName").val().trim();
	let workIsForName = $("#workIsFor").val();
	let serviceId = $("#workIsForProviderForId").val();
	if (!typeOfProfession) {
		alert("Please select a profession type.");
		return;
	}
	if (!providerFor || !serviceId) {
		alert("Please enter service or consultant details.");
		return;
	}
	if (!workIsForName) {
		alert("Please entre Work Is For.");
		return;
	}

	let requestData = {
		workIsForName: workIsForName,
		providerFor: providerFor,
		typeOfProfession: { id: parseInt(typeOfProfession) },
		service: { id: parseInt(serviceId) }
	};

	$.ajax({
		url: "api/admin/saveWorkIsFor",
		type: "POST",
		contentType: "application/json",
		data: JSON.stringify(requestData),
		success: function(response) {
			alert(response.message);			
			$("#workIsFor").val("");
		},
		error: function(xhr) {
			const message = xhr.responseJSON && xhr.responseJSON.message;
			alert(message || `Failed to save Work Is For (HTTP ${xhr.status})`);
		}
	});
}

function saveInstallmentWork() {
	let typeOfProfession = $("#installationWorkProfession").val().trim();
	let providerFor = $("#installationWorkProviderForName").val().trim();
	let installationWorkName = $("#installationWork").val();
	let serviceId = $("#installationWorkProviderForId").val();
	if (!typeOfProfession) {
		alert("Please select a profession type.");
		return;
	}
	if (!providerFor || !serviceId) {
		alert("Please enter service or consultant details.");
		return;
	}
	if (!installationWorkName) {
		alert("Please entre Installation Work.");
		return;
	}

	let requestData = {
		installationWorkName: installationWorkName,
		providerFor: providerFor,
		typeOfProfession: { id: parseInt(typeOfProfession) },
		service: { id: parseInt(serviceId) }
	};

	$.ajax({
		url: "api/admin/saveInstallationWork",
		type: "POST",
		contentType: "application/json",
		data: JSON.stringify(requestData),
		success: function(response) {
			alert(response.message);
			$("#installationWork").val("");
			
		},
		error: function(xhr) {
			const message = xhr.responseJSON && xhr.responseJSON.message;
			alert(message || `Failed to save Installation Work (HTTP ${xhr.status})`);
		}
	});
}

function saveRepairingWork() {
	let typeOfProfession = $("#repairingWorkProfession").val().trim();
	let providerFor = $("#repairingWorkProviderForName").val().trim();
	let repairingWorkName = $("#repairingWork").val();
	let serviceId = $("#repairingWorkProviderForId").val();
	if (!typeOfProfession) {
		alert("Please select a profession type.");
		return;
	}
	if (!providerFor || !serviceId) {
		alert("Please enter service or consultant details.");
		return;
	}
	if (!repairingWorkName) {
		alert("Please entre Repairing Work.");
		return;
	}

	let requestData = {
		repairingWorkName: repairingWorkName,
		providerFor: providerFor,
		typeOfProfession: { id: parseInt(typeOfProfession) },
		service: { id: parseInt(serviceId) }
	};

	$.ajax({
		url: "api/admin/saveRepairingWork",
		type: "POST",
		contentType: "application/json",
		data: JSON.stringify(requestData),
		success: function(response) {
			alert(response.message);
			$("#repairingWork").val("");
			
		},
		error: function(xhr) {
			const message = xhr.responseJSON && xhr.responseJSON.message;
			alert(message || `Failed to save Repairing Work (HTTP ${xhr.status})`);
		}
	});
}

function saveConsultancy() {
	let typeOfProfession = $("#consultancyProfession").val().trim();
	let providerFor = $("#consultancyProviderForName").val().trim();
	let consultancyName = $("#consultancy").val();
	let serviceId = $("#consultancyProviderForId").val();
	if (!typeOfProfession) {
		alert("Please select a profession type.");
		return;
	}
	if (!providerFor || !serviceId) {
		alert("Please enter service or consultant details.");
		return;
	}
	if (!consultancyName) {
		alert("Please entre Consultancy.");
		return;
	}

	let requestData = {
		consultancyName: consultancyName,
		providerFor: providerFor,
		typeOfProfession: { id: parseInt(typeOfProfession) },
		service: { id: parseInt(serviceId) }
	};

	$.ajax({
		url: "api/admin/saveConsultancy",
		type: "POST",
		contentType: "application/json",
		data: JSON.stringify(requestData),
		success: function(response) {
			alert(response.message);
			$("#consultancy").val("");
			
		},
		error: function(xhr) {
			const message = xhr.responseJSON && xhr.responseJSON.message;
			alert(message || `Failed to save Consultancy (HTTP ${xhr.status})`);
		}
	});
}

$(document).on("click", ".view-workisfor-btn", function() {
	fetchWorkIsFor();
});

$(document).on("click", ".view-installationWork-btn", function() {
	fetchInstallmentWork();
});

$(document).on("click", ".view-repairingWork-btn", function() {
	fetchRepairingWork();
});

$(document).on("click", ".view-consultancy-btn", function() {
	fetchConsultancy();
});

function fetchWorkIsFor() {
	$.ajax({
		url: "api/admin/getAllWorkIsFor",
		method: "GET",
		success: function(response) {
			let tableBody = $("#workIsForTableBody").empty();

			if (!response.data || response.data.length === 0) {
				tableBody.append(`<tr><td colspan="5" class="text-center">No Data found.</td></tr>`);
				return;
			}

			response.data.forEach((work, index) => {
				let typeOfProfession = work.typeOfProfession ? work.typeOfProfession : "N/A";
				let providerFor = work.providerFor ? work.providerFor : "Unknown";
				let workIsForName = work.workIsForName ? work.workIsForName : "Unknown";

				tableBody.append(`
                    <tr>
                        <td>${index + 1}</td>
                        <td>${typeOfProfession}</td>
                        <td>${providerFor}</td>
                        <td>${workIsForName}</td>
                        <td>
                            <button class="btn btn-danger btn-sm" onclick="deleteWorkIsFor(${work.id})">
                                <i class="fa fa-trash"></i>
                            </button>
                        </td>
                    </tr>
                `);
			});
		},
		error: function(xhr) {
			console.error("Error fetching Work Is For:", xhr.responseText);
			alert("Failed to fetch Work Is For.");
		}
	});
}

function fetchInstallmentWork() {
	$.ajax({
		url: "api/admin/getAllInstallmentWork",
		method: "GET",
		success: function(response) {
			let tableBody = $("#installationWorkTableBody").empty();

			if (!response.data || response.data.length === 0) {
				tableBody.append(`<tr><td colspan="5" class="text-center">No Data found.</td></tr>`);
				return;
			}

			response.data.forEach((work, index) => {
				let typeOfProfession = work.typeOfProfession ? work.typeOfProfession : "N/A";
				let providerFor = work.providerFor ? work.providerFor : "Unknown";
				let installationWorkName = work.installationWorkName ? work.installationWorkName : "Unknown";

				tableBody.append(`
                    <tr>
                        <td>${index + 1}</td>
                        <td>${typeOfProfession}</td>
                        <td>${providerFor}</td>
                        <td>${installationWorkName}</td>
                        <td>
                            <button class="btn btn-danger btn-sm" onclick="deleteInstallmentWork(${work.id})">
                                <i class="fa fa-trash"></i>
                            </button>
                        </td>
                    </tr>
                `);
			});
		},
		error: function(xhr) {
			console.error("Error fetching Installment Work:", xhr.responseText);
			alert("Failed to fetch Installment Work.");
		}
	});
}

function fetchRepairingWork() {
	$.ajax({
		url: "api/admin/getAllRepairingWork",
		method: "GET",
		success: function(response) {
			let tableBody = $("#repairingWorkTableBody").empty();

			if (!response.data || response.data.length === 0) {
				tableBody.append(`<tr><td colspan="5" class="text-center">No Data found.</td></tr>`);
				return;
			}

			response.data.forEach((work, index) => {
				let typeOfProfession = work.typeOfProfession ? work.typeOfProfession : "N/A";
				let providerFor = work.providerFor ? work.providerFor : "Unknown";
				let repairingWorkName = work.repairingWorkName ? work.repairingWorkName : "Unknown";

				tableBody.append(`
                    <tr>
                        <td>${index + 1}</td>
                        <td>${typeOfProfession}</td>
                        <td>${providerFor}</td>
                        <td>${repairingWorkName}</td>
                        <td>
                            <button class="btn btn-danger btn-sm" onclick="deleteRepairingWork(${work.id})">
                                <i class="fa fa-trash"></i>
                            </button>
                        </td>
                    </tr>
                `);
			});
		},
		error: function(xhr) {
			console.error("Error fetching Repairing Work:", xhr.responseText);
			alert("Failed to fetch Repairing Work.");
		}
	});
}

function fetchConsultancy() {
	$.ajax({
		url: "api/admin/getAllConsultancy",
		method: "GET",
		success: function(response) {
			let tableBody = $("#consultancyTableBody").empty();

			if (!response.data || response.data.length === 0) {
				tableBody.append(`<tr><td colspan="5" class="text-center">No Data found.</td></tr>`);
				return;
			}

			response.data.forEach((consultant, index) => {
				let typeOfProfession = consultant.typeOfProfession ? consultant.typeOfProfession : "N/A";
				let providerFor = consultant.providerFor ? consultant.providerFor : "Unknown";
				let consultancyName = consultant.consultancyName ? consultant.consultancyName : "Unknown";

				tableBody.append(`
                    <tr>
                        <td>${index + 1}</td>
                        <td>${typeOfProfession}</td>
                        <td>${providerFor}</td>
                        <td>${consultancyName}</td>
                        <td>
                            <button class="btn btn-danger btn-sm" onclick="deleteConsultancy(${consultant.id})">
                                <i class="fa fa-trash"></i>
                            </button>
                        </td>
                    </tr>
                `);
			});
		},
		error: function(xhr) {
			console.error("Error fetching Consultancy:", xhr.responseText);
			alert("Failed to fetch Consultancy.");
		}
	});
}

function deleteWorkIsFor(id) {
	if (!confirm("Are you sure you want to delete this Work Is For?")) return;

	$.ajax({
		url: `api/admin/deleteWorkIsForById/${id}`,
		type: "DELETE",
		success: function() {
			alert("Work Is For deleted successfully!");
			fetchWorkIsFor();
		},
		error: function() {
			alert("Failed to delete Work Is For. Please try again.");
		}
	});
}

function deleteInstallmentWork(id) {
	if (!confirm("Are you sure you want to delete this Installment Work?")) return;

	$.ajax({
		url: `api/admin/deleteInstallmentWorkById/${id}`,
		type: "DELETE",
		success: function() {
			alert("Installment Work deleted successfully!");
			fetchInstallmentWork();
		},
		error: function() {
			alert("Failed to delete Installment Work. Please try again.");
		}
	});
}

function deleteRepairingWork(id) {
	if (!confirm("Are you sure you want to delete this Repairing Work??")) return;

	$.ajax({
		url: `api/admin/deleteRepairingWorkById/${id}`,
		type: "DELETE",
		success: function() {
			alert("Repairing Work deleted successfully!");
			fetchRepairingWork();
		},
		error: function() {
			alert("Failed to delete Repairing Work. Please try again.");
		}
	});
}

function deleteConsultancy(id) {
	if (!confirm("Are you sure you want to delete this Consultancy??")) return;

	$.ajax({
		url: `api/admin/deleteConsultancyById/${id}`,
		type: "DELETE",
		success: function() {
			alert("Consultancy deleted successfully!");
			fetchConsultancy();
		},
		error: function() {
			alert("Failed to delete Consultancy. Please try again.");
		}
	});
}

function searchWorkIsFor() {
	let input = document.getElementById("searchWorkIsFor").value.toLowerCase();
	let rows = document.querySelectorAll("#workIsForTableBody tr");

	rows.forEach(row => {
		let text = row.innerText.toLowerCase();
		row.style.display = text.includes(input) ? "" : "none";
	});
}

function searchInstallmentWork() {
	let input = document.getElementById("searchInstallmentWork").value.toLowerCase();
	let rows = document.querySelectorAll("#installationWorkTableBody tr");

	rows.forEach(row => {
		let text = row.innerText.toLowerCase();
		row.style.display = text.includes(input) ? "" : "none";
	});
}

function searchRepairingWork() {
	let input = document.getElementById("searchRepairingWork").value.toLowerCase();
	let rows = document.querySelectorAll("#repairingWorkTableBody tr");

	rows.forEach(row => {
		let text = row.innerText.toLowerCase();
		row.style.display = text.includes(input) ? "" : "none";
	});
}

function searchConsultancy() {
	let input = document.getElementById("searchConsultancy").value.toLowerCase();
	let rows = document.querySelectorAll("#consultancyTableBody tr");

	rows.forEach(row => {
		let text = row.innerText.toLowerCase();
		row.style.display = text.includes(input) ? "" : "none";
	});
}
