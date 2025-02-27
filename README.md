## Backend API Details  

### 1. ✅ Authentication & Security  
- Implemented **JWT-based login** using **Spring Security**  
- Supports **multi-role login** (Admin, Service Provider, Seller, Manufacturer)  

### 2. ✅ User Management API  
- `/register` → Register a new user  
- `/login` → Authenticate user & generate token  
- `/users` → Get all users  
- `/users/{id}` → Get user by ID  
- `/users/{id}` (PUT) → Update user info  
- `/users/{id}` (DELETE) → Delete user  

### 3. ✅ Service Provider API  
- `/saveServiceProvider` → Register a service provider  
- `/getAllServiceProviders` → Fetch all service providers  
- `/getServiceProviderById/{id}` → Get a service provider by ID  
- `/updateServiceProvider/{id}` → Update service provider details  
- `/deleteServiceProvider/{id}` → Remove a service provider  

### 4. ✅ Seller API  
- `/saveSeller` → Register a seller  
- `/getAllSellers` → Get all sellers  
- `/getSellerById/{id}` → Fetch seller details  
- `/updateSeller/{id}` → Modify seller info  
- `/deleteSeller/{id}` → Remove seller  

### 5. ✅ Manufacturer API  
- `/saveManufacturer` → Register a manufacturer  
- `/getAllManufacturers` → Get all manufacturers  
- `/getManufacturerById/{id}` → Fetch manufacturer details  
- `/updateManufacturer/{id}` → Modify manufacturer info  
- `/deleteManufacturer/{id}` → Remove manufacturer  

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
