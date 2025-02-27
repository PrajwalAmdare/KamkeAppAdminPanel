<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="ISO-8859-1" />
<title>Sidenav</title>
<link rel="stylesheet" href="css/admin.css" />
<script src="https://kit.fontawesome.com/ae73087723.js"
	crossorigin="anonymous"></script>
<link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css"
	rel="stylesheet" />
<script
	src="https://cdnjs.cloudflare.com/ajax/libs/apexcharts/3.46.0/apexcharts.min.js"></script>
<link rel="stylesheet"
	href="https://maxcdn.bootstrapcdn.com/bootstrap/4.5.2/css/bootstrap.min.css" />
<script
	src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.8/dist/umd/popper.min.js"
	integrity="sha384-I7E8VVD/ismYTF4hNIPjVp/Zjvgyol6VFvRkX/vR+Vc4jQkC+hVqc2pM8ODewa9r"
	crossorigin="anonymous"></script>
<script
	src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.min.js"
	integrity="sha384-0pUGZvbkm6XF6gxjEnlmuGrJXVbNuzT9qBBavbLwCsOGabYfZo0T0to5eqruptLy"
	crossorigin="anonymous"></script>
<link rel="stylesheet"
	href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.2/css/all.min.css"
	integrity="sha512-SnH5WK+bZxgPHs44uWIX+LLJAJ9/2PkPKZ5QiAj6Ta86w+fsb2TkcmfRyVX3pBnMFcV7oQPJkl9QevSCWr3W6A=="
	crossorigin="anonymous" referrerpolicy="no-referrer" />
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link
	href="https://fonts.googleapis.com/css2?family=Delicious+Handrawn&family=Knewave&family=Nunito:ital,wght@0,200..1000;1,200..1000&family=Outfit:wght@100..900&family=Playwrite+IN:wght@100..400&family=Playwrite+VN:wght@100..400&family=Poppins:ital,wght@0,100;0,200;0,300;0,400;0,500;0,600;0,700;0,800;0,900;1,100;1,200;1,300;1,400;1,500;1,600;1,700;1,800;1,900&family=Satisfy&display=swap"
	rel="stylesheet">
<script src="https://code.jquery.com/jquery-3.6.4.min.js"></script>
<script src="js/sidenav.js"></script>
</head>
<style>
@import
	url("https://fonts.googleapis.com/css2?family=Poppins:wght@400;600&display=swap")
	;

@import
	url("https://fonts.googleapis.com/css2?family=Alegreya:ital,wght@0,400..900;1,400..900&display=swap")
	;
</style>
<body>

	<div class="left closed" id="sidebar">
		<ul class="tree">

			<li id="have-dropdown" style="list-style: none">
				<div class="module-div module-div-with-dropdown">
					<i class="fa-regular fa-folder icon-orange"></i> <span
						class="module-text">Subscription</span> <span
						class="dropdown-indicator"> <i class="fas fa-chevron-down"></i>
						<i class="fas fa-chevron-up" style="display: none;"></i>
					</span>
				</div>
				<ul class="nested">
					<li><a href="blank">Select Plans</a></li>
					<li><a href="">Update Plans</a></li>
				</ul>
			</li>


			<li id="have-dropdown" style="list-style: none">
				<div class="module-div module-div-with-dropdown">
					<i class="fa-brands fa-wpforms icon-red"></i> <span
						class="module-text">Form</span> <span class="dropdown-indicator">
						<i class="fas fa-chevron-down"></i> <i class="fas fa-chevron-up"
						style="display: none;"></i>
					</span>
				</div>
				<ul class="nested">
					<li>Section 2.1</li>
					<li>Section 2.2</li>
					<li>Section 2.3</li>
				</ul>
			</li>
			<li style="list-style: none">
				<div class="module-div">
					<i class="fa-solid fa-table icon-blue"></i> <span
						class="module-text">Table</span>
				</div>
			</li>
			<li style="list-style: none">
				<div class="module-div">
					<i class="fa-solid fa-chart-column icon-purple"></i> <span
						class="module-text">Charts</span>
				</div>
			</li>
			<li style="list-style: none">
				<div class="module-div">
					<i class="fa-solid fa-gem icon-green"></i> <span
						class="module-text">Icon</span>
				</div>
			</li>

			<li style="list-style: none">
				<div class="module-div">
					<i class="fa-solid fa-table icon-skyblue"></i> <span
						class="module-text">Table</span>
				</div>
			</li>

			<li id="have-dropdown" style="list-style: none">
				<div class="module-div module-div-with-dropdown">
					<i class="fa-regular fa-folder icon-pink"></i> <span
						class="module-text">Document</span> <span
						class="dropdown-indicator"> <i class="fas fa-chevron-down"></i>
						<i class="fas fa-chevron-up" style="display: none;"></i>
					</span>
				</div>
				<ul class="nested">
					<li>Section 1.1</li>
					<li>Section 1.2</li>
				</ul>
			</li>

			<li style="list-style: none">
				<div class="module-div">
					<i class="fa-solid fa-table icon-skyblue"></i> <span
						class="module-text">Table</span>
				</div>
			</li>

			<li style="list-style: none">
				<div class="module-div">
					<i class="fa-solid fa-gem icon-green"></i> <span
						class="module-text">Icon</span>
				</div>
			</li>

		</ul>
	</div>

	<script>
           
            function toggleNested(event) {
                const sidebar = document.getElementById('sidebar');
                if (sidebar.classList.contains('closed')) {
                    return;
                }

                const currentNested = event.currentTarget.querySelector('.nested');
                const allNested = document.querySelectorAll('.nested');


                allNested.forEach(nested => {
                    if (nested !== currentNested && nested.classList.contains('active')) {
                        nested.classList.remove('active');
                        const moduleText = nested.parentNode.querySelector('.module-text');
                        moduleText.classList.remove('active');
                        const dropdownIndicator = nested.parentNode.querySelector('.dropdown-indicator');
                        dropdownIndicator.querySelector('.fa-chevron-down').style.display = 'inline-block';
                        dropdownIndicator.querySelector('.fa-chevron-up').style.display = 'none';
                        nested.style.maxHeight = '0';
                        nested.style.opacity = 0;
                    }
                });


                if (currentNested) {
                    currentNested.classList.toggle('active');
                    const moduleText = event.currentTarget.querySelector('.module-text');
                    const dropdownIndicator = event.currentTarget.querySelector('.dropdown-indicator');
                    if (currentNested.classList.contains('active')) {
                        moduleText.classList.add('active');
                        dropdownIndicator.querySelector('.fa-chevron-down').style.display = 'none';
                        dropdownIndicator.querySelector('.fa-chevron-up').style.display = 'inline-block';
                        currentNested.style.maxHeight = currentNested.scrollHeight + 'px';
                        currentNested.style.opacity = 1;
                    } else {
                        moduleText.classList.remove('active');
                        dropdownIndicator.querySelector('.fa-chevron-down').style.display = 'inline-block';
                        dropdownIndicator.querySelector('.fa-chevron-up').style.display = 'none';
                        currentNested.style.maxHeight = '0';
                        currentNested.style.opacity = 0;
                    }
                }
            }

            function resetDropdownIndicators() {
                const sidebar = document.getElementById('sidebar');
                const nestedLists = document.querySelectorAll('.nested');
                nestedLists.forEach(nested => {
                    nested.classList.remove('active');
                    nested.style.maxHeight = '0';
                    nested.style.opacity = 0;
                    const moduleText = nested.parentNode.querySelector('.module-text');
                    moduleText.classList.remove('active');
                    const dropdownIndicator = nested.parentNode.querySelector('.dropdown-indicator');
                    dropdownIndicator.querySelector('.fa-chevron-down').style.display = 'inline-block';
                    dropdownIndicator.querySelector('.fa-chevron-up').style.display = 'none';
                });
            }

            function updateModuleTextDisplay() {
                const sidebar = document.getElementById('sidebar');
                const moduleTexts = document.querySelectorAll('.module-text');
                moduleTexts.forEach(text => {
                    text.style.display = sidebar.classList.contains('closed') ? 'none' : 'inline';
                });
            }

            function updateNestedVisibility() {
                const sidebar = document.getElementById('sidebar');
                const nestedLists = document.querySelectorAll('.nested');
                nestedLists.forEach(nested => {
                    if (sidebar.classList.contains('closed')) {
                        nested.classList.remove('active');
                    }
                });
            }

            function updateIconSize() {
                const sidebar = document.getElementById('sidebar');
                const icons = document.querySelectorAll('.module-div i');
                const iconSize = sidebar.classList.contains('closed') ? '25px' : '20px';
                icons.forEach(icon => {
                    icon.style.fontSize = iconSize;
                });
            }

            document.addEventListener('DOMContentLoaded', function () {
                const sidebar = document.getElementById('sidebar');
                const content = document.getElementById('content');
                sidebar.classList.add('closed');
                content.classList.add('closed');
                updateModuleTextDisplay();
                updateNestedVisibility();
                updateIconSize();
                resetDropdownIndicators();
            });

            document.querySelectorAll('.tree li').forEach(item => {
                item.addEventListener('click', toggleNested);
            });

            document.querySelectorAll('.nested li').forEach(item => {
                item.addEventListener('click', function (event) {
                    event.stopPropagation();
                });
            });      
            </script>
</body>
</html>
