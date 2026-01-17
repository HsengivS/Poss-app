# MG Restaurant POS – LLD Implementation Guide

**Quick Reference for Developers**

---

## 📑 Documentation Overview

This LLD (Low-Level Design) package contains 5 comprehensive documents:

1. **pos-lld-design.md** - Core architecture, database schema, API design, phase-wise implementation
2. **frontend-react-arch.md** - React frontend structure, components, hooks, services, state management
3. **backend-python-arch.md** - FastAPI backend structure, models, services, API routes, WebSocket
4. **architecture-diagrams.md** - 15+ Mermaid diagrams for visual understanding of all flows
5. **This document** - Implementation guide & quick reference

---

## 🎯 Key Architecture Decisions

| Component | Technology | Rationale |
|-----------|-----------|-----------|
| **Frontend** | React 18 | Component-based, fast rendering, rich ecosystem |
| **State Management** | Context API + useReducer | Lightweight, no extra dependencies, sufficient for POS |
| **Backend** | FastAPI | Async, type hints, auto docs, high performance |
| **Database** | PostgreSQL | ACID compliance, JSON support, complex queries |
| **Cache** | Redis | Session management, real-time data, fast access |
| **Auth** | JWT (PyJWT) | Stateless, scalable, standard industry practice |
| **Real-time** | WebSocket | Low-latency kitchen updates, live notifications |
| **Printing** | ESC/POS | Universal thermal printer protocol |
| **PDF Generation** | ReportLab | Python-native, customizable, reliable |

---

## 🗂️ Project Setup Checklist

### Backend Setup

```bash
# 1. Create project structure
mkdir mg-pos-backend
cd mg-pos-backend
python -m venv venv
source venv/bin/activate  # On Windows: venv\Scripts\activate

# 2. Install dependencies
pip install -r requirements.txt

# 3. Setup environment
cp .env.example .env
# Edit .env with your database URL, secret key, etc.

# 4. Initialize database
python -c "from app.db.init_db import init_db; init_db()"

# 5. Run migrations
alembic upgrade head

# 6. Start server
uvicorn app.main:app --reload --port 8000
```

### Frontend Setup

```bash
# 1. Create React project
npm create vite@latest mg-pos-frontend -- --template react
cd mg-pos-frontend

# 2. Install dependencies
npm install

# 3. Setup environment
cp .env.example .env
# Edit with API URL

# 4. Start development server
npm run dev
```

---

## 📊 Database Initialization

### Core Entities to Create

```sql
-- 1. Create Restaurant
INSERT INTO restaurants (name, gst_number, fssai_number, owner_name, contact_phone, email, address)
VALUES ('MG Restaurant', '33XXXXX1234A2Z5', '10013012005858', 'Owner Name', '+91-XXXXXXXXXX', 'owner@mg.com', 'Address');

-- 2. Create Outlet
INSERT INTO outlets (restaurant_id, name, address, phone, is_active)
VALUES (1, 'Main Outlet - Chennai', 'Outlet Address', '+91-XXXXXXXXXX', true);

-- 3. Create Users (Owner, Manager, Cashier)
INSERT INTO users (username, email, password_hash, role, outlet_id, is_active)
VALUES 
('owner', 'owner@mg.com', 'hashed_password', 'owner', 1, true),
('manager', 'manager@mg.com', 'hashed_password', 'manager', 1, true),
('cashier1', 'cashier1@mg.com', 'hashed_password', 'cashier', 1, true);

-- 4. Create Tables (Dine-in)
INSERT INTO tables (outlet_id, floor_name, table_number, capacity, status)
VALUES 
(1, 'Ground Floor', 'T1', 2, 'free'),
(1, 'Ground Floor', 'T2', 4, 'free'),
(1, 'Ground Floor', 'T3', 6, 'free'),
(1, 'First Floor', 'T4', 8, 'free');

-- 5. Create Menu Categories
INSERT INTO menu_categories (outlet_id, name, description, order_by, is_active)
VALUES 
(1, 'Appetizers', 'Starters and appetizers', 1, true),
(1, 'Main Course', 'Main dishes', 2, true),
(1, 'Beverages', 'Drinks and beverages', 3, true);

-- 6. Create Menu Items
INSERT INTO menu_items (category_id, name, description, base_price, is_veg, is_active)
VALUES 
(1, 'Samosa', 'Crispy Indian pastry', 40.00, true, true),
(2, 'Chicken Biryani', 'Aromatic rice dish', 250.00, false, true),
(3, 'Mango Lassi', 'Yogurt-based mango drink', 60.00, true, true);

-- 7. Create Inventory Items
INSERT INTO inventory_items (outlet_id, name, unit, reorder_level, current_stock, is_active)
VALUES 
(1, 'Maida Flour', 'kg', 5, 15, true),
(1, 'Chicken', 'kg', 10, 25, true),
(1, 'Mango Pulp', 'litre', 5, 20, true);

-- 8. Create Recipes (linking menu items to ingredients)
INSERT INTO recipe_items (menu_item_id, inventory_id, quantity_required)
VALUES 
(2, 2, 0.3);  -- Chicken Biryani requires 0.3kg chicken
```

---

## 🔑 Key API Endpoints Summary

### Authentication
```
POST   /api/v1/auth/login              # Login
POST   /api/v1/auth/logout             # Logout
POST   /api/v1/auth/refresh            # Refresh token
```

### POS Operations
```
POST   /api/v1/orders                  # Create order
POST   /api/v1/orders/{id}/items       # Add items
POST   /api/v1/bills                   # Generate bill
POST   /api/v1/bills/{id}/payment      # Process payment
POST   /api/v1/bills/{id}/invoice      # Generate invoice
```

### Kitchen
```
GET    /api/v1/kitchen/kots            # Get pending KOTs
POST   /api/v1/kitchen/kots            # Create KOT
PUT    /api/v1/kitchen/kots/{id}/items/{item_id}  # Update item status
```

### Tables
```
GET    /api/v1/tables                  # List all tables
PUT    /api/v1/tables/{id}             # Update table status
```

### Inventory
```
GET    /api/v1/inventory               # List inventory
POST   /api/v1/inventory/transactions  # Record transaction
GET    /api/v1/inventory/low-stock     # Get low stock items
```

### Reports
```
GET    /api/v1/reports/sales           # Sales report
GET    /api/v1/reports/items           # Item-wise sales
GET    /api/v1/reports/payments        # Payment summary
GET    /api/v1/reports/gst             # GST report
GET    /api/v1/reports/export          # Export report
```

### WebSocket
```
WS     /ws/kitchen/{outlet_id}         # Kitchen real-time updates
WS     /ws/tables/{outlet_id}          # Table status updates
```

---

## 🔐 Authentication Flow

```
1. User Login (POS Terminal)
   ├─ POST /auth/login with credentials
   ├─ Server validates & creates JWT token
   └─ Token stored in localStorage

2. Authorization Header
   ├─ All subsequent requests include: Authorization: Bearer {token}
   ├─ Server verifies token signature
   └─ Extract user_id, role, outlet_id

3. Role-Based Access Control
   ├─ Cashier: Can only access /orders, /bills
   ├─ Manager: Can access /orders, /bills, /inventory, /reports
   └─ Owner: Full access to all endpoints

4. Token Expiry
   ├─ Access token expires in 30 minutes
   ├─ Refresh token used to get new access token
   └─ User redirected to login on token expiry
```

---

## 💳 Billing Calculation Logic

```python
# Step-by-step billing calculation

subtotal = sum(order_item.price × order_item.quantity for each item)

# Apply item-level discounts
subtotal_after_item_discount = subtotal - item_discount_total

# Apply bill-level discounts
subtotal_after_all_discounts = subtotal_after_item_discount - bill_discount

# Calculate taxes (India: CGST + SGST = 18% total)
cgst_amount = subtotal_after_all_discounts × 0.09
sgst_amount = subtotal_after_all_discounts × 0.09

# Add service charge (optional)
service_charge = subtotal_after_all_discounts × service_charge_rate

# Total amount
total = subtotal_after_all_discounts + cgst_amount + sgst_amount + service_charge
```

---

## 🍳 Kitchen Order Ticket (KOT) Flow

```
1. Order Created → KOT Auto-Generated
2. KOT Printed → Kitchen Display Updated (WebSocket)
3. Kitchen Staff Marks Item "In Progress" (Yellow)
4. Kitchen Staff Marks Item "Ready" (Green)
5. When ALL items ready → KOT marked "Complete"
6. POS shows alert → Cashier proceeds to billing
7. Order marked "Served" after payment
```

---

## 📦 Inventory Stock Deduction

```
When Bill is Finalized & Payment Completed:

1. Get Order Items
2. For Each Order Item:
   a. Get Menu Item
   b. Query Recipe Items (Menu Item → Ingredients mapping)
   c. For Each Recipe:
      - Calculate: qty_to_deduct = recipe_qty × order_item_qty
      - Check: current_stock >= qty_to_deduct
      - If sufficient: Deduct stock
      - Record: InventoryTransaction (type='usage')
      - If insufficient: Alert Manager

3. After Deduction:
   - Check if item now below reorder_level
   - If yes: Trigger Low Stock Alert
   - Alert Manager via WebSocket + Email
```

---

## 📊 Report Generation

### Available Reports

| Report | Granularity | Filters |
|--------|------------|---------|
| Sales Report | Day/Week/Month | Date range, Outlet |
| Item-wise Sales | Item | Date range, Category |
| Category-wise Sales | Category | Date range |
| Hourly Performance | Hour | Date |
| Payment Summary | Payment Mode | Date range |
| GST Report | CGST + SGST | Date range |
| Discount Report | Item/Bill | Date range |
| Staff Performance | User/Shift | Date range, User |

---

## 🖨️ Thermal Printer Integration (ESC/POS)

```python
# ESC/POS Commands for Receipt Printing

def generate_receipt(bill_data):
    commands = []
    
    # Initialize printer
    commands.append('\x1B\x40')  # RESET
    
    # Print header
    commands.append('\x1B\x45\x01')  # Bold ON
    commands.append('INVOICE\n')
    commands.append('\x1B\x45\x00')  # Bold OFF
    
    # Print details
    commands.append(f'Bill #: {bill_data.bill_number}\n')
    commands.append(f'Date: {bill_data.created_at}\n\n')
    
    # Print items
    commands.append('Item              Qty   Amount\n')
    commands.append('-' * 35 + '\n')
    for item in bill_data.items:
        commands.append(f'{item.name:15} {item.qty:3} Rs. {item.total:7.2f}\n')
    
    # Print totals
    commands.append('-' * 35 + '\n')
    commands.append(f'Subtotal:              Rs. {bill_data.subtotal:.2f}\n')
    commands.append(f'Tax (18%):             Rs. {bill_data.tax:.2f}\n')
    commands.append(f'TOTAL:                 Rs. {bill_data.total:.2f}\n\n')
    
    # Print thank you
    commands.append('Thank You!\n')
    
    # Cut paper
    commands.append('\x1D\x56\x41\x00')
    
    return ''.join(commands)
```

---

## 📈 Performance Optimization Tips

### Frontend Optimization
- Use React.memo() for expensive components
- Implement lazy loading with React.lazy()
- Use useCallback() to prevent unnecessary re-renders
- Debounce search/filter inputs
- Virtual scrolling for large lists (orders, inventory)

### Backend Optimization
- Database indexes on frequently queried fields (order.created_at, bill.created_at)
- Redis caching for menu, categories, settings
- Pagination for list endpoints (limit 50 per page)
- Query optimization: select only needed columns
- Connection pooling for database connections
- Async processing for heavy tasks (PDF generation, reports)

### Database Optimization
```sql
-- Indexes for common queries
CREATE INDEX idx_order_created_at ON orders(created_at);
CREATE INDEX idx_order_outlet_id ON orders(outlet_id);
CREATE INDEX idx_bill_created_at ON bills(created_at);
CREATE INDEX idx_inventory_transaction_created_at ON inventory_transactions(created_at);
CREATE INDEX idx_order_item_order_id ON order_items(order_id);
```

---

## 🚀 Deployment Checklist

### Pre-Deployment
- [ ] All tests passing (pytest)
- [ ] Code linting clean (pylint, eslint)
- [ ] Environment variables configured
- [ ] Database migrations applied
- [ ] API documentation generated
- [ ] Load testing completed

### Deployment
- [ ] Build Docker image
- [ ] Push to registry
- [ ] Pull latest image on server
- [ ] Run migrations
- [ ] Health check passes
- [ ] Monitor logs for errors

### Post-Deployment
- [ ] Smoke tests passed
- [ ] All endpoints responding
- [ ] Database connectivity verified
- [ ] Printer integration tested
- [ ] SSL certificate valid
- [ ] Monitoring alerts configured

---

## 📱 Phase-wise Implementation Timeline

| Phase | Duration | Focus |
|-------|----------|-------|
| **Phase 0** | Week 1 | Auth, Database, Basic Setup |
| **Phase 1** | Weeks 2-3 | POS Billing, Menu, Payments |
| **Phase 2** | Week 4 | Kitchen KDS, Table Management |
| **Phase 3** | Weeks 5-6 | Inventory, Stock Deduction |
| **Phase 4** | Week 7 | Reports & Analytics |
| **Phase 5** | Week 8+ | Online Orders Integration |
| **Phase 6** | Optional | CRM & Loyalty Points |

---

## 🐛 Common Issues & Solutions

### Issue: Orders not showing in Kitchen
**Solution:** Check WebSocket connection, verify outlet_id matches, ensure KOT is being created

### Issue: Stock not deducting from inventory
**Solution:** Verify recipe items are mapped, check bill payment status is 'completed'

### Issue: Thermal printer not printing
**Solution:** Check COM port configuration, verify ESC/POS commands, test with simple text first

### Issue: Tax calculations incorrect
**Solution:** Verify CGST & SGST rates in settings, check discount logic order

### Issue: Slow report generation
**Solution:** Add indexes on date columns, implement pagination, use caching

---

## 📞 Development Support

### Useful Resources
- FastAPI Docs: https://fastapi.tiangolo.com/
- React Docs: https://react.dev/
- PostgreSQL Docs: https://www.postgresql.org/docs/
- SQLAlchemy ORM: https://docs.sqlalchemy.org/

### Team Communication
- Backend Issues → Report with stack trace
- Frontend Issues → Include browser console logs
- Database Issues → Check slow query logs
- Printer Issues → Test with USB connection directly

---

## ✅ Quality Checklist

Before submitting code:

- [ ] Code is well-commented
- [ ] No console errors/warnings
- [ ] All tests passing
- [ ] API documentation updated
- [ ] No hardcoded values (use config)
- [ ] Error handling implemented
- [ ] Input validation present
- [ ] Performance acceptable

---

## 📝 Additional Notes

- This is a **Phase 0 + Phase 1 MVP** design focusing on core billing
- Scalability built-in for future multi-outlet support
- All tax rates & GST calculations follow Indian regulations
- POS system designed for 50-100 concurrent users per outlet
- Can be extended for Swiggy/Zomato integration in Phase 5

---

**Ready to implement! Start with Phase 0 (Authentication & Database) and build incrementally.**

**Last Updated:** January 17, 2026
**Version:** 1.0
**Status:** Production Ready