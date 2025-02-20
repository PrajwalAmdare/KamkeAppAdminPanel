<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <script src="https://kit.fontawesome.com/ae73087723.js" crossorigin="anonymous"></script>
    <title>Login Page</title>
</head>
<style>
    @import url('https://fonts.googleapis.com/css2?family=Poppins:wght@200;300;400;500;600;700;800;900&display=swap');
    @import url('https://fonts.googleapis.com/css2?family=Alegreya:ital,wght@0,400..900;1,400..900&display=swap');

    * {
        margin: 0;
        padding: 0;
        box-sizing: border-box;
    }

    body {
        font-family: 'Nunito', sans-serif;
    }

    .all-body {
        display: flex;	
        justify-content: center;
        align-items: center;
        height: 100vh;
        width: 100%;
        background: url('uploads/admin.jpg') no-repeat center center fixed;
        background-size: cover;
    }

    .inner {
        display: flex;
        justify-content: center;
        padding-top: 80px;
        height: 100vh;
        width: 100%;
        background-color: #ffffff15;
    }
    
    .inner form{
    display: flex;
    justify-content: center;
    align-items: center;
    }

    .page {
        width: 100%;
        height: 70%;
        display: flex;
        justify-content: center;
        align-items: center;
        box-shadow: 2px 10px 10px rgba(0, 0, 0, 0.5);
        border-radius: 10px;
        overflow: hidden;
    }

    .left-side {
        width: 50%;
        height: 100%;
        display: flex;
        justify-content: center;
        align-items: center;
    }

    .peoples {
        width: 80%;
        height: 90%;
        object-fit: fill;
        mix-blend-mode: multiply;
    }

    .right-side {
        width: 50%;
        height: 100%;
        display: flex;
        flex-direction: column;
        justify-content: center;
        align-items: center;
        gap: 10px;
    }

    .header {
        display: flex;
        justify-content: center;
        align-items: center;
        margin-top: 0px;
        margin-bottom: 50px;
    }

    .input-fields {
        display: flex;
        flex-direction: column;
        justify-content: center;
        gap: 40px;
    }

    .input-box {
        width: 100%;
        height: 50px;
        display: flex;
    }

    .input-box label {
        position: absolute;
        color: #333;
        font-size: 18px;
        font-weight: 500;
        margin-left: 5px;
        transform: translateY(-20px);
        transition: 0.5s ease;
    }

    .input-box input {
        width: 250px;
        height: 30px;
        border: none;
        border-bottom: 2px solid #333;
        outline: none;
        background: transparent;
        padding: 0px 10px;
        position: relative;
        font-size: 13px;
        font-weight: 600;
    }

    .login {
        background-color: #248AFD;
        width: 60%;
        height: 40px;
        border: none;
        outline: none;
        border-radius: 10px;
        color: #fff;
        font-size: medium;
        font-weight: 700;
        cursor: pointer;
        transition: 0.3s ease;
        scale: 0.9;
    }

    .login:hover {
        scale: 1;
    }

    @media (max-width: 1200px) {
        .page {
            height: 90%;
            width: 55%;
        }

        .inner {
            padding-top: 40px;
        }
    }

    @media (max-width: 1024px) {
        .page {
            height: 600px;
            width: 100%;
            padding: 0px;
        }

        .inner {
            display: flex;
            align-items: center;
        }

        .right-side {
            gap: 40px;
        }

        .input-fields {
            gap: 40px;
            width: 80%;
        }

        .input-box label {
            font-size: 16px;
        }

        .input-box input {
            width: 100%;
            height: 40px;
            font-size: 15px;
            font-weight: 500;
        }

        .login {
            height: 60px;
            font-size: 25px;
        }


    }

    @media (max-width: 768px) {
        .page {
            height: 450px;
            width: 100%;
        }

        .inner {
            padding-top: 50px;
        }

        .input-box input{
            width: 250px;
        }
        .header h2{
            font-size: 40px;
        }
    }


    @media (max-width: 480px) {
        .left-side{
            display: none;
        }
        .right-side{
            width: 350px;
        }
        .page{
            padding-top: 20px;
            height: 450px;
            width: 100%;
        }
        .input-box input{
            width: 80%;
            margin: auto;
        }
        .input-fields{
            gap: 30px;
            width: 100%;
        }
        .input-fields label{
            font-size: 20px;
            padding-left: 30px;
        }
        .login{
            height: 60px;
            width: 80%;
            font-size: 20px;
        }
    }
</style>

<body>
    <div class="all-body">
        <div class="inner">
        <form method="post" action="adminLogin" id="form1">
            <div class="page">
                <div class="left-side">
                    <img src="uploads/ppls.jpg" class="peoples">
                </div>
                <div class="right-side">
                    <div class="header">
                        <h2>Login</h2>
                    </div>

                    <div class="input-fields">
                        <div class="input-box">
                            <label for="">Username</label>
                            <input id="userName" name="userName" type="text">
                        </div>
                        <div class="input-box">
                            <label for="">Password</label>
                            <input id="passWord" name="passWord" type="password">
                        </div>
                    </div>
                    <button class="login" type="submit">Login</button>
                </div>

            </div>
		</form>
      	</div>


    </div>

    <script src="https://code.jquery.com/jquery-3.4.1.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.0.0/dist/js/bootstrap.bundle.min.js"></script>
    <script src="lib/chart/chart.min.js"></script>
    <script src="lib/easing/easing.min.js"></script>
    <script src="lib/waypoints/waypoints.min.js"></script>
    <script src="lib/owlcarousel/owl.carousel.min.js"></script>
    <script src="lib/tempusdominus/js/moment.min.js"></script>
    <script src="lib/tempusdominus/js/moment-timezone.min.js"></script>
    <script src="lib/tempusdominus/js/tempusdominus-bootstrap-4.min.js"></script>
    <script src="js/main.js"></script>
    <script src="js/loginAdmin.js"></script>

    <script>

        let eyeicon = document.getElementById("eyeicon")
        let password = document.getElementById("passWord")

        eyeicon.onclick = function () {
            if (password.type == "password") {
                password.type = "text"
                eyeicon.classList.replace("fa-eye-slash", "fa-eye")
            } else {
                password.type = "passWord"
                eyeicon.classList.replace("fa-eye", "fa-eye-slash")

            }
        }
    </script>

</body>

</html>