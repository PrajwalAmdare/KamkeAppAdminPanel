<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Unverified Seller</title>

<link rel="stylesheet"
      href="https://cdn.jsdelivr.net/npm/bootstrap@4.5.3/dist/css/bootstrap.min.css">
<link rel="stylesheet"
      href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
<style>
 body{font-family:Arial,Helvetica,sans-serif;background:#f4f4f4;padding:20px}
 .action-btns{border:none;background:transparent}
 .datatable thead{position:sticky;top:0;left:0}
</style>
</head>
<body>
 <jsp:include page="sidenav.jsp"/>
 <jsp:include page="header.jsp"/>

 <main class="main">
  <div class="pagetitle">
   <h1>Unverified Seller</h1>
   <nav>
    <ol class="breadcrumb">
      <li class="breadcrumb-item"><a href="index"><i class="fa-solid fa-store" style="font-size:25px"></i></a></li>
      <li class="breadcrumb-item">Unverified Seller</li>
    </ol>
   </nav>

   <div class="row">
    <div class="col-lg-3">
      <input type="text" id="searchBox" class="form-control"
             placeholder="Search in Verified Sellers" onkeyup="searchTable()">
    </div>
   </div>

   <div class="card mt-4">
    <div class="card-body p-0" style="height:500px;overflow:auto">
     <table class="table table-borderless datatable" id="unverifiedSellerTable">
       <thead class="table-light">
         <tr>
          <th>Sr No</th><th>User Name</th><th>Name</th><th>Mobile</th>
          <th>Email</th><th>Address</th><th>Actions</th>
         </tr>
       </thead>
       <tbody id="tableBody">
         <tr><td colspan="7" class="text-center">Loading data...</td></tr>
       </tbody>
     </table>
    </div>
   </div>
  </div>

  <!-- Seller details modal -->
  <div class="modal fade" id="sellerModal" tabindex="-1">
   <div class="modal-dialog modal-lg">
    <div class="modal-content">
     <div class="modal-header">
      <h5 class="modal-title">Seller Details</h5>
      <button type="button" class="close" data-dismiss="modal" onclick="closeModal()">&times;</button>
     </div>
     <div class="modal-body">
       <div class="row">
         <div class="col-md-6"><label>User Name:</label><input id="username" class="form-control" disabled></div>
         <div class="col-md-6"><label>Name:</label><input id="name" class="form-control" disabled></div>
         <div class="col-md-6"><label>Mobile:</label><input id="mobileNo" class="form-control" disabled></div>
         <div class="col-md-6"><label>Email:</label><input id="email" class="form-control" disabled></div>
         <div class="col-md-6"><label>Seller Type:</label><input id="sellerType" class="form-control" disabled></div>
         <div class="col-md-6"><label>Shop Name:</label><input id="shopName" class="form-control" disabled></div>
         <div class="col-md-6"><label>Shop Open Time:</label><input id="shopOpen" class="form-control" disabled></div>
         <div class="col-md-6"><label>Shop Close Time:</label><input id="shopClose" class="form-control" disabled></div>
         <div class="col-md-12"><label>Address:</label><textarea id="address" rows="2" class="form-control" disabled></textarea></div>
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
<script src="js/Admin/inactiveSeller.js"></script>
</body>
</html>
