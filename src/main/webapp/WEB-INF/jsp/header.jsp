
<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
pageEncoding="ISO-8859-1"%>
<!DOCTYPE html>
<html>
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <script
      src="https://kit.fontawesome.com/ae73087723.js"
      crossorigin="anonymous"
    ></script>
    <link
      href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css"
      rel="stylesheet"
    />
    <script src="https://cdnjs.cloudflare.com/ajax/libs/apexcharts/3.46.0/apexcharts.min.js"></script>
    <link
      rel="stylesheet"
      href="https://cdn.jsdelivr.net/npm/bootstrap@4.0.0/dist/css/bootstrap.min.css"
      integrity="sha384-Gn5384xqQ1aoWXA+058RXPxPg6fy4IWvTNh0E263XmFcJlSAwiGgFAW/dAiS6JXm"
      crossorigin="anonymous"
    />
    <link
      rel="stylesheet"
      href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css"
    />
    <title>Header</title>
    <link rel="stylesheet" href="css/admin.css" />
  </head>
  <body>
    <header id="header" class="header fixed-top d-flex align-items-center">
      <!-- Logo Section -->
      <div class="d-flex align-items-center justify-content-between">
        <a href="index" class="logo d-flex align-items-center">
          <img src="https://admin.kamke.in/uploads/kamkelogo.jpg"/>
        </a>
        <i class="bi bi-list toggle-sidebar-btn"></i>
      </div>
      
      <div class="d-flex align-items-center d-xl-none ms-auto mr-3">
        <i class="bi bi-search toggle-search-btn" style="font-size: 20px; cursor: pointer; color: #012970;"></i>
      </div>

      <!-- Search Bar -->
      <div class="search-bar">
        <form
          onsubmit="return false;"
          class="search-form d-flex align-items-center"
        >
          <input
            type="text"
            name="query"
            id="headerSearchBox"
            placeholder="Universal Search..."
            title="Search anywhere on this page"
            list="searchSuggestions"
            autocomplete="off"
          />
          <datalist id="searchSuggestions"></datalist>
          <button type="button" title="Search">
            <i class="bi bi-search"></i>
          </button>
        </form>
      </div>
    </header>
  </body>
  
  <script>
  const handleToggleSidebar = () => {
	document.body.classList.toggle('toggle-sidebar');
  }
  
  document.addEventListener('DOMContentLoaded', () => {
	const toggleSidebarBtn = document.querySelector('.toggle-sidebar-btn');
	if (toggleSidebarBtn) {
	  toggleSidebarBtn.addEventListener('click', handleToggleSidebar);
	}
	
	const toggleSearchBtn = document.querySelector('.toggle-search-btn');
	if (toggleSearchBtn) {
	  toggleSearchBtn.addEventListener('click', () => {
		document.querySelector('.search-bar').classList.toggle('search-bar-show');
	  });
	}
	
	// Universal Table Search Logic for Header Search Bar
    const headerSearch = document.getElementById('headerSearchBox');
    const datalist = document.getElementById('searchSuggestions');
    
    if (headerSearch && datalist) {
        
        // 1. Populate Auto-Suggestions from Table Data
        setTimeout(() => {
            const suggestionSet = new Set();
            const rows = document.querySelectorAll('table tbody tr');
            
            rows.forEach(row => {
                const cells = row.querySelectorAll('td');
                // Extract text from columns 2, 3, and 4 (usually Name, Email, Phone)
                cells.forEach((cell, index) => {
                    if (index >= 1 && index <= 3) {
                        const text = cell.textContent.trim();
                        if (text && text.length > 2 && text.length < 50) {
                            suggestionSet.add(text);
                        }
                    }
                });
            });

            // Append unique suggestions to datalist
            suggestionSet.forEach(text => {
                const option = document.createElement('option');
                option.value = text;
                datalist.appendChild(option);
            });
        }, 500); // Slight delay to ensure tables are fully rendered

        // 2. Filter Table Logic
        const filterTable = function() {
            const term = this.value.toLowerCase();
            const rows = document.querySelectorAll('table tbody tr');
            rows.forEach(row => {
                const text = row.textContent.toLowerCase();
                row.style.display = text.includes(term) ? '' : 'none';
            });
        };

        // Listen to both typing and clicking a suggestion
        headerSearch.addEventListener('keyup', filterTable);
        headerSearch.addEventListener('input', filterTable);
    }
  });
</script>
</html>
