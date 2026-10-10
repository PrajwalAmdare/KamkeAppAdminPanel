$(document).ready(function() {
    loadProvidersAnalytics();
    loadBrandAnalytics();
});

function loadProvidersAnalytics() {
    $.get("api/admin/countProvidersByService", function(response) {
        let tableContent = "";
        
        if (response.status === "success" && response.data && response.data.length > 0) {
            response.data.forEach(item => {
                tableContent += `
                    <tr>
                        <td class="fw-bold">${item.serviceName}</td>
                        <td class="text-center"><span class="badge bg-info text-dark border">${item.count} Providers</span></td>
                    </tr>`;
            });
        } else {
            tableContent = "<tr><td colspan='2' class='text-center text-muted'>No providers data found.</td></tr>";
        }
        
        $("#providersBody").html(tableContent);
    }).fail(function() {
        $("#providersBody").html("<tr><td colspan='2' class='text-center text-danger'>Failed to load data.</td></tr>");
    });
}

function loadBrandAnalytics() {
    $.get("api/admin/getBrandAndSellerAnalytics", function(response) {
        let tableContent = "";
        
        if (response.status === "success" && response.data && response.data.brands.length > 0) {
            
            $("#totalBrandsBadge").text(response.data.totalBrands + " Total Brands");
            
            response.data.brands.forEach(item => {
                tableContent += `
                    <tr>
                        <td class="fw-bold text-primary">${item.brand}</td>
                        <td class="text-center">${item.brandListings}</td>
                        <td class="text-center"><span class="badge bg-success border">${item.sellerCount} Sellers</span></td>
                    </tr>`;
            });
        } else {
            tableContent = "<tr><td colspan='3' class='text-center text-muted'>No brand data found.</td></tr>";
        }
        
        $("#brandsBody").html(tableContent);
    }).fail(function() {
        $("#brandsBody").html("<tr><td colspan='3' class='text-center text-danger'>Failed to load data.</td></tr>");
    });
}
