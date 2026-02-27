# POS System - Screens & Features Reference

## Screen Breakdown

### 1. LOGIN SCREEN
**File**: `LoginScreen.kt`

#### Features
- Username input field
- Password input field
- Login button
- Register link
- Demo credentials display
- Error messages via Snackbar
- Loading indicator during authentication

#### User Actions
- Enter username and password
- Tap "Login" to authenticate
- Tap "Don't have an account? Register" to create new account
- View demo credentials (admin/123456)

#### Validation
- Username required
- Password required
- Login button enabled only when both fields filled

#### State Management
- Managed by `AuthViewModel`
- Tracks authentication status
- Displays error messages

---

### 2. REGISTER SCREEN
**File**: `LoginScreen.kt` (Conditional rendering)

#### Features
- Username input field
- Email input field
- Password input field
- Register button
- Back to Login link
- Loading indicator
- Success/error messages

#### User Actions
- Enter username, email, and password
- Tap "Register" to create account
- Tap "Back to Login" to cancel
- Auto-switches to login on success

#### Validation
- All fields required
- Username availability check
- Email format validation
- Password strength (basic)

---

### 3. DASHBOARD SCREEN
**File**: `DashboardScreen.kt`

#### Features
- Header with app title and username
- Logout button in header
- Today's Statistics Cards:
  - Total Orders count
  - Total Sales amount
- Quick Action Buttons:
  - Products (manage inventory)
  - Orders History (view past orders)
  - New Order (create new order)

#### Information Displayed
- Current username
- Today's order count (from database)
- Today's total sales (from database)

#### User Actions
- Tap "Products" → Navigate to ProductListScreen
- Tap "Orders History" → Navigate to OrderListScreen
- Tap "New Order" → Navigate to CartScreen
- Tap "Logout" → Return to LoginScreen

#### State Management
- Managed by `OrderViewModel`
- Displays real-time statistics

---

### 4. PRODUCT LIST SCREEN
**File**: `ProductListScreen.kt`

#### Features
- Top app bar with:
  - Screen title "Products"
  - Home icon button
  - Shopping cart icon button
- Search bar for product search
- Product listing (card-based)
- Add Product button (floating)
- Cart button (floating)
- Empty state message

#### Product Card Display
- Product name (large text)
- SKU (small text)
- Stock quantity (small text)
- Price (formatted with currency)
- Edit button (pencil icon)

#### User Actions
- Type in search bar to filter products
- Tap "Add Product" button → Navigate to ProductFormScreen
- Tap Edit button on product → Navigate to ProductFormScreen with product data
- Tap Shopping Cart button → Navigate to CartScreen
- Tap Home icon → Navigate to DashboardScreen

#### State Management
- Managed by `ProductViewModel`
- Real-time product list updates
- Search filtering

#### Sorting
- Default: alphabetical by name
- Search results: by relevance

---

### 5. PRODUCT FORM SCREEN
**File**: `ProductFormScreen.kt`

#### Features
- Back arrow button in header
- Title changes based on create vs edit mode
- Form fields:
  - Product Name (required)
  - SKU (required)
  - Price (decimal, required)
  - Stock Quantity (integer, required)
  - Description (optional)
- Cancel button
- Add/Update Product button
- Danger Zone section (edit mode only):
  - Delete Product button

#### Validations
- Product name required
- SKU required
- Price must be valid decimal
- Stock must be valid integer
- Error messages display inline

#### User Actions
- Fill in product details
- Tap "Cancel" → Go back without saving
- Tap "Add Product" (create) → Save and navigate back
- Tap "Update Product" (edit) → Save changes and navigate back
- Tap "Delete Product" → Remove product and navigate back

#### State Management
- Managed by `ProductViewModel`
- Auto-refresh list after changes
- Success messages displayed

#### Mode Support
- Create mode: No product data
- Edit mode: Pre-filled with existing data

---

### 6. SHOPPING CART SCREEN
**File**: `CartScreen.kt`

#### Features
- Back arrow button in header
- Screen title: "Shopping Cart"
- Cart items list (if items exist):
  - Product name
  - Unit price
  - Quantity controls (+/- buttons and input field)
  - Line total price
  - Remove button per item
- Empty state message (if no items)
- Checkout summary section:
  - Customer name input
  - Payment method selector (buttons):
    - CASH (default)
    - CARD
    - ONLINE
  - Discount amount input
  - Summary display:
    - Subtotal
    - Tax (10%)
    - Discount
    - TOTAL (highlighted)
- Action buttons:
  - Continue Shopping
  - Complete Order

#### Cart Item Row Features
- Product information
- Quantity adjustment (-, input, +)
- Remove item button
- Line total calculation

#### Calculation Logic
- Subtotal = Sum of (Quantity × Price)
- Tax = Subtotal × 10%
- Discount = User-entered amount
- Total = Subtotal + Tax - Discount

#### User Actions
- Adjust item quantities
- Remove items from cart
- Enter customer name
- Select payment method
- Apply discount
- Complete order (generates invoice)
- Continue shopping (navigate back)

#### State Management
- Managed by `CartViewModel`
- Real-time total calculations
- Async checkout processing

#### Validation
- Discount cannot exceed subtotal
- At least one item required
- Loading state during checkout

---

### 7. ORDER LIST SCREEN
**File**: `OrderListScreen.kt`

#### Features
- Back arrow button in header
- Screen title: "Orders History"
- Order listing (card-based)
- Empty state message (if no orders)
- Loading indicator

#### Order Card Display
- Order number
- Customer name
- Date and time
- Order status
- Total amount
- Delete button (trash icon)

#### User Actions
- Tap order card → Navigate to InvoiceScreen for that order
- Tap delete icon → Remove order
- Tap back button → Return to Dashboard

#### State Management
- Managed by `OrderViewModel`
- Automatic order list refresh
- Real-time updates

#### Sorting
- Default: newest first (descending date)

#### Filtering (Future)
- By date range
- By status
- By customer

---

### 8. INVOICE SCREEN
**File**: `InvoiceScreen.kt`

#### Features
- Back arrow button in header
- Screen title: "Invoice - {OrderNumber}"
- Professional invoice layout with:

##### Header Section
- "INVOICE" title
- Order number
- Current date and time

##### Bill To Section
- Customer name
- Payment method

##### Items Section
- Table with columns:
  - Item (product ID)
  - Qty (quantity)
  - Unit Price
  - Total
- One row per order item

##### Summary Section
- Subtotal
- Tax (10% included)
- Discount
- TOTAL (highlighted)

##### Footer
- Thank you message

#### User Actions
- Review invoice details
- Tap "Back to Orders" → Navigate back to OrderListScreen
- Tap "Print" → Prepare invoice for printing
- View all order details and calculations

#### State Management
- Managed by `OrderViewModel`
- Displays order data from database

#### Print Support
- Professional layout ready for printing
- All calculations shown
- Professional formatting

---

## Screen Navigation Flow

```
┌─────────────────────────────────────────────────┐
│                 LOGIN SCREEN                    │
│  (or REGISTER SCREEN - optional)                │
└──────────────────────┬──────────────────────────┘
                       │
                       ↓ [Login Success]
                       
┌─────────────────────────────────────────────────┐
│              DASHBOARD SCREEN                   │
│        (Home - Stats & Quick Actions)           │
└─────┬─────────────────┬───────────────────┬─────┘
      │                 │                   │
      ↓                 ↓                   ↓
   Products          Orders              New Order
   ListScreen        ListScreen           CartScreen
      │                 │                   │
      ├→ ProductForm    │                   │
      │  Screen         │                   ├→ Invoice Screen
      │  (Add/Edit)     │                   │  (Auto-generated)
      │                 │                   │
      │                 ├→ Invoice Screen   │
      │                 │  (View)           │
      │                 │                   │
      ↓                 ↓                   ↓
   Back to          Back to            Back to
   Products         Orders             Dashboard
   
   [Any Screen] ← [Logout Button] → [Login Screen]
```

## Common User Workflows

### Workflow 1: Add and Sell a Product
```
1. Login (admin/123456)
2. Dashboard → Products
3. Click "Add Product"
4. Fill details → Save
5. Dashboard → New Order
6. Add product to cart
7. Adjust quantity
8. Select payment method
9. Complete Order
10. View Invoice
```

### Workflow 2: Check Today's Sales
```
1. Login
2. View Dashboard statistics
3. Click "Orders History"
4. Review all orders from today
5. Click any order → View invoice
```

### Workflow 3: Manage Inventory
```
1. Login
2. Dashboard → Products
3. Search for product
4. Click Edit
5. Update stock/price/details
6. Save changes
7. Or Delete if discontinued
```

### Workflow 4: Process Multiple Orders
```
1. Login
2. For each customer:
   - Dashboard → New Order
   - Add products to cart
   - Enter customer name
   - Select payment method
   - Complete Order
   - Print invoice if needed
```

## UI Components Used

### Composables by Screen

| Screen | Components |
|--------|------------|
| Login | TextField, Button, Text, Column, Row, Card |
| Dashboard | Button, Card, Text, Row, Column, Icon, IconButton |
| Product List | TextField, Card, Row, LazyColumn, IconButton, Button |
| Product Form | OutlinedTextField, Button, Card, Column, Text |
| Cart | Button, Card, Row, LazyColumn, TextField, Text |
| Orders | Card, Row, LazyColumn, Text, IconButton, Column |
| Invoice | Card, Text, Divider, Column, Row, Text |

### Material3 Components
- Material3 Theme
- Primary & Surface Colors
- Typography Styles
- Shapes & Spacing

### Icons Used
- Search
- Add
- Edit
- Delete
- ShoppingCart
- ArrowBack
- Home
- ExitToApp
- List

## State Management Pattern

All screens use:
- `ViewModel` for state management
- `StateFlow` for reactive updates
- `collectAsState()` in Compose
- `LaunchedEffect` for side effects
- Coroutines for async operations

---

## Performance Considerations

- **Lazy Composition**: Lists use LazyColumn for efficiency
- **State Hoisting**: Minimizes recompositions
- **Async Operations**: Database calls don't block UI
- **Memory**: Images not stored locally (optimization)

---

## Accessibility Features (Currently)
- Proper content descriptions for icons
- Readable text sizes
- Sufficient color contrast
- Logical tab order

---

## Next Steps for Enhancement

1. Add product images
2. Implement offline support
3. Add sync with backend
4. Support multiple users/roles
5. Add analytics dashboard
6. Implement barcode scanning
7. PDF export for invoices
8. Email integration

---

**Reference**: Comprehensive screen documentation for POS System v1.0

