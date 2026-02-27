# POS System - Complete Documentation

## Overview
This is a complete Point of Sale (POS) system developed for Android using Kotlin and Jetpack Compose. The system provides comprehensive functionality for managing products, orders, and generating invoices with a professional user interface.

## Features

### 1. **Authentication & User Management**
- Login screen with credential validation
- User registration capability
- Default demo credentials (Username: `admin`, Password: `123456`)
- Session management with local storage

### 2. **Product Management (CRUD)**
- **Create**: Add new products with name, SKU, price, stock quantity, and description
- **Read**: View all products with search and filter capabilities
- **Update**: Edit product details and stock levels
- **Delete**: Remove products from inventory
- Product activation/deactivation
- Stock management with real-time updates

### 3. **Order Management**
- Create new orders with multiple items
- View complete order history
- Order details with line items
- Order status tracking (PENDING, COMPLETED, CANCELLED)
- Customer information capture
- Order deletion with confirmation

### 4. **Shopping Cart/Checkout**
- Add products to cart with quantity selection
- Update quantities inline
- Remove items from cart
- Subtotal, tax, and discount calculations
- Multiple payment methods (CASH, CARD, ONLINE)
- Customer name input
- Discount application
- Order finalization with automatic stock deduction

### 5. **Invoice Management**
- Professional invoice generation
- Invoice preview screen
- Invoice printing capability (framework ready)
- Invoice details including:
  - Order number and date/time
  - Customer information
  - Item list with quantities and prices
  - Subtotal, tax, and discount
  - Total amount
  - Payment method

### 6. **Dashboard**
- Today's statistics (order count and total sales)
- Quick action buttons to all major features
- User information display
- Logout functionality

## Project Structure

```
com.example.myapplication/
├── data/
│   ├── database/
│   │   └── AppDatabase.kt                 # Room database setup
│   ├── entities/
│   │   ├── UserEntity.kt
│   │   ├── ProductEntity.kt
│   │   ├── OrderEntity.kt
│   │   └── OrderItemEntity.kt
│   ├── dao/
│   │   ├── UserDao.kt
│   │   ├── ProductDao.kt
│   │   ├── OrderDao.kt
│   │   └── OrderItemDao.kt
│   └── repository/
│       ├── UserRepository.kt
│       ├── ProductRepository.kt
│       └── OrderRepository.kt
├── ui/
│   ├── screens/
│   │   ├── LoginScreen.kt
│   │   ├── DashboardScreen.kt
│   │   ├── ProductListScreen.kt
│   │   ├── ProductFormScreen.kt
│   │   ├── CartScreen.kt
│   │   ├── OrderListScreen.kt
│   │   └── InvoiceScreen.kt
│   ├── navigation/
│   │   └── PosNavGraph.kt                 # Navigation routing
│   └── theme/
│       └── (existing theme files)
├── viewmodel/
│   ├── AuthViewModel.kt
│   ├── ProductViewModel.kt
│   ├── CartViewModel.kt
│   └── OrderViewModel.kt
├── util/
│   ├── Constants.kt
│   └── Formatters.kt
└── MainActivity.kt
```

## Database Schema

### Users Table
- `id`: Long (Primary Key)
- `username`: String (Unique)
- `password`: String
- `email`: String
- `createdAt`: Long

### Products Table
- `id`: Long (Primary Key)
- `name`: String
- `description`: String
- `price`: Double
- `stock`: Int
- `sku`: String (Unique)
- `imageUrl`: String
- `createdAt`: Long
- `isActive`: Boolean

### Orders Table
- `id`: Long (Primary Key)
- `orderNumber`: String (Unique)
- `customerName`: String
- `totalAmount`: Double
- `taxAmount`: Double
- `discountAmount`: Double
- `orderStatus`: String
- `createdAt`: Long
- `paymentMethod`: String

### OrderItems Table
- `id`: Long (Primary Key)
- `orderId`: Long (Foreign Key)
- `productId`: Long (Foreign Key)
- `quantity`: Int
- `unitPrice`: Double
- `lineTotal`: Double

## Technology Stack

### Core
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM with Repository Pattern

### Dependencies
- **Database**: Room (SQLite)
- **Navigation**: Jetpack Navigation Compose
- **Lifecycle**: ViewModel & StateFlow
- **Coroutines**: For async operations
- **Material3**: Material Design Components

### Key Libraries Versions
- Room: 2.6.1
- Navigation Compose: 2.7.5
- Lifecycle ViewModel: 2.6.1
- Android Gradle Plugin: 8.11.1
- Kotlin: 2.0.21

## Navigation Flow

```
Login Screen
    ↓
Dashboard Screen
    ├→ Products List Screen
    │     ├→ Add Product Screen
    │     └→ Edit Product Screen
    ├→ Orders History Screen
    │     └→ Invoice Screen
    └→ New Order/Checkout Screen
          └→ Invoice Screen (after checkout)
```

## Key ViewModels

### AuthViewModel
- Manages login/registration
- Tracks authentication state
- Stores current user information

### ProductViewModel
- CRUD operations for products
- Product search and filtering
- Stock management

### CartViewModel
- Shopping cart management
- Item quantity updates
- Discount application
- Tax calculations
- Order checkout processing

### OrderViewModel
- Retrieve order history
- Order details and items
- Today's statistics (order count, sales total)
- Order deletion

## Constants

Default authentication:
- **Username**: `admin`
- **Password**: `123456`
- **Email**: `admin@pos.com`

Tax Rate: 10%
Currency: US Dollar ($)

## How to Use

### 1. **Starting the Application**
```
1. Launch the app
2. Login with default credentials (admin/123456) or register new account
3. You'll be directed to the Dashboard
```

### 2. **Managing Products**
```
1. Tap "Products" button on Dashboard
2. View all available products
3. Search products using search bar
4. Tap "Add Product" to create new product
5. Fill in product details and save
6. Edit or delete products from the list
```

### 3. **Creating Orders**
```
1. Tap "New Order" or select from Dashboard
2. Browse available products
3. Add products to cart with desired quantities
4. Adjust quantities or remove items as needed
5. Enter customer name (optional)
6. Select payment method
7. Apply discount if needed
8. Review totals and click "Complete Order"
```

### 4. **Viewing Invoices**
```
1. Complete an order to automatically generate invoice
2. Or go to "Orders History" to view and print previous invoices
3. Invoice shows all details including items, totals, and payment info
4. Tap "Print" button to prepare invoice for printing
```

### 5. **Order History**
```
1. Navigate to "Orders History" from Dashboard
2. View all past orders with details
3. Click an order to view its invoice
4. Delete orders if needed
```

## Calculations

### Order Total Calculation
```
Subtotal = Sum of (Quantity × Unit Price) for all items
Tax = Subtotal × 10%
Total = Subtotal + Tax - Discount
```

### Stock Management
- Stock decreases when order is completed
- Stock increases when order items are removed
- Real-time stock validation during checkout

## Error Handling

- Input validation on all forms
- Duplicate SKU prevention
- Stock availability checks
- Graceful error messages to users
- Database transaction safety with Room

## Future Enhancements

1. **PDF Export**: Generate PDF invoices
2. **Email Integration**: Send invoices via email
3. **Advanced Analytics**: Daily/weekly sales reports
4. **Multi-currency Support**: Support multiple currencies
5. **Barcode Scanning**: Product search via barcode
6. **Customer Management**: Maintain customer database
7. **Inventory Alerts**: Low stock notifications
8. **User Roles**: Admin, Cashier, Manager roles
9. **Cloud Sync**: Sync data with backend server
10. **Receipt Printer Integration**: Direct receipt printing

## Building & Running

### Prerequisites
- Android Studio with Kotlin support
- Android SDK 29+ (min version)
- Android SDK 36 (target version)

### Build Steps
```bash
1. Open project in Android Studio
2. Wait for Gradle sync to complete
3. Run → Run 'app' or click the Run button
4. Select your emulator or device
```

### Gradle Build
```bash
# Build APK
./gradlew build

# Build and install on device
./gradlew installDebug
```

## Testing

### Manual Testing Scenarios

1. **Authentication**
   - Login with correct credentials
   - Login with incorrect credentials
   - Register new user
   - Duplicate username prevention

2. **Product Management**
   - Add product with all fields
   - Add product with missing fields (should show error)
   - Search for products
   - Edit product
   - Delete product

3. **Orders**
   - Add product to cart
   - Increase/decrease quantity
   - Remove from cart
   - Apply discount
   - Complete order
   - View invoice

4. **Data Persistence**
   - Kill app and relaunch
   - Verify data persists

## Troubleshooting

### App Won't Build
- Clean build: `./gradlew clean build`
- Invalidate caches: Android Studio → File → Invalidate Caches

### Database Issues
- App uses `fallbackToDestructiveMigration()` so schema changes will clear data
- Clear app data: Settings → Apps → MyApplication → Storage → Clear Data

### Navigation Issues
- Ensure all screens are properly declared in `PosNavGraph.kt`
- Check route constants in `Constants.kt`

## Performance Notes

- All database operations run on background threads via coroutines
- UI state management through StateFlow and collectAsState
- Lazy composition of list items for better performance
- Efficient database queries with proper indexing on SKU and orderNumber

## Security Considerations

- Passwords stored locally (enhancement: add bcrypt hashing)
- No API keys or secrets in code
- Input validation on all user inputs
- SQL injection prevented via Room parameterized queries

## Support & Documentation

For issues or questions:
1. Check this README
2. Review the code comments in key files
3. Consult Android documentation:
   - [Room Documentation](https://developer.android.com/training/data-storage/room)
   - [Compose Documentation](https://developer.android.com/jetpack/compose)
   - [ViewModel Guide](https://developer.android.com/topic/libraries/architecture/viewmodel)

## License

This project is created for demonstration purposes.

---

## Quick Reference - Demo Credentials

**Login Credentials:**
- Username: `admin`
- Password: `123456`

**Default Settings:**
- Tax Rate: 10%
- Currency: US Dollar ($)
- Min SDK: 29
- Target SDK: 36

---

**Last Updated**: February 2026
**Version**: 1.0

