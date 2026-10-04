<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Registered Seller</title>

<link rel="stylesheet"
      href="https://cdn.jsdelivr.net/npm/bootstrap@4.5.3/dist/css/bootstrap.min.css">
<link rel="stylesheet"
      href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
<style>
 body {
   font-family: Arial, Helvetica, sans-serif;
   background: #f4f4f4;
   padding: 20px;
 }
 .action-btns {
   border: none;
   background: transparent;
 }
 .datatable thead {
   position: sticky;
   top: 0;
   left: 0;
   background-color: #f8f9fa;
   z-index: 1;
 }
</style>
</head>
<body>
 <jsp:include page="sidenav.jsp"/>
 <jsp:include page="header.jsp"/>

 <main id="main" class="main">
  <div class="pagetitle">
   <h1>Registered Seller</h1>
   <nav>
    <ol class="breadcrumb">
      <li class="breadcrumb-item">
        <a href="index"><i class="fa-solid fa-store" style="font-size:25px"></i></a>
      </li>
      <li class="breadcrumb-item action">Registered Seller</li>
    </ol>
   </nav>

   <!-- Search (same layout as other pages) -->
   <div class="row">
    <div class="col-lg-3">
      <div class="d-flex flex-column formFields">
        <input type="text" id="searchBox" class="form-control"
               placeholder="Search in Registered Seller" onkeyup="searchTable()">
      </div>
    </div>
   </div>

   <!-- Table area in dashboard/card like others -->
   <div class="dashboard mt-5">
    <div class="row">
      <div class="col-lg-12">
        <div class="card recent-sales overflow-auto">
          <div class="card-body p-0" style="height:500px; width:100%; overflow:auto">
            <table class="table table-borderless datatable" id="verifiedSellerTable">
              <thead class="table-light">
                <tr>
                  <th>Sr No</th>
                  <th>User Name</th>
                  <th>Name</th>
                  <th>Mobile</th>
                  <th>Email</th>
                  <th>Address</th>
                  <th style="min-width: 150px;">Signup At</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody id="tableBody">
                <tr><td colspan="7" class="text-center">Loading data...</td></tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
   </div>
  </div>

  <!-- Seller details modal -->
  <div class="modal fade" id="sellerModal" tabindex="-1">
   <div class="modal-dialog modal-lg">
    <div class="modal-content">
     <div class="modal-header">
      <h5 class="modal-title">Seller Details</h5>
      <button type="button" class="close" data-dismiss="modal" onclick="closeModal()">&times;</button>
     </div>
     <div class="modal-body">
       <div class="row">
         <div class="col-md-6">
           <label>User Name:</label>
           <input id="username" class="form-control" disabled>
         </div>
         <div class="col-md-6">
           <label>Name:</label>
           <input id="name" class="form-control" disabled>
         </div>
         <div class="col-md-6">
           <label>Mobile:</label>
           <input id="mobileNo" class="form-control" disabled>
         </div>
         <div class="col-md-6">
           <label>Email:</label>
           <input id="email" class="form-control" disabled>
         </div>
         <div class="col-md-6">
           <label>Seller Type:</label>
           <input id="sellerType" class="form-control" disabled>
         </div>
         <div class="col-md-6">
           <label>Shop Name:</label>
           <input id="shopName" class="form-control" disabled>
         </div>
         <div class="col-md-6">
           <label>Shop Open Time:</label>
           <input id="shopOpen" class="form-control" disabled>
         </div>
         <div class="col-md-6">
           <label>Shop Close Time:</label>
           <input id="shopClose" class="form-control" disabled>
         </div>
         <div class="col-md-12">
           <label>Address:</label>
           <textarea id="address" rows="2" class="form-control" disabled></textarea>
         </div>
       </div>
     </div>
     <div class="modal-footer">
       <button id="deleteBtn" class="btn btn-danger">Delete</button>
       <button class="btn btn-secondary" onclick="closeModal()">Close</button>
     </div>
    </div>
   </div>
  </div>
 </main>

<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@4.5.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="js/Admin/activeSeller.js"></script>
</body>
</html>
