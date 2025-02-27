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
    <title>Admin Dashboard</title>
    <link rel="stylesheet" href="css/admin.css" />
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.2/css/all.min.css"
        integrity="sha512-SnH5WK+bZxgPHs44uWIX+LLJAJ9/2PkPKZ5QiAj6Ta86w+fsb2TkcmfRyVX3pBnMFcV7oQPJkl9QevSCWr3W6A=="
        crossorigin="anonymous" referrerpolicy="no-referrer" />
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link
        href="https://fonts.googleapis.com/css2?family=Delicious+Handrawn&family=Knewave&family=Nunito:ital,wght@0,200..1000;1,200..1000&family=Outfit:wght@100..900&family=Playwrite+IN:wght@100..400&family=Playwrite+VN:wght@100..400&family=Poppins:ital,wght@0,100;0,200;0,300;0,400;0,500;0,600;0,700;0,800;0,900;1,100;1,200;1,300;1,400;1,500;1,600;1,700;1,800;1,900&family=Satisfy&display=swap"
        rel="stylesheet">
        <script src="js/adminscript.js"></script>
  </head>
  
  <body>
    
            <div class="top">
                <div class="top-left">
                    <div class="top-btn-div">
                        <i class="fa-solid fa-bars" onclick="clickSidebar()"></i>
                    </div>
                    <div class="top-search-icon-div">
                        <i class="fa-solid fa-magnifying-glass" id="searchIcon" style="color: #007bff;"></i>
                    </div>
                    <div class="top-heading-div">
                        <h2><a href="dashboard"> AdminDashboard</a></h2>
                    </div>
                    <div class="top-search-div">
                        <input type="text" id="searchInput" placeholder="search........">

                        <span class="magnifying">
                            <i class="fa-solid fa-magnifying-glass" style="color: #248AFD;"></i>
                            <!-- hidden  -->
                        </span>

                    </div>
                </div>
                <div class="top-right">

                    <div class="top-bell-msg-span">

                        <div class="top-bell-div">
                            <span class="icon"><i class="fa-solid fa-bell" style="color: #248AFD"></i></span>
                            <span class="badge">5</span>
                           
                        </div>

                        <div class="top-msg-div drop">
                            <span class="icon"><i class="fa-regular fa-message" style="color: #248AFD; "></i></span>
                            <span class="badge">5</span>
                        </div>

                    </div>
                    <div class="top-profile-div">
                        <span class="profile-span">
                            <img src="uploads/profile.png">
                            <!-- <span class="badge">5</span> -->
                        </span>
                        <div class="dropdown">
                            <i class="fas fa-chevron-down"></i>
                            <div class="dropdown-content">
                                <a href="#">Link 1</a>
                                <a href="#">Link 2</a>
                                <a href="#">Link 3</a>
                            </div>
                        </div>
                    </div>
                </div>
            </div>


            <div id="searchModal" class="search-modal">
                <div class="search-modal-content">
                    <span class="close" onclick="closeModal()">&times;</span>
                    <input type="text" placeholder="Search...">
                </div>
            </div>
        

  </body>
</html>
