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
        <p class="mb-0 opacity-75" id="loginSubtitle">Username/Email + Password</p>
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
        
        <div id="mfaSection" class="mb-3 hidden">
            <p id="mfaInstructions"></p>
            <div id="mfaSetup" class="alert alert-info hidden">
                <p>Add this account to Google Authenticator, Microsoft Authenticator, or another TOTP app using the key below.</p>
                <label for="mfaSecret"><strong>Authenticator setup key</strong></label>
                <input type="text" id="mfaSecret" class="form-control" readonly>
                <p class="mt-2 mb-0">Enter the current 6-digit code from your authenticator app.</p>
            </div>
            <input type="text" id="mfaCode" class="form-control" placeholder="Authenticator code or recovery code" autocomplete="one-time-code" maxlength="64">
            <div id="recoveryCodesPanel" class="alert alert-warning mt-3 hidden">
                <strong>Save these one-time recovery codes now.</strong>
                <p>They are shown only once. Store them somewhere secure.</p>
                <pre id="recoveryCodes"></pre>
            </div>
            <button type="button" id="verifyMfaBtn" class="btn-admin mt-3">Verify and continue</button>
        </div>
        
        <!-- Buttons -->
        <div class="mb-3">
            <button id="loginBtn" class="btn-admin">Admin Login</button>
        </div>
        
        <div class="text-center">
            <small class="text-muted" id="helpText">An authenticator code is required after password verification.</small>
        </div>
    </div>
</div>

<script>
(function() {
    const contextPath = "${pageContext.request.contextPath}";
    const API_BASE = window.location.origin + contextPath + '/api/auth';

    const usernameInput = document.getElementById('username');
    const passwordInput = document.getElementById('password');
    const loginBtn = document.getElementById('loginBtn');
    const mfaSection = document.getElementById('mfaSection');
    const mfaInstructions = document.getElementById('mfaInstructions');
    const mfaSetup = document.getElementById('mfaSetup');
    const mfaSecret = document.getElementById('mfaSecret');
    const mfaCode = document.getElementById('mfaCode');
    const verifyMfaBtn = document.getElementById('verifyMfaBtn');
    const recoveryCodesPanel = document.getElementById('recoveryCodesPanel');
    const recoveryCodes = document.getElementById('recoveryCodes');
    const loginSubtitle = document.getElementById('loginSubtitle');
    let mfaChallengeToken = null;
    
    // 1. PASSWORD LOGIN (Username/Email)
    loginBtn.onclick = async () => {
        const username = usernameInput.value.trim();
        const password = passwordInput.value.trim();
        
        if (!username || !password) {
            alert('Enter username/email and password');
            return;
        }
        
        try {
            loginBtn.disabled = true;
            loginBtn.innerHTML = ' Authenticating...';
            
            const payload = { username, password, role: 'ADMIN' };
            
            const res = await fetch(`api/auth/loginByOTPorPassword`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });
            
            const data = await res.json();
            if (!res.ok) {
                throw new Error(data.message || `Login failed (${res.status})`);
            }
            if (data.status === 'mfa_setup_required' || data.status === 'mfa_required') {
                beginMfaChallenge(data);
                return;
            }
            if (data.status !== 'success') {
                throw new Error(data.message || 'Login failed');
            }
            completeLogin(data.data);
        } catch(e) {
            alert('Login error: ' + e.message);
        } finally {
            loginBtn.disabled = false;
            loginBtn.innerHTML = ' Admin Login';
        }
    };
    
    function beginMfaChallenge(response) {
        const data = response.data || {};
        mfaChallengeToken = data.challengeToken;
        if (!mfaChallengeToken) {
            throw new Error('The server did not return a valid MFA challenge.');
        }
        loginBtn.classList.add('hidden');
        usernameInput.disabled = true;
        passwordInput.disabled = true;
        mfaSection.classList.remove('hidden');
        if (data.mfaSetupRequired) {
            mfaInstructions.textContent = 'Authenticator setup is required before admin access is enabled.';
            mfaSetup.classList.remove('hidden');
            mfaSecret.value = data.secret || '';
            loginSubtitle.textContent = 'Set up administrator authenticator';
        } else {
            mfaInstructions.textContent = 'Enter the current code from your authenticator app. A one-time recovery code can be used if needed.';
            loginSubtitle.textContent = 'Administrator verification';
        }
        mfaCode.focus();
    }

    verifyMfaBtn.onclick = async () => {
        if (!mfaChallengeToken || !mfaCode.value.trim()) {
            alert('Enter an authenticator or recovery code.');
            return;
        }
        verifyMfaBtn.disabled = true;
        verifyMfaBtn.textContent = 'Verifying...';
        try {
            const res = await fetch(API_BASE + '/admin/mfa/verify', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    challengeToken: mfaChallengeToken,
                    code: mfaCode.value.trim()
                })
            });
            const data = await res.json();
            if (!res.ok || data.status !== 'success') {
                throw new Error(data.message || `MFA verification failed (${res.status})`);
            }
            const result = data.data || {};
            if (Array.isArray(result.recoveryCodes) && result.recoveryCodes.length) {
                recoveryCodes.textContent = result.recoveryCodes.join('\n');
                recoveryCodesPanel.classList.remove('hidden');
                verifyMfaBtn.classList.add('hidden');
                mfaCode.classList.add('hidden');
                mfaInstructions.textContent = 'Authenticator enabled successfully. Save the recovery codes, then continue to the admin panel.';
                const continueButton = document.createElement('button');
                continueButton.type = 'button';
                continueButton.className = 'btn-admin mt-3';
                continueButton.textContent = 'Continue to Admin Panel';
                continueButton.onclick = () => completeLogin(result.user);
                recoveryCodesPanel.after(continueButton);
            } else {
                completeLogin(result.user);
            }
        } catch (e) {
            alert(e.message);
        } finally {
            verifyMfaBtn.disabled = false;
            verifyMfaBtn.textContent = 'Verify and continue';
        }
    };

    function completeLogin(user) {
        if (!user || !user.id) {
            alert('The server returned an incomplete admin login response.');
            return;
        }
        localStorage.removeItem('jwtToken');
        localStorage.removeItem('userRole');
        localStorage.removeItem('userId');
        localStorage.removeItem('loginTime');
        window.location.href = 'index';
    }
    
    // INIT
    usernameInput.focus();
    localStorage.removeItem('jwtToken');
    localStorage.removeItem('userRole');
    localStorage.removeItem('userId');
    localStorage.removeItem('loginTime');
    mfaCode.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') verifyMfaBtn.click();
    });
    console.log('Admin MFA login ready.');
})();
</script>
</body>
</html>
