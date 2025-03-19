document.addEventListener("DOMContentLoaded", function () {
    fetchSellerData();
});

function fetchSellerData() {
    fetch("/api/admin/getAllSellers") // Replace with your actual API URL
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

function populateTable(seller) {
    const tableBody = document.getElementById("tableBody");
    tableBody.innerHTML = ""; // Clear previous entries

    seller.forEach((seller, index) => {
        let row = `
            <tr>
                <th scope="row">${index + 1}</th>
                <td>${seller.username}</td>
                <td>${seller.name}</td>
                <td>${seller.mobileNo}</td>
                <td>${seller.email}</td>
                <td>${seller.address}</td>
                <td>${seller.sellerType}</td>
                <td>${seller.shopName}</td>
                <td>${seller.shopOpenTime}</td>
                <td>${seller.shopCloseTime}</td>
                <td>
                    <button type="button" class="action-btns" style="border:none;"  onclick="deleteSeller(${seller.id})">
                        <i class="fa-solid fa-trash" style="color: red;"></i>
                    </button>
                </td>
            </tr>
        `;
        tableBody.innerHTML += row;
    });
}

// Function to handle manufacturer deletion
function deleteSeller(id) {
    if (confirm("Are you sure you want to delete this seller?")) {
        fetch(`/api/admin/deleteSeller/${id}`, {
            method: "DELETE"
        })
        .then(response => response.json())
        .then(data => {
            alert(data.message);
            fetchSellerData(); // Refresh the table after deletion
        })
        .catch(error => console.error("Error:", error));
    }
}

 function searchTable() {
            let input = document.getElementById("searchBox").value.toLowerCase();
            let rows = document.querySelectorAll("#seller tbody tr");

            rows.forEach(row => {
                let text = row.textContent.toLowerCase();
                row.style.display = text.includes(input) ? "" : "none";
            });
        }
