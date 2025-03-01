<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>BO/Mfg Form</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background-color: #f4f4f4;
            padding: 20px;
        }
        table {
            width: 100%;
            border-collapse: collapse;
            margin: 20px 0;
            background-color: white;
            box-shadow: 0px 0px 10px rgba(0, 0, 0, 0.1);
            border-radius: 8px;
            overflow: hidden;
        }
        th, td {
            border: 1px solid #ddd;
            padding: 12px;
            text-align: left;
        }
        th {
            background-color: #007BFF;
            color: white;
        }
        tr:nth-child(even) {
            background-color: #f9f9f9;
        }
        tr:hover {
            background-color: #f1f1f1;
        }
        .action-icons {
            display: flex;
            gap: 10px;
        }
        .action-icons i {
            cursor: pointer;
            font-size: 18px;
        }
        .table-heading {
            text-align: center;
            font-size: 20px;
            font-weight: bold;
            padding: 10px;
            background-color: #007BFF;
            color: white;
        }
    </style>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css">
</head>
<body>
<jsp:include page="sidenav.jsp"></jsp:include>
	<jsp:include page="header.jsp"></jsp:include>
<main id="main" class="main">
<div class="pagetitle">
        <table>
            <thead>
                <tr>
                    <th colspan="8" class="table-heading">Brand Owner / Manufacturer Form</th>
                </tr>
                <tr>
                    <th>Sr No</th>
                    <th>Brand Name</th>
                    <th>Company Name</th>
                    <th>Location</th>
                    <th>Email</th>
                    <th>Product Categories</th>
                    <th>Logo</th>
                    <th>Action</th>
                </tr>
            </thead>
            <tbody>
                <tr><td>1</td><td>BrandX</td><td>BrandX Pvt Ltd</td><td>City A</td><td>brandx@example.com</td><td>Clothing, Accessories</td><td><img src="logo1.png" alt="BrandX Logo" width="50"></td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
                <tr><td>2</td><td>BrandY</td><td>BrandY Industries</td><td>City B</td><td>brandy@example.com</td><td>Electronics, Gadgets</td><td><img src="logo2.png" alt="BrandY Logo" width="50"></td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
                <tr><td>3</td><td>BrandZ</td><td>BrandZ Enterprises</td><td>City C</td><td>brandz@example.com</td><td>Home Decor, Furniture</td><td><img src="logo3.png" alt="BrandZ Logo" width="50"></td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
                <tr><td>4</td><td>BrandA</td><td>BrandA Ltd</td><td>City D</td><td>branda@example.com</td><td>Automobile</td><td><img src="logo4.png" alt="BrandA Logo" width="50"></td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
                <tr><td>5</td><td>BrandB</td><td>BrandB Corp</td><td>City E</td><td>brandb@example.com</td><td>Sports Equipment</td><td><img src="logo5.png" alt="BrandB Logo" width="50"></td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
                <tr><td>6</td><td>BrandC</td><td>BrandC Industries</td><td>City F</td><td>brandc@example.com</td><td>Beauty Products</td><td><img src="logo6.png" alt="BrandC Logo" width="50"></td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
                <tr><td>7</td><td>BrandD</td><td>BrandD Pvt Ltd</td><td>City G</td><td>brandd@example.com</td><td>Healthcare</td><td><img src="logo7.png" alt="BrandD Logo" width="50"></td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
            </tbody>
        </table>
    </div>
</main>
</body>
</html>