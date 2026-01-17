# MG Restaurant POS – System Architecture Diagrams

**Using Mermaid Diagrams for Visual Understanding**

---

## 1. System Architecture Diagram

```mermaid
graph TB
    subgraph "Client Layer"
        POS["🖥️ POS Terminal<br/>React"]
        KDS["👨‍🍳 Kitchen Display<br/>React"]
        Dashboard["📊 Admin Dashboard<br/>React"]
    end
    
    subgraph "API Gateway Layer"
        Gateway["⚡ FastAPI Gateway<br/>HTTP/REST + WebSocket"]
    end
    
    subgraph "Business Logic Layer"
        AuthSvc["🔐 Auth Service<br/>JWT, Role-based"]
        OrderSvc["📋 Order Service<br/>Create, Modify, Cancel"]
        BillSvc["💳 Bill Service<br/>Tax, Discount, Payment"]
        KitchenSvc["🍳 Kitchen Service<br/>KOT Management"]
        InventorySvc["📦 Inventory Service<br/>Stock, Recipes"]
        ReportSvc["📈 Report Service<br/>Analytics, Export"]
    end
    
    subgraph "Data Layer"
        PostgreSQL["🗄️ PostgreSQL<br/>Primary Database"]
        Redis["⚡ Redis<br/>Cache & Sessions"]
    end
    
    subgraph "External Services"
        Printer["🖨️ Thermal Printer<br/>ESC/POS"]
        Email["📧 Email Service<br/>Invoice Delivery"]
        WhatsApp["💬 WhatsApp<br/>Invoice & Alerts"]
    end
    
    POS --> Gateway
    KDS --> Gateway
    Dashboard --> Gateway
    
    Gateway --> AuthSvc
    Gateway --> OrderSvc
    Gateway --> BillSvc
    Gateway --> KitchenSvc
    Gateway --> InventorySvc
    Gateway --> ReportSvc
    
    AuthSvc --> PostgreSQL
    OrderSvc --> PostgreSQL
    BillSvc --> PostgreSQL
    KitchenSvc --> PostgreSQL
    InventorySvc --> PostgreSQL
    ReportSvc --> PostgreSQL
    
    Gateway --> Redis
    AuthSvc --> Redis
    OrderSvc --> Redis
    
    BillSvc --> Printer
    BillSvc --> Email
    BillSvc --> WhatsApp
```

---

## 2. Order Processing Flow (State Machine)

```mermaid
stateDiagram-v2
    [*] --> OrderCreated: Create Order
    
    OrderCreated --> ItemsAdded: Add Items to Order
    ItemsAdded --> ItemsAdded: Add More Items / Remove Items
    
    ItemsAdded --> OnHold: User: Hold Order
    OnHold --> ItemsAdded: User: Resume Order
    
    ItemsAdded --> KOTGenerated: Generate KOT
    KOTGenerated --> KOTPrinted: Print KOT
    KOTPrinted --> KitchenPreparing: Kitchen Starts Cooking
    
    KitchenPreparing --> ItemsReady: All Items Ready
    ItemsReady --> OrderReady: Order Status = Ready
    
    OrderReady --> BillGenerated: Generate Bill
    BillGenerated --> DiscountsApplied: Apply Discounts (Optional)
    DiscountsApplied --> TaxCalculated: Calculate Tax
    TaxCalculated --> PaymentProcessing: Process Payment
    
    PaymentProcessing --> Completed: Bill Settled ✓
    PaymentProcessing --> Cancelled: Payment Cancelled
    
    ItemsAdded --> Cancelled: Cancel Order
    
    Completed --> [*]
    Cancelled --> [*]
```

---

## 3. Database Entity Relationship (ER Diagram)

```mermaid
erDiagram
    USERS ||--o{ ORDERS : creates
    USERS ||--o{ BILLS : generates
    USERS ||--o{ INVENTORY_TRANSACTIONS : records
    
    RESTAURANT ||--o{ OUTLETS : contains
    OUTLETS ||--o{ USERS : has
    OUTLETS ||--o{ ORDERS : processes
    OUTLETS ||--o{ TABLES : manages
    OUTLETS ||--o{ MENU_CATEGORIES : offers
    OUTLETS ||--o{ INVENTORY_ITEMS : stocks
    
    MENU_CATEGORIES ||--o{ MENU_ITEMS : contains
    MENU_ITEMS ||--o{ ITEM_VARIANTS : has
    MENU_ITEMS ||--o{ ORDER_ITEMS : in
    MENU_ITEMS ||--o{ RECIPE_ITEMS : uses
    
    ORDERS ||--o{ ORDER_ITEMS : contains
    ORDERS ||--o{ BILLS : generates
    ORDERS ||--o{ KOT_MASTER : creates
    ORDERS ||--o{ TABLES : assigned_to
    
    KOT_MASTER ||--o{ KOT_ITEMS : contains
    
    INVENTORY_ITEMS ||--o{ INVENTORY_TRANSACTIONS : track
    INVENTORY_ITEMS ||--o{ RECIPE_ITEMS : required_in
    
    VENDORS ||--o{ INVENTORY_ITEMS : supplies
```

---

## 4. Real-time Kitchen Updates (WebSocket Flow)

```mermaid
sequenceDiagram
    actor User as POS User
    participant POS as POS<br/>Terminal
    participant API as FastAPI<br/>Gateway
    participant KitchenSvc as Kitchen<br/>Service
    participant KDS as Kitchen<br/>Display
    participant DB as PostgreSQL
    
    User->>POS: Create & Submit Order
    POS->>API: POST /api/v1/orders
    API->>DB: Save Order + Items
    API->>KitchenSvc: Generate KOT
    KitchenSvc->>DB: Create KOT Record
    KitchenSvc->>KDS: WebSocket: new_kot Event
    KDS-->>KDS: Display New Order
    
    Note over KDS: Kitchen Staff Sees Order
    
    KDS->>API: Update Item Status: in_progress
    API->>DB: Update KOT_ITEM Status
    API->>KDS: WebSocket: status_update (reflect)
    KDS-->>KDS: Update UI (Yellow)
    
    KDS->>API: Update Item Status: ready
    API->>DB: Update KOT_ITEM Status
    API->>KDS: WebSocket: item_ready Event
    API->>POS: WebSocket: item_ready Event
    POS-->>POS: Show Ready Alert
    
    KDS->>API: Mark KOT Complete
    API->>POS: WebSocket: order_ready Event
    POS-->>User: Beep + Visual Alert
    User->>POS: Proceed to Bill
```

---

## 5. Billing Process with Tax Calculation

```mermaid
flowchart LR
    subgraph "Bill Calculation Flow"
        A["Order Items<br/>subtotal = sum(item_price × qty)"] --> B["Apply Item<br/>Discounts"]
        B --> C["Subtotal After<br/>Item Discount"]
        C --> D["Apply Bill<br/>Level Discount"]
        D --> E["Subtotal After<br/>All Discounts"]
        E --> F["Calculate CGST<br/>amount = subtotal × 0.09"]
        E --> G["Calculate SGST<br/>amount = subtotal × 0.09"]
        F --> H["Add Service<br/>Charge (Optional)"]
        G --> H
        H --> I["Total Amount<br/>= subtotal + tax + charge"]
    end
    
    I --> J{"Payment Mode"}
    J -->|Cash| K["Process<br/>Cash Payment"]
    J -->|UPI| L["Process<br/>UPI Payment"]
    J -->|Card| M["Process<br/>Card Payment"]
    J -->|Mixed| N["Multiple<br/>Payments"]
    
    K --> O["Generate Invoice"]
    L --> O
    M --> O
    N --> O
    
    O --> P["Print Receipt"]
    O --> Q["Send WhatsApp"]
    O --> R["Send Email"]
    
    P --> S["✓ Order Complete"]
    Q --> S
    R --> S
```

---

## 6. Inventory Auto-Deduction Flow

```mermaid
graph TD
    A["Bill Finalized<br/>Payment Successful"] --> B["Get Order Items"]
    B --> C{For Each<br/>Order Item}
    
    C --> D["Get Menu Item"]
    D --> E["Query Recipe Items<br/>for Menu Item"]
    E --> F{For Each<br/>Recipe}
    
    F --> G["Calculate Required Qty<br/>= recipe_qty × order_qty"]
    G --> H["Check Stock Level<br/>inventory.current_stock >= required_qty"]
    
    H -->|Sufficient| I["Deduct Stock<br/>current_stock -= required_qty"]
    H -->|Insufficient| J["❌ Alert Manager<br/>Low Stock"]
    
    I --> K["Record Transaction<br/>type=usage, ref=ORDER_ID"]
    K --> L["Check Reorder Level"]
    
    L -->|Below Reorder| M["🔔 Trigger Alert<br/>Low Stock Notification"]
    L -->|Above Reorder| N["✓ Continue"]
    
    M --> O["Notify Manager via<br/>WebSocket + Email"]
    J --> O
    N --> O
    
    O --> P["Inventory Update Complete"]
```

---

## 7. Authentication & Authorization Flow

```mermaid
sequenceDiagram
    actor User
    participant Client as React<br/>Frontend
    participant API as FastAPI<br/>API
    participant AuthSvc as Auth<br/>Service
    participant Redis as Redis<br/>Cache
    
    User->>Client: Enter Username & Password
    Client->>API: POST /api/v1/auth/login
    API->>AuthSvc: authenticate_user(username, password)
    AuthSvc->>AuthSvc: Hash & Verify Password
    
    alt Authentication Success
        AuthSvc->>AuthSvc: Create JWT Token<br/>(includes user_id, role, outlet_id)
        AuthSvc->>Redis: Store Session<br/>(user_id → token, exp_time)
        API-->>Client: Return {token, user_data}
        Client->>Client: Save Token (localStorage)
        User-->>User: ✓ Logged In
    else Authentication Failure
        API-->>Client: 401 Unauthorized
        User-->>User: ❌ Invalid Credentials
    end
    
    Note over Client,API: Subsequent Requests
    
    User->>Client: Navigate to POS
    Client->>API: GET /api/v1/orders<br/>Header: Authorization: Bearer {token}
    API->>AuthSvc: verify_token(token)
    AuthSvc->>Redis: Validate Token in Cache
    
    alt Token Valid
        AuthSvc->>API: Return {user_id, role, outlet_id}
        API->>API: Check RBAC:<br/>role=cashier → can access POS
        API-->>Client: Return Orders Data
    else Token Expired/Invalid
        API-->>Client: 401 Unauthorized
        Client->>Client: Redirect to Login
    end
```

---

## 8. Table Management & Dine-in Flow

```mermaid
graph TB
    subgraph "Table States"
        Free["🟩 FREE<br/>No Order"]
        Running["🟦 RUNNING<br/>Order in Progress"]
        Billed["🟨 BILLED<br/>Awaiting Payment"]
    end
    
    subgraph "Transitions"
        T1["User Clicks Table"]
        T2["Create Order<br/>for Table"]
        T3["Kitchen Prepares<br/>Items"]
        T4["Items Ready"]
        T5["Generate Bill"]
        T6["Payment Processed"]
        T7["Table Freed"]
    end
    
    Free --> T1
    T1 --> T2
    T2 --> Running
    Running --> T3
    T3 --> T4
    T4 --> T5
    T5 --> Billed
    Billed --> T6
    T6 --> T7
    T7 --> Free
    
    Running -->|Can Merge| Running
    Running -->|Can Split| Billed
    
    style Free fill:#90EE90
    style Running fill:#87CEEB
    style Billed fill:#FFFF99
```

---

## 9. Report Generation Pipeline

```mermaid
graph LR
    subgraph "Data Collection"
        A["Sales Report<br/>Query Orders & Bills"]
        B["Item-wise Sales<br/>Sum by menu_item"]
        C["Category-wise Sales<br/>Sum by category"]
        D["Hourly Performance<br/>Group by hour"]
        E["Payment Summary<br/>Sum by mode"]
        F["GST Report<br/>CGST + SGST"]
    end
    
    subgraph "Processing"
        G["Aggregate Data"]
        H["Calculate Metrics<br/>avg, total, count"]
        I["Format for Display"]
    end
    
    subgraph "Export"
        J["Generate CSV"]
        K["Generate Excel<br/>XLSX"]
        L["Generate PDF<br/>ReportLab"]
    end
    
    A --> G
    B --> G
    C --> G
    D --> G
    E --> G
    F --> G
    
    G --> H
    H --> I
    I --> J
    I --> K
    I --> L
    
    J --> M["📊 Download"]
    K --> M
    L --> M
```

---

## 10. Payment Processing State Machine

```mermaid
stateDiagram-v2
    [*] --> PendingPayment
    
    PendingPayment --> CashSelected: User selects Cash
    PendingPayment --> UPISelected: User selects UPI
    PendingPayment --> CardSelected: User selects Card
    PendingPayment --> MixedSelected: User selects Mixed
    
    CashSelected --> CashEntered: Enter Amount
    CashEntered --> ValidateAmount: Validate >= Total
    
    UPISelected --> UPIInitiated: Initiate UPI
    UPIInitiated --> UPIWaiting: Waiting for Response
    UPIWaiting --> UPISuccess: Payment Confirmed
    UPIWaiting --> UPIFailed: Payment Failed
    
    CardSelected --> CardDetails: Enter Card Details
    CardDetails --> CardProcessing: Process Payment
    CardProcessing --> CardSuccess: Payment Success
    CardProcessing --> CardFailed: Payment Failed
    
    MixedSelected --> MultipleMode: Select Payment Modes
    MultipleMode --> ProcessMultiple: Process Each Mode
    ProcessMultiple --> MultiSuccess: All Modes Done
    
    ValidateAmount --> PaymentSuccess
    UPISuccess --> PaymentSuccess
    CardSuccess --> PaymentSuccess
    MultiSuccess --> PaymentSuccess
    
    PaymentSuccess --> InvoiceGen: Generate Invoice
    PaymentSuccess --> [*]
    
    UPIFailed --> PendingPayment
    CardFailed --> PendingPayment
```

---

## 11. Inventory Movement Flow (Stock Lifecycle)

```mermaid
graph TD
    A["Inventory Item<br/>Created"]
    
    A --> B["Opening Stock<br/>Transaction"]
    B --> C["Current Stock<br/>= opening_qty"]
    
    C --> D["Purchase Entry<br/>from Vendor"]
    D --> E["Current Stock<br/>+= purchase_qty"]
    
    E --> F["Order Processing"]
    F --> G["Recipe Lookup<br/>Item → Ingredients"]
    G --> H["Deduct Stock<br/>-= recipe_qty × order_qty"]
    H --> I["Usage Transaction<br/>Recorded"]
    
    E --> J["Wastage Entry<br/>Manual Recording"]
    J --> K["Current Stock<br/>-= wastage_qty"]
    K --> L["Wastage Transaction<br/>Recorded"]
    
    I --> M["Check Reorder Level"]
    L --> M
    
    M -->|Below Level| N["🔔 Low Stock Alert"]
    M -->|Above Level| O["Continue"]
    
    N --> P["Alert Manager"]
    O --> P
    
    P --> Q["Decision Point"]
    Q -->|Purchase| R["Back to Purchase Entry"]
    Q -->|Ignore| S["No Action"]
    
    style A fill:#FFF8DC
    style B fill:#FFE4B5
    style I fill:#FFB6C1
    style L fill:#FFB6C1
    style N fill:#FF6347
```

---

## 12. Multi-User Concurrent Operations

```mermaid
graph TB
    subgraph "Concurrent Scenarios"
        A["Cashier 1<br/>Processing Order"]
        B["Cashier 2<br/>Creating Bill"]
        C["Manager<br/>Checking Reports"]
        D["Kitchen Staff<br/>Updating KOT"]
    end
    
    subgraph "Data Layer"
        E["PostgreSQL<br/>Transactions"]
        F["Redis Cache<br/>Real-time Data"]
    end
    
    subgraph "Conflicts Handling"
        G["Order Lock"]
        H["Bill Isolation"]
        I["Report Snapshot"]
        J["KOT Timestamp"]
    end
    
    A --> G
    B --> H
    C --> I
    D --> J
    
    G --> E
    H --> E
    I --> E
    J --> E
    
    E --> F
    F --> K["Synchronized<br/>State"]
    
    A -.->|Real-time Update| D
    B -.->|Event Notification| C
```

---

## 13. Component Interaction - POS Terminal

```mermaid
graph TB
    subgraph "POS Terminal Components"
        Header["Header<br/>User Info, Outlet"]
        MenuPanel["Menu Panel<br/>Categories & Items"]
        CartPanel["Cart Panel<br/>Selected Items"]
        Total["Total Display<br/>Price, Tax"]
        Actions["Action Buttons<br/>Checkout, Hold, Discount"]
    end
    
    subgraph "State Management (OrderContext)"
        State["Order State<br/>items[], discounts[], total"]
    end
    
    subgraph "Services"
        OrderSvc["Order Service<br/>API Calls"]
        BillSvc["Bill Service<br/>Calculate Tax"]
        PrintSvc["Print Service<br/>ESC/POS"]
    end
    
    MenuPanel --> State
    CartPanel --> State
    State --> Total
    Actions --> State
    
    Actions -->|Checkout| BillSvc
    BillSvc --> OrderSvc
    OrderSvc --> PrintSvc
    
    PrintSvc -->|Send to Printer| Printer["🖨️ Thermal<br/>Printer"]
```

---

## 14. Error Handling & Logging Pipeline

```mermaid
graph TD
    A["API Request"] --> B["Middleware"}]
    B --> C{Error<br/>Occurs?}
    
    C -->|No| D["Process Request"]
    D --> E["Success Response"]
    
    C -->|Yes| F["Catch Exception"]
    F --> G{Exception<br/>Type}
    
    G -->|Validation| H["400 Bad Request"]
    G -->|Authentication| I["401 Unauthorized"]
    G -->|Authorization| J["403 Forbidden"]
    G -->|Not Found| K["404 Not Found"]
    G -->|Business Logic| L["422 Unprocessable"]
    G -->|Server Error| M["500 Internal Error"]
    
    H --> N["Log Error<br/>Request + Stack Trace"]
    I --> N
    J --> N
    K --> N
    L --> N
    M --> N
    
    N --> O["Send to Logger"]
    O --> P["File System<br/>logs/"]
    O --> Q["Sentry<br/>Error Tracking"]
    
    E --> R["Log Success<br/>Response Time"]
    H --> S["Return Error<br/>Response"]
    I --> S
    J --> S
    K --> S
    L --> S
    M --> S
```

---

## 15. Deployment Pipeline

```mermaid
graph LR
    A["Developer<br/>Commits Code"] -->|Push| B["GitHub<br/>Repository"]
    B -->|Trigger| C["CI/CD Pipeline<br/>GitHub Actions"]
    C --> D["Run Tests<br/>pytest"]
    D -->|Pass| E["Build Docker<br/>Image"]
    D -->|Fail| F["❌ Notify Developer"]
    E --> G["Push to Registry<br/>Docker Hub"]
    G --> H["Deploy to VPS<br/>docker-compose up"]
    H --> I["Run Migrations<br/>Alembic"]
    I --> J["Health Check<br/>API /health"]
    J -->|Healthy| K["✓ Production<br/>Active"]
    J -->|Unhealthy| L["❌ Rollback"]
    
    style A fill:#E8F5E9
    style K fill:#C8E6C9
    style F fill:#FFCDD2
    style L fill:#FFCDD2
```

---

**End of System Architecture Diagrams**