<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Verified Service Providers</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@4.5.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
    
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
        .data-container {
            height: 500px;
            overflow-y: auto;
        }
        .action-btns {
            border: none;
            outline: none;
            background-color: transparent;
        }
    </style>
</head>
<body>
    <jsp:include page="sidenav.jsp"></jsp:include>
    <jsp:include page="header.jsp"></jsp:include>
    
    <main id="main" class="main">
        <div class="pagetitle">
            <h1>List of Verified Service Providers</h1>
            <nav>
                <ol class="breadcrumb">
                    <li class="breadcrumb-item"><a href="index"><i class="fa-brands fa-servicestack" style="font-size: 25px;"></i></a></li>
                    <li class="breadcrumb-item action">Verified Service Providers</li>
                </ol>
            </nav>

            <div class="dashboard mt-5">
                <div class="row">
                    <div class="col-lg-12">
                        <div class="card recent-sales overflow-auto">
                            <div class="card-body p-0" style="height: 500px; width: 100%; overflow: auto">
                                <table class="table table-borderless datatable" id="verifiedProvidersTable">
                                    <thead class="table-light" style="position: sticky; top: 0; left: 0">
                                        <tr>
                                             <th>Sr. No</th>
                                            <th>Username</th>
                                            <th>Name</th>
                                            <th>Mobile No</th>
                                            <th>Email</th>
                                            <th>Address</th>
                                            <th>Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody id="tableBody">
                                        <tr>
                                            <td colspan="8" class="text-center">Loading data...</td>
                                        </tr>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Modal for Provider Details -->
            <div class="modal fade" id="providerModal" tabindex="-1" role="dialog" aria-labelledby="providerModalLabel" aria-hidden="true">
                <div class="modal-dialog modal-lg">
                    <div class="modal-content">
                        <h2 class="text-center mt-3">Verified Service Provider Details</h2>
                        <div class="data-container p-3">
                            <div class="row">
                                <div class="col-lg-6">
                                    <label>Provider Name</label>
                                    <input type="text" id="name" class="form-control" disabled>
                                </div>
                                <div class="col-lg-6">
                                    <label>Email</label>
                                    <input type="text" id="email" class="form-control" disabled>
                                </div>
                                <div class="col-lg-6">
                                    <label>Contact No</label>
                                    <input type="text" id="mobileNo" class="form-control" disabled>
                                </div>
                                <div class="col-lg-6">
                                    <label>Business Type</label>
                                    <input type="text" id="businessType" class="form-control" disabled>
                                </div>
                                <div class="col-lg-12">
                                    <label>Address</label>
                                    <textarea id="address" class="form-control" rows="2" disabled></textarea>
                                </div>
                                <div class="col-lg-6">
                                    <label>Services Offered</label>
                                    <input type="text" id="servicesOffered" class="form-control" disabled>
                                </div>
                                <div class="col-lg-6">
                                    <label>Experience</label>
                                    <input type="text" id="experience" class="form-control" disabled>
                                </div>
                            </div>
                            <div class="text-center mt-3">
                                <button type="button" class="btn btn-danger" data-dismiss="modal">Close</button>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

        </div>
    </main>

    <!-- JS Scripts -->
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@4.5.3/dist/js/bootstrap.bundle.min.js"></script>
    <script src="js/Admin/verifiedServiceProvider.js"></script>
</body>
</html>
