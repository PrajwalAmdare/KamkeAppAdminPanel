<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Admin Login | KAMKEAPP</title>
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
<link href="https://fonts.googleapis.com/css2?family=Gagalin&display=swap" rel="stylesheet">
<style>
body { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); font-family: 'Segoe UI', sans-serif; }
.login-container { max-width: 500px; margin: 100px auto; background: #fff; border-radius: 20px; box-shadow: 0 20px 40px rgba(0,0,0,0.3); overflow: hidden; }
.admin-header { background: linear-gradient(135deg, #dc3545, #8c57ff); color: white; padding: 30px; text-align: center; }
.admin-header h2 { font-family: 'Gagalin', cursive; font-size: 2.2em; margin: 0; }
.form-section { padding: 40px; }
.form-control { border-radius: 12px; height: 55px; border: 2px solid #e9ecef; padding-left: 20px; font-size: 16px; }
.form-control:focus { border-color: #8c57ff; box-shadow: 0 0 0 0.2rem rgba(140, 87, 255, 0.25); }
.btn-admin { background: linear-gradient(135deg, #dc3545, #8c57ff); color: white; border: none; border-radius: 12px; padding: 15px; width: 100%; font-size: 18px; font-weight: 600; height: 55px; }
.btn-admin:hover { transform: translateY(-2px); box-shadow: 0 10px 20px rgba(140, 87, 255, 0.4); }
.btn-otp { background: #28a745; border-radius: 8px; width: 140px; height: 50px; font-weight: 600; }
.hidden { display: none !important; }
.admin-badge { background: #dc3545; color: white; padding: 5px 15px; border-radius: 25px; font-size: 14px; font-weight: 600; }
</style>
</head>
<body>
<div class="login-container">
    <!-- Admin Header -->
    <div class="admin-header">
        <div class="admin-badge mb-3"> ADMIN PORTAL</div>
        <h2>Admin Login</h2>
        <p class="mb-0 opacity-75" id="loginSubtitle">Password, then SMS verification</p>
    </div>
    
    <!-- Admin Form -->
    <div class="form-section">
        <div class="mb-4">
            <input type="text" id="username" class="form-control mb-3" placeholder="Admin username">
        </div>
        
        <!-- Password Field (Always visible) -->
        <div class="mb-3">
            <input type="password" id="password" class="form-control" placeholder=" Password">
        </div>
        
        <!-- OTP Flow (Hidden by default) -->
        <div id="otpSection" class="mb-3 hidden">
            <input type="text" id="otpField" class="form-control" placeholder=" Enter 4-digit OTP" inputmode="numeric" autocomplete="one-time-code" maxlength="4">
        </div>
        
        <!-- Buttons -->
        <div class="mb-3">
            <button id="loginBtn" class="btn-admin"> Admin Login</button>
        </div>
        
        <div class="text-center">
            <small class="text-muted" id="helpText">An OTP is sent after password verification</small>
        </div>
    </div>
</div>

<script>
(function() {
    const contextPath = "${pageContext.request.contextPath}";
    const API_BASE = window.location.origin + contextPath + '/api/auth';

    const usernameInput = document.getElementById('username');
    const passwordInput = document.getElementById('password');
    const otpField = document.getElementById('otpField');
    const loginBtn = document.getElementById('loginBtn');
    const otpSection = document.getElementById('otpSection');
    const loginSubtitle = document.getElementById('loginSubtitle');
    const helpText = document.getElementById('helpText');

    let otpSent = false;

    loginBtn.onclick = async () => {
        try {
            loginBtn.disabled = true;
            if (!otpSent) {
                const username = usernameInput.value.trim();
                const password = passwordInput.value;
                if (!username || !password) {
                    alert('Enter your admin username and password');
                    return;
                }

                loginBtn.innerHTML = ' Checking password...';
                const response = await fetch(`${API_BASE}/admin/login/step1`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ username, password })
                });
                const data = await response.json();
                if (!response.ok || data.status !== 'success') {
                    alert(data.message || 'Password verification failed');
                    return;
                }

                otpSent = true;
                usernameInput.disabled = true;
                passwordInput.parentElement.classList.add('hidden');
                otpSection.classList.remove('hidden');
                loginSubtitle.textContent = 'Password verified';
                helpText.textContent = 'Enter the verification code sent to the admin mobile';
                loginBtn.innerHTML = ' Verify OTP';
                otpField.focus();
            } else {
                const otp = otpField.value.trim();
                if (!/^\d{4}$/.test(otp)) {
                    alert('Enter the verification code from your SMS');
                    return;
                }

                loginBtn.innerHTML = ' Verifying OTP...';
                const response = await fetch(`${API_BASE}/admin/login/step2`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ otp })
                });
                await handleLoginResponse(response);
            }
        } catch (e) {
            alert('Login error: ' + e.message);
        } finally {
            loginBtn.disabled = false;
            loginBtn.innerHTML = otpSent ? ' Verify OTP' : ' Admin Login';
        }
    };

    otpField.onkeypress = (e) => {
        if (e.key === 'Enter' && otpField.value.length === 4) {
            loginBtn.click();
        }
    };

    otpField.oninput = () => {
        if (otpField.value.length >= 4) {
            otpField.value = otpField.value.slice(0, 4);
        }
    };
    
    // Response handler (shared)
    async function handleLoginResponse(res) {
        if (!res.ok) {
            const text = await res.text();
            console.error('Login failed:', res.status, text.substring(0,200));
            alert(`Login failed: ${res.status}`);
            return;
        }
        
        const data = await res.json();
        if (data.status === 'success') {
            localStorage.setItem('jwtToken', data.data.token);
            localStorage.setItem('userRole', 'ADMIN');
            localStorage.setItem('userId', data.data.id);
            localStorage.setItem('loginTime', Date.now().toString());
            
            alert(` Welcome Admin!`);
            setTimeout(() => window.location.href = 'index', 1000);
        } else {
            alert(data.message || 'Login failed');
        }
    }
    

    usernameInput.focus();
    localStorage.removeItem('loginTime');
    console.log(' Admin Login Ready! API:', API_BASE);
    
    document.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') {
            if (otpSent && otpField.value.length === 4) loginBtn.click();
            else loginBtn.click();
        }
    });
})();
</script>
</body>
</html>
