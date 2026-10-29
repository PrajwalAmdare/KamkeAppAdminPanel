<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Push Notifications - Promotional Partner | Kamke Admin</title>

    <!-- Design System CSS -->
    <link rel="stylesheet" href="css/admin.css">
    <link rel="stylesheet" href="css/partnerModule.css">

    <!-- Icons & Fonts -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <link rel="stylesheet" href="https://maxcdn.bootstrapcdn.com/bootstrap/4.5.2/css/bootstrap.min.css">

    <!-- External Utilities -->
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
</head>
<body>
    <jsp:include page="sidenav.jsp"></jsp:include>
    <jsp:include page="header.jsp"></jsp:include>

    <main id="main" class="main">
        <!-- Page Title & Breadcrumbs -->
        <div class="pagetitle mb-3">
            <h1>Promotional Partner - Push Notifications</h1>
            <nav>
                <ol class="breadcrumb">
                    <li class="breadcrumb-item"><a href="index"><i class="bi bi-house-door"></i></a></li>
                    <li class="breadcrumb-item">Promotional Partner</li>
                    <li class="breadcrumb-item active">Push Notifications</li>
                </ol>
            </nav>
        </div>

        <!-- 1. Compose Form & Live Phone Preview -->
        <div class="row mb-4">
            <!-- Left: Compose Form -->
            <div class="col-lg-7 mb-4 mb-lg-0">
                <div class="card shadow-sm border h-100">
                    <div class="card-header bg-white py-3 border-bottom d-flex align-items-center">
                        <i class="fa-solid fa-paper-plane text-primary mr-2" style="font-size: 18px;"></i>
                        <h5 class="mb-0 font-weight-bold text-dark" style="font-size: 16px;">Compose Push Notification</h5>
                    </div>
                    <div class="card-body p-4">
                        <form id="composeNotificationForm" onsubmit="submitNotification(event)">
                            <!-- Audience Selection -->
                            <div class="form-group mb-3">
                                <label class="font-weight-bold text-dark">Target Audience <span class="text-danger">*</span></label>
                                <select id="targetAudienceSelect" class="form-control" required onchange="handleAudienceChange()">
                                    <option value="ALL">All Users (Full Community)</option>
                                    <option value="SERVICE_PROVIDER">Service Providers Only</option>
                                    <option value="ACTIVE_MEMBERS">Active Members (Paid/Valid Plan)</option>
                                    <option value="INACTIVE_MEMBERS">Inactive Members (Free/Expired)</option>
                                    <option value="REFERRAL_CODE">Users Under a Specific Referral Code</option>
                                    <option value="SINGLE_USER">Single User (Specific Mobile / ID)</option>
                                </select>
                            </div>

                            <!-- Dynamic Target Input (Code / Single User) -->
                            <div class="form-group mb-3" id="targetValueGroup" style="display: none;">
                                <label class="font-weight-bold text-dark" id="targetValueLabel">Referral Code</label>
                                <input type="text" id="targetValueInput" class="form-control" placeholder="Enter code or mobile number" list="notifCodeSuggestionsList" autocomplete="off">
                                <datalist id="notifCodeSuggestionsList"></datalist>
                                <small class="text-muted" id="targetValueHint">Enter the exact unique referral code.</small>
                            </div>

                            <!-- Notification Title -->
                            <div class="form-group mb-3">
                                <label class="font-weight-bold text-dark">Notification Title <span class="text-danger">*</span></label>
                                <input type="text" id="notificationTitle" class="form-control" placeholder="e.g. Exclusive 20% Referral Commission Bonus!" required maxlength="100">
                            </div>

                            <!-- Notification Message -->
                            <div class="form-group mb-3">
                                <label class="font-weight-bold text-dark">Message Body <span class="text-danger">*</span></label>
                                <textarea id="notificationMessage" class="form-control" rows="3" placeholder="Write your notification message here..." required maxlength="300"></textarea>
                                <div class="text-right mt-1"><small class="text-muted" id="charCount">0 / 300</small></div>
                            </div>

                            <!-- Optional Image & Deep Link -->
                            <div class="row">
                                <div class="col-md-6 form-group mb-3">
                                    <label class="font-weight-bold text-dark">Optional Banner Image URL</label>
                                    <input type="url" id="notificationImage" class="form-control" placeholder="https://example.com/banner.jpg">
                                </div>
                                <div class="col-md-6 form-group mb-3">
                                    <label class="font-weight-bold text-dark">Optional Deep Link / URL</label>
                                    <input type="text" id="notificationDeepLink" class="form-control" placeholder="e.g. kamke://membership or URL">
                                </div>
                            </div>

                            <!-- Send Options: Send Now vs Schedule -->
                            <div class="form-group mb-3 p-3 bg-light rounded border">
                                <label class="font-weight-bold text-dark mb-2 d-block">Dispatch Schedule</label>
                                <div class="d-flex align-items-center gap-4">
                                    <div class="custom-control custom-radio mr-4">
                                        <input type="radio" id="sendOptionNow" name="sendOption" class="custom-control-input" value="NOW" checked onchange="handleScheduleToggle()">
                                        <label class="custom-control-label font-weight-bold" for="sendOptionNow">
                                            <i class="fa-solid fa-bolt text-warning mr-1"></i> Send Immediately
                                        </label>
                                    </div>
                                    <div class="custom-control custom-radio">
                                        <input type="radio" id="sendOptionSchedule" name="sendOption" class="custom-control-input" value="SCHEDULE" onchange="handleScheduleToggle()">
                                        <label class="custom-control-label font-weight-bold" for="sendOptionSchedule">
                                            <i class="fa-solid fa-calendar-clock text-primary mr-1"></i> Schedule for Later
                                        </label>
                                    </div>
                                </div>

                                <!-- Schedule Datetime Input -->
                                <div class="mt-3" id="scheduleDateTimeContainer" style="display: none;">
                                    <label class="font-weight-bold text-secondary" style="font-size: 13px;">Select Date & Time (IST):</label>
                                    <input type="datetime-local" id="scheduledDateTime" class="form-control" style="max-width: 320px;">
                                </div>
                            </div>

                            <!-- Submit Button -->
                            <button type="submit" class="btn btn-primary px-4 py-2 font-weight-bold" id="submitBtn">
                                <i class="fa-solid fa-paper-plane mr-2"></i> Send Notification
                            </button>
                        </form>
                    </div>
                </div>
            </div>

            <!-- Right: Interactive Smartphone Preview -->
            <div class="col-lg-5">
                <div class="card shadow-sm border h-100">
                    <div class="card-header bg-white py-3 border-bottom d-flex justify-content-between align-items-center">
                        <h5 class="mb-0 font-weight-bold text-dark" style="font-size: 16px;">
                            <i class="bi bi-phone text-primary mr-1"></i> Live Device Preview
                        </h5>
                        <span class="badge badge-light border text-muted">Android / iOS</span>
                    </div>
                    <div class="card-body p-3 d-flex justify-content-center align-items-center">
                        <div class="phone-mockup">
                            <div class="phone-notch"></div>
                            <div class="phone-screen">
                                <!-- Phone Header Status Bar -->
                                <div class="phone-time-bar">
                                    <span id="previewCurrentTime">09:41</span>
                                    <span>
                                        <i class="fa-solid fa-signal mr-1"></i>
                                        <i class="fa-solid fa-wifi mr-1"></i>
                                        <i class="fa-solid fa-battery-full"></i>
                                    </span>
                                </div>

                                <!-- Live Interactive Notification Banner -->
                                <div class="phone-notification-banner" id="previewBanner">
                                    <div class="phone-notif-header">
                                        <div class="phone-app-info">
                                            <img src="https://admin.kamke.in/uploads/kamkelogo.jpg" alt="Kamke" class="phone-app-icon" onerror="this.src='favicon.ico'">
                                            <span class="phone-app-name">Kamke Partner</span>
                                        </div>
                                        <span class="phone-notif-time">now</span>
                                    </div>
                                    <div class="phone-notif-title" id="previewTitle">Notification Title Preview</div>
                                    <div class="phone-notif-message" id="previewMessage">Your composed notification message will appear here live as you type.</div>
                                    <img src="" id="previewImage" class="phone-notif-image" alt="Notification Banner">
                                </div>

                                <!-- Decorative Phone Lockscreen Wallpaper Elements -->
                                <div class="text-center text-white mt-5 pt-4" style="opacity: 0.6;">
                                    <div style="font-size: 42px; font-weight: 200;" id="phoneClockLarge">09:41</div>
                                    <div style="font-size: 13px;" id="phoneDateLarge">Monday, 26 October</div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- 2. Campaign History Table Card -->
        <div class="pp-table-card">
            <div class="pp-table-header">
                <h5 class="pp-table-title">
                    <i class="fa-solid fa-clock-rotate-left text-primary"></i> Notification Dispatch History
                </h5>
                <div class="d-flex align-items-center">
                    <div class="input-group input-group-sm mr-3" style="width: 220px;">
                        <input type="text" id="historySearchInput" class="form-control" placeholder="Search history...">
                    </div>
                    <button type="button" class="btn btn-outline-secondary btn-sm" onclick="loadNotificationHistory()" title="Refresh History">
                        <i class="bi bi-arrow-clockwise"></i>
                    </button>
                </div>
            </div>

            <div class="pp-table-responsive">
                <table class="pp-table" id="historyTable">
                    <thead>
                        <tr>
                            <th style="width: 50px;">#</th>
                            <th>Title & Message</th>
                            <th>Target Audience</th>
                            <th>Sent / Scheduled Time</th>
                            <th class="text-center" style="width: 140px;">Delivered Count</th>
                            <th class="text-center" style="width: 130px;">Status</th>
                        </tr>
                    </thead>
                    <tbody id="historyTableBody">
                        <!-- Loaded dynamically -->
                    </tbody>
                </table>
            </div>

            <!-- Server-Side Pagination Bar -->
            <div class="pp-pagination" id="historyPaginationBar">
                <div class="pp-page-info" id="historyPageInfoText">Showing 0 of 0 campaigns</div>
                <div class="pp-page-controls" id="historyPageControls">
                    <!-- Dynamic page controls -->
                </div>
            </div>
        </div>

    </main>

    <!-- Custom Scripts -->
    <script src="js/adminCsrf.js"></script>
    <script src="js/Admin/partnerCommon.js"></script>
    <script src="js/Admin/partnerNotifications.js"></script>
</body>
</html>
