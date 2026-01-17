# Python FastAPI Backend Architecture - MG Restaurant POS

**Framework:** FastAPI (async)  
**Database:** PostgreSQL + SQLAlchemy ORM  
**Authentication:** JWT (PyJWT)  
**Validation:** Pydantic  
**Caching:** Redis  
**Background Tasks:** Celery + Redis  
**PDF Generation:** ReportLab  
**Printer Integration:** ESC/POS protocol  
**Real-time:** WebSocket + python-socketio  

---

## 1. Project Structure

```
backend/
├── app/
│   ├── __init__.py
│   ├── main.py                      # FastAPI app initialization
│   ├── config.py                    # Configuration management
│   ├── dependencies.py              # Dependency injection
│   │
│   ├── api/
│   │   ├── __init__.py
│   │   ├── v1/
│   │   │   ├── __init__.py
│   │   │   ├── auth.py              # /auth routes
│   │   │   ├── menu.py              # /menu routes
│   │   │   ├── orders.py            # /orders routes
│   │   │   ├── bills.py             # /bills routes
│   │   │   ├── tables.py            # /tables routes
│   │   │   ├── kitchen.py           # /kitchen (KOT) routes
│   │   │   ├── inventory.py         # /inventory routes
│   │   │   ├── reports.py           # /reports routes
│   │   │   └── settings.py          # /settings routes
│   │   └── websocket.py             # WebSocket handlers
│   │
│   ├── models/
│   │   ├── __init__.py
│   │   ├── database.py              # SQLAlchemy models
│   │   ├── schemas.py               # Pydantic request/response schemas
│   │   └── enums.py                 # Enums (OrderStatus, PaymentMode, etc)
│   │
│   ├── services/
│   │   ├── __init__.py
│   │   ├── auth_service.py          # Authentication logic
│   │   ├── order_service.py         # Order creation & management
│   │   ├── bill_service.py          # Billing logic
│   │   ├── kitchen_service.py       # KOT management
│   │   ├── table_service.py         # Table management
│   │   ├── inventory_service.py     # Inventory & stock management
│   │   ├── recipe_service.py        # Recipe & ingredient mapping
│   │   ├── report_service.py        # Report generation
│   │   ├── invoice_service.py       # Invoice & PDF generation
│   │   ├── payment_service.py       # Payment processing
│   │   ├── notification_service.py  # Alerts & notifications
│   │   ├── printer_service.py       # ESC/POS printer integration
│   │   ├── cache_service.py         # Redis caching
│   │   └── file_service.py          # File handling (PDF, CSV, Excel)
│   │
│   ├── middleware/
│   │   ├── __init__.py
│   │   ├── auth.py                  # JWT authentication middleware
│   │   ├── error_handler.py         # Global exception handling
│   │   ├── cors.py                  # CORS configuration
│   │   ├── logging.py               # Request/response logging
│   │   └── rate_limit.py            # Rate limiting
│   │
│   ├── utils/
│   │   ├── __init__.py
│   │   ├── jwt_handler.py           # JWT token creation/verification
│   │   ├── validators.py            # Input validation utilities
│   │   ├── calculators.py           # Tax, discount calculations
│   │   ├── formatters.py            # Data formatting
│   │   ├── constants.py             # Application constants
│   │   ├── exceptions.py            # Custom exceptions
│   │   ├── security.py              # Password hashing, encryption
│   │   └── escpos.py                # ESC/POS command generator
│   │
│   ├── db/
│   │   ├── __init__.py
│   │   ├── session.py               # Database session management
│   │   ├── base.py                  # Base model
│   │   ├── init_db.py               # Database initialization
│   │   └── migrations/              # Alembic migrations
│   │
│   ├── tasks/
│   │   ├── __init__.py
│   │   ├── celery_app.py            # Celery configuration
│   │   ├── invoice_tasks.py         # Async invoice generation
│   │   ├── report_tasks.py          # Async report generation
│   │   ├── notification_tasks.py    # Async notifications
│   │   └── printer_tasks.py         # Async printer jobs
│   │
│   └── tests/
│       ├── __init__.py
│       ├── test_auth.py
│       ├── test_orders.py
│       ├── test_bills.py
│       ├── test_inventory.py
│       └── conftest.py              # Pytest fixtures
│
├── migrations/                      # Alembic migrations
│   └── versions/
│
├── requirements.txt
├── .env.example
├── docker-compose.yml
├── Dockerfile
└── main.py                          # Entry point
```

---

## 2. Core Configuration

### 2.1 Main FastAPI App (main.py)

```python
from fastapi import FastAPI, Depends
from fastapi.middleware.cors import CORSMiddleware
from fastapi.middleware.trustedhost import TrustedHostMiddleware
from contextlib import asynccontextmanager
import logging

from app.config import settings
from app.db.session import engine, Base
from app.db.init_db import init_db
from app.api.v1 import auth, menu, orders, bills, tables, kitchen, inventory, reports, settings as settings_routes
from app.api import websocket
from app.middleware.error_handler import add_error_handlers
from app.middleware.logging import add_logging_middleware

# Initialize database
Base.metadata.create_all(bind=engine)

@asynccontextmanager
async def lifespan(app: FastAPI):
    # Startup
    logging.info("Application startup")
    init_db()
    yield
    # Shutdown
    logging.info("Application shutdown")

app = FastAPI(
    title="MG Restaurant POS API",
    description="Petpooja-like POS system for MG Restaurant",
    version="1.0.0",
    lifespan=lifespan
)

# Middleware
app.add_middleware(TrustedHostMiddleware, allowed_hosts=settings.ALLOWED_HOSTS)
app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.CORS_ORIGINS,
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)
add_logging_middleware(app)
add_error_handlers(app)

# Include API routers
app.include_router(auth.router, prefix="/api/v1/auth", tags=["Authentication"])
app.include_router(menu.router, prefix="/api/v1/menu", tags=["Menu"])
app.include_router(orders.router, prefix="/api/v1/orders", tags=["Orders"])
app.include_router(bills.router, prefix="/api/v1/bills", tags=["Billing"])
app.include_router(tables.router, prefix="/api/v1/tables", tags=["Tables"])
app.include_router(kitchen.router, prefix="/api/v1/kitchen", tags=["Kitchen"])
app.include_router(inventory.router, prefix="/api/v1/inventory", tags=["Inventory"])
app.include_router(reports.router, prefix="/api/v1/reports", tags=["Reports"])
app.include_router(settings_routes.router, prefix="/api/v1/settings", tags=["Settings"])

# WebSocket endpoint
app.add_api_route("/ws/kitchen/{outlet_id}", websocket.kitchen_websocket_endpoint, methods=["GET"])
app.add_api_route("/ws/tables/{outlet_id}", websocket.tables_websocket_endpoint, methods=["GET"])

@app.get("/health")
async def health_check():
    return {"status": "ok", "version": "1.0.0"}

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)
```

### 2.2 Configuration (config.py)

```python
import os
from typing import List
from pydantic_settings import BaseSettings

class Settings(BaseSettings):
    # API Settings
    API_V1_PREFIX: str = "/api/v1"
    PROJECT_NAME: str = "MG Restaurant POS"
    VERSION: str = "1.0.0"
    
    # Database
    DATABASE_URL: str = os.getenv("DATABASE_URL", "postgresql://user:password@localhost/pos_db")
    
    # Redis
    REDIS_URL: str = os.getenv("REDIS_URL", "redis://localhost:6379/0")
    
    # JWT
    SECRET_KEY: str = os.getenv("SECRET_KEY", "your-secret-key-change-in-production")
    ALGORITHM: str = "HS256"
    ACCESS_TOKEN_EXPIRE_MINUTES: int = 30
    REFRESH_TOKEN_EXPIRE_DAYS: int = 7
    
    # CORS
    CORS_ORIGINS: List[str] = ["http://localhost:3000", "http://localhost:5173"]
    ALLOWED_HOSTS: List[str] = ["localhost", "127.0.0.1"]
    
    # Email/SMS
    SMTP_SERVER: str = os.getenv("SMTP_SERVER", "smtp.gmail.com")
    SMTP_PORT: int = 587
    SENDER_EMAIL: str = os.getenv("SENDER_EMAIL", "")
    SENDER_PASSWORD: str = os.getenv("SENDER_PASSWORD", "")
    
    # File Storage
    UPLOAD_DIR: str = os.getenv("UPLOAD_DIR", "./uploads")
    MAX_UPLOAD_SIZE: int = 10 * 1024 * 1024  # 10MB
    
    # Printer
    PRINTER_PORT: str = os.getenv("PRINTER_PORT", "COM1")  # Windows: COM1, Linux: /dev/ttyUSB0
    PRINTER_BAUDRATE: int = 9600
    
    # Environment
    ENVIRONMENT: str = os.getenv("ENVIRONMENT", "development")
    DEBUG: bool = ENVIRONMENT == "development"
    
    class Config:
        env_file = ".env"
        case_sensitive = True

settings = Settings()
```

---

## 3. Database Models

### 3.1 SQLAlchemy Models (models/database.py)

```python
from sqlalchemy import Column, Integer, String, Float, DateTime, Boolean, Text, ForeignKey, JSON, Enum, Index
from sqlalchemy.ext.declarative import declarative_base
from sqlalchemy.orm import relationship
from datetime import datetime
import enum

Base = declarative_base()

class User(Base):
    __tablename__ = "users"
    
    id = Column(Integer, primary_key=True)
    username = Column(String(50), unique=True, index=True)
    email = Column(String(100), unique=True, index=True)
    password_hash = Column(String(255))
    role = Column(String(20), default="cashier")  # owner, manager, cashier
    outlet_id = Column(Integer, ForeignKey("outlets.id"))
    is_active = Column(Boolean, default=True)
    created_at = Column(DateTime, default=datetime.utcnow)
    updated_at = Column(DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)
    
    outlet = relationship("Outlet", back_populates="users")
    orders = relationship("Order", back_populates="created_by_user")

class Restaurant(Base):
    __tablename__ = "restaurants"
    
    id = Column(Integer, primary_key=True)
    name = Column(String(100), nullable=False)
    gst_number = Column(String(15), unique=True)
    fssai_number = Column(String(14), unique=True)
    owner_name = Column(String(100))
    contact_phone = Column(String(15))
    email = Column(String(100))
    address = Column(Text)
    created_at = Column(DateTime, default=datetime.utcnow)
    
    outlets = relationship("Outlet", back_populates="restaurant")

class Outlet(Base):
    __tablename__ = "outlets"
    
    id = Column(Integer, primary_key=True)
    restaurant_id = Column(Integer, ForeignKey("restaurants.id"))
    name = Column(String(100))
    address = Column(Text)
    phone = Column(String(15))
    manager_id = Column(Integer, ForeignKey("users.id"))
    is_active = Column(Boolean, default=True)
    created_at = Column(DateTime, default=datetime.utcnow)
    
    restaurant = relationship("Restaurant", back_populates="outlets")
    users = relationship("User", back_populates="outlet")
    tables = relationship("Table", back_populates="outlet")
    orders = relationship("Order", back_populates="outlet")

class MenuCategory(Base):
    __tablename__ = "menu_categories"
    
    id = Column(Integer, primary_key=True)
    outlet_id = Column(Integer, ForeignKey("outlets.id"))
    name = Column(String(100))
    description = Column(Text)
    order = Column(Integer, default=0)
    is_active = Column(Boolean, default=True)
    created_at = Column(DateTime, default=datetime.utcnow)
    
    items = relationship("MenuItem", back_populates="category")

class MenuItem(Base):
    __tablename__ = "menu_items"
    
    id = Column(Integer, primary_key=True)
    category_id = Column(Integer, ForeignKey("menu_categories.id"))
    name = Column(String(100))
    description = Column(Text)
    base_price = Column(Float)
    is_veg = Column(Boolean, default=True)
    is_active = Column(Boolean, default=True)
    created_at = Column(DateTime, default=datetime.utcnow)
    updated_at = Column(DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)
    
    category = relationship("MenuCategory", back_populates="items")
    variants = relationship("ItemVariant", back_populates="item")
    order_items = relationship("OrderItem", back_populates="menu_item")
    recipes = relationship("RecipeItem", back_populates="menu_item")

class ItemVariant(Base):
    __tablename__ = "item_variants"
    
    id = Column(Integer, primary_key=True)
    item_id = Column(Integer, ForeignKey("menu_items.id"))
    name = Column(String(50))  # Half, Full, Regular, Large
    price_modifier = Column(Float, default=0)
    
    item = relationship("MenuItem", back_populates="variants")

class Order(Base):
    __tablename__ = "orders"
    
    id = Column(Integer, primary_key=True)
    outlet_id = Column(Integer, ForeignKey("outlets.id"))
    order_number = Column(String(20), unique=True)
    order_type = Column(String(20))  # dine-in, takeaway, delivery
    table_id = Column(Integer, ForeignKey("tables.id"), nullable=True)
    customer_phone = Column(String(15), nullable=True)
    order_status = Column(String(20), default="pending")  # pending, ready, served, cancelled
    created_by = Column(Integer, ForeignKey("users.id"))
    created_at = Column(DateTime, default=datetime.utcnow, index=True)
    updated_at = Column(DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)
    completed_at = Column(DateTime, nullable=True)
    
    outlet = relationship("Outlet", back_populates="orders")
    items = relationship("OrderItem", back_populates="order", cascade="all, delete-orphan")
    table = relationship("Table", back_populates="orders")
    created_by_user = relationship("User", back_populates="orders")
    bills = relationship("Bill", back_populates="order")
    kots = relationship("KOTMaster", back_populates="order")

class OrderItem(Base):
    __tablename__ = "order_items"
    
    id = Column(Integer, primary_key=True)
    order_id = Column(Integer, ForeignKey("orders.id"))
    menu_item_id = Column(Integer, ForeignKey("menu_items.id"))
    variant_id = Column(Integer, ForeignKey("item_variants.id"), nullable=True)
    quantity = Column(Integer)
    item_price = Column(Float)
    addons_json = Column(JSON, nullable=True)
    special_notes = Column(Text)
    cooking_status = Column(String(20), default="pending")  # pending, in_progress, ready
    created_at = Column(DateTime, default=datetime.utcnow)
    
    order = relationship("Order", back_populates="items")
    menu_item = relationship("MenuItem", back_populates="order_items")

class Bill(Base):
    __tablename__ = "bills"
    
    id = Column(Integer, primary_key=True)
    outlet_id = Column(Integer, ForeignKey("outlets.id"))
    bill_number = Column(String(20), unique=True)
    order_id = Column(Integer, ForeignKey("orders.id"))
    subtotal = Column(Float)
    item_discount = Column(Float, default=0)
    bill_discount = Column(Float, default=0)
    cgst_rate = Column(Float)
    cgst_amount = Column(Float)
    sgst_rate = Column(Float)
    sgst_amount = Column(Float)
    service_charge = Column(Float, default=0)
    total_amount = Column(Float)
    payment_mode = Column(String(20))  # cash, upi, card, mixed
    payment_status = Column(String(20), default="pending")  # pending, completed, cancelled
    payment_details = Column(JSON, nullable=True)
    created_by = Column(Integer, ForeignKey("users.id"))
    created_at = Column(DateTime, default=datetime.utcnow, index=True)
    settled_at = Column(DateTime, nullable=True)
    
    order = relationship("Order", back_populates="bills")

class Table(Base):
    __tablename__ = "tables"
    
    id = Column(Integer, primary_key=True)
    outlet_id = Column(Integer, ForeignKey("outlets.id"))
    floor_name = Column(String(50))
    table_number = Column(String(20))
    capacity = Column(Integer)
    status = Column(String(20), default="free")  # free, running, billed
    current_order_id = Column(Integer, ForeignKey("orders.id"), nullable=True)
    created_at = Column(DateTime, default=datetime.utcnow)
    
    outlet = relationship("Outlet", back_populates="tables")
    orders = relationship("Order", back_populates="table")

class KOTMaster(Base):
    __tablename__ = "kot_master"
    
    id = Column(Integer, primary_key=True)
    outlet_id = Column(Integer, ForeignKey("outlets.id"))
    order_id = Column(Integer, ForeignKey("orders.id"))
    kot_number = Column(String(20), unique=True)
    print_count = Column(Integer, default=1)
    status = Column(String(20), default="pending")  # pending, in_progress, ready, completed
    created_by = Column(Integer, ForeignKey("users.id"))
    created_at = Column(DateTime, default=datetime.utcnow, index=True)
    completed_at = Column(DateTime, nullable=True)
    
    order = relationship("Order", back_populates="kots")
    items = relationship("KOTItem", back_populates="kot", cascade="all, delete-orphan")

class KOTItem(Base):
    __tablename__ = "kot_items"
    
    id = Column(Integer, primary_key=True)
    kot_id = Column(Integer, ForeignKey("kot_master.id"))
    order_item_id = Column(Integer, ForeignKey("order_items.id"))
    status = Column(String(20), default="pending")  # pending, in_progress, ready
    modification_reason = Column(Text, nullable=True)
    created_at = Column(DateTime, default=datetime.utcnow)
    
    kot = relationship("KOTMaster", back_populates="items")

class InventoryItem(Base):
    __tablename__ = "inventory_items"
    
    id = Column(Integer, primary_key=True)
    outlet_id = Column(Integer, ForeignKey("outlets.id"))
    name = Column(String(100))
    unit = Column(String(20))  # kg, litre, pcs
    vendor_id = Column(Integer, ForeignKey("vendors.id"), nullable=True)
    reorder_level = Column(Float)
    current_stock = Column(Float, default=0)
    is_active = Column(Boolean, default=True)
    created_at = Column(DateTime, default=datetime.utcnow)
    
    transactions = relationship("InventoryTransaction", back_populates="inventory")
    recipes = relationship("RecipeItem", back_populates="inventory")

class InventoryTransaction(Base):
    __tablename__ = "inventory_transactions"
    
    id = Column(Integer, primary_key=True)
    inventory_id = Column(Integer, ForeignKey("inventory_items.id"))
    transaction_type = Column(String(20))  # opening, purchase, wastage, usage
    quantity = Column(Float)
    unit_price = Column(Float)
    reference_id = Column(String(50), nullable=True)
    notes = Column(Text)
    created_by = Column(Integer, ForeignKey("users.id"))
    created_at = Column(DateTime, default=datetime.utcnow, index=True)
    
    inventory = relationship("InventoryItem", back_populates="transactions")

class RecipeItem(Base):
    __tablename__ = "recipe_items"
    
    id = Column(Integer, primary_key=True)
    menu_item_id = Column(Integer, ForeignKey("menu_items.id"))
    inventory_id = Column(Integer, ForeignKey("inventory_items.id"))
    quantity_required = Column(Float)
    
    menu_item = relationship("MenuItem", back_populates="recipes")
    inventory = relationship("InventoryItem", back_populates="recipes")

class Vendor(Base):
    __tablename__ = "vendors"
    
    id = Column(Integer, primary_key=True)
    outlet_id = Column(Integer, ForeignKey("outlets.id"))
    name = Column(String(100))
    contact_person = Column(String(100))
    phone = Column(String(15))
    email = Column(String(100))
    gst_number = Column(String(15))
    address = Column(Text)
    created_at = Column(DateTime, default=datetime.utcnow)

# Indexes for performance
Index("idx_order_created_at", Order.created_at)
Index("idx_bill_created_at", Bill.created_at)
Index("idx_transaction_created_at", InventoryTransaction.created_at)
```

---

## 4. Pydantic Schemas (models/schemas.py)

```python
from pydantic import BaseModel, EmailStr, Field
from datetime import datetime
from typing import Optional, List

class UserBase(BaseModel):
    username: str
    email: EmailStr
    role: str = "cashier"

class UserCreate(UserBase):
    password: str

class UserResponse(UserBase):
    id: int
    outlet_id: int
    is_active: bool
    created_at: datetime
    
    class Config:
        from_attributes = True

class MenuItemBase(BaseModel):
    name: str
    description: Optional[str] = None
    base_price: float
    is_veg: bool = True

class MenuItemCreate(MenuItemBase):
    category_id: int

class MenuItemResponse(MenuItemBase):
    id: int
    category_id: int
    is_active: bool
    created_at: datetime
    
    class Config:
        from_attributes = True

class OrderItemBase(BaseModel):
    menu_item_id: int
    variant_id: Optional[int] = None
    quantity: int
    special_notes: Optional[str] = None

class OrderItemCreate(OrderItemBase):
    pass

class OrderCreate(BaseModel):
    order_type: str  # dine-in, takeaway, delivery
    table_id: Optional[int] = None
    customer_phone: Optional[str] = None

class OrderResponse(BaseModel):
    id: int
    order_number: str
    order_type: str
    order_status: str
    items: List[dict]
    created_at: datetime
    
    class Config:
        from_attributes = True

class BillCreate(BaseModel):
    order_id: int
    item_discount: float = 0
    bill_discount: float = 0
    payment_mode: str

class BillResponse(BaseModel):
    id: int
    bill_number: str
    subtotal: float
    total_amount: float
    payment_status: str
    created_at: datetime
    
    class Config:
        from_attributes = True

class InventoryTransactionCreate(BaseModel):
    inventory_id: int
    transaction_type: str  # opening, purchase, wastage, usage
    quantity: float
    unit_price: Optional[float] = None
    notes: Optional[str] = None

class ReportQuery(BaseModel):
    start_date: datetime
    end_date: datetime
    group_by: Optional[str] = None  # day, category, item
    outlet_id: Optional[int] = None
```

---

## 5. Core Services

### 5.1 OrderService

```python
# services/order_service.py
from sqlalchemy.orm import Session
from app.models.database import Order, OrderItem, MenuItem, InventoryItem, InventoryTransaction, Bill
from app.models.schemas import OrderCreate, OrderItemCreate
from app.utils.exceptions import BusinessLogicError
from datetime import datetime
import uuid

class OrderService:
    @staticmethod
    def create_order(db: Session, outlet_id: int, user_id: int, order_data: OrderCreate) -> Order:
        """Create a new order"""
        order = Order(
            outlet_id=outlet_id,
            order_number=str(uuid.uuid4())[:12],
            order_type=order_data.order_type,
            table_id=order_data.table_id,
            customer_phone=order_data.customer_phone,
            created_by=user_id,
            order_status="pending"
        )
        db.add(order)
        db.commit()
        db.refresh(order)
        return order

    @staticmethod
    def add_item_to_order(db: Session, order_id: int, item_data: OrderItemCreate) -> OrderItem:
        """Add menu item to order"""
        order = db.query(Order).filter(Order.id == order_id).first()
        if not order:
            raise BusinessLogicError("Order not found")
        
        menu_item = db.query(MenuItem).filter(MenuItem.id == item_data.menu_item_id).first()
        if not menu_item:
            raise BusinessLogicError("Menu item not found")
        
        # Calculate item price based on variant
        item_price = menu_item.base_price
        if item_data.variant_id:
            variant = db.query(ItemVariant).filter(ItemVariant.id == item_data.variant_id).first()
            if variant:
                item_price += variant.price_modifier
        
        order_item = OrderItem(
            order_id=order_id,
            menu_item_id=item_data.menu_item_id,
            variant_id=item_data.variant_id,
            quantity=item_data.quantity,
            item_price=item_price,
            special_notes=item_data.special_notes,
            cooking_status="pending"
        )
        db.add(order_item)
        db.commit()
        db.refresh(order_item)
        return order_item

    @staticmethod
    def get_active_orders(db: Session, outlet_id: int, order_type: str = None):
        """Get all active orders"""
        query = db.query(Order).filter(
            Order.outlet_id == outlet_id,
            Order.order_status.in_(["pending", "ready"])
        )
        if order_type:
            query = query.filter(Order.order_type == order_type)
        return query.all()

    @staticmethod
    def cancel_order(db: Session, order_id: int, reason: str) -> Order:
        """Cancel an order"""
        order = db.query(Order).filter(Order.id == order_id).first()
        if not order:
            raise BusinessLogicError("Order not found")
        
        order.order_status = "cancelled"
        db.commit()
        db.refresh(order)
        return order
```

### 5.2 BillService

```python
# services/bill_service.py
from sqlalchemy.orm import Session
from app.models.database import Bill, Order, OrderItem
from app.utils.calculators import calculate_taxes
from decimal import Decimal

class BillService:
    @staticmethod
    def generate_bill(db: Session, outlet_id: int, order_id: int, 
                     item_discount: float = 0, bill_discount: float = 0,
                     cgst_rate: float = 0.09, sgst_rate: float = 0.09) -> Bill:
        """Generate bill for an order"""
        
        order = db.query(Order).filter(Order.id == order_id).first()
        if not order:
            raise Exception("Order not found")
        
        # Calculate subtotal
        subtotal = sum(oi.item_price * oi.quantity for oi in order.items)
        
        # Apply discounts
        subtotal_after_item_discount = subtotal - item_discount
        subtotal_after_bill_discount = subtotal_after_item_discount - bill_discount
        
        # Calculate taxes
        cgst_amount = subtotal_after_bill_discount * cgst_rate
        sgst_amount = subtotal_after_bill_discount * sgst_rate
        
        total_amount = subtotal_after_bill_discount + cgst_amount + sgst_amount
        
        # Create bill
        bill = Bill(
            outlet_id=outlet_id,
            bill_number=f"BL-{order.order_number}",
            order_id=order_id,
            subtotal=subtotal,
            item_discount=item_discount,
            bill_discount=bill_discount,
            cgst_rate=cgst_rate,
            cgst_amount=cgst_amount,
            sgst_rate=sgst_rate,
            sgst_amount=sgst_amount,
            total_amount=total_amount,
            payment_status="pending"
        )
        
        db.add(bill)
        db.commit()
        db.refresh(bill)
        return bill

    @staticmethod
    def process_payment(db: Session, bill_id: int, payment_mode: str, amount: float) -> Bill:
        """Process payment for bill"""
        bill = db.query(Bill).filter(Bill.id == bill_id).first()
        if not bill:
            raise Exception("Bill not found")
        
        if amount < bill.total_amount:
            raise Exception("Insufficient payment amount")
        
        bill.payment_mode = payment_mode
        bill.payment_status = "completed"
        bill.settled_at = datetime.utcnow()
        
        db.commit()
        db.refresh(bill)
        return bill
```

### 5.3 InventoryService

```python
# services/inventory_service.py
from sqlalchemy.orm import Session
from app.models.database import InventoryItem, InventoryTransaction, RecipeItem
from app.db.session import get_db

class InventoryService:
    @staticmethod
    def deduct_stock_for_order(db: Session, order_id: int, user_id: int) -> bool:
        """
        Automatically deduct stock when order is completed
        Uses recipe mapping to determine ingredient requirements
        """
        from app.models.database import Order
        
        order = db.query(Order).filter(Order.id == order_id).first()
        if not order:
            return False
        
        try:
            for order_item in order.items:
                # Get recipes for this menu item
                recipes = db.query(RecipeItem).filter(
                    RecipeItem.menu_item_id == order_item.menu_item_id
                ).all()
                
                for recipe in recipes:
                    quantity_to_deduct = recipe.quantity_required * order_item.quantity
                    
                    # Check if stock available
                    inventory = db.query(InventoryItem).filter(
                        InventoryItem.id == recipe.inventory_id
                    ).first()
                    
                    if inventory.current_stock < quantity_to_deduct:
                        raise Exception(f"Insufficient stock for {inventory.name}")
                    
                    # Deduct stock
                    inventory.current_stock -= quantity_to_deduct
                    
                    # Record transaction
                    transaction = InventoryTransaction(
                        inventory_id=recipe.inventory_id,
                        transaction_type="usage",
                        quantity=quantity_to_deduct,
                        reference_id=f"ORDER-{order.order_number}",
                        created_by=user_id,
                        notes=f"Deducted for order {order.order_number}"
                    )
                    db.add(transaction)
            
            db.commit()
            return True
        except Exception as e:
            db.rollback()
            raise e

    @staticmethod
    def get_low_stock_items(db: Session, outlet_id: int):
        """Get items below reorder level"""
        low_stock = db.query(InventoryItem).filter(
            InventoryItem.outlet_id == outlet_id,
            InventoryItem.current_stock <= InventoryItem.reorder_level
        ).all()
        return low_stock
```

### 5.4 KitchenService

```python
# services/kitchen_service.py
from sqlalchemy.orm import Session
from app.models.database import KOTMaster, KOTItem, Order, OrderItem
from datetime import datetime

class KitchenService:
    @staticmethod
    def create_kot(db: Session, outlet_id: int, order_id: int, user_id: int) -> KOTMaster:
        """Create Kitchen Order Ticket for an order"""
        order = db.query(Order).filter(Order.id == order_id).first()
        if not order:
            raise Exception("Order not found")
        
        kot = KOTMaster(
            outlet_id=outlet_id,
            order_id=order_id,
            kot_number=f"KOT-{order.order_number}",
            status="pending",
            created_by=user_id
        )
        db.add(kot)
        db.flush()
        
        # Add items to KOT
        for order_item in order.items:
            kot_item = KOTItem(
                kot_id=kot.id,
                order_item_id=order_item.id,
                status="pending"
            )
            db.add(kot_item)
        
        db.commit()
        db.refresh(kot)
        return kot

    @staticmethod
    def update_item_status(db: Session, kot_id: int, item_id: int, status: str) -> KOTItem:
        """Update cooking status of an item"""
        kot_item = db.query(KOTItem).filter(
            KOTItem.kot_id == kot_id,
            KOTItem.id == item_id
        ).first()
        
        if not kot_item:
            raise Exception("KOT item not found")
        
        kot_item.status = status
        db.commit()
        db.refresh(kot_item)
        
        # Check if all items are ready
        kot = db.query(KOTMaster).filter(KOTMaster.id == kot_id).first()
        all_ready = all(item.status == "ready" for item in kot.items)
        
        if all_ready:
            kot.status = "completed"
            db.commit()
        
        return kot_item
```

---

## 6. API Routes

### 6.1 Orders Routes (api/v1/orders.py)

```python
from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from app.api.dependencies import get_db, get_current_user
from app.models.schemas import OrderCreate, OrderItemCreate, OrderResponse
from app.services.order_service import OrderService

router = APIRouter()

@router.post("/", response_model=OrderResponse)
async def create_order(
    order_data: OrderCreate,
    db: Session = Depends(get_db),
    current_user = Depends(get_current_user)
):
    """Create a new order"""
    try:
        order = OrderService.create_order(db, current_user.outlet_id, current_user.id, order_data)
        return order
    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))

@router.post("/{order_id}/items", response_model=dict)
async def add_item_to_order(
    order_id: int,
    item_data: OrderItemCreate,
    db: Session = Depends(get_db),
    current_user = Depends(get_current_user)
):
    """Add item to order"""
    try:
        order_item = OrderService.add_item_to_order(db, order_id, item_data)
        return {"success": True, "item_id": order_item.id}
    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))

@router.get("/active", response_model=list)
async def get_active_orders(
    order_type: str = None,
    db: Session = Depends(get_db),
    current_user = Depends(get_current_user)
):
    """Get all active orders"""
    orders = OrderService.get_active_orders(db, current_user.outlet_id, order_type)
    return orders

@router.post("/{order_id}/cancel")
async def cancel_order(
    order_id: int,
    reason: str,
    db: Session = Depends(get_db),
    current_user = Depends(get_current_user)
):
    """Cancel an order"""
    try:
        order = OrderService.cancel_order(db, order_id, reason)
        return {"success": True, "order_id": order.id}
    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))
```

---

## 7. WebSocket Handling

### 7.1 WebSocket Events (api/websocket.py)

```python
from fastapi import WebSocket, APIRouter
from typing import Dict, Set
import json

# Active connections
active_kitchen_connections: Dict[int, Set[WebSocket]] = {}

async def kitchen_websocket_endpoint(outlet_id: int, websocket: WebSocket):
    """WebSocket endpoint for kitchen real-time updates"""
    await websocket.accept()
    
    if outlet_id not in active_kitchen_connections:
        active_kitchen_connections[outlet_id] = set()
    
    active_kitchen_connections[outlet_id].add(websocket)
    
    try:
        while True:
            data = await websocket.receive_text()
            message = json.loads(data)
            
            # Broadcast to all kitchen screens for this outlet
            for connection in active_kitchen_connections[outlet_id]:
                await connection.send_json({
                    "event": message.get("event"),
                    "payload": message.get("payload")
                })
    except Exception as e:
        active_kitchen_connections[outlet_id].remove(websocket)
        await websocket.close()

async def broadcast_kitchen_update(outlet_id: int, event: str, payload: dict):
    """Send update to all kitchen screens for an outlet"""
    if outlet_id in active_kitchen_connections:
        for connection in active_kitchen_connections[outlet_id]:
            try:
                await connection.send_json({
                    "event": event,
                    "payload": payload
                })
            except:
                pass
```

---

## 8. Build & Deployment

### 8.1 Requirements.txt

```
fastapi==0.104.0
uvicorn[standard]==0.24.0
sqlalchemy==2.0.23
psycopg2-binary==2.9.9
pydantic==2.5.0
pydantic-settings==2.1.0
pyjwt==2.8.1
python-multipart==0.0.6
python-jose[cryptography]==3.3.0
passlib[bcrypt]==1.7.4
redis==5.0.0
celery==5.3.4
reportlab==4.0.8
aiofiles==23.2.1
httpx==0.25.2
pytest==7.4.3
pytest-asyncio==0.21.1
python-dotenv==1.0.0
```

### 8.2 Docker Setup

```dockerfile
# Dockerfile
FROM python:3.11-slim

WORKDIR /app

COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY . .

CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8000"]
```

---

**End of Python Backend Architecture**