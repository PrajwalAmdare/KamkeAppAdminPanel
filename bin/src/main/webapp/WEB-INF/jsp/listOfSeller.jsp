<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Seller Form</title>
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
<main>
    <jsp:include page="header.jsp"></jsp:include>
    <div class="bottom">
        <jsp:include page="sidenav.jsp"></jsp:include>
        <table>
            <thead>
                <tr>
                    <th colspan="8" class="table-heading">Seller Form</th>
                </tr>
                <tr>
                    <th>Sr No</th>
                    <th>Seller Name</th>
                    <th>Shop Name</th>
                    <th>Location</th>
                    <th>Email</th>
                    <th>Products Sold</th>
                    <th>Shop Open Time</th>
                    <th>Action</th>
                </tr>
            </thead>
            <tbody>
                <tr><td>1</td><td>John Doe</td><td>Shop 1</td><td>City A</td><td>seller1@example.com</td><td>Electronics</td><td>9 AM - 9 PM</td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
                <tr><td>2</td><td>Jane Smith</td><td>Shop 2</td><td>City B</td><td>seller2@example.com</td><td>Clothing</td><td>10 AM - 8 PM</td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
                <tr><td>3</td><td>Michael Johnson</td><td>Shop 3</td><td>City C</td><td>seller3@example.com</td><td>Groceries</td><td>8 AM - 10 PM</td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
                <tr><td>4</td><td>Sarah Williams</td><td>Shop 4</td><td>City D</td><td>seller4@example.com</td><td>Furniture</td><td>9 AM - 7 PM</td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
                <tr><td>5</td><td>Chris Brown</td><td>Shop 5</td><td>City E</td><td>seller5@example.com</td><td>Books</td><td>11 AM - 6 PM</td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
                <tr><td>6</td><td>Emily Davis</td><td>Shop 6</td><td>City F</td><td>seller6@example.com</td><td>Jewelry</td><td>12 PM - 8 PM</td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
                <tr><td>7</td><td>David Martinez</td><td>Shop 7</td><td>City G</td><td>seller7@example.com</td><td>Home Decor</td><td>10 AM - 9 PM</td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
                <tr><td>8</td><td>Olivia Wilson</td><td>Shop 8</td><td>City H</td><td>seller8@example.com</td><td>Sports Equipment</td><td>8 AM - 5 PM</td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
                <tr><td>9</td><td>James Taylor</td><td>Shop 9</td><td>City I</td><td>seller9@example.com</td><td>Toys</td><td>9 AM - 7 PM</td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
                <tr><td>10</td><td>Sophia Anderson</td><td>Shop 10</td><td>City J</td><td>seller10@example.com</td><td>Beauty Products</td><td>10 AM - 6 PM</td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
            </tbody>
        </table>
    </div>
</main>
</body>
</html>
