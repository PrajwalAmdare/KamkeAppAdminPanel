### 🔀 Branch Workflow

1. Do NOT push to `main` or `dev`.
2. Create a feature branch using your name:
   ```bash
   git checkout dev
   git checkout -b yourname/feature-name
git push origin yourname/feature-name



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
