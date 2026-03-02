# Business Flow: Product Options & Order Creation

Complete end-to-end flow from **product setup by admin** to **order placed by customer on mobile**.

---

## Phase 1 — Admin: Product Setup (Back-office / Admin Panel)

```
┌─────────────────────────────────────────────────────────────────────────┐
│                     ADMIN SETUP FLOW                                    │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  ┌─────────────────────────┐                                            │
│  │  STEP 1: CREATE PRODUCT │                                            │
│  │                         │   POST /api/products                       │
│  │  Name: "Latte"          │   {                                        │
│  │  Price: 25000           │     "name": "Latte",                       │
│  │  SKU: "BEV-001"         │     "price": 25000,                        │
│  │  Stock: 100             │     "stock": 100,                          │
│  │                         │     "sku": "BEV-001"                       │
│  └───────┬─────────────────┘   }                                        │
│          │ Response: productId = 1                                      │
│          ▼                                                              │
│  ┌─────────────────────────┐                                            │
│  │  STEP 2: ADD OPTION     │                                            │
│  │  GROUP "Temperature"    │   POST /api/products/1/options              │
│  │                         │   {                                        │
│  │  isRequired: true       │     "name": "Temperature",                 │
│  │  allowMultiple: false   │     "isRequired": true,                    │
│  │                         │     "allowMultiple": false,                 │
│  │                         │     "choices": [                            │
│  │                         │       { "name": "Hot",  "extraPrice": 0,   │
│  │                         │         "isDefault": true },                │
│  │                         │       { "name": "Iced", "extraPrice": 3000,│
│  │                         │         "isDefault": false }                │
│  │                         │     ]                                       │
│  └───────┬─────────────────┘   }                                        │
│          │ Response: groupId=1, choiceIds=[1,2]                         │
│          ▼                                                              │
│  ┌─────────────────────────┐                                            │
│  │  STEP 3: ADD OPTION     │                                            │
│  │  GROUP "Size"           │   POST /api/products/1/options              │
│  │                         │   {                                        │
│  │  isRequired: true       │     "name": "Size",                        │
│  │  allowMultiple: false   │     "isRequired": true,                    │
│  │                         │     "allowMultiple": false,                 │
│  │                         │     "choices": [                            │
│  │                         │       { "name": "Regular", "extraPrice": 0,│
│  │                         │         "isDefault": true },                │
│  │                         │       { "name": "Large", "extraPrice": 5000│
│  │                         │         , "isDefault": false }              │
│  │                         │     ]                                       │
│  └───────┬─────────────────┘   }                                        │
│          │ Response: groupId=2, choiceIds=[3,4]                         │
│          ▼                                                              │
│  ┌─────────────────────────┐                                            │
│  │  STEP 4: ADD OPTION     │                                            │
│  │  GROUP "Add-ons"        │   POST /api/products/1/options              │
│  │                         │   {                                        │
│  │  isRequired: false      │     "name": "Add-ons",                     │
│  │  allowMultiple: true    │     "isRequired": false,                    │
│  │                         │     "allowMultiple": true,                  │
│  │                         │     "choices": [                            │
│  │                         │       { "name": "Vanilla Syrup",           │
│  │                         │         "extraPrice": 4000 },               │
│  │                         │       { "name": "Caramel Syrup",           │
│  │                         │         "extraPrice": 4000 },               │
│  │                         │       { "name": "Extra Shot",              │
│  │                         │         "extraPrice": 5000 }                │
│  │                         │     ]                                       │
│  └───────┬─────────────────┘   }                                        │
│          │ Response: groupId=3, choiceIds=[5,6,7]                       │
│          ▼                                                              │
│  ┌─────────────────────────┐                                            │
│  │  ✅ PRODUCT READY!      │                                            │
│  │                         │   Product "Latte" (id=1)                   │
│  │  Latte - Rp 25,000      │   now has 3 option groups                  │
│  │  ├─ Temperature (1of1)  │   with 7 choices total                     │
│  │  ├─ Size (1of1)         │                                            │
│  │  └─ Add-ons (0+)        │   Ready for customers to order!            │
│  └─────────────────────────┘                                            │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## Phase 2 — Customer: Browsing & Ordering (Mobile App)

```
┌─────────────────────────────────────────────────────────────────────────┐
│                     CUSTOMER ORDER FLOW                                 │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  ┌─────────────────────────┐                                            │
│  │  STEP 5: BROWSE MENU    │   GET /api/products                        │
│  │                         │                                            │
│  │  ┌───────────────────┐  │   Response:                                │
│  │  │ 🟤 Latte  Rp25,000│  │   [                                       │
│  │  │ ☕ Espresso Rp20K  │  │     { "id":1, "name":"Latte",             │
│  │  │ 🧋 Matcha  Rp28K  │  │       "price":25000, ... },               │
│  │  └───────────────────┘  │     { "id":2, "name":"Espresso",           │
│  │                         │       "price":20000, ... }                  │
│  │  User taps "Latte" ──►  │   ]                                        │
│  └───────┬─────────────────┘                                            │
│          │                                                              │
│          ▼                                                              │
│  ┌─────────────────────────┐                                            │
│  │  STEP 6: LOAD OPTIONS   │   GET /api/products/1/options              │
│  │  (Customization Screen) │                                            │
│  │                         │   Response: 3 groups with 7 choices        │
│  │  Build UI dynamically:  │                                            │
│  │                         │                                            │
│  │  For each group:        │                                            │
│  │  ┌─────────────────┐    │                                            │
│  │  │ if !allowMultiple│    │   → render RADIO BUTTONS                  │
│  │  │ if allowMultiple │    │   → render CHECKBOXES                     │
│  │  │ if isRequired    │    │   → mark label with *                     │
│  │  │ if isDefault     │    │   → pre-select that choice                │
│  │  └─────────────────┘    │                                            │
│  │                         │                                            │
│  │  ┌─ Temperature* ─────┐ │                                            │
│  │  │  ● Hot        +Rp 0│ │   ← isDefault=true, pre-selected          │
│  │  │  ○ Iced   +Rp 3,000│ │                                            │
│  │  └────────────────────┘ │                                            │
│  │  ┌─ Size* ────────────┐ │                                            │
│  │  │  ○ Regular    +Rp 0│ │                                            │
│  │  │  ● Large  +Rp 5,000│ │   ← user selects this                     │
│  │  └────────────────────┘ │                                            │
│  │  ┌─ Add-ons ──────────┐ │                                            │
│  │  │  ☑ Vanilla +Rp4,000│ │   ← user checks this                      │
│  │  │  ☐ Caramel +Rp4,000│ │                                            │
│  │  │  ☐ Extra Shot +Rp5K│ │                                            │
│  │  └────────────────────┘ │                                            │
│  │                         │                                            │
│  │  Quantity: [  2  ]      │                                            │
│  └───────┬─────────────────┘                                            │
│          │                                                              │
│          ▼                                                              │
│  ┌─────────────────────────┐                                            │
│  │  STEP 7: PRICE PREVIEW  │   LOCAL CALCULATION (no API call)          │
│  │  (Calculate on mobile)  │                                            │
│  │                         │   base   = 25,000  (from product.price)    │
│  │                         │   + Hot  =      0  (choiceId: 1)           │
│  │                         │   + Large= +5,000  (choiceId: 4)           │
│  │                         │   + Vanilla=+4,000 (choiceId: 5)           │
│  │                         │   ─────────────────                        │
│  │  Unit Price: Rp 34,000  │   unitPrice = 34,000                       │
│  │  Qty: 2                 │   lineTotal = 34,000 × 2 = 68,000         │
│  │  Subtotal:  Rp 68,000   │                                            │
│  │                         │                                            │
│  │  ┌──────────────────┐   │   Collect selected choice IDs:             │
│  │  │  [Add to Cart 🛒]│   │   choiceIds = [1, 4, 5]                    │
│  │  └──────────────────┘   │   (Hot=1, Large=4, Vanilla=5)              │
│  └───────┬─────────────────┘                                            │
│          │                                                              │
│          ▼                                                              │
│  ┌─────────────────────────┐                                            │
│  │  STEP 8: CART           │   LOCAL STATE (no API call)                │
│  │                         │                                            │
│  │  🛒 Your Cart            │   Store in local cart array:               │
│  │  ┌───────────────────┐  │   cartItems = [                            │
│  │  │ Latte             │  │     {                                      │
│  │  │ Hot, Large,       │  │       productId: 1,                        │
│  │  │ +Vanilla Syrup    │  │       productName: "Latte",                │
│  │  │ x2      Rp 68,000│  │       quantity: 2,                          │
│  │  └───────────────────┘  │       choiceIds: [1, 4, 5],                │
│  │  ┌───────────────────┐  │       choiceLabels: ["Hot","Large",        │
│  │  │ Espresso          │  │         "Vanilla Syrup"],                   │
│  │  │ (no options)      │  │       unitPrice: 34000,                     │
│  │  │ x1      Rp 20,000│  │       lineTotal: 68000                      │
│  │  └───────────────────┘  │     },                                     │
│  │                         │     {                                      │
│  │  Total:     Rp 88,000   │       productId: 2,                        │
│  │                         │       quantity: 1,                          │
│  │  ┌──────────────────┐   │       choiceIds: [],                       │
│  │  │  [Place Order 📦] │   │       unitPrice: 20000,                    │
│  │  └──────────────────┘   │       lineTotal: 20000                     │
│  └───────┬─────────────────┘     }                                      │
│          │                     ]                                        │
│          ▼                                                              │
│  ┌─────────────────────────┐                                            │
│  │  STEP 9: VALIDATE       │   MOBILE-SIDE CHECKS (before submit)       │
│  │                         │                                            │
│  │  For each cart item:    │   ✅ All isRequired groups have selection? │
│  │  Check required groups  │   ✅ allowMultiple=false has exactly 1?    │
│  │  have selections        │   ✅ Quantity > 0?                         │
│  │                         │   ✅ At least 1 item in cart?              │
│  └───────┬─────────────────┘                                            │
│          │ All checks pass ✅                                           │
│          ▼                                                              │
│  ┌─────────────────────────┐                                            │
│  │  STEP 10: SUBMIT ORDER  │   POST /api/orders                         │
│  │                         │                                            │
│  │  Send ONLY these fields:│   {                                        │
│  │  - productId            │     "customerName": "John",                │
│  │  - quantity             │     "paymentMethod": "CASH",               │
│  │  - choiceIds            │     "items": [                              │
│  │                         │       {                                    │
│  │  Do NOT send:           │         "productId": 1,                    │
│  │  ❌ unitPrice           │         "quantity": 2,                      │
│  │  ❌ lineTotal           │         "choiceIds": [1, 4, 5]             │
│  │  ❌ option names        │       },                                   │
│  │  (server calculates!)   │       {                                    │
│  │                         │         "productId": 2,                    │
│  │                         │         "quantity": 1                      │
│  │                         │       }                                    │
│  │                         │     ]                                       │
│  └───────┬─────────────────┘   }                                        │
│          │                                                              │
│          ▼                                                              │
│  ┌─────────────────────────┐                                            │
│  │  STEP 11: SERVER        │   SERVER AUTO-CALCULATES:                   │
│  │  PROCESSING             │                                            │
│  │  (already implemented   │   Item 1 (Latte):                          │
│  │   on backend!)          │   basePrice = 25,000 (from product table)  │
│  │                         │   + choiceId 1 (Hot)     = +0              │
│  │                         │   + choiceId 4 (Large)   = +5,000          │
│  │                         │   + choiceId 5 (Vanilla) = +4,000          │
│  │                         │   unitPrice = 34,000                       │
│  │                         │   lineTotal = 34,000 × 2 = 68,000         │
│  │                         │                                            │
│  │                         │   Item 2 (Espresso):                       │
│  │                         │   basePrice = 20,000 (no options)          │
│  │                         │   unitPrice = 20,000                       │
│  │                         │   lineTotal = 20,000 × 1 = 20,000         │
│  │                         │                                            │
│  │                         │   totalAmount = 68,000 + 20,000 = 88,000   │
│  └───────┬─────────────────┘                                            │
│          │                                                              │
│          ▼                                                              │
│  ┌─────────────────────────┐                                            │
│  │  STEP 12: CONFIRMATION  │   Use SERVER response for receipt          │
│  │  (Receipt / Success)    │                                            │
│  │                         │   Response includes:                       │
│  │  ┌───────────────────┐  │   - orderNumber: "ORD-A1B2C3D4"           │
│  │  │ ✅ Order Placed!  │  │   - totalAmount: 88,000                    │
│  │  │                   │  │   - items[0].unitPrice: 34,000             │
│  │  │ ORD-A1B2C3D4      │  │   - items[0].selectedOptions:             │
│  │  │                   │  │       "Temperature → Hot"                  │
│  │  │ Latte x2  Rp68,000│  │       "Size → Large (+5,000)"             │
│  │  │  • Hot             │  │       "Add-ons → Vanilla (+4,000)"        │
│  │  │  • Large +5K       │  │   - items[1].unitPrice: 20,000            │
│  │  │  • Vanilla +4K     │  │   - items[1].selectedOptions: null        │
│  │  │ Espresso x1 Rp20K │  │                                            │
│  │  │                   │  │   ⚠️ Use server prices for receipt,        │
│  │  │ Total: Rp 88,000  │  │      not your local calculation!           │
│  │  └───────────────────┘  │                                            │
│  └─────────────────────────┘                                            │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## Data Model Overview

```
Product (e.g., "Latte", price: 25000)
  └── OptionGroup (e.g., "Temperature")     ← isRequired: true, allowMultiple: false
  │     ├── Choice: "Hot"      (extraPrice: 0,    isDefault: true)
  │     └── Choice: "Iced"     (extraPrice: 3000, isDefault: false)
  │
  └── OptionGroup (e.g., "Size")            ← isRequired: true, allowMultiple: false
  │     ├── Choice: "Regular"  (extraPrice: 0,    isDefault: true)
  │     └── Choice: "Large"    (extraPrice: 5000, isDefault: false)
  │
  └── OptionGroup (e.g., "Add-ons")         ← isRequired: false, allowMultiple: true
        ├── Choice: "Vanilla Syrup" (extraPrice: 4000)
        ├── Choice: "Caramel Syrup" (extraPrice: 4000)
        └── Choice: "Extra Shot"    (extraPrice: 5000)
```

---

## API Calls — Quick Reference

| Phase | Step | API Call | Who | Purpose |
|---|---|---|---|---|
| **Admin** | 1 | `POST /api/products` | Admin | Create the product (Latte) |
| **Admin** | 2 | `POST /api/products/1/options` | Admin | Add "Temperature" group with choices |
| **Admin** | 3 | `POST /api/products/1/options` | Admin | Add "Size" group with choices |
| **Admin** | 4 | `POST /api/products/1/options` | Admin | Add "Add-ons" group with choices |
| **Customer** | 5 | `GET /api/products` | Mobile | Load product menu |
| **Customer** | 6 | `GET /api/products/1/options` | Mobile | Load customization options for selected product |
| **Customer** | 7 | — (local) | Mobile | Calculate price preview on device |
| **Customer** | 8 | — (local) | Mobile | Manage cart state on device |
| **Customer** | 9 | — (local) | Mobile | Validate required options before submit |
| **Customer** | 10 | `POST /api/orders` | Mobile | Submit order with `choiceIds` |
| **Server** | 11 | — (auto) | Server | Calculate prices, save order |
| **Customer** | 12 | — (use response) | Mobile | Show confirmation / receipt |

---

## Mobile UI Logic — Option Group Rendering

| `isRequired` | `allowMultiple` | UI Component | Behavior |
|---|---|---|---|
| `true` | `false` | **Radio buttons** | Must pick exactly 1. Pre-select `isDefault: true` choice |
| `true` | `true` | **Checkboxes** | Must pick at least 1 |
| `false` | `false` | **Radio buttons + "None"** | Can skip or pick 1 |
| `false` | `true` | **Checkboxes** | Can skip or pick any number |

---

## Price Calculation Formula

```
unitPrice = product.price + sum(selectedChoices.map(c => c.extraPrice))
lineTotal = unitPrice × quantity
totalAmount = sum(allItems.map(i => i.lineTotal))
```

**Example:**

```
Latte base price:           Rp 25,000
+ Hot (choiceId: 1):        Rp      0
+ Large (choiceId: 4):      Rp  5,000
+ Vanilla Syrup (choiceId: 5): Rp  4,000
──────────────────────────────────────
Unit Price:                 Rp 34,000
× Quantity 2:               Rp 68,000 (lineTotal)
```

---

## Order Request Body Example

**What mobile sends:**

```json
{
  "customerName": "John",
  "paymentMethod": "CASH",
  "items": [
    {
      "productId": 1,
      "quantity": 2,
      "choiceIds": [1, 4, 5]
    },
    {
      "productId": 2,
      "quantity": 1
    }
  ]
}
```

> ⚠️ **Only send `productId`, `quantity`, and `choiceIds`.** Do NOT send `unitPrice`, `lineTotal`, or option names — the server calculates everything.

---

## Order Response Example

**What server returns:**

```json
{
  "message": "Successfully created order",
  "httpStatusCode": 201,
  "data": {
    "id": 1,
    "orderNumber": "ORD-A1B2C3D4",
    "customerName": "John",
    "totalAmount": 88000.0,
    "taxAmount": 0.0,
    "discountAmount": 0.0,
    "orderStatus": "COMPLETED",
    "paymentMethod": "CASH",
    "items": [
      {
        "id": 1,
        "orderId": 1,
        "productId": 1,
        "quantity": 2,
        "unitPrice": 34000.0,
        "lineTotal": 68000.0,
        "selectedOptions": [
          { "id": 1, "optionGroupName": "Temperature", "optionChoiceName": "Hot", "extraPrice": 0.0 },
          { "id": 2, "optionGroupName": "Size", "optionChoiceName": "Large", "extraPrice": 5000.0 },
          { "id": 3, "optionGroupName": "Add-ons", "optionChoiceName": "Vanilla Syrup", "extraPrice": 4000.0 }
        ]
      },
      {
        "id": 2,
        "orderId": 1,
        "productId": 2,
        "quantity": 1,
        "unitPrice": 20000.0,
        "lineTotal": 20000.0,
        "selectedOptions": null
      }
    ]
  }
}
```

---

## Key Rules to Remember

1. **Admin creates product FIRST** → then adds option groups with choices to that product
2. **Mobile only sends `choiceIds`** → never send option names, extra prices, or calculated totals in the order request
3. **Server is the source of truth for pricing** → always use `unitPrice`, `lineTotal`, `totalAmount` from the server response for the receipt/confirmation screen
4. **Local price preview is just for UX** → show it while the user is browsing, but replace with server values after order is placed
5. **Products without options work normally** → just omit `choiceIds` or send `[]`, the server uses the base product price
6. **Validation on mobile** → before allowing "Add to Cart", check that all `isRequired` groups have at least one selection, and that `allowMultiple: false` groups have exactly one selection
