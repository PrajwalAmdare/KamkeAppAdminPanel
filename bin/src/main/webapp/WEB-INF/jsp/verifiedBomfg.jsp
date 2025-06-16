<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>BO/Mfg Form</title>

<!-- Bootstrap CSS -->
<link rel="stylesheet"
    href="https://cdn.jsdelivr.net/npm/bootstrap@4.5.3/dist/css/bootstrap.min.css"
    crossorigin="anonymous">
<script src="https://code.jquery.com/jquery-3.5.1.min.js"
    crossorigin="anonymous"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@4.5.3/dist/js/bootstrap.bundle.min.js"
    crossorigin="anonymous"></script>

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

.modal-content {
    margin-top: 20px;
}

.data-container {
    height: 500px;
    overflow-y: scroll;
}

.action-btns {
    border: none;
    outline: none;
    background-color: transparent;
}

button:focus {
    outline: none;
    border: none;
}
</style>
</head>

<body>
    <jsp:include page="sidenav.jsp"></jsp:include>
    <jsp:include page="header.jsp"></jsp:include>
    <main id="main" class="main">
        <div class="pagetitle">
            <h1>Verified Brand Owner / Manufacturer</h1>
            <nav>
                <ol class="breadcrumb">
                    <li class="breadcrumb-item"><a href="index"> 
                        <i class="fa-solid fa-industry" style="font-size: 25px;"></i>
                    </a></li>
                    <li class="breadcrumb-item action">Verified Brand Owner / Manufacturer</li>
                </ol>
            </nav>

            <div class="dashboard mt-5">
                <div class="row">
                    <div class="col-lg-12">
                        <div class="card recent-sales overflow-auto">
                            <div class="card-body p-0" style="height: 500px; width: 100%; overflow: auto">
                                <table class="table table-borderless datatable" id="membershipTable">
                                    <thead class="table-light" style="position: sticky; top: 0; left: 0">
                                        <tr style="font-family: 'Poppins', sans-serif">
                                            <th>Sr.no</th>
                                            <th>BO/MFG Name</th>
                                            <th>Contact No</th>
                                            <th>Brand Name</th>
                                            <th>Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody id="tableBody">
                                        <!-- Data will be loaded dynamically -->
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Modal for Viewing Details -->
            <div class="modal fade bd-example-modal-lg" tabindex="-1" role="dialog" aria-labelledby="myLargeModalLabel" aria-hidden="true">
                <div class="modal-dialog modal-lg">
                    <div class="modal-content">
                        <h2 style="margin: auto; margin-top: 20px; margin-bottom: 20px;">Manufacturer Details</h2>

                        <div class="data-container p-4">
                            <div class="row">
                                <div class="col-lg-6">
                                    <div class="d-flex flex-column formFields">
                                        <label>BO/MFG Name</label>
                                        <input type="text" id="modalName" class="form-control" disabled />
                                    </div>
                                </div>

                                <div class="col-lg-6">
                                    <div class="d-flex flex-column formFields">
                                        <label>Brand Name</label>
                                        <input type="text" id="modalBrand" class="form-control" disabled />
                                    </div>
                                </div>

                                <div class="col-lg-6 mt-3">
                                    <div class="d-flex flex-column formFields">
                                        <label>Contact No</label>
                                        <input type="text" id="modalMobile" class="form-control" disabled />
                                    </div>
                                </div>
                            </div>
                        </div>

                        <div class="modal-footer">
                            <button type="button" class="btn btn-secondary" data-dismiss="modal">Close</button>
                        </div>

                    </div>
                </div>
            </div>

        </div>
    </main>

    <script src="js/Admin/listOfManufacturers.js"></script>
</body>
</html>
