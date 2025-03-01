document.addEventListener("DOMContentLoaded", function () {
    let eyeicon = document.getElementById("eyeicon");
    let password = document.getElementById("passWord");

    if (eyeicon && password) { // Check if elements exist
        eyeicon.onclick = function () {
            if (password.type === "password") {
                password.type = "text";
                eyeicon.classList.replace("fa-eye-slash", "fa-eye");
            } else {
                password.type = "password";
                eyeicon.classList.replace("fa-eye", "fa-eye-slash");
            }
        };
    } else {
        console.error("eyeicon or password field not found!");
    }
});



document.addEventListener("DOMContentLoaded", function () {
    const loginForm = document.getElementById("form1");

    if (loginForm) {
        loginForm.addEventListener("submit", function (event) {
            event.preventDefault(); // Prevent default form submission

            let username = document.getElementById("userName").value.trim();
            let password = document.getElementById("passWord").value.trim();

            if (!username || !password) {
                alert("Please enter both username and password.");
                return;
            }

            // Prepare login request payload
            let loginData = {
                username: username,
                password: password
            };

            // Send AJAX request to backend
            fetch("/api/auth/login", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(loginData)
            })
            .then(response => response.json())
            .then(data => {
                if (data.status === "success") {
                    alert("Login successful!");
                    window.location.href = "/dashboard"; // Redirect to dashboard
                } else {
                    alert("Invalid credentials. Please try again.");
                }
            })
            .catch(error => {
                console.error("Error during login:", error);
                alert("Something went wrong. Please try again later.");
            });
        });
    } else {
        console.error("Login form not found!");
    }
});
