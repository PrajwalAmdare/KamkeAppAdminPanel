<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Paid BO/Mfg</title>

  <!-- Bootstrap CSS -->
  <link rel="stylesheet"
        href="https://cdn.jsdelivr.net/npm/bootstrap@4.5.3/dist/css/bootstrap.min.css">
  <!-- Font Awesome -->
  <link rel="stylesheet"
        href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">

  <style>
    body {
      font-family: Arial, sans-serif;
      background-color: #f4f4f4;
      padding: 20px;
    }
    .action-button {
      display: flex;
      gap: 10px;
    }
    .datatable thead {
      position: sticky;
      top: 0;
      background-color: #f8f9fa;
      z-index: 1;
    }
    .action-btns {
      border: none;
      background-color: transparent;
    }
  </style>
</head>
<body>

  <jsp:include page="sidenav.jsp" />
  <jsp:include page="header.jsp" />

  <main id="main" class="main">
    <div class="pagetitle">
      <h1>Paid BO/Mfg</h1>
      <nav>
        <ol class="breadcrumb">
          <li class="breadcrumb-item">
            <a href="index"><i class="fa-solid fa-industry" style="font-size: 25px;"></i></a>
          </li>
          <li class="breadcrumb-item action">Paid BO/Mfg</li>
        </ol>
      </nav>

      <!-- Search (same layout as other pages) -->
      <div class="row">
        <div class="col-lg-3">
          <div class="d-flex flex-column formFields">
            <input type="text"
                   id="searchBox"
                   class="form-control"
                   placeholder="Search Manufacturer..."
                   onkeyup="searchTable()">
          </div>
        </div>
      </div>

      <!-- Table area wrapped in dashboard/card like other pages -->
      <div class="dashboard mt-5">
        <div class="row">
          <div class="col-lg-12">
            <div class="card recent-sales overflow-auto">
              <div class="card-body p-0" style="height: 500px; width: 100%; overflow: auto;">
                <table class="table table-borderless datatable" id="unverifiedManufacturerTable">
                  <thead class="table-light">
                    <tr>
                      <th>Sr. No</th>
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
                    <tr>
                      <td colspan="7" class="text-center">Loading data...</td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        </div>
      </div>

    </div>

    <!-- Manufacturer Details Modal -->
    <div class="modal fade" id="manufacturerModal" tabindex="-1" role="dialog">
      <div class="modal-dialog modal-lg" role="document">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">Manufacturer Details</h5>
            <button type="button" class="close" data-dismiss="modal" onclick="closeModal()">&times;</button>
          </div>
          <div class="modal-body">
            <div class="row">
              <div class="col-md-6">
                <label>Username:</label>
                <input type="text" id="username" class="form-control" disabled>
              </div>
              <div class="col-md-6">
                <label>Name:</label>
                <input type="text" id="name" class="form-control" disabled>
              </div>
              <div class="col-md-6">
                <label>Mobile No:</label>
                <input type="text" id="mobileNo" class="form-control" disabled>
              </div>
              <div class="col-md-6">
                <label>Email:</label>
                <input type="email" id="email" class="form-control" disabled>
              </div>
              <div class="col-md-12">
                <label>Address:</label>
                <textarea id="address" class="form-control" rows="2" disabled></textarea>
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

  <!-- Scripts -->
  <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
  <script src="https://cdn.jsdelivr.net/npm/bootstrap@4.5.3/dist/js/bootstrap.bundle.min.js"></script>
  <script src="js/Admin/unverifiedManufacturer.js"></script>
</body>
</html>
