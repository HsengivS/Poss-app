# MG Restaurant POS – Low-Level Design (LLD)

**Project:** MG Restaurant POS System  
**Created:** January 17, 2026  
**Version:** 1.0  

---

## 📋 Table of Contents

1. [System Architecture](#system-architecture)
2. [Database Schema](#database-schema)
3. [API Design](#api-design)
4. [Frontend Architecture](#frontend-architecture)
5. [Backend Architecture](#backend-architecture)
6. [Data Flow Diagrams](#data-flow-diagrams)
7. [Component Interactions](#component-interactions)
8. [Phase-wise Implementation](#phase-wise-implementation)

---

## System Architecture

### High-Level System Overview

```
┌─────────────────────────────────────────────────────────────┐
│                     CLIENT LAYER                            │
├──────────────────┬──────────────────┬──────────────────────┤
│  POS Terminal    │  Kitchen Screen  │  Admin Dashboard     │
│  (React)         │  (React)         │  (React)             │
└────────┬─────────┴────────┬─────────┴──────────┬───────────┘
         │                  │                    │
         └──────────────────┼────────────────────┘
                            │ (HTTP/REST + WebSocket)
                    ┌───────▼─────────┐
                    │   API Gateway   │
                    │ (FastAPI)       │
                    └───────┬─────────┘
         ┌──────────────────┼──────────────────┐
         │                  │                  │
    ┌────▼─────┐  ┌────────▼────┐  ┌──────────▼───┐
    │ Auth     │  │ Business    │  │ Integration  │
    │ Service  │  │ Logic       │  │ Service      │
    └────┬─────┘  └────────┬────┘  └──────────┬───┘
         │                 │                  │
         └─────────────────┼──────────────────┘
                           │
                    ┌──────▼──────┐
                    │  Data       │
                    │  Layer      │
                    └──────┬──────┘
         ┌──────────────────┼──────────────────┐
         │                  │                  │
    ┌────▼─────┐  ┌────────▼────┐  ┌──────────▼───┐
    │PostgreSQL│  │   Redis     │  │ External     │
    │ Database │  │   Cache     │  │ Services     │
    └──────────┘  └─────────────┘  └──────────────┘
```

---

## Database Schema

### Entity-Relationship Model

#### Core Tables

**1. users**
```sql
id (PK) | username | email | password_hash | role | outlet_id (FK) | 
is_active | created_at | updated_at
```

**2. restaurants**
```sql
id (PK) | name | gst_number | fssai_number | owner_name | 
contact_phone | email | address | created_at
```

**3. outlets**
```sql
id (PK) | restaurant_id (FK) | name | address | phone | 
manager_id (FK) | is_active | created_at
```

**4. menu_categories**
```sql
id (PK) | outlet_id (FK) | name | description | order | 
is_active | created_at
```

**5. menu_items**
```sql
id (PK) | category_id (FK) | name | description | base_price | 
is_veg | is_active | created_at | updated_at
```

**6. item_variants**
```sql
id (PK) | item_id (FK) | name (e.g., Half/Full) | 
price_modifier | created_at
```

**7. item_addons**
```sql
id (PK) | item_id (FK) | addon_id (FK) | created_at
```

**8. addons**
```sql
id (PK) | outlet_id (FK) | name | price | category | 
is_active | created_at
```

**9. orders**
```sql
id (PK) | outlet_id (FK) | bill_id (FK) | order_number | 
order_type (dine-in/takeaway/delivery) | table_id (FK) | 
customer_phone | order_status (pending/preparing/ready/served/cancelled) | 
created_by (FK - user) | created_at | updated_at | completed_at
```

**10. order_items**
```sql
id (PK) | order_id (FK) | menu_item_id (FK) | variant_id (FK) | 
quantity | item_price | addons_json | special_notes | 
cooking_status (pending/in_progress/ready/served) | created_at
```

**11. bills**
```sql
id (PK) | outlet_id (FK) | bill_number | order_id (FK) | 
subtotal | item_discount | item_discount_amount | bill_discount | 
bill_discount_amount | cgst_rate | cgst_amount | sgst_rate | 
sgst_amount | service_charge | total_amount | payment_mode | 
payment_status (pending/completed/cancelled) | created_by (FK) | 
created_at | settled_at
```

**12. tables**
```sql
id (PK) | outlet_id (FK) | floor_name | table_number | 
capacity | status (free/running/billed) | current_order_id (FK) | 
created_at
```

**13. inventory_items**
```sql
id (PK) | outlet_id (FK) | name | unit (kg/litre/pcs) | 
vendor_id (FK) | reorder_level | is_active | created_at
```

**14. inventory_transactions**
```sql
id (PK) | inventory_id (FK) | transaction_type 
(opening/purchase/wastage/usage) | quantity | unit_price | 
reference_id | notes | created_by (FK) | created_at
```

**15. recipe_items**
```sql
id (PK) | menu_item_id (FK) | inventory_id (FK) | 
quantity_required | unit | created_at
```

**16. kot_master** (Kitchen Order Ticket)
```sql
id (PK) | outlet_id (FK) | order_id (FK) | kot_number | 
print_count | status (pending/in_progress/ready/completed) | 
created_by (FK) | created_at | completed_at
```

**17. kot_items**
```sql
id (PK) | kot_id (FK) | order_item_id (FK) | status 
(pending/in_progress/ready) | modification_reason | created_at
```

**18. vendors**
```sql
id (PK) | outlet_id (FK) | name | contact_person | phone | 
email | address | gst_number | created_at
```

---

## API Design

### REST API Endpoints Structure

#### Authentication Endpoints
```
POST   /api/v1/auth/login           - User login
POST   /api/v1/auth/logout          - User logout
POST   /api/v1/auth/refresh         - Refresh JWT token
POST   /api/v1/auth/verify          - Verify token
```

#### Menu Management
```
GET    /api/v1/menu/categories      - List all categories
POST   /api/v1/menu/categories      - Create category
PUT    /api/v1/menu/categories/{id} - Update category

GET    /api/v1/menu/items           - List menu items (with filters)
POST   /api/v1/menu/items           - Create item
PUT    /api/v1/menu/items/{id}      - Update item
DELETE /api/v1/menu/items/{id}      - Soft delete item

GET    /api/v1/menu/items/{id}/variants    - Get variants
POST   /api/v1/menu/items/{id}/variants    - Add variant

GET    /api/v1/menu/addons          - List addons
POST   /api/v1/menu/addons          - Create addon
```

#### Order Management
```
POST   /api/v1/orders               - Create new order
GET    /api/v1/orders/{id}          - Get order details
PUT    /api/v1/orders/{id}          - Update order (add/remove items)
POST   /api/v1/orders/{id}/hold     - Hold bill
POST   /api/v1/orders/{id}/unhold   - Resume held bill
POST   /api/v1/orders/{id}/cancel   - Cancel order

POST   /api/v1/orders/split         - Split bill
POST   /api/v1/orders/merge         - Merge bills

GET    /api/v1/orders/active        - Get active orders (filtered by user role)
```

#### Billing & Payment
```
POST   /api/v1/bills                - Generate bill
GET    /api/v1/bills/{id}           - Get bill details
POST   /api/v1/bills/{id}/payment   - Process payment
POST   /api/v1/bills/{id}/invoice   - Generate invoice PDF
POST   /api/v1/bills/{id}/email     - Email invoice
POST   /api/v1/bills/{id}/whatsapp  - Send via WhatsApp
```

#### Table Management
```
GET    /api/v1/tables               - Get all tables with status
PUT    /api/v1/tables/{id}          - Update table status
POST   /api/v1/tables/{id}/assign   - Assign order to table
POST   /api/v1/tables/{id}/release  - Release table
```

#### Kitchen Operations
```
GET    /api/v1/kitchen/kots         - Get pending KOTs
POST   /api/v1/kitchen/kots         - Create KOT
PUT    /api/v1/kitchen/kots/{id}    - Update KOT status
PUT    /api/v1/kitchen/kots/{id}/items/{item_id} - Update item status
POST   /api/v1/kitchen/kots/{id}/modify - Modify KOT with reason
```

#### Inventory Management
```
GET    /api/v1/inventory            - List inventory items
POST   /api/v1/inventory            - Add inventory item
PUT    /api/v1/inventory/{id}       - Update inventory

POST   /api/v1/inventory/transactions - Record transaction
GET    /api/v1/inventory/transactions - Get transaction history
GET    /api/v1/inventory/low-stock   - Get low stock alerts

GET    /api/v1/recipes              - List recipes
POST   /api/v1/recipes              - Create recipe
PUT    /api/v1/recipes/{id}         - Update recipe
```

#### Reports & Analytics
```
GET    /api/v1/reports/sales        - Sales report (daily/weekly/monthly)
GET    /api/v1/reports/items        - Item-wise sales
GET    /api/v1/reports/categories   - Category-wise sales
GET    /api/v1/reports/hourly       - Hourly performance
GET    /api/v1/reports/payments     - Payment mode summary
GET    /api/v1/reports/gst          - GST report
GET    /api/v1/reports/discounts    - Discount & cancellation report
GET    /api/v1/reports/staff        - Staff performance
GET    /api/v1/reports/inventory    - Inventory consumption
GET    /api/v1/reports/export       - Export (CSV/Excel)
```

#### Settings & Configuration
```
GET    /api/v1/settings/restaurant  - Get restaurant settings
PUT    /api/v1/settings/restaurant  - Update restaurant settings

GET    /api/v1/settings/taxes       - Get tax settings
PUT    /api/v1/settings/taxes       - Update tax settings

GET    /api/v1/settings/outlet      - Get outlet settings
PUT    /api/v1/settings/outlet      - Update outlet settings
```

#### WebSocket Events (Real-time)
```
WS     /ws/kitchen/{outlet_id}      - Kitchen real-time updates
WS     /ws/tables/{outlet_id}       - Table status updates
WS     /ws/orders/{outlet_id}       - Order updates
WS     /ws/inventory/{outlet_id}    - Inventory alerts
```

---

## Frontend Architecture (React)

### Directory Structure
```
src/
├── components/
│   ├── POS/
│   │   ├── BillingCounter.jsx
│   │   ├── MenuPanel.jsx
│   │   ├── CartPanel.jsx
│   │   ├── PaymentModal.jsx
│   │   └── BillSplitModal.jsx
│   ├── Kitchen/
│   │   ├── KOTDisplay.jsx
│   │   ├── KOTCard.jsx
│   │   └── CookingStatusTracker.jsx
│   ├── Tables/
│   │   ├── TableGrid.jsx
│   │   ├── TableCard.jsx
│   │   └── TableStatusModal.jsx
│   ├── Inventory/
│   │   ├── InventoryList.jsx
│   │   ├── StockForm.jsx
│   │   └── LowStockAlerts.jsx
│   ├── Reports/
│   │   ├── SalesReport.jsx
│   │   ├── PaymentReport.jsx
│   │   └── InventoryReport.jsx
│   ├── Settings/
│   │   ├── RestaurantSettings.jsx
│   │   ├── TaxSettings.jsx
│   │   └── UserManagement.jsx
│   └── Common/
│       ├── Header.jsx
│       ├── Sidebar.jsx
│       ├── Loading.jsx
│       └── ErrorBoundary.jsx
├── pages/
│   ├── Login.jsx
│   ├── POSPage.jsx
│   ├── KitchenPage.jsx
│   ├── TablesPage.jsx
│   ├── InventoryPage.jsx
│   ├── ReportsPage.jsx
│   └── SettingsPage.jsx
├── context/
│   ├── AuthContext.js
│   ├── OrderContext.js
│   ├── NotificationContext.js
│   └── WebSocketContext.js
├── hooks/
│   ├── useAuth.js
│   ├── useFetch.js
│   ├── useWebSocket.js
│   └── useLocalStorage.js
├── services/
│   ├── apiClient.js
│   ├── authService.js
│   ├── orderService.js
│   ├── billService.js
│   ├── kitchenService.js
│   ├── inventoryService.js
│   ├── reportService.js
│   └── webSocketService.js
├── utils/
│   ├── formatters.js
│   ├── validators.js
│   ├── calculators.js
│   ├── printers.js
│   └── constants.js
├── styles/
│   ├── global.css
│   ├── variables.css
│   └── [component-styles].css
└── App.jsx
```

### State Management (Context API + useReducer)
```
AuthContext
├── user
├── token
├── logout()
└── login()

OrderContext
├── orders (active)
├── currentOrder
├── addItem()
├── removeItem()
├── updateQuantity()
├── applyDiscount()
└── finalizeOrder()

NotificationContext
├── notifications
├── showNotification()
└── clearNotification()

WebSocketContext
├── connect()
├── disconnect()
├── subscribe()
└── unsubscribe()
```

---

## Backend Architecture (Python/FastAPI)

### Directory Structure
```
backend/
├── app/
│   ├── __init__.py
│   ├── main.py                 # FastAPI app initialization
│   ├── config.py               # Configuration management
│   ├── dependencies.py         # Dependency injection
│   ├── api/
│   │   ├── __init__.py
│   │   ├── v1/
│   │   │   ├── __init__.py
│   │   │   ├── auth.py         # Auth routes
│   │   │   ├── menu.py         # Menu routes
│   │   │   ├── orders.py       # Order routes
│   │   │   ├── bills.py        # Billing routes
│   │   │   ├── tables.py       # Table routes
│   │   │   ├── kitchen.py      # Kitchen/KOT routes
│   │   │   ├── inventory.py    # Inventory routes
│   │   │   ├── reports.py      # Reports routes
│   │   │   └── settings.py     # Settings routes
│   │   └── websocket.py        # WebSocket handlers
│   ├── models/
│   │   ├── __init__.py
│   │   ├── database.py         # SQLAlchemy models
│   │   ├── schemas.py          # Pydantic schemas
│   │   └── enums.py            # Enums
│   ├── services/
│   │   ├── __init__.py
│   │   ├── auth_service.py     # Auth logic
│   │   ├── order_service.py    # Order business logic
│   │   ├── bill_service.py     # Billing logic
│   │   ├── inventory_service.py # Inventory logic
│   │   ├── report_service.py   # Report generation
│   │   ├── invoice_service.py  # Invoice generation
│   │   ├── notification_service.py # Alerts & notifications
│   │   └── printer_service.py  # Printer integration
│   ├── middleware/
│   │   ├── __init__.py
│   │   ├── auth.py             # JWT auth middleware
│   │   ├── error_handler.py    # Global error handling
│   │   └── logging.py          # Request logging
│   ├── utils/
│   │   ├── __init__.py
│   │   ├── jwt_handler.py      # JWT utilities
│   │   ├── validators.py       # Input validation
│   │   ├── calculators.py      # Tax/discount calculations
│   │   ├── pdf_generator.py    # PDF invoice generation
│   │   └── exc.py              # Custom exceptions
│   └── db/
│       ├── __init__.py
│       ├── session.py          # Database session
│       ├── migrations.py       # Alembic migrations
│       └── seed_data.py        # Initial data
├── tests/
│   ├── __init__.py
│   ├── test_auth.py
│   ├── test_orders.py
│   ├── test_bills.py
│   └── test_inventory.py
├── requirements.txt
├── .env.example
├── docker-compose.yml
└── Dockerfile
```

### Core Services Architecture

**AuthService**
```
- authenticate_user(username, password)
- create_access_token(user_id, role)
- verify_token(token)
- logout(user_id)
- refresh_token(refresh_token)
```

**OrderService**
```
- create_order(outlet_id, order_data)
- add_item_to_order(order_id, item_data)
- remove_item_from_order(order_id, item_id)
- update_item_quantity(order_id, item_id, quantity)
- hold_order(order_id)
- resume_order(order_id)
- split_bill(order_id, items_distribution)
- merge_bills(bill_ids)
- cancel_order(order_id, reason)
- get_active_orders(outlet_id, order_type)
```

**BillService**
```
- generate_bill(order_id, discount_data)
- calculate_taxes(subtotal, tax_rates)
- apply_discount(bill_id, discount_type, amount)
- process_payment(bill_id, payment_mode, amount)
- validate_payment(bill_id)
- finalize_bill(bill_id)
- get_bill_details(bill_id)
```

**KitchenService**
```
- create_kot(order_id)
- update_kot_status(kot_id, status)
- update_item_status(kot_id, item_id, status)
- modify_kot(kot_id, modifications, reason)
- get_pending_kots(outlet_id)
- print_kot(kot_id) -> ESC/POS format
```

**InventoryService**
```
- add_inventory_item(outlet_id, item_data)
- record_transaction(inventory_id, type, quantity, unit_price)
- deduct_stock(menu_item_id, quantity) - on order/bill
- get_low_stock_items(outlet_id)
- get_stock_level(inventory_id)
- calculate_recipe_requirements(menu_item_id, quantity)
- get_inventory_report(outlet_id, date_range)
```

**ReportService**
```
- get_sales_report(outlet_id, date_range, groupby)
- get_item_wise_sales(outlet_id, date_range)
- get_category_wise_sales(outlet_id, date_range)
- get_hourly_performance(outlet_id, date)
- get_payment_summary(outlet_id, date_range)
- get_gst_report(outlet_id, date_range)
- get_discount_report(outlet_id, date_range)
- get_staff_performance(outlet_id, user_id, date_range)
- export_to_csv(report_data)
- export_to_excel(report_data)
```

**InvoiceService**
```
- generate_pdf_invoice(bill_id)
- send_email_invoice(bill_id, email)
- send_whatsapp_invoice(bill_id, phone)
- get_invoice_data(bill_id)
```

---

## Data Flow Diagrams

### Order to Bill Flow
```
User creates Order
    ↓
[Create Order in DB]
    ↓
User adds Menu Items → Apply Variants & Add-ons
    ↓
[OrderItems created, Recipe stock deducted (reserved)]
    ↓
Send KOT to Kitchen (WebSocket)
    ↓
Kitchen marks items as Ready
    ↓
[Order status → Served]
    ↓
User applies Discounts (if any)
    ↓
Generate Bill (Calculate Tax)
    ↓
Process Payment
    ↓
Generate Invoice (PDF)
    ↓
Optional: Email/WhatsApp Invoice
    ↓
Send Receipt to Printer (ESC/POS)
    ↓
Order Complete
```

### Real-time Kitchen Updates (WebSocket)
```
Order Created (POST /api/orders)
    ↓
KOT Generated + Printed
    ↓
WebSocket Message to Kitchen Display: {event: "new_kot", kot_id, items}
    ↓
Kitchen marks item as "in_progress"
    ↓
WebSocket Message to POS: {event: "item_status_update", order_id, item_id, status}
    ↓
POS Updates order status (internal state)
    ↓
Kitchen marks item as "ready"
    ↓
Kitchen marks KOT as "completed"
    ↓
WebSocket Message: {event: "order_ready", order_id}
    ↓
POS Alert: "Order {id} Ready!"
```

### Inventory Deduction Flow
```
Order Finalized (Bill Paid)
    ↓
For each OrderItem:
  - Get Menu Item
  - Fetch associated Recipes
  - For each Recipe:
    - Calculate: quantity_required = recipe_qty × order_item_qty
    - Check stock: inventory_level >= quantity_required
    - If sufficient: Deduct from inventory
    - If insufficient: Alert manager (partial or fail)
    ↓
[InventoryTransaction recorded: type='usage']
    ↓
Check if any item now below reorder_level
    ↓
If yes: Create Low Stock Alert (WebSocket to Manager)
```

---

## Component Interactions

### POS Terminal UI Flow
```
Login Screen
    ↓
POS Dashboard (AuthContext check)
    ↓
├─ Menu Panel (sidebar) - List categories & items
├─ Cart Panel (main) - Current order items
└─ Payment Panel (bottom) - Total, discounts, payment
    ↓
User selects Item
    ↓
Modal: Select Variant (Half/Full, etc.)
    ↓
Modal: Select Add-ons
    ↓
Item added to Cart (OrderContext state)
    ↓
User clicks "Complete Order"
    ↓
Modal: Select Order Type (Dine-in/Takeaway/Delivery)
    ↓
For Dine-in: Modal to select Table
    ↓
Order Created (POST /api/orders)
    ↓
KOT printed + Kitchen notified (WebSocket)
    ↓
Order status: "Pending Kitchen"
    ↓
Cashier waits OR creates new order
    ↓
Kitchen marks ready
    ↓
Cashier clicks "Ready to Bill"
    ↓
Modal: Apply Discounts (item/bill level)
    ↓
Generate Bill (Calculate Tax)
    ↓
Modal: Payment Details (Mode, Amount)
    ↓
Payment processed
    ↓
Modal: Print/Email/WhatsApp Invoice
    ↓
Order Complete
```

### Kitchen Display System (KDS) Flow
```
Kitchen Page Loaded
    ↓
WebSocket connected to /ws/kitchen/{outlet_id}
    ↓
Listen for: new_kot, item_update, kot_modification events
    ↓
Display: Pending KOTs (grid/cards by station if multi-station)
    ↓
KOT shows: Order number, Items (quantity), Order time, Table (if dine-in)
    ↓
Kitchen clicks "Start Cooking" on item
    ↓
Status: in_progress (yellow highlight)
    ↓
Kitchen clicks "Ready" on item
    ↓
Status: ready (green highlight)
    ↓
All items ready? → KOT mark as "Completed"
    ↓
WebSocket notifies POS: order_ready
    ↓
POS shows alert to cashier
```

### Table Management Flow
```
Tables Page Loaded
    ↓
Fetch all tables with current status (GET /api/tables)
    ↓
Display: Table grid (Floor view)
    ├─ Free (white background)
    ├─ Running (blue - order in progress)
    └─ Billed (yellow - awaiting payment)
    ↓
Cashier clicks Table (Dine-in order creation)
    ↓
Modal: Create new order for this table
    ↓
Order created → Table status: Running
    ↓
Items added, Kitchen notified
    ↓
Bill finalized → Table status: Billed
    ↓
Payment processed → Table status: Free
```

---

## Phase-wise Implementation

### Phase 0: Foundation & Setup (Week 1)

**Deliverables:**
- User authentication & role management
- Base database schema
- API structure

**Key Tasks:**
1. Setup FastAPI project + React setup
2. Implement JWT auth
3. Create User, Restaurant, Outlet tables
4. Role-based access control (RBAC)
5. Basic environment configuration

**Files:**
- Backend: `auth.py`, `database.py`, `models.py`
- Frontend: `Login.jsx`, `AuthContext.js`, `authService.js`

---

### Phase 1: Billing & Orders (MVP) (Week 2-3)

**Deliverables:**
- POS billing UI
- Menu management (create, read, update items/categories)
- Order creation & management
- Payment processing
- Invoice generation

**Key Tasks:**
1. Menu CRUD operations
2. Order creation flow (dine-in, takeaway, delivery)
3. Cart management + state
4. Bill generation with tax calculations
5. Multiple payment modes
6. PDF invoice generation
7. Thermal printer integration (ESC/POS)
8. WhatsApp/Email invoice delivery

**Files:**
- Backend: `menu.py`, `orders.py`, `bills.py`, `invoice_service.py`
- Frontend: `POSPage.jsx`, `MenuPanel.jsx`, `CartPanel.jsx`, `PaymentModal.jsx`

---

### Phase 2: Table & Kitchen (KOT) (Week 4)

**Deliverables:**
- Table management UI
- Kitchen display system (KDS)
- KOT generation & printing
- Real-time updates via WebSocket

**Key Tasks:**
1. Table CRUD + status management
2. Dine-in order assignment to tables
3. KOT auto-generation
4. Kitchen screen UI
5. Item-wise cooking status tracking
6. KOT modification flow
7. WebSocket real-time updates
8. Thermal printer for KOT

**Files:**
- Backend: `tables.py`, `kitchen.py`, `websocket.py`, `printer_service.py`
- Frontend: `KitchenPage.jsx`, `TablesPage.jsx`, `KOTDisplay.jsx`, `webSocketService.js`

---

### Phase 3: Inventory & Stock Control (Week 5-6)

**Deliverables:**
- Inventory module
- Recipe mapping
- Automatic stock deduction
- Low stock alerts
- Inventory reports

**Key Tasks:**
1. Inventory item CRUD
2. Recipe creation (item → ingredients mapping)
3. Auto stock deduction on bill finalization
4. Low stock alert system
5. Purchase entry workflow
6. Wastage tracking
7. Inventory reports

**Files:**
- Backend: `inventory.py`, `inventory_service.py`
- Frontend: `InventoryPage.jsx`, `StockForm.jsx`, `LowStockAlerts.jsx`

---

### Phase 4: Reports & Analytics (Week 7)

**Deliverables:**
- Sales reports (daily/weekly/monthly)
- Financial reports (GST, payment mode summary, discounts)
- Staff performance reports
- Export functionality (CSV/Excel)

**Key Tasks:**
1. Report queries optimization
2. Report service with aggregations
3. Report UI pages
4. Export to CSV/Excel
5. Date range filters
6. Caching for performance

**Files:**
- Backend: `reports.py`, `report_service.py`
- Frontend: `ReportsPage.jsx`, `SalesReport.jsx`, `PaymentReport.jsx`

---

### Phase 5: Online Orders & Aggregators (Week 8+)

**Deliverables:**
- Manual Swiggy/Zomato order entry
- Commission tracking
- Separate pricing rules

**Key Tasks:**
1. Online order type in order model
2. Commission calculation
3. Aggregator pricing rules
4. API integrations (optional)

**Files:**
- Backend: `orders.py` (extend), `aggregator_service.py`
- Frontend: `POSPage.jsx` (extend for online orders)

---

### Phase 6: CRM & Loyalty (Optional)

**Deliverables:**
- Customer management
- Loyalty points system
- WhatsApp promotions

**Key Tasks:**
1. Customer model & CRUD
2. Points calculation & redemption
3. Communication service (WhatsApp/SMS)

---

### Phase 7 & 8: Multi-Outlet & AI (Future)

**Focus:** Scalability, multi-outlet support, predictive analytics

---

## Summary: Key Technical Decisions

| Aspect | Decision | Reason |
|--------|----------|--------|
| **Frontend** | React | Fast, component-based, rich ecosystem |
| **Backend** | FastAPI | Async, type hints, auto docs, performance |
| **Database** | PostgreSQL | ACID, JSON support, complex queries |
| **Cache** | Redis | Session storage, real-time data, performance |
| **Auth** | JWT | Stateless, scalable, standard |
| **Real-time** | WebSocket | Low latency, perfect for KDS & alerts |
| **Printing** | ESC/POS | Standard thermal printer protocol |
| **PDF** | ReportLab | Python native, customizable |
| **Deployment** | Docker + VPS | Reproducible, scalable, portable |

---

**End of LLD Document**