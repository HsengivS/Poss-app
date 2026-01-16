# 🍽️ MG Restaurant POS – Product & Development Plan
Petpooja-like POS System (Phase-wise Roadmap)

---

## 🎯 Objective
Build a cost-efficient, scalable POS system for MG Restaurant covering:
- Billing
- Kitchen operations
- Inventory
- Reporting
- Future online & CRM integrations

Development assisted by GPT-5.2 Codex.

---

## 🧱 Phase 0 – Foundation & Setup
**Timeline:** Week 1

### Features
- Restaurant profile setup
- GST & FSSAI details
- User authentication & role management
- Outlet configuration (single outlet)
- Basic settings (tax, service charge)

### Roles
- Owner
- Manager
- Cashier

### Deliverables
- Auth system
- Base database schema
- Environment configuration

---

## 🧾 Phase 1 – Billing & Orders (MVP)
**Timeline:** Week 2–3  
**Goal:** Replace manual billing completely

### Menu Management
- Categories
- Items
- Variants (Half / Full)
- Add-ons
- Item availability toggle

### Order Types
- Dine-in
- Takeaway
- Delivery (manual)

### Billing
- Create / edit / hold bills
- Split & merge bills
- Discounts (item & bill level)

### Payments
- Cash
- UPI
- Card
- Mixed payments

### Tax & Invoice
- CGST / SGST
- Service charge
- Thermal printer support
- WhatsApp / Email invoice (PDF)

### Deliverables
- POS billing UI
- Invoice generation service
- Payment handling logic

---

## 🍳 Phase 2 – Table & Kitchen (KOT)
**Timeline:** Week 4

### Table Management
- Floors & tables
- Table status (Free / Running / Billed)
- Assign orders to tables

### Kitchen Order Ticket (KOT)
- Auto KOT generation
- KOT printer integration
- Item-wise cooking status
- KOT modification with reason

### Deliverables
- Kitchen screen UI
- Table management UI
- KOT workflow

---

## 📦 Phase 3 – Inventory & Stock Control
**Timeline:** Week 5–6

### Inventory
- Raw materials
- Units (kg, litre, pcs)
- Vendors

### Recipe Mapping
- Item → ingredient linkage
- Auto stock deduction on sale

### Stock Operations
- Opening stock
- Purchase entry
- Wastage entry
- Low stock alerts

### Reports
- Daily consumption
- Stock variance
- Ingredient usage report

### Deliverables
- Inventory module
- Stock ledger
- Alert system

---

## 📊 Phase 4 – Reports & Analytics
**Timeline:** Week 7

### Sales Reports
- Daily / weekly / monthly
- Item-wise & category-wise
- Hour-wise performance

### Financial Reports
- Payment mode summary
- GST report
- Discount & cancellation report

### Staff Reports
- Shift-wise sales
- Cashier performance

### Export
- CSV / Excel

---

## 🌐 Phase 5 – Online Orders & Aggregators
**Timeline:** Week 8+

### Online Orders
- Manual Swiggy / Zomato entry
- Separate pricing rules
- Commission tracking

### Integrations (Optional)
- Swiggy POS API
- Zomato POS API

---

## 👥 Phase 6 – CRM & Loyalty
**Timeline:** Optional

### Customer Management
- Phone-based profiles
- Order history

### Loyalty
- Points system
- Redeem logic

### Communication
- WhatsApp promotions
- SMS receipts

---

## 🏬 Phase 7 – Multi-Outlet Support
**Timeline:** Future Scale

- Multiple outlets
- Central menu
- Outlet-level pricing
- Central reporting

---

## 🤖 Phase 8 – Advanced / AI Add-ons
**Timeline:** Optional

- Demand forecasting
- Purchase prediction
- Wastage analytics
- Accounting integrations (Tally / Zoho)

---

## 🧠 Tech Stack (Recommended)
```txt
Frontend  : React / Next.js
Backend   : FastAPI / Node.js
Database  : PostgreSQL
Cache     : Redis
Auth      : JWT
Infra     : Docker + VPS
Printer   : ESC/POS
AI Assist : GPT-5.2 Codex
