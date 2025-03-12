document.addEventListener("DOMContentLoaded", function () {
    fetch("/api/admin/getStatusCountsOnDashboard")
        .then(response => response.json())
        .then(data => {
            if (data.status === "success") {
                const counts = data.data;
                console.log("data "+counts.totalSellers);
                document.getElementById("totalSellers").textContent = counts.totalSellers;
                document.getElementById("activeSellers").textContent = counts.activeSellers;
                document.getElementById("inactiveSellers").textContent = counts.inactiveSellers;
                
                document.getElementById("totalServiceProviders").textContent = counts.totalServiceProviders;
                document.getElementById("activeServiceProviders").textContent = counts.activeServiceProviders;
                document.getElementById("inactiveServiceProviders").textContent = counts.inactiveServiceProviders;
                
                document.getElementById("totalManufacturers").textContent = counts.totalManufacturers;
                document.getElementById("activeManufacturers").textContent = counts.activeManufacturers;
                document.getElementById("inactiveManufacturers").textContent = counts.inactiveManufacturers;
                
                document.getElementById("totalCustomer").textContent = counts.totalCustomer;
            }
        })
        .catch(error => console.error("Error fetching data:", error));
});
