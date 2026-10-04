document.addEventListener("DOMContentLoaded", function() {
	fetchCustomerData();
});

function fetchCustomerData() {
	fetch("api/admin/getAllCustomers") // Replace with your actual API URL
		.then(response => response.json())
		.then(data => {
			if (data.status === "success") {
				populateTable(data.data);
			} else {
				console.error("Error fetching data:", data.message);
			}
		})
		.catch(error => console.error("Error:", error));
}

function populateTable(customers) {
	const tableBody = document.getElementById("tableBody");
	tableBody.innerHTML = ""; // Clear previous entries

	customers.forEach((customer, index) => {
		let dateStr = customer.createdAt ? new Date(customer.createdAt).toLocaleString() : "N/A";
		let row = `
            <tr>
                <th scope="row">${index + 1}</th>
                <td>${dateStr}</td>
                <td>${customer.username}</td>
                <td>${customer.name}</td>
                <td>${customer.mobileNo}</td>
                <td>${customer.email}</td>
                <td>${customer.address}</td>
                <td>
                    <button type="button" class="action-btns" style="border:none;" onclick="deleteCustomer(${customer.id})">
                        <i class="fa-solid fa-trash" style="color: red;"></i>
                    </button>
                </td>               
            </tr>
        `;
		tableBody.innerHTML += row;
	});
}
// Function to handle manufacturer deletion
function deleteCustomer(id) {
    if (confirm("Are you sure you want to delete this customer?")) {
        fetch(`api/admin/deleteCustomer/${id}`, {
            method: "DELETE"
        })
        .then(response => response.json())
        .then(data => {
            alert(data.message);
            fetchCustomerData(); // Refresh the table after deletion
        })
        .catch(error => console.error("Error:", error));
    }
}
function searchTable() {
            let input = document.getElementById("searchBox").value.toLowerCase();
            let rows = document.querySelectorAll("#customer tbody tr");

            rows.forEach(row => {
                let text = row.textContent.toLowerCase();
                row.style.display = text.includes(input) ? "" : "none";
            });
        }