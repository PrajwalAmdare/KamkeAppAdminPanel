
## Backend API Details  

### 1. ✅ Authentication & Security  
- Implemented **JWT-based login** using **Spring Security**  
- Supports **multi-role login** (Admin,Customer, Service Provider, Seller, Manufacturer)  

### 2. ✅ User Management API  
- `/register` → Register a new user  
- `/login` → Authenticate user & generate token   

### 3. ✅ Service Provider API  
- `/api/service-provider/saveServiceProvider` → Register a service provider  
- `/api/service-provider/getAllServiceProviders` → Fetch all service providers  
- `/api/service-provider/getServiceProviderById/{id}` → Get a service provider by ID  
- `/api/service-provider/updateServiceProvider/{id}` → Update service provider details  
- `/api/service-provider/deleteServiceProvider/{id}` → Remove a service provider  

### 4. ✅ Seller API  
- `/api/seller/saveSeller` → Register a seller  
- `/api/seller/getAllSellers` → Get all sellers  
- `/api/seller/getSellerById/{id}` → Fetch seller details  
- `/api/seller/updateSeller/{id}` → Modify seller info  
- `/api/seller/deleteSeller/{id}` → Remove seller  

### 5. ✅ Manufacturer API  
- `/api/manufacturer/saveManufacturer` → Register a manufacturer  
- `/api/manufacturer/getAllManufacturers` → Get all manufacturers  
- `/api/manufacturer/getManufacturerById/{id}` → Fetch manufacturer details  
- `/api/manufacturer/updateManufacturer/{id}` → Modify manufacturer info  
- `/api/manufacturer/deleteManufacturer/{id}` → Remove manufacturer  

### 6. ✅ Product & Category API  
- `/saveCategory` → Add a new category  
- `/listCategories` → Fetch all categories  
- `/getCategoryById/{id}` → Fetch category details  
- `/updateCategory` → Modify category  
- `/deleteCategory/{id}` → Remove category  

### 7. ✅ Orders & Transactions API  
- `/createOrder` → Place a new order  
- `/getOrderById/{id}` → Fetch order details  
- `/listOrders` → Get all orders  
- `/updateOrder/{id}` → Modify order  
- `/deleteOrder/{id}` → Cancel order  

### 8. ✅ Payments API (Razorpay Integration)  
- `/initiatePayment` → Start a payment transaction  
- `/verifyPayment` → Validate payment status  
- `/getPaymentDetails/{id}` → Fetch payment history  

---

## **Frontend Module**  

✅ **Admin Panel**  
- User management  
- Role & permission settings  
- Data analytics & reports  

✅ **Service Provider Dashboard**  
- Add & manage services  
- View customer bookings  

✅ **Seller Panel**  
- Manage product listings  
- Track orders & earnings  

✅ **Manufacturer Portal**  
- Handle bulk orders  
- Track production & dispatch  

✅ **Customer Section**  
- Browse services & products  
- Make secure payments  

---

### 🎯 **Future Enhancements**  
- **Mobile App Integration** (React Native)  
- **Cloud Hosting on AWS**  
- **AI-powered recommendations for users**  

---

Now your **Kamke App README** is **fully structured and project-specific**. 🚀 Let me know if you need modifications! 😊  

## Admin membership and push notification configuration

The Free Membership plan uses a duration of `0` to represent unlimited access. The Active Membership is a 30-day Service Provider plan priced at INR 150; it provides Promotional Partner status and does not gate access to the application.

Admin push delivery uses Firebase Cloud Messaging. Configure `FIREBASE_PROJECT_ID` and `FIREBASE_CREDENTIALS_PATH` in the server environment, pointing the latter to a Firebase service-account JSON file. Keep that credential file outside the repository. Admin pushes are also saved as in-app notifications for recipients with registered device tokens.

Admin panel sign-in requires an authenticator app (TOTP). On first successful password login, the admin panel displays a setup key to add manually in an authenticator app, then asks for a code to finish enrollment. Ten single-use recovery codes are displayed once after enrollment. Admin pages and `/api/admin/**` endpoints require the MFA-authenticated server session.

Before starting a new installation, set `ADMIN_INITIAL_PASSWORD` to a strong initial admin password and `MFA_ENCRYPTION_KEY` to a Base64-encoded 32-byte random key (for example, generate it with `openssl rand -base64 32`). The encryption key protects authenticator secrets in the database and must be backed up securely; losing it prevents MFA verification. Neither secret belongs in source control. For HTTPS deployments set `SESSION_COOKIE_SECURE=true`. Existing installations must rotate any previously configured default admin password before exposing the panel.
