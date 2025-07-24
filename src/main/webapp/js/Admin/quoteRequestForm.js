$(document).ready(function() {

	$("#workIsForProfession, #expertiseProfession, #repairingWorkProfession").on("change", function() {
		let selectedProfessionId = $(this).val();
		if (selectedProfessionId) {
			populateServiceDropdown(selectedProfessionId);
		} else {
			clearServiceDropdowns();
		}
	});
	$("#consultancyProfession").on("change", function() {
		let selectedProfessionId = $(this).val();
		if (selectedProfessionId) {
			populateServiceDropdown1(selectedProfessionId);
		} else {
			clearServiceDropdowns();
		}
	});
});

function populateServiceDropdown(selectedProfessionId) {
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
				{ selector: "#workIsForProviderFor", hiddenId: "#workIsForProviderForId", hiddenName: "#workIsForProviderForName" },
				{ selector: "#installationWorkProviderFor", hiddenId: "#installationWorkProviderForId", hiddenName: "#installationWorkProviderForName" },
				{ selector: "#repairingWorkProviderFor", hiddenId: "#repairingWorkProviderForId", hiddenName: "#repairingWorkProviderForName" },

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

function populateServiceDropdown1(selectedProfessionId) {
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
