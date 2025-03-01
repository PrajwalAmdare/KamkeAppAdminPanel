<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0" />
<script src="https://kit.fontawesome.com/ae73087723.js"
	crossorigin="anonymous"></script>
<link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css"
	rel="stylesheet" />
<script
	src="https://cdnjs.cloudflare.com/ajax/libs/apexcharts/3.46.0/apexcharts.min.js"></script>
<link rel="stylesheet"
	href="https://cdn.jsdelivr.net/npm/bootstrap@4.0.0/dist/css/bootstrap.min.css"
	integrity="sha384-Gn5384xqQ1aoWXA+058RXPxPg6fy4IWvTNh0E263XmFcJlSAwiGgFAW/dAiS6JXm"
	crossorigin="anonymous" />
<link rel="stylesheet"
	href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" />
<title>Admin Dashboard</title>
<link rel="stylesheet" href="css/admin.css" />
</head>

<body>

	<main>
		<jsp:include page="header.jsp"></jsp:include>
		<div class="bottom">
			<jsp:include page="sidenav.jsp"></jsp:include>
			
			<div class="right">

                <div class="right-heading-div">
                    <h2>Choose Your Plan</h2>
                    <p>Lorem ipsum dolor sit amet consectetur adipisicing elit. Eum, fugiat. Lorem, ipsum dolor sit amet
                        consectetur adipisicing elit. Incidunt
                    </p>
                </div>

                <div class="plans">
                    <div class="month">
                        <div class="plan-head">
                            <h2>1 Month plan</h2>
                        </div>
                        <div class="price">
                            <p>Rs.5000/-&nbsp;</p>
                            <strike>6000.00</strike>
                        </div>
                        <div class="discount">
                            <p>10% Off</p>
                        </div>
                        <div class="btn">
                            <button>Subscribe Now</button>
                        </div>

                        <ul>
                            <li><i class="fa-solid fa-check" style="color: green; margin-top:3px;"></i>Lorem ipsum dolor
                                sit amet.</li>
                            <li><i class="fa-solid fa-check" style="color: green; margin-top:3px;"></i>Lorem ipsum dolor
                                sit amet.</li>
                            <li><i class="fa-solid fa-check" style="color: green; margin-top:3px;"></i>Lorem ipsum dolor
                                sit amet.</li>
                            <li><i class="fa-solid fa-check" style="color: green; margin-top:3px;"></i>Lorem ipsum dolor
                                sit amet.</li>
                            <li><i class="fa-solid fa-check" style="color: green; margin-top:3px;"></i>Lorem ipsum dolor
                                sit amet.</li>
                        </ul>

                    </div>

                    <div class="month">
                        <div class="plan-head">
                            <h2>3 Month plan</h2>
                        </div>
                        <div class="price">
                            <p>Rs.5000/-&nbsp;</p>
                            <strike>6000.00</strike>
                        </div>
                        <div class="discount">
                            <p>10% Off</p>
                        </div>
                        <div class="btn">
                            <button>Subscribe Now</button>
                        </div>

                        <ul>
                            <li><i class="fa-solid fa-check" style="color: green; margin-top:3px;"></i>Lorem ipsum dolor
                                sit amet.</li>
                            <li><i class="fa-solid fa-check" style="color: green; margin-top:3px;"></i>Lorem ipsum dolor
                                sit amet.</li>
                            <li><i class="fa-solid fa-check" style="color: green; margin-top:3px;"></i>Lorem ipsum dolor
                                sit amet.</li>
                            <li><i class="fa-solid fa-check" style="color: green; margin-top:3px;"></i>Lorem ipsum dolor
                                sit amet.</li>
                            <li><i class="fa-solid fa-check" style="color: green; margin-top:3px;"></i>Lorem ipsum dolor
                                sit amet.</li>
                        </ul>

                    </div>

                    <div class="month">
                        <div class="plan-head">
                            <h2>6 Month plan</h2>
                        </div>
                        <div class="price">
                            <p>Rs.5000/-&nbsp;</p>
                            <strike>6000.00</strike>
                        </div>
                        <div class="discount">
                            <p>10% Off</p>
                        </div>
                        <div class="btn">
                            <button>Subscribe Now</button>
                        </div>

                        <ul>
                            <li><i class="fa-solid fa-check" style="color: green; margin-top:3px;"></i>Lorem ipsum dolor
                                sit amet.</li>
                            <li><i class="fa-solid fa-check" style="color: green; margin-top:3px;"></i>Lorem ipsum dolor
                                sit amet.</li>
                            <li><i class="fa-solid fa-check" style="color: green; margin-top:3px;"></i>Lorem ipsum dolor
                                sit amet.</li>
                            <li><i class="fa-solid fa-check" style="color: green; margin-top:3px;"></i>Lorem ipsum dolor
                                sit amet.</li>
                            <li><i class="fa-solid fa-check" style="color: green; margin-top:3px;"></i>Lorem ipsum dolor
                                sit amet.</li>
                        </ul>

                    </div>

                    <div class="month">
                        <div class="plan-head">
                            <h2>1 Year plan</h2>
                        </div>
                        <div class="price">
                            <p>Rs.5000/-&nbsp;</p>
                            <strike>6000.00</strike>
                        </div>
                        <div class="discount">
                            <p>10% Off</p>
                        </div>
                        <div class="btn">
                            <button>Subscribe Now</button>
                        </div>

                        <ul>
                            <li><i class="fa-solid fa-check" style="color: green; margin-top:3px;"></i>Lorem ipsum dolor
                                sit amet.</li>
                            <li><i class="fa-solid fa-check" style="color: green; margin-top:3px;"></i>Lorem ipsum dolor
                                sit amet.</li>
                            <li><i class="fa-solid fa-check" style="color: green; margin-top:3px;"></i>Lorem ipsum dolor
                                sit amet.</li>
                            <li><i class="fa-solid fa-check" style="color: green; margin-top:3px;"></i>Lorem ipsum dolor
                                sit amet.</li>
                            <li><i class="fa-solid fa-check" style="color: green; margin-top:3px;"></i>Lorem ipsum dolor
                                sit amet.</li>
                        </ul>

                    </div>

                </div>


            </div>
		</div>
	</main>
	

	<script src="js/chartScript.js"></script>
	<script src="js/adminscript.js"></script>
</body>
</html>
