# POS System - Quick Start Guide

## 5-Minute Setup

### Step 1: Open the Project
1. Launch **Android Studio**
2. Open `/Users/lohot.siboro/AndroidStudioProjects/MyApplication`
3. Wait for Gradle sync to complete

### Step 2: Run the Application
1. Click the **Run** button (green play icon)
2. Select your emulator or connected device
3. Wait for the app to build and launch (~30-60 seconds)

### Step 3: Login
- **Username**: `admin`
- **Password**: `123456`
- Click **Login**

### Step 4: Explore Features

#### Add Products
1. Tap "Products" button
2. Click "Add Product"
3. Fill in:
   - Product Name: "Coffee"
   - SKU: "SKU001"
   - Price: "5.99"
   - Stock: "50"
4. Tap "Add Product"

#### Create Order
1. From Dashboard, tap "New Order"
2. Look for products from list
3. Tap a product to add to cart (or search)
4. Set quantity and click "Add to Cart"
5. Add more products if desired
6. Enter customer name: "John Doe"
7. Select payment method: "CASH"
8. Apply discount if desired: "0.00"
9. Click "Complete Order"

#### View Invoice
1. After completing order, invoice appears automatically
2. Review order details and totals
3. Click "Print" to prepare for printing

#### Check Order History
1. From Dashboard, tap "Orders History"
2. View all completed orders
3. Click any order to see full invoice

#### Manage Products
1. Go to Products
2. Click Edit (pencil icon) to modify
3. Click Delete (trash icon) to remove
4. Use search to find products quickly

## Navigation Map

```
┌─────────────────────────────┐
│    LOGIN SCREEN             │
│  (admin / 123456)           │
└──────────────┬──────────────┘
               │
     ┌─────────▼──────────┐
     │   DASHBOARD        │
     │  (Home & Stats)    │
     └┬────────┬──────────┬┐
      │        │          ││
   Products  Orders  New Order
      │        │          │└─→ CART → INVOICE
      │        │          └───────────────────┘
      │        └──────────────┬─────────────────┐
      │                       │                 │
    CRUD           View History          Print Invoice
                               │
                          INVOICE
```

## Keyboard Shortcuts (Emulator)

- **Back**: ESC key
- **Home**: Ctrl+Home
- **Menu**: F2
- **Volume Up**: Ctrl+5
- **Volume Down**: Ctrl+6

## Common Tasks

### Add Multiple Products (Batch)
1. Product 1: "Espresso", "ESPR001", $2.50, Stock: 100
2. Product 2: "Latte", "LATT001", $3.50, Stock: 80
3. Product 3: "Cappuccino", "CAPP001", $4.00, Stock: 75

### Complete a Full Transaction
1. Go to Products
2. Add 2-3 sample products
3. New Order
4. Add each product with quantity
5. Apply $5 discount
6. Complete order
7. View invoice

## Troubleshooting

| Issue | Solution |
|-------|----------|
| App crashes on startup | Clear app data and restart |
| Gradle sync fails | File → Invalidate Caches → Restart |
| Products not appearing | Ensure you added products first |
| Can't add to cart | Check stock availability |
| Invoice shows as empty | Ensure order items were added |

## Tips & Tricks

1. **Search Products**: Use the search bar for quick product lookup
2. **Adjust Quantities**: Click +/- buttons on cart items or type quantity
3. **Discount Application**: Enter discount amount to reduce order total
4. **Order Verification**: Always review invoice before marking complete
5. **Stock Management**: Monitor stock levels in product list

## Database Reset

If you want to start fresh:
1. Settings → Apps → MyApplication
2. Storage → Clear Data
3. Restart the app
4. Login again with demo credentials

## Architecture Overview

```
UI Layer (Compose)
    ↓
ViewModel Layer
    ↓
Repository Layer
    ↓
DAO Layer (Room)
    ↓
SQLite Database
```

All operations are async and thread-safe using Kotlin Coroutines.

## Performance Notes

- **First Launch**: ~5 seconds (database initialization)
- **Product List**: Loads instantly with search
- **Order Creation**: <2 seconds
- **Invoice Generation**: Immediate

## What's Next?

After mastering the basics:

1. **Export Invoices**: Tap Print to generate PDF
2. **Advanced Search**: Use filters in product list
3. **Order Analytics**: Check today's sales on dashboard
4. **Register New User**: Create another account

## Feature Checklist

- ✅ User Authentication (Login/Register)
- ✅ Product CRUD (Create, Read, Update, Delete)
- ✅ Search Products
- ✅ Shopping Cart
- ✅ Order Checkout
- ✅ Invoice Generation
- ✅ Order History
- ✅ Stock Management
- ✅ Tax Calculation (10%)
- ✅ Discount Application
- ✅ Dashboard with Stats

## Demo Scenario

**Scenario: Coffee Shop Daily Operations**

```
Morning Setup:
- Add 5 coffee products with quantities

Customer 1:
- Add 2x Espresso, 1x Cappuccino
- Pay with CASH
- View invoice

Customer 2:
- Add 3x Latte
- Apply $2 discount
- Pay with CARD
- Print invoice

End of Day:
- Check "Orders History" for total sales
- View "Dashboard" for statistics
```

---

**Ready to use!** 🚀

For detailed documentation, see `POS_SYSTEM_README.md`

