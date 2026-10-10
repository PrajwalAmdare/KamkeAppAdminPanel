const searchIcon = document.getElementById("searchIcon");

        function openModal() {
            document.getElementById("searchModal").style.display = "block";
        }

        function closeModal() {
            document.getElementById("searchModal").style.display = "none";
        }


        if (searchIcon) {
            searchIcon.addEventListener("click", function () {
                const isInputVisible = window.getComputedStyle(document.querySelector(".top-search-div input")).display !== "none";
                if (!isInputVisible) {
                    openModal();
                }
            });
        }


        function openModal() {
            document.getElementById("searchModal").style.display = "block";
        }

        function closeModal() {
            document.getElementById("searchModal").style.display = "none";
        }


        window.onclick = function (event) {
            if (event.target == document.getElementById("searchModal")) {
                closeModal();
            }
        };


        function clickSidebar() {
            const sidebar = document.getElementById('sidebar');
            const content = document.getElementById('content');
            const isSmallScreen = window.innerWidth <= 700;

            sidebar.classList.toggle('closed');


            if (sidebar.classList.contains('closed')) {
                resetDropdownIndicators();
            }

            updateModuleTextDisplay();
            updateNestedVisibility();
            updateIconSize();
        }

 
		
		
		

