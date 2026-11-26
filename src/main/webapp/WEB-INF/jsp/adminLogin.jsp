<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Portal Login | KAMKE Enterprise</title>
    <!-- Google Fonts: Inter & Plus Jakarta Sans -->
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&family=Plus+Jakarta+Sans:wght@500;600;700;800&display=swap" rel="stylesheet">
    <!-- Bootstrap 5.3 CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <!-- Bootstrap Icons -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    
    <style>
        :root {
            --brand-primary: #078ab8;
            --brand-primary-light: #38bdf8;
            --brand-primary-dark: #055367;
            --brand-accent: #0ea5e9;
            --bg-dark: #0a0f1d;
            --card-bg: rgba(15, 23, 42, 0.75);
            --card-border: rgba(255, 255, 255, 0.1);
            --text-primary: #f8fafc;
            --text-secondary: #94a3b8;
            --text-muted: #64748b;
            --input-bg: rgba(15, 23, 42, 0.6);
            --input-border: rgba(148, 163, 184, 0.2);
            --input-focus: #078ab8;
            --success: #10b981;
            --warning: #f59e0b;
            --danger: #ef4444;
        }

        * {
            box-sizing: border-box;
            margin: 0;
            padding: 0;
        }

        body {
            font-family: 'Inter', sans-serif;
            background-color: var(--bg-dark);
            color: var(--text-primary);
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            overflow-x: hidden;
            position: relative;
        }

        /* Ambient glowing background */
        .ambient-glow-1 {
            position: fixed;
            top: -15%;
            left: -10%;
            width: 600px;
            height: 600px;
            background: radial-gradient(circle, rgba(7, 138, 184, 0.25) 0%, rgba(7, 138, 184, 0) 70%);
            border-radius: 50%;
            filter: blur(80px);
            z-index: 0;
            pointer-events: none;
            animation: pulse-glow 12s ease-in-out infinite alternate;
        }

        .ambient-glow-2 {
            position: fixed;
            bottom: -20%;
            right: -10%;
            width: 700px;
            height: 700px;
            background: radial-gradient(circle, rgba(14, 165, 233, 0.2) 0%, rgba(5, 83, 103, 0) 70%);
            border-radius: 50%;
            filter: blur(100px);
            z-index: 0;
            pointer-events: none;
            animation: pulse-glow 16s ease-in-out infinite alternate-reverse;
        }

        .ambient-grid {
            position: fixed;
            inset: 0;
            background-image: radial-gradient(rgba(255, 255, 255, 0.04) 1px, transparent 1px);
            background-size: 32px 32px;
            z-index: 0;
            pointer-events: none;
        }

        @keyframes pulse-glow {
            0% { transform: scale(1) translate(0, 0); opacity: 0.7; }
            100% { transform: scale(1.15) translate(40px, 30px); opacity: 1; }
        }

        /* Main Container */
        .login-wrapper {
            position: relative;
            z-index: 1;
            width: 100%;
            max-width: 1060px;
            margin: 24px;
        }

        .login-card {
            background: var(--card-bg);
            backdrop-filter: blur(24px);
            -webkit-backdrop-filter: blur(24px);
            border: 1px solid var(--card-border);
            border-radius: 28px;
            box-shadow: 0 25px 60px -15px rgba(0, 0, 0, 0.6), 0 0 40px -10px rgba(7, 138, 184, 0.15);
            overflow: hidden;
            display: flex;
            min-height: 640px;
        }

        /* Left Hero Panel */
        .hero-panel {
            flex: 1.05;
            background: linear-gradient(145deg, rgba(7, 138, 184, 0.95) 0%, rgba(5, 83, 103, 0.95) 60%, rgba(10, 25, 40, 0.98) 100%);
            position: relative;
            overflow: hidden;
            padding: 48px 44px;
            display: flex;
            flex-direction: column;
            justify-content: space-between;
        }

        .hero-panel::before {
            content: '';
            position: absolute;
            top: 0;
            left: 0;
            right: 0;
            bottom: 0;
            background: url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='%23ffffff' fill-opacity='0.04' fill-rule='evenodd'%3E%3Cpath d='M36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 34v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 4V0H4v4H0v2h4v4h2V6h4V4H6z'/%3E%3C/g%3E%3C/svg%3E");
            opacity: 0.6;
            pointer-events: none;
        }

        .brand-badge {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            background: rgba(255, 255, 255, 0.12);
            border: 1px solid rgba(255, 255, 255, 0.2);
            padding: 6px 14px;
            border-radius: 999px;
            font-size: 0.8rem;
            font-weight: 600;
            letter-spacing: 0.5px;
            text-transform: uppercase;
            color: #ffffff;
            width: fit-content;
            backdrop-filter: blur(10px);
        }

        .brand-logo-img {
            max-height: 48px;
            border-radius: 10px;
            background: #ffffff;
            padding: 4px;
            box-shadow: 0 8px 20px rgba(0, 0, 0, 0.25);
        }

        .hero-title {
            font-family: 'Plus Jakarta Sans', sans-serif;
            font-size: 2.15rem;
            font-weight: 800;
            line-height: 1.25;
            color: #ffffff;
            margin-top: 24px;
            margin-bottom: 14px;
        }

        .hero-desc {
            color: rgba(255, 255, 255, 0.85);
            font-size: 0.98rem;
            line-height: 1.6;
            margin-bottom: 32px;
        }

        .feature-list {
            list-style: none;
            display: flex;
            flex-direction: column;
            gap: 16px;
        }

        .feature-item {
            display: flex;
            align-items: flex-start;
            gap: 14px;
            color: #ffffff;
        }

        .feature-icon-box {
            width: 36px;
            height: 36px;
            border-radius: 10px;
            background: rgba(255, 255, 255, 0.15);
            border: 1px solid rgba(255, 255, 255, 0.25);
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 1.1rem;
            flex-shrink: 0;
            color: #ffffff;
        }

        .feature-text h6 {
            font-size: 0.95rem;
            font-weight: 600;
            margin-bottom: 2px;
            color: #ffffff;
        }

        .feature-text p {
            font-size: 0.82rem;
            color: rgba(255, 255, 255, 0.75);
            margin-bottom: 0;
        }

        .hero-footer {
            margin-top: 36px;
            padding-top: 20px;
            border-top: 1px solid rgba(255, 255, 255, 0.15);
            display: flex;
            align-items: center;
            justify-content: space-between;
            font-size: 0.8rem;
            color: rgba(255, 255, 255, 0.75);
        }

        .status-dot {
            width: 8px;
            height: 8px;
            background: #22c55e;
            border-radius: 50%;
            display: inline-block;
            box-shadow: 0 0 10px #22c55e;
            animation: pulse-status 2s infinite;
        }

        @keyframes pulse-status {
            0% { transform: scale(0.95); opacity: 0.8; }
            50% { transform: scale(1.3); opacity: 1; }
            100% { transform: scale(0.95); opacity: 0.8; }
        }

        /* Right Form Panel */
        .form-panel {
            flex: 1.25;
            padding: 48px 44px;
            display: flex;
            flex-direction: column;
            justify-content: center;
            position: relative;
        }

        .portal-header {
            margin-bottom: 28px;
        }

        .portal-header h3 {
            font-family: 'Plus Jakarta Sans', sans-serif;
            font-size: 1.85rem;
            font-weight: 700;
            color: var(--text-primary);
            letter-spacing: -0.5px;
            margin-bottom: 6px;
        }

        .portal-header p {
            color: var(--text-secondary);
            font-size: 0.92rem;
            margin-bottom: 0;
        }

        /* Steps Indicator */
        .steps-container {
            display: flex;
            align-items: center;
            gap: 12px;
            margin-bottom: 24px;
        }

        .step-pill {
            display: flex;
            align-items: center;
            gap: 8px;
            font-size: 0.8rem;
            font-weight: 600;
            padding: 6px 14px;
            border-radius: 20px;
            background: rgba(255, 255, 255, 0.05);
            color: var(--text-muted);
            border: 1px solid rgba(255, 255, 255, 0.06);
            transition: all 0.3s ease;
        }

        .step-pill.active {
            background: rgba(7, 138, 184, 0.18);
            border-color: rgba(7, 138, 184, 0.5);
            color: var(--brand-primary-light);
        }

        .step-pill.completed {
            background: rgba(16, 185, 129, 0.15);
            border-color: rgba(16, 185, 129, 0.4);
            color: #34d399;
        }

        .step-line {
            flex: 1;
            height: 2px;
            background: rgba(255, 255, 255, 0.08);
            border-radius: 2px;
        }

        /* Form Inputs */
        .custom-label {
            font-size: 0.85rem;
            font-weight: 600;
            color: var(--text-secondary);
            margin-bottom: 8px;
            display: flex;
            align-items: center;
            justify-content: space-between;
        }

        .input-group-custom {
            position: relative;
            display: flex;
            align-items: center;
            margin-bottom: 20px;
        }

        .input-group-custom .input-icon {
            position: absolute;
            left: 18px;
            color: var(--text-muted);
            font-size: 1.15rem;
            pointer-events: none;
            transition: color 0.25s ease;
            z-index: 2;
        }

        .custom-input {
            width: 100%;
            height: 52px;
            background: var(--input-bg);
            border: 1.5px solid var(--input-border);
            border-radius: 14px;
            padding: 0 48px 0 50px;
            color: var(--text-primary);
            font-size: 0.95rem;
            font-weight: 500;
            transition: all 0.25s ease;
            outline: none;
        }

        .custom-input::placeholder {
            color: var(--text-muted);
            font-weight: 400;
        }

        .custom-input:focus {
            border-color: var(--brand-primary-light);
            background: rgba(15, 23, 42, 0.85);
            box-shadow: 0 0 0 4px rgba(7, 138, 184, 0.2);
        }

        .input-group-custom:focus-within .input-icon {
            color: var(--brand-primary-light);
        }

        .input-action-btn {
            position: absolute;
            right: 14px;
            background: transparent;
            border: none;
            color: var(--text-muted);
            font-size: 1.1rem;
            cursor: pointer;
            padding: 6px;
            border-radius: 8px;
            display: flex;
            align-items: center;
            justify-content: center;
            transition: color 0.2s;
            z-index: 2;
        }

        .input-action-btn:hover {
            color: var(--text-primary);
        }

        /* Caps Lock Warning */
        .caps-warning {
            display: none;
            font-size: 0.78rem;
            color: var(--warning);
            margin-top: -14px;
            margin-bottom: 14px;
            align-items: center;
            gap: 6px;
        }

        /* Checkbox styling */
        .custom-checkbox-container {
            display: flex;
            align-items: center;
            justify-content: space-between;
            margin-bottom: 24px;
            font-size: 0.85rem;
        }

        .custom-checkbox {
            display: flex;
            align-items: center;
            gap: 8px;
            color: var(--text-secondary);
            cursor: pointer;
            user-select: none;
        }

        .custom-checkbox input[type="checkbox"] {
            width: 17px;
            height: 17px;
            accent-color: var(--brand-primary);
            cursor: pointer;
            border-radius: 4px;
        }

        .forgot-link {
            color: var(--brand-primary-light);
            text-decoration: none;
            font-weight: 500;
            transition: color 0.2s;
        }

        .forgot-link:hover {
            color: #ffffff;
            text-decoration: underline;
        }

        /* Submit Button */
        .btn-submit-login {
            width: 100%;
            height: 52px;
            background: linear-gradient(135deg, #078ab8 0%, #00a4cc 100%);
            border: none;
            border-radius: 14px;
            color: #ffffff;
            font-size: 1rem;
            font-weight: 600;
            letter-spacing: 0.3px;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 10px;
            cursor: pointer;
            transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
            box-shadow: 0 8px 24px -4px rgba(7, 138, 184, 0.5);
            position: relative;
            overflow: hidden;
        }

        .btn-submit-login:hover:not(:disabled) {
            transform: translateY(-2px);
            box-shadow: 0 12px 28px -4px rgba(7, 138, 184, 0.65);
            background: linear-gradient(135deg, #099bce 0%, #00b4e0 100%);
        }

        .btn-submit-login:active:not(:disabled) {
            transform: translateY(0);
        }

        .btn-submit-login:disabled {
            opacity: 0.7;
            cursor: not-allowed;
            transform: none !important;
        }

        /* Secondary Button */
        .btn-secondary-custom {
            width: 100%;
            height: 48px;
            background: rgba(255, 255, 255, 0.06);
            border: 1px solid rgba(255, 255, 255, 0.12);
            border-radius: 14px;
            color: var(--text-primary);
            font-size: 0.92rem;
            font-weight: 600;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            cursor: pointer;
            transition: all 0.2s ease;
        }

        .btn-secondary-custom:hover {
            background: rgba(255, 255, 255, 0.1);
            border-color: rgba(255, 255, 255, 0.2);
            color: #ffffff;
        }

        /* MFA Setup & Verification View */
        .mfa-container {
            display: none;
            animation: fadeInSlide 0.35s cubic-bezier(0.4, 0, 0.2, 1);
        }

        @keyframes fadeInSlide {
            from { opacity: 0; transform: translateY(12px); }
            to { opacity: 1; transform: translateY(0); }
        }

        .mfa-setup-box {
            background: rgba(7, 138, 184, 0.08);
            border: 1px solid rgba(7, 138, 184, 0.25);
            border-radius: 18px;
            padding: 22px;
            margin-bottom: 22px;
        }

        .qr-card {
            background: #ffffff;
            border-radius: 14px;
            padding: 12px;
            display: inline-block;
            box-shadow: 0 8px 24px rgba(0, 0, 0, 0.3);
            border: 2px solid rgba(7, 138, 184, 0.2);
            margin: 12px 0;
        }

        .qr-card img {
            display: block;
            width: 160px;
            height: 160px;
            border-radius: 6px;
        }

        .secret-badge {
            background: rgba(15, 23, 42, 0.85);
            border: 1px solid rgba(255, 255, 255, 0.15);
            border-radius: 12px;
            padding: 8px 14px;
            display: flex;
            align-items: center;
            justify-content: space-between;
            margin-top: 10px;
        }

        .secret-code {
            font-family: 'Consolas', 'Courier New', monospace;
            font-size: 0.95rem;
            letter-spacing: 2px;
            color: var(--brand-primary-light);
            font-weight: 700;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
        }

        .btn-copy-secret {
            background: rgba(255, 255, 255, 0.1);
            border: 1px solid rgba(255, 255, 255, 0.15);
            border-radius: 8px;
            color: #ffffff;
            font-size: 0.78rem;
            font-weight: 600;
            padding: 5px 12px;
            cursor: pointer;
            transition: all 0.2s;
            display: inline-flex;
            align-items: center;
            gap: 6px;
        }

        .btn-copy-secret:hover {
            background: var(--brand-primary);
            border-color: var(--brand-primary);
        }

        /* 6-Digit OTP Box Grid */
        .otp-inputs-grid {
            display: flex;
            gap: 10px;
            justify-content: center;
            margin: 20px 0 24px 0;
        }

        .otp-box {
            width: 52px;
            height: 60px;
            background: var(--input-bg);
            border: 2px solid var(--input-border);
            border-radius: 14px;
            text-align: center;
            font-size: 1.5rem;
            font-weight: 700;
            color: #ffffff;
            transition: all 0.25s ease;
            outline: none;
        }

        .otp-box:focus {
            border-color: var(--brand-primary-light);
            background: rgba(15, 23, 42, 0.9);
            box-shadow: 0 0 0 4px rgba(7, 138, 184, 0.25);
            transform: translateY(-2px);
        }

        .otp-box.filled {
            border-color: rgba(7, 138, 184, 0.5);
            background: rgba(7, 138, 184, 0.12);
        }

        /* Recovery Codes Grid */
        .recovery-codes-container {
            background: rgba(245, 158, 11, 0.08);
            border: 1px solid rgba(245, 158, 11, 0.3);
            border-radius: 18px;
            padding: 22px;
            margin-bottom: 24px;
        }

        .recovery-grid {
            display: grid;
            grid-template-columns: repeat(2, 1fr);
            gap: 8px;
            margin: 14px 0;
        }

        .recovery-code-chip {
            background: rgba(15, 23, 42, 0.85);
            border: 1px solid rgba(245, 158, 11, 0.25);
            border-radius: 8px;
            padding: 8px 12px;
            font-family: monospace;
            font-size: 0.92rem;
            font-weight: 600;
            color: #fbbf24;
            text-align: center;
            letter-spacing: 1.5px;
        }

        /* Alerts & Toasts */
        .toast-banner {
            display: none;
            border-radius: 14px;
            padding: 12px 18px;
            margin-bottom: 20px;
            font-size: 0.88rem;
            font-weight: 500;
            align-items: center;
            gap: 12px;
            animation: shakeAlert 0.4s ease;
        }

        .toast-banner.show {
            display: flex;
        }

        .toast-danger {
            background: rgba(239, 68, 68, 0.15);
            border: 1px solid rgba(239, 68, 68, 0.35);
            color: #fca5a5;
        }

        .toast-success {
            background: rgba(16, 185, 129, 0.15);
            border: 1px solid rgba(16, 185, 129, 0.35);
            color: #6ee7b7;
        }

        .toast-warning {
            background: rgba(245, 158, 11, 0.15);
            border: 1px solid rgba(245, 158, 11, 0.35);
            color: #fcd34d;
        }

        .toast-info {
            background: rgba(7, 138, 184, 0.15);
            border: 1px solid rgba(7, 138, 184, 0.35);
            color: #7dd3fc;
        }

        @keyframes shakeAlert {
            0%, 100% { transform: translateX(0); }
            20%, 60% { transform: translateX(-6px); }
            40%, 80% { transform: translateX(6px); }
        }

        /* Floating Toasts */
        .toast-fixed-container {
            position: fixed;
            top: 24px;
            right: 24px;
            z-index: 9999;
            display: flex;
            flex-direction: column;
            gap: 10px;
            pointer-events: none;
        }

        .floating-toast {
            pointer-events: auto;
            background: rgba(15, 23, 42, 0.95);
            border: 1px solid rgba(255, 255, 255, 0.12);
            backdrop-filter: blur(12px);
            padding: 14px 20px;
            border-radius: 14px;
            box-shadow: 0 10px 30px rgba(0, 0, 0, 0.5);
            color: #ffffff;
            font-size: 0.9rem;
            display: flex;
            align-items: center;
            gap: 12px;
            min-width: 300px;
            max-width: 420px;
            animation: slideInRight 0.3s cubic-bezier(0.4, 0, 0.2, 1);
            transition: all 0.3s;
        }

        @keyframes slideInRight {
            from { opacity: 0; transform: translateX(50px); }
            to { opacity: 1; transform: translateX(0); }
        }

        /* Responsive Breakpoints */
        @media (max-width: 991.98px) {
            .hero-panel {
                display: none;
            }
            .form-panel {
                padding: 40px 28px;
            }
            .login-card {
                max-width: 500px;
                margin: 0 auto;
                min-height: auto;
            }
        }

        @media (max-width: 480px) {
            .otp-box {
                width: 44px;
                height: 52px;
                font-size: 1.3rem;
            }
            .form-panel {
                padding: 32px 20px;
            }
        }
    </style>
</head>
<body>

    <!-- Ambient glowing lights -->
    <div class="ambient-glow-1"></div>
    <div class="ambient-glow-2"></div>
    <div class="ambient-grid"></div>

    <!-- Floating Toast Notification System -->
    <div class="toast-fixed-container" id="toastContainer"></div>

    <!-- Main Login Card Container -->
    <div class="login-wrapper">
        <div class="login-card">
            
            <!-- Left Hero Panel (Enterprise Branding & Features) -->
            <div class="hero-panel">
                <div>
                    <!-- Brand Top Bar -->
                    <div class="d-flex align-items-center justify-content-between mb-4">
                        <div class="d-flex align-items-center gap-3">
                            <img id="adminBrandLogo" alt="KAMKE Logo" class="brand-logo-img">
                            <script>
                                (function() {
                                    const logo = document.getElementById('adminBrandLogo');
                                    const isKamkeApp = window.location.pathname.startsWith('/KAMKEAPP');
                                    logo.src = (isKamkeApp ? '/KAMKEAPP' : '') + '/uploads/kamkelogo.jpg';
                                })();
                            </script>
                            <div>
                                <span class="brand-badge"><i class="bi bi-shield-lock-fill"></i> Enterprise Portal</span>
                            </div>
                        </div>
                    </div>

                    <!-- Hero Content -->
                    <h1 class="hero-title">KAMKE Enterprise Administration</h1>
                    <p class="hero-desc">Secure unified access console for promotional partners, referral engine, payouts, and customer management.</p>

                    <!-- Feature Highlights -->
                    <ul class="feature-list">
                        <li class="feature-item">
                            <div class="feature-icon-box">
                                <i class="bi bi-shield-check"></i>
                            </div>
                            <div class="feature-text">
                                <h6>Two-Factor Security (TOTP)</h6>
                                <p>Standard RFC 6238 encrypted time-based one-time passcodes.</p>
                            </div>
                        </li>
                        <li class="feature-item">
                            <div class="feature-icon-box">
                                <i class="bi bi-graph-up-arrow"></i>
                            </div>
                            <div class="feature-text">
                                <h6>Live Partner & Revenue Engine</h6>
                                <p>Real-time commission tracking, withdrawal slots & RazorpayX payouts.</p>
                            </div>
                        </li>
                        <li class="feature-item">
                            <div class="feature-icon-box">
                                <i class="bi bi-fingerprint"></i>
                            </div>
                            <div class="feature-text">
                                <h6>Audit Logging & Session Defense</h6>
                                <p>Strict role-based access control and encrypted token validation.</p>
                            </div>
                        </li>
                    </ul>
                </div>

                <!-- Hero Footer -->
                <div class="hero-footer">
                    <div class="d-flex align-items-center gap-2">
                        <span class="status-dot"></span>
                        <span>System Status: <strong>Operational</strong></span>
                    </div>
                    <span>v2.4 Enterprise</span>
                </div>
            </div>

            <!-- Right Form Panel -->
            <div class="form-panel">
                
                <!-- Steps Tracker -->
                <div class="steps-container" id="stepsIndicator">
                    <div class="step-pill active" id="pillStep1">
                        <i class="bi bi-1-circle-fill"></i> Credentials
                    </div>
                    <div class="step-line"></div>
                    <div class="step-pill" id="pillStep2">
                        <i class="bi bi-2-circle-fill"></i> Two-Factor Auth
                    </div>
                    <div class="step-line"></div>
                    <div class="step-pill" id="pillStep3">
                        <i class="bi bi-check-circle-fill"></i> Access
                    </div>
                </div>

                <!-- Portal Header -->
                <div class="portal-header">
                    <h3 id="panelTitle">Administrator Login</h3>
                    <p id="panelSubtitle">Enter your credentials to securely access the admin panel</p>
                </div>

                <!-- In-card Alert Banner -->
                <div class="toast-banner toast-danger" id="cardAlert">
                    <i class="bi bi-exclamation-triangle-fill fs-5" id="cardAlertIcon"></i>
                    <span id="cardAlertMessage">Invalid credentials. Please verify your details.</span>
                </div>

                <!-- ================= STEP 1: CREDENTIALS FORM ================= -->
                <div id="credentialsSection">
                    <!-- Username or Email Field -->
                    <div class="mb-3">
                        <label class="custom-label" for="username">
                            <span>Admin Username / Mobile</span>
                        </label>
                        <div class="input-group-custom">
                            <i class="bi bi-person-fill input-icon"></i>
                            <input type="text" id="username" class="custom-input" 
                                   placeholder="Enter admin username or email" 
                                   autocomplete="username" autofocus>
                        </div>
                    </div>

                    <!-- Password Field -->
                    <div class="mb-2">
                        <label class="custom-label" for="password">
                            <span>Password</span>
                        </label>
                        <div class="input-group-custom">
                            <i class="bi bi-lock-fill input-icon"></i>
                            <input type="password" id="password" class="custom-input" 
                                   placeholder="Enter account password" 
                                   autocomplete="current-password">
                            <button type="button" class="input-action-btn" id="togglePasswordBtn" title="Toggle password visibility">
                                <i class="bi bi-eye" id="togglePasswordIcon"></i>
                            </button>
                        </div>
                        <!-- Caps Lock Warning -->
                        <div class="caps-warning" id="capsLockWarning">
                            <i class="bi bi-exclamation-circle-fill"></i> Caps Lock is ON
                        </div>
                    </div>

                    <!-- Remember & Help -->
                    <div class="custom-checkbox-container">
                        <label class="custom-checkbox">
                            <input type="checkbox" id="rememberMe">
                            <span>Remember username</span>
                        </label>
                        <a href="javascript:void(0)" class="forgot-link" id="helpLink">Need help?</a>
                    </div>

                    <!-- Submit Login Button -->
                    <div class="mb-3">
                        <button type="button" id="loginBtn" class="btn-submit-login">
                            <i class="bi bi-box-arrow-in-right fs-5"></i>
                            <span id="loginBtnText">Sign In to Dashboard</span>
                        </button>
                    </div>

                    <div class="text-center mt-3">
                        <small class="text-muted d-flex align-items-center justify-content-center gap-2">
                            <i class="bi bi-shield-lock"></i> MFA authentication required upon sign-in
                        </small>
                    </div>
                </div>

                <!-- ================= STEP 2: MFA CHALLENGE SECTION ================= -->
                <div id="mfaSection" class="mfa-container">
                    
                    <!-- Back Button -->
                    <button type="button" class="btn btn-sm btn-link text-decoration-none text-secondary p-0 mb-3" id="backToLoginBtn">
                        <i class="bi bi-arrow-left me-1"></i> Back to sign in
                    </button>

                    <!-- Initial Setup Instructions (Shown only when mfaSetupRequired is true) -->
                    <div id="mfaSetup" class="mfa-setup-box d-none">
                        <div class="d-flex align-items-center gap-2 mb-2 text-info">
                            <i class="bi bi-qr-code-scan fs-5"></i>
                            <h6 class="mb-0 fw-bold">Step 1: Set Up Authenticator App</h6>
                        </div>
                        <p class="small text-secondary mb-2">
                            Scan the QR code below using <strong>Google Authenticator</strong>, <strong>Microsoft Authenticator</strong>, or <strong>1Password</strong>:
                        </p>
                        
                        <div class="text-center">
                            <div class="qr-card">
                                <img id="mfaQrCode" alt="Scan QR Code" style="display: none;">
                                <div id="qrPlaceholder" class="p-4 text-secondary small">
                                    <div class="spinner-border spinner-border-sm text-info mb-2"></div>
                                    <div>Generating QR Code...</div>
                                </div>
                            </div>
                        </div>

                        <!-- Manual Key -->
                        <div class="mt-2">
                            <span class="small text-muted">Or enter setup key manually:</span>
                            <div class="secret-badge">
                                <span id="mfaSecretDisplay" class="secret-code">JBSW Y3DP EHPK 3PXP</span>
                                <input type="hidden" id="mfaSecret">
                                <button type="button" class="btn-copy-secret" id="copySecretBtn">
                                    <i class="bi bi-clipboard" id="copyIcon"></i>
                                    <span id="copyBtnText">Copy</span>
                                </button>
                            </div>
                        </div>
                    </div>

                    <!-- TOTP Instructions -->
                    <div class="mb-3">
                        <div class="d-flex align-items-center justify-content-between mb-1">
                            <label class="custom-label mb-0" id="mfaInputLabel">
                                <span>Enter 6-Digit Authenticator Code</span>
                            </label>
                            <a href="javascript:void(0)" class="forgot-link small" id="toggleRecoveryBtn">
                                Use emergency backup code
                            </a>
                        </div>
                        <p class="small text-secondary mb-0" id="mfaInstructions">
                            Enter the 6-digit verification code generated by your authenticator app.
                        </p>
                    </div>

                    <!-- 6 Individual Digit Inputs for TOTP -->
                    <div class="otp-inputs-grid" id="otpBoxesContainer">
                        <input type="text" maxlength="1" class="otp-box" inputmode="numeric" pattern="[0-9]*" data-index="0" autofocus>
                        <input type="text" maxlength="1" class="otp-box" inputmode="numeric" pattern="[0-9]*" data-index="1">
                        <input type="text" maxlength="1" class="otp-box" inputmode="numeric" pattern="[0-9]*" data-index="2">
                        <input type="text" maxlength="1" class="otp-box" inputmode="numeric" pattern="[0-9]*" data-index="3">
                        <input type="text" maxlength="1" class="otp-box" inputmode="numeric" pattern="[0-9]*" data-index="4">
                        <input type="text" maxlength="1" class="otp-box" inputmode="numeric" pattern="[0-9]*" data-index="5">
                    </div>

                    <!-- Unified Input (for Recovery Code or fallback) -->
                    <div class="input-group-custom d-none" id="recoveryCodeInputGroup">
                        <i class="bi bi-key-fill input-icon"></i>
                        <input type="text" id="mfaCode" class="custom-input" 
                               placeholder="Enter 8-12 character recovery code" 
                               autocomplete="one-time-code" maxlength="64"
                               style="letter-spacing: 2px; font-family: monospace; font-weight: 600;">
                    </div>

                    <!-- Verify Button -->
                    <div class="mb-3">
                        <button type="button" id="verifyMfaBtn" class="btn-submit-login">
                            <i class="bi bi-shield-check fs-5"></i>
                            <span id="verifyBtnText">Verify & Access Console</span>
                        </button>
                    </div>



                    <div class="text-center">
                        <small class="text-muted" id="totpTimer">
                            <i class="bi bi-clock-history me-1"></i> Codes refresh every 30 seconds
                        </small>
                    </div>
                </div>

                <!-- ================= STEP 3: RECOVERY CODES VAULT (On Initial Enrollment) ================= -->
                <div id="recoveryCodesPanel" class="mfa-container">
                    <div class="recovery-codes-container">
                        <div class="d-flex align-items-center gap-2 mb-2 text-warning">
                            <i class="bi bi-exclamation-diamond-fill fs-5"></i>
                            <h6 class="mb-0 fw-bold">Emergency Backup Recovery Codes</h6>
                        </div>
                        <p class="small text-secondary mb-3">
                            Save these 10 one-time recovery codes in a secure password manager. They will allow you to regain access if you lose your authenticator device. <strong>They will not be shown again.</strong>
                        </p>

                        <!-- Code Grid -->
                        <div class="recovery-grid" id="recoveryCodesGrid"></div>

                        <!-- Hidden pre element for backward compatibility with scripts / tests -->
                        <pre id="recoveryCodes" class="d-none"></pre>

                        <!-- Actions -->
                        <div class="d-flex gap-2 mt-3">
                            <button type="button" class="btn-secondary-custom flex-grow-1" id="copyAllRecoveryBtn">
                                <i class="bi bi-clipboard2-check"></i> Copy All Codes
                            </button>
                            <button type="button" class="btn-secondary-custom flex-grow-1" id="downloadRecoveryBtn">
                                <i class="bi bi-download"></i> Download .TXT
                            </button>
                        </div>
                    </div>

                    <!-- Confirmation Checkbox -->
                    <div class="mb-3">
                        <label class="custom-checkbox">
                            <input type="checkbox" id="savedCodesConfirm" checked>
                            <span class="small text-secondary">I have safely recorded and stored these recovery codes</span>
                        </label>
                    </div>

                    <!-- Finish Button -->
                    <button type="button" id="finishEnrollmentBtn" class="btn-submit-login">
                        <i class="bi bi-arrow-right-circle fs-5"></i>
                        <span>Enter Admin Dashboard</span>
                    </button>
                </div>

            </div>
        </div>
    </div>

    <!-- Help Modal -->
    <div class="modal fade" id="helpModal" tabindex="-1" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content text-light" style="background: #0f172a; border: 1px solid rgba(255,255,255,0.15); border-radius: 20px;">
                <div class="modal-header border-bottom border-secondary">
                    <h5 class="modal-title d-flex align-items-center gap-2">
                        <i class="bi bi-question-circle text-info"></i> Admin Access Assistance
                    </h5>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body">
                    <h6 class="text-info fw-bold">Lost Authenticator Access?</h6>
                    <p class="small text-secondary">
                        If you have lost your mobile device or access to your authenticator application, you can sign in using one of the 10 one-time emergency backup recovery codes provided during MFA enrollment.
                    </p>
                    <h6 class="text-info fw-bold mt-3">Account Locked or Forgotten Password?</h6>
                    <p class="small text-secondary">
                        For security reasons, admin credentials cannot be self-reset via email. Please contact the senior system infrastructure administrator to verify your identity and generate a temporary access key.
                    </p>
                </div>
                <div class="modal-footer border-top border-secondary">
                    <button type="button" class="btn btn-secondary rounded-pill px-4" data-bs-dismiss="modal">Close</button>
                </div>
            </div>
        </div>
    </div>

    <!-- Bootstrap 5 JS -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>

    <script>
    (function() {
        // Determine base context path from the current URL:
        // Local: window.location.pathname starts with /KAMKEAPP (e.g. /KAMKEAPP/login) -> appBase is '/KAMKEAPP'
        // Server: reverse proxy maps root to /KAMKEAPP (e.g. /login or /) -> appBase is ''
        const isContextInUrl = window.location.pathname.startsWith('/KAMKEAPP');
        const appBase = isContextInUrl ? '/KAMKEAPP' : '';
        const API_BASE = window.location.origin + appBase + '/api/auth';

        // Elements
        const usernameInput = document.getElementById('username');
        const passwordInput = document.getElementById('password');
        const togglePasswordBtn = document.getElementById('togglePasswordBtn');
        const togglePasswordIcon = document.getElementById('togglePasswordIcon');
        const capsLockWarning = document.getElementById('capsLockWarning');
        const rememberMeCheckbox = document.getElementById('rememberMe');
        const loginBtn = document.getElementById('loginBtn');
        const loginBtnText = document.getElementById('loginBtnText');
        const credentialsSection = document.getElementById('credentialsSection');
        
        // MFA Elements
        const mfaSection = document.getElementById('mfaSection');
        const mfaSetup = document.getElementById('mfaSetup');
        const mfaSecret = document.getElementById('mfaSecret');
        const mfaSecretDisplay = document.getElementById('mfaSecretDisplay');
        const mfaCode = document.getElementById('mfaCode');
        const copySecretBtn = document.getElementById('copySecretBtn');
        const verifyMfaBtn = document.getElementById('verifyMfaBtn');
        const verifyBtnText = document.getElementById('verifyBtnText');
        const backToLoginBtn = document.getElementById('backToLoginBtn');
        const toggleRecoveryBtn = document.getElementById('toggleRecoveryBtn');
        const otpBoxesContainer = document.getElementById('otpBoxesContainer');
        const recoveryCodeInputGroup = document.getElementById('recoveryCodeInputGroup');
        const otpBoxes = Array.from(document.querySelectorAll('.otp-box'));

        // Recovery codes elements
        const recoveryCodesPanel = document.getElementById('recoveryCodesPanel');
        const recoveryCodesGrid = document.getElementById('recoveryCodesGrid');
        const recoveryCodes = document.getElementById('recoveryCodes');
        const copyAllRecoveryBtn = document.getElementById('copyAllRecoveryBtn');
        const downloadRecoveryBtn = document.getElementById('downloadRecoveryBtn');
        const savedCodesConfirm = document.getElementById('savedCodesConfirm');
        const finishEnrollmentBtn = document.getElementById('finishEnrollmentBtn');

        // Headers & Tracker
        const panelTitle = document.getElementById('panelTitle');
        const panelSubtitle = document.getElementById('panelSubtitle');
        const pillStep1 = document.getElementById('pillStep1');
        const pillStep2 = document.getElementById('pillStep2');
        const pillStep3 = document.getElementById('pillStep3');
        const cardAlert = document.getElementById('cardAlert');
        const cardAlertMessage = document.getElementById('cardAlertMessage');
        const cardAlertIcon = document.getElementById('cardAlertIcon');
        const toastContainer = document.getElementById('toastContainer');
        const helpLink = document.getElementById('helpLink');

        let mfaChallengeToken = null;
        let isRecoveryMode = false;
        let authenticatedUser = null;
        let generatedRecoveryList = [];
        let currentAdminUsername = 'Kamke';

        // -------------------------------------------------------------
        // Toast and Alert Notification Utilities
        // -------------------------------------------------------------
        function showToast(message, type = 'info', duration = 4000) {
            const toast = document.createElement('div');
            toast.className = 'floating-toast';
            
            let iconClass = 'bi-info-circle-fill text-info';
            if (type === 'success') iconClass = 'bi-check-circle-fill text-success';
            if (type === 'danger' || type === 'error') iconClass = 'bi-exclamation-triangle-fill text-danger';
            if (type === 'warning') iconClass = 'bi-exclamation-diamond-fill text-warning';

            toast.innerHTML = `
                <i class="bi ` + iconClass + ` fs-5"></i>
                <div class="flex-grow-1">` + escapeHtml(message) + `</div>
                <button type="button" class="btn-close btn-close-white small" style="font-size: 0.7rem;"></button>
            `;

            const closeBtn = toast.querySelector('.btn-close');
            closeBtn.onclick = () => {
                toast.style.opacity = '0';
                toast.style.transform = 'translateX(50px)';
                setTimeout(() => toast.remove(), 300);
            };

            toastContainer.appendChild(toast);

            setTimeout(() => {
                if (toast.parentElement) {
                    toast.style.opacity = '0';
                    toast.style.transform = 'translateX(50px)';
                    setTimeout(() => toast.remove(), 300);
                }
            }, duration);
        }

        function showAlertBanner(message, type = 'danger') {
            cardAlert.className = 'toast-banner show toast-' + type;
            cardAlertMessage.textContent = message;
            if (type === 'danger') cardAlertIcon.className = 'bi bi-exclamation-triangle-fill fs-5';
            else if (type === 'success') cardAlertIcon.className = 'bi bi-check-circle-fill fs-5';
            else if (type === 'warning') cardAlertIcon.className = 'bi bi-exclamation-diamond-fill fs-5';
            else cardAlertIcon.className = 'bi bi-info-circle-fill fs-5';
        }

        function hideAlertBanner() {
            cardAlert.className = 'toast-banner';
        }

        function escapeHtml(str) {
            return String(str).replace(/[&<>"']/g, function(m) {
                return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[m];
            });
        }

        // -------------------------------------------------------------
        // Password Visibility & Caps Lock
        // -------------------------------------------------------------
        togglePasswordBtn.addEventListener('click', () => {
            const isPassword = passwordInput.getAttribute('type') === 'password';
            passwordInput.setAttribute('type', isPassword ? 'text' : 'password');
            togglePasswordIcon.className = isPassword ? 'bi bi-eye-slash' : 'bi bi-eye';
        });

        passwordInput.addEventListener('keyup', (e) => {
            if (e.getModifierState && e.getModifierState('CapsLock')) {
                capsLockWarning.style.display = 'flex';
            } else {
                capsLockWarning.style.display = 'none';
            }
        });

        // Help Modal Trigger
        helpLink.addEventListener('click', () => {
            const modalEl = document.getElementById('helpModal');
            const bsModal = new bootstrap.Modal(modalEl);
            bsModal.show();
        });

        // -------------------------------------------------------------
        // Step 1: Password Login
        // -------------------------------------------------------------
        loginBtn.addEventListener('click', handlePasswordLogin);

        async function handlePasswordLogin() {
            hideAlertBanner();
            const username = usernameInput.value.trim();
            const password = passwordInput.value.trim();
            currentAdminUsername = username;

            if (!username) {
                showAlertBanner('Please enter your admin username or email.');
                usernameInput.focus();
                return;
            }

            if (!password) {
                showAlertBanner('Please enter your administrator account password.');
                passwordInput.focus();
                return;
            }

            // Remember username handling
            if (rememberMeCheckbox.checked) {
                localStorage.setItem('kamke_remembered_admin', username);
            } else {
                localStorage.removeItem('kamke_remembered_admin');
            }

            try {
                loginBtn.disabled = true;
                loginBtnText.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span> Authenticating...';

                const payload = { username, password, role: 'ADMIN' };
                const res = await fetch(API_BASE + '/loginByOTPorPassword', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(payload)
                });

                const data = await res.json();
                if (!res.ok) {
                    throw new Error(data.message || ('Authentication failed (Code ' + res.status + ')'));
                }

                if (data.status === 'mfa_setup_required' || data.status === 'mfa_required') {
                    beginMfaChallenge(data);
                    return;
                }

                if (data.status !== 'success') {
                    throw new Error(data.message || 'Login failed');
                }

                completeLogin(data.data);
            } catch (err) {
                showAlertBanner(err.message || 'Network error communicating with authentication service.');
            } finally {
                loginBtn.disabled = false;
                loginBtnText.textContent = 'Sign In to Dashboard';
            }
        }

        // -------------------------------------------------------------
        // Step 2: Begin MFA Challenge
        // -------------------------------------------------------------
        function beginMfaChallenge(response) {
            const data = response.data || {};
            mfaChallengeToken = data.challengeToken;
            if (!mfaChallengeToken) {
                showAlertBanner('Security error: No MFA challenge token provided by server.');
                return;
            }

            hideAlertBanner();

            // Transition Steps
            pillStep1.className = 'step-pill completed';
            pillStep1.innerHTML = '<i class="bi bi-check-circle-fill"></i> Credentials';
            pillStep2.className = 'step-pill active';

            // Hide credentials, display MFA
            credentialsSection.style.display = 'none';
            mfaSection.style.display = 'block';

            if (data.mfaSetupRequired) {
                panelTitle.textContent = 'Set Up Authenticator';
                panelSubtitle.textContent = 'Link your mobile authenticator to protect your administrator account';
                mfaSetup.classList.remove('d-none');
                
                // Formatted secret
                const rawSecret = data.secret || '';
                mfaSecret.value = rawSecret;
                mfaSecretDisplay.textContent = rawSecret.replace(/(.{4})/g, '$1 ').trim();

                // QR Code
                if (data.otpauthUri) {
                    const qrImg = document.getElementById('mfaQrCode');
                    const qrPlaceholder = document.getElementById('qrPlaceholder');
                    const qrUrl = 'https://api.qrserver.com/v1/create-qr-code/?size=180x180&data=' + encodeURIComponent(data.otpauthUri);
                    
                    qrImg.onload = () => {
                        qrImg.style.display = 'block';
                        qrPlaceholder.style.display = 'none';
                    };
                    qrImg.onerror = () => {
                        qrPlaceholder.innerHTML = '<span class="text-warning small"><i class="bi bi-exclamation-triangle"></i> QR image failed. Please enter key manually below.</span>';
                    };
                    qrImg.src = qrUrl;
                }
            } else {
                panelTitle.textContent = 'Two-Factor Authentication';
                panelSubtitle.textContent = 'Verify your identity to proceed to the console';
                mfaSetup.classList.add('d-none');
            }

            // Reset and focus OTP input
            clearOtpBoxes();
            otpBoxes[0].focus();
            showToast('Security challenge initiated. Please verify with your authenticator.', 'info');
        }

        // Return to Credentials
        backToLoginBtn.addEventListener('click', () => {
            hideAlertBanner();
            mfaSection.style.display = 'none';
            credentialsSection.style.display = 'block';
            pillStep1.className = 'step-pill active';
            pillStep1.innerHTML = '<i class="bi bi-1-circle-fill"></i> Credentials';
            pillStep2.className = 'step-pill';
            panelTitle.textContent = 'Administrator Login';
            panelSubtitle.textContent = 'Enter your credentials to securely access the admin panel';
            passwordInput.value = '';
            passwordInput.focus();
        });

        // Copy Secret Key
        copySecretBtn.addEventListener('click', () => {
            const keyToCopy = mfaSecret.value;
            if (!keyToCopy) return;

            navigator.clipboard.writeText(keyToCopy).then(() => {
                const copyBtnText = document.getElementById('copyBtnText');
                const copyIcon = document.getElementById('copyIcon');
                copyBtnText.textContent = 'Copied!';
                copyIcon.className = 'bi bi-check-lg';
                showToast('Setup key copied to clipboard!', 'success');
                setTimeout(() => {
                    copyBtnText.textContent = 'Copy';
                    copyIcon.className = 'bi bi-clipboard';
                }, 2500);
            }).catch(() => {
                showToast('Unable to copy automatically. Please copy manually.', 'warning');
            });
        });

        // -------------------------------------------------------------
        // OTP 6-Digit Box Interactive UX
        // -------------------------------------------------------------
        function clearOtpBoxes() {
            otpBoxes.forEach(b => {
                b.value = '';
                b.classList.remove('filled');
            });
            mfaCode.value = '';
        }

        function getOtpValue() {
            if (isRecoveryMode) {
                return mfaCode.value.trim();
            }
            return otpBoxes.map(b => b.value).join('');
        }

        otpBoxes.forEach((box, index) => {
            // Typing digits
            box.addEventListener('input', (e) => {
                const val = box.value.replace(/[^0-9]/g, '');
                box.value = val ? val[val.length - 1] : '';
                
                if (box.value) {
                    box.classList.add('filled');
                    if (index < otpBoxes.length - 1) {
                        otpBoxes[index + 1].focus();
                    }
                } else {
                    box.classList.remove('filled');
                }

                // Synchronize unified hidden input
                mfaCode.value = getOtpValue();

                // If all 6 filled, trigger verification
                if (getOtpValue().length === 6) {
                    verifyMfaBtn.click();
                }
            });

            // Backspace and arrows navigation
            box.addEventListener('keydown', (e) => {
                if (e.key === 'Backspace' && !box.value && index > 0) {
                    otpBoxes[index - 1].focus();
                    otpBoxes[index - 1].value = '';
                    otpBoxes[index - 1].classList.remove('filled');
                    mfaCode.value = getOtpValue();
                } else if (e.key === 'ArrowLeft' && index > 0) {
                    otpBoxes[index - 1].focus();
                } else if (e.key === 'ArrowRight' && index < otpBoxes.length - 1) {
                    otpBoxes[index + 1].focus();
                } else if (e.key === 'Enter') {
                    verifyMfaBtn.click();
                }
            });

            // Paste event support (e.g. copying 6 digits from authenticator app)
            box.addEventListener('paste', (e) => {
                e.preventDefault();
                const pasteData = (e.clipboardData || window.clipboardData).getData('text').trim().replace(/[^0-9]/g, '');
                if (!pasteData) return;

                const chars = pasteData.slice(0, 6).split('');
                chars.forEach((char, i) => {
                    if (otpBoxes[i]) {
                        otpBoxes[i].value = char;
                        otpBoxes[i].classList.add('filled');
                    }
                });

                mfaCode.value = getOtpValue();

                const nextFocus = Math.min(chars.length, otpBoxes.length - 1);
                otpBoxes[nextFocus].focus();

                if (chars.length === 6) {
                    verifyMfaBtn.click();
                }
            });
        });

        // Toggle Recovery Code Mode
        toggleRecoveryBtn.addEventListener('click', () => {
            hideAlertBanner();
            isRecoveryMode = !isRecoveryMode;
            if (isRecoveryMode) {
                otpBoxesContainer.classList.add('d-none');
                recoveryCodeInputGroup.classList.remove('d-none');
                toggleRecoveryBtn.textContent = 'Use standard 6-digit TOTP code';
                document.getElementById('mfaInputLabel').querySelector('span').textContent = 'Emergency Recovery Code';
                document.getElementById('mfaInstructions').textContent = 'Enter one of your 10 alphanumeric backup codes provided at enrollment.';
                mfaCode.value = '';
                mfaCode.focus();
            } else {
                recoveryCodeInputGroup.classList.add('d-none');
                otpBoxesContainer.classList.remove('d-none');
                toggleRecoveryBtn.textContent = 'Use emergency backup code';
                document.getElementById('mfaInputLabel').querySelector('span').textContent = 'Enter 6-Digit Authenticator Code';
                document.getElementById('mfaInstructions').textContent = 'Enter the 6-digit verification code generated by your authenticator app.';
                clearOtpBoxes();
                otpBoxes[0].focus();
            }
        });

        // -------------------------------------------------------------
        // Step 2 Verification API Call
        // -------------------------------------------------------------
        verifyMfaBtn.addEventListener('click', handleMfaVerification);



        async function handleMfaVerification() {
            hideAlertBanner();
            const code = getOtpValue();

            if (!mfaChallengeToken) {
                showAlertBanner('Missing MFA session challenge. Please sign in again.');
                return;
            }

            if (!code || (!isRecoveryMode && code.length !== 6)) {
                showAlertBanner(isRecoveryMode ? 'Please enter a valid recovery code.' : 'Please enter the complete 6-digit verification code.');
                if (!isRecoveryMode) otpBoxes[0].focus();
                else mfaCode.focus();
                return;
            }

            try {
                verifyMfaBtn.disabled = true;
                verifyBtnText.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span> Verifying...';

                const res = await fetch(API_BASE + '/admin/mfa/verify', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({
                        challengeToken: mfaChallengeToken,
                        code: code
                    })
                });

                const data = await res.json();
                if (!res.ok || data.status !== 'success') {
                    throw new Error(data.message || ('Verification failed (Code ' + res.status + ')'));
                }

                const result = data.data || {};
                authenticatedUser = result.user;

                if (authenticatedUser && authenticatedUser.token) {
                    localStorage.setItem('jwtToken', authenticatedUser.token);
                    const isSecure = window.location.protocol === 'https:' ? '; Secure' : '';
                    document.cookie = 'jwtToken=' + encodeURIComponent(authenticatedUser.token) + '; path=/; max-age=604800; SameSite=Lax' + isSecure;
                }

                // Check if initial enrollment returned recovery codes
                if (Array.isArray(result.recoveryCodes) && result.recoveryCodes.length) {
                    showRecoveryCodesVault(result.recoveryCodes);
                } else {
                    completeLogin(authenticatedUser);
                }
            } catch (err) {
                showAlertBanner(err.message || 'MFA verification failed. Please try again.');
                if (!isRecoveryMode) {
                    clearOtpBoxes();
                    otpBoxes[0].focus();
                }
            } finally {
                verifyMfaBtn.disabled = false;
                verifyBtnText.textContent = 'Verify & Access Console';
            }
        }

        // -------------------------------------------------------------
        // Step 3: Recovery Codes Security Vault
        // -------------------------------------------------------------
        function showRecoveryCodesVault(codes) {
            generatedRecoveryList = codes;
            mfaSection.style.display = 'none';
            recoveryCodesPanel.style.display = 'block';

            panelTitle.textContent = 'Save Emergency Recovery Codes';
            panelSubtitle.textContent = 'Store these emergency keys safely before continuing';

            // Update Steps
            pillStep2.className = 'step-pill completed';
            pillStep2.innerHTML = '<i class="bi bi-check-circle-fill"></i> Two-Factor Auth';
            pillStep3.className = 'step-pill active';

            // Populate recovery codes grid
            recoveryCodesGrid.innerHTML = '';
            codes.forEach(code => {
                const chip = document.createElement('div');
                chip.className = 'recovery-code-chip';
                chip.textContent = code;
                recoveryCodesGrid.appendChild(chip);
            });

            // Fill hidden pre element for test compatibility
            recoveryCodes.textContent = codes.join('\n');

            showToast('Two-Factor Authentication activated successfully!', 'success');
        }

        // Copy All Recovery Codes
        copyAllRecoveryBtn.addEventListener('click', () => {
            if (!generatedRecoveryList.length) return;
            const textToCopy = "KAMKE ADMIN RECOVERY CODES\n==========================\n" + 
                               generatedRecoveryList.join('\n') + 
                               "\n\nEach code can only be used once.";
            
            navigator.clipboard.writeText(textToCopy).then(() => {
                showToast('All recovery codes copied to clipboard!', 'success');
                savedCodesConfirm.checked = true;
                finishEnrollmentBtn.disabled = false;
            }).catch(() => {
                showToast('Please select and copy the codes manually.', 'warning');
            });
        });

        // Download Recovery Codes as .txt
        downloadRecoveryBtn.addEventListener('click', () => {
            if (!generatedRecoveryList.length) return;
            const text = "KAMKE ENTERPRISE ADMIN RECOVERY CODES\n" +
                         "Generated: " + new Date().toISOString() + "\n" +
                         "======================================\n\n" +
                         generatedRecoveryList.map((c, i) => (i + 1) + ". " + c).join('\n') +
                         "\n\nStore this document in an encrypted, secure location.";
            
            const blob = new Blob([text], { type: 'text/plain;charset=utf-8' });
            const url = URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = 'kamke-admin-recovery-codes.txt';
            document.body.appendChild(a);
            a.click();
            document.body.removeChild(a);
            URL.revokeObjectURL(url);

            showToast('Recovery codes downloaded to your machine!', 'success');
            savedCodesConfirm.checked = true;
            finishEnrollmentBtn.disabled = false;
        });

        savedCodesConfirm.addEventListener('change', () => {
            finishEnrollmentBtn.disabled = !savedCodesConfirm.checked;
        });

        finishEnrollmentBtn.addEventListener('click', () => {
            completeLogin(authenticatedUser);
        });

        // -------------------------------------------------------------
        // Final Step: Complete Login & Redirect
        // -------------------------------------------------------------
        function completeLogin(user) {
            if (!user || (!user.id && !user.username)) {
                showAlertBanner('The server returned an incomplete administrator profile.');
                return;
            }

            if (user.token) {
                localStorage.setItem('jwtToken', user.token);
                const isSecure = window.location.protocol === 'https:' ? '; Secure' : '';
                document.cookie = 'jwtToken=' + encodeURIComponent(user.token) + '; path=/; max-age=604800; SameSite=Lax' + isSecure;
            }

            localStorage.setItem('userRole', user.role || 'ADMIN');
            localStorage.setItem('userId', user.id || '');
            localStorage.setItem('loginTime', Date.now().toString());

            // Complete tracker
            pillStep3.className = 'step-pill completed';
            panelTitle.textContent = 'Welcome, Administrator';
            panelSubtitle.textContent = 'Session authorized. Redirecting to console...';

            showToast('Authentication successful! Loading dashboard...', 'success');

            const dest = appBase ? (appBase + '/index') : '/index';
            setTimeout(() => {
                window.location.href = dest;
            }, 600);
        }

        // -------------------------------------------------------------
        // Initialization & Hygiene
        // -------------------------------------------------------------
        // Session cleanliness on login page mount
        if (window.location.search.includes('logout') || window.location.search.includes('expired')) {
            localStorage.removeItem('jwtToken');
            localStorage.removeItem('userRole');
            localStorage.removeItem('userId');
            localStorage.removeItem('loginTime');
            document.cookie = 'jwtToken=; path=/; expires=Thu, 01 Jan 1970 00:00:00 GMT; max-age=0;';
        }

        // Pre-fill remembered username
        const rememberedUser = localStorage.getItem('kamke_remembered_admin');
        if (rememberedUser) {
            usernameInput.value = rememberedUser;
            rememberMeCheckbox.checked = true;
            passwordInput.focus();
        } else {
            usernameInput.focus();
        }

        // Enter key shortcuts
        [usernameInput, passwordInput].forEach(inp => {
            inp.addEventListener('keypress', (e) => {
                if (e.key === 'Enter') handlePasswordLogin();
            });
        });

        mfaCode.addEventListener('keypress', (e) => {
            if (e.key === 'Enter') verifyMfaBtn.click();
        });

        console.log('KAMKE Enterprise Admin Login UI initialized.');
    })();
    </script>
</body>
</html>
