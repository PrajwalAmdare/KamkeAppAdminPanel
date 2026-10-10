document.addEventListener("DOMContentLoaded", function () {
    fetch("api/admin/getStatusCountsOnDashboard")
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
    // Fetch Provider Analytics
    fetch("api/admin/providerAnalytics")
        .then(response => response.json())
        .then(data => {
            const tbody = document.getElementById("providerAnalyticsBody");
            tbody.innerHTML = "";
            if (data && data.length > 0) {
                data.forEach(item => {
                    tbody.innerHTML += `<tr><td>${item.service || 'N/A'}</td><td>${item.count}</td></tr>`;
                });
            } else {
                tbody.innerHTML = `<tr><td colspan="2" class="text-center">No data available</td></tr>`;
            }
        })
        .catch(error => console.error("Error fetching provider analytics:", error));

    // Fetch Seller Analytics
    fetch("api/admin/sellerAnalytics")
        .then(response => response.json())
        .then(response => {
            const tbody = document.getElementById("sellerAnalyticsBody");
            const totalListedBrands = document.getElementById("totalListedBrands");
            tbody.innerHTML = "";
            if (response.status === "success" && response.data) {
                const data = response.data;
                totalListedBrands.textContent = `${data.totalBrands} brands`;
                if (Array.isArray(data.brands) && data.brands.length > 0) {
                    data.brands.forEach(item => {
                        tbody.innerHTML += `<tr><td>${item.brand || 'N/A'}</td><td>${item.brandListings}</td><td>${item.sellerCount}</td></tr>`;
                    });
                } else {
                    tbody.innerHTML = `<tr><td colspan="3" class="text-center">No brands listed</td></tr>`;
                }
            } else {
                tbody.innerHTML = `<tr><td colspan="3" class="text-center">No data available</td></tr>`;
            }
        })
        .catch(error => {
            document.getElementById("sellerAnalyticsBody").innerHTML = `<tr><td colspan="3" class="text-center text-danger">Error fetching brand analytics</td></tr>`;
            console.error("Error fetching seller analytics:", error);
        });
});
