document.addEventListener("DOMContentLoaded", function () {
    fetchManufacturerData();
});

function fetchManufacturerData() {
    fetch("/api/admin/getAllManufacturers") // Replace with your actual API URL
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

function populateTable(manufacturers) {
    const tableBody = document.getElementById("tableBody");
    tableBody.innerHTML = ""; // Clear previous entries

    manufacturers.forEach((manufacturer, index) => {
        let row = `
            <tr>
                <th scope="row">${index + 1}</th>
                <td>${manufacturer.username}</td>
                <td>${manufacturer.name}</td>
                <td>${manufacturer.mobileNo}</td>
                <td>${manufacturer.email}</td>
                <td>${manufacturer.address}</td>
                <td>
                    <button type="button" class="action-btns" style="border:none;" onclick="deleteManufacturer(${manufacturer.id})">
                        <i class="fa-solid fa-trash" style="color: red;"></i>
                    </button>
                </td>
            </tr>
        `;
        tableBody.innerHTML += row;
    });
}

// Function to handle manufacturer deletion
function deleteManufacturer(id) {
    if (confirm("Are you sure you want to delete this manufacturer?")) {
        fetch(`/api/admin/deleteManufacturer/${id}`, {
            method: "DELETE"
        })
        .then(response => response.json())
        .then(data => {
            alert(data.message);
            fetchManufacturerData(); // Refresh the table after deletion
        })
        .catch(error => console.error("Error:", error));
    }
}
 function searchTable() {
            let input = document.getElementById("searchBox").value.toLowerCase();
            let rows = document.querySelectorAll("#Bo/Mfg tbody tr");

            rows.forEach(row => {
                let text = row.textContent.toLowerCase();
                row.style.display = text.includes(input) ? "" : "none";
            });
        }