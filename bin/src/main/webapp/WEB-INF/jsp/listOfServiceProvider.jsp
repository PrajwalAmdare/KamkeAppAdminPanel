<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Service Provider Form</title>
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
                    <th colspan="8" class="table-heading">Service Provider Form</th>
                </tr>
                <tr>
                    <th>Sr No</th>
                    <th>Provider Name</th>
                    <th>Business Type</th>
                    <th>Location</th>
                    <th>Email</th>
                    <th>Services Offered</th>
                    <th>Experience</th>
                    <th>Action</th>
                </tr>
            </thead>
            <tbody>
                <tr><td>1</td><td>John Doe</td><td>Consultant</td><td>City A</td><td>provider1@example.com</td><td>IT Solutions</td><td>5 Years</td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
                <tr><td>2</td><td>Jane Smith</td><td>Freelancer</td><td>City B</td><td>provider2@example.com</td><td>Marketing</td><td>3 Years</td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
                <tr><td>3</td><td>Michael Johnson</td><td>Agency</td><td>City C</td><td>provider3@example.com</td><td>Designing</td><td>7 Years</td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
                <tr><td>4</td><td>Sarah Williams</td><td>Consultant</td><td>City D</td><td>provider4@example.com</td><td>Legal Advice</td><td>10 Years</td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
                <tr><td>5</td><td>Chris Brown</td><td>Freelancer</td><td>City E</td><td>provider5@example.com</td><td>Photography</td><td>2 Years</td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
                <tr><td>6</td><td>Emily Davis</td><td>Agency</td><td>City F</td><td>provider6@example.com</td><td>Software Development</td><td>6 Years</td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
                <tr><td>7</td><td>David Martinez</td><td>Consultant</td><td>City G</td><td>provider7@example.com</td><td>Education</td><td>4 Years</td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
                <tr><td>8</td><td>Olivia Wilson</td><td>Freelancer</td><td>City H</td><td>provider8@example.com</td><td>Fitness Coaching</td><td>8 Years</td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
                <tr><td>9</td><td>James Taylor</td><td>Agency</td><td>City I</td><td>provider9@example.com</td><td>Event Management</td><td>9 Years</td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
                <tr><td>10</td><td>Sophia Anderson</td><td>Consultant</td><td>City J</td><td>provider10@example.com</td><td>Business Consulting</td><td>12 Years</td><td class="action-icons"><i class="fas fa-eye" title="View"></i><i class="fas fa-check-circle" title="Accept"></i><i class="fas fa-ban" title="Block"></i></td></tr>
            </tbody>
        </table>
    </div>
</main>
</body>
</html>