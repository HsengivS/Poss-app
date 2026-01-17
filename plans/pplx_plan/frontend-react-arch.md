# React Frontend Architecture - MG Restaurant POS

**Framework:** React 18+  
**State Management:** Context API + useReducer  
**Styling:** CSS Modules / Tailwind CSS  
**HTTP Client:** Axios  
**Form Handling:** React Hook Form  
**Date Handling:** date-fns  
**Printing:** ESC/POS lib (browser-based thermal printer)

---

## 1. Project Structure

```
frontend/
├── public/
│   ├── index.html
│   └── assets/
│       ├── logo.png
│       └── icons/
├── src/
│   ├── components/
│   │   ├── POS/
│   │   │   ├── BillingCounter.jsx         # Main billing interface
│   │   │   ├── MenuPanel.jsx              # Menu categories & items
│   │   │   ├── CartPanel.jsx              # Current order items
│   │   │   ├── PaymentModal.jsx           # Payment processing
│   │   │   ├── BillSplitModal.jsx         # Split bill logic
│   │   │   ├── DiscountModal.jsx          # Discount application
│   │   │   └── BillingCounter.module.css
│   │   ├── Kitchen/
│   │   │   ├── KitchenDisplay.jsx         # Main KDS screen
│   │   │   ├── KOTCard.jsx                # Individual KOT display
│   │   │   ├── ItemStatusTracker.jsx      # Item cooking status
│   │   │   ├── KOTModifyModal.jsx         # KOT modification
│   │   │   └── KitchenDisplay.module.css
│   │   ├── Tables/
│   │   │   ├── TableGrid.jsx              # Visual table layout
│   │   │   ├── TableCard.jsx              # Individual table
│   │   │   ├── TableContextMenu.jsx       # Right-click options
│   │   │   └── TableGrid.module.css
│   │   ├── Inventory/
│   │   │   ├── InventoryList.jsx          # Item list with levels
│   │   │   ├── StockForm.jsx              # Add/edit stock
│   │   │   ├── LowStockAlerts.jsx         # Alert system
│   │   │   ├── RecipeMapping.jsx          # Item-ingredient mapping
│   │   │   └── Inventory.module.css
│   │   ├── Reports/
│   │   │   ├── SalesReport.jsx            # Sales analytics
│   │   │   ├── InventoryReport.jsx        # Stock usage
│   │   │   ├── PaymentReport.jsx          # Payment summary
│   │   │   ├── GSTReport.jsx              # Tax report
│   │   │   ├── StaffReport.jsx            # Performance metrics
│   │   │   ├── ReportFilters.jsx          # Date range, filters
│   │   │   ├── ReportExport.jsx           # CSV/Excel download
│   │   │   └── Reports.module.css
│   │   ├── Settings/
│   │   │   ├── RestaurantSettings.jsx     # Business details
│   │   │   ├── TaxSettings.jsx            # Tax configuration
│   │   │   ├── UserManagement.jsx         # User CRUD
│   │   │   ├── RolePermissions.jsx        # Role-based access
│   │   │   ├── PrinterSettings.jsx        # Printer config
│   │   │   └── Settings.module.css
│   │   ├── Common/
│   │   │   ├── Header.jsx                 # Top navigation
│   │   │   ├── Sidebar.jsx                # Left navigation
│   │   │   ├── Modal.jsx                  # Reusable modal
│   │   │   ├── Loading.jsx                # Loading spinner
│   │   │   ├── ErrorBoundary.jsx          # Error handling
│   │   │   ├── Toast.jsx                  # Notifications
│   │   │   ├── Button.jsx                 # Reusable button
│   │   │   ├── Input.jsx                  # Reusable input
│   │   │   ├── Select.jsx                 # Reusable select
│   │   │   └── Common.module.css
│   │   └── Modals/
│   │       ├── VariantSelector.jsx        # Size/variant selection
│   │       ├── AddonSelector.jsx          # Addon selection
│   │       └── OrderTypeSelector.jsx      # Order type selection
│   │
│   ├── pages/
│   │   ├── Login.jsx                      # Authentication
│   │   ├── POSPage.jsx                    # Billing terminal
│   │   ├── KitchenPage.jsx                # Kitchen display
│   │   ├── TablesPage.jsx                 # Table management
│   │   ├── InventoryPage.jsx              # Inventory management
│   │   ├── ReportsPage.jsx                # Reports dashboard
│   │   ├── SettingsPage.jsx               # Configuration
│   │   └── DashboardPage.jsx              # Home/overview
│   │
│   ├── context/
│   │   ├── AuthContext.js                 # User & auth state
│   │   ├── OrderContext.js                # Order & cart state
│   │   ├── NotificationContext.js         # Toast/alerts
│   │   ├── WebSocketContext.js            # Real-time updates
│   │   ├── SettingsContext.js             # App settings
│   │   └── reducers/
│   │       ├── authReducer.js
│   │       ├── orderReducer.js
│   │       └── notificationReducer.js
│   │
│   ├── hooks/
│   │   ├── useAuth.js                     # Auth logic
│   │   ├── useFetch.js                    # Data fetching
│   │   ├── useWebSocket.js                # WebSocket management
│   │   ├── useLocalStorage.js             # Local storage
│   │   ├── useNotification.js             # Toast notification
│   │   ├── useDebounce.js                 # Debouncing
│   │   └── usePrint.js                    # Printer integration
│   │
│   ├── services/
│   │   ├── api/
│   │   │   ├── apiClient.js               # Axios configuration
│   │   │   ├── authService.js             # Auth API calls
│   │   │   ├── orderService.js            # Order API calls
│   │   │   ├── billService.js             # Billing API calls
│   │   │   ├── kitchenService.js          # Kitchen API calls
│   │   │   ├── tableService.js            # Table API calls
│   │   │   ├── inventoryService.js        # Inventory API calls
│   │   │   ├── reportService.js           # Reports API calls
│   │   │   ├── settingsService.js         # Settings API calls
│   │   │   └── mediaService.js            # File upload/download
│   │   ├── webSocketService.js            # WebSocket handler
│   │   ├── printService.js                # Thermal printer service
│   │   ├── invoiceService.js              # PDF generation
│   │   ├── notificationService.js         # Notification service
│   │   └── storageService.js              # Local/session storage
│   │
│   ├── utils/
│   │   ├── formatters.js                  # Date, currency formatting
│   │   ├── validators.js                  # Input validation
│   │   ├── calculators.js                 # Tax, discount calculations
│   │   ├── constants.js                   # Global constants
│   │   ├── helpers.js                     # Utility functions
│   │   └── escPos.js                      # ESC/POS printer commands
│   │
│   ├── styles/
│   │   ├── index.css                      # Global styles
│   │   ├── variables.css                  # CSS variables (colors, spacing)
│   │   ├── responsive.css                 # Media queries
│   │   ├── animations.css                 # Animations
│   │   └── theme.css                      # Light/dark theme
│   │
│   ├── App.jsx                            # Main app component
│   ├── App.module.css
│   └── index.js                           # React entry point
│
├── package.json
├── .env.example
├── .gitignore
└── vite.config.js / webpack.config.js     # Build config
```

---

## 2. Core Components

### 2.1 BillingCounter Component

**Purpose:** Main POS terminal interface

```jsx
// components/POS/BillingCounter.jsx
import React, { useContext, useReducer, useEffect } from 'react';
import { OrderContext } from '../../context/OrderContext';
import { AuthContext } from '../../context/AuthContext';
import MenuPanel from './MenuPanel';
import CartPanel from './CartPanel';
import PaymentModal from './PaymentModal';
import styles from './BillingCounter.module.css';

export default function BillingCounter() {
  const { user } = useContext(AuthContext);
  const { orders, currentOrder, addItem, applyDiscount, finalizeOrder } = useContext(OrderContext);
  
  const [showPaymentModal, setShowPaymentModal] = React.useState(false);
  const [selectedOrderType, setSelectedOrderType] = React.useState('dine-in');
  const [selectedTable, setSelectedTable] = React.useState(null);

  const handleCheckout = () => {
    if (currentOrder.items.length === 0) {
      alert('Add items to order');
      return;
    }
    setShowPaymentModal(true);
  };

  return (
    <div className={styles.billingCounter}>
      <div className={styles.header}>
        <h1>POS Terminal - {user.outlet_name}</h1>
        <span className={styles.user}>{user.username}</span>
      </div>

      <div className={styles.container}>
        <MenuPanel onItemSelect={addItem} />
        <CartPanel 
          order={currentOrder}
          onCheckout={handleCheckout}
          onApplyDiscount={applyDiscount}
        />
      </div>

      {showPaymentModal && (
        <PaymentModal
          order={currentOrder}
          orderType={selectedOrderType}
          table={selectedTable}
          onClose={() => setShowPaymentModal(false)}
          onSuccess={() => {
            finalizeOrder();
            setShowPaymentModal(false);
          }}
        />
      )}
    </div>
  );
}
```

### 2.2 KitchenDisplay Component

**Purpose:** Real-time kitchen order display system

```jsx
// components/Kitchen/KitchenDisplay.jsx
import React, { useContext, useEffect, useState } from 'react';
import { WebSocketContext } from '../../context/WebSocketContext';
import { NotificationContext } from '../../context/NotificationContext';
import KOTCard from './KOTCard';
import styles from './KitchenDisplay.module.css';

export default function KitchenDisplay() {
  const { subscribe, unsubscribe } = useContext(WebSocketContext);
  const { notify } = useContext(NotificationContext);
  const [kots, setKots] = useState([]);
  const [filter, setFilter] = useState('pending'); // pending, in_progress, completed

  useEffect(() => {
    // Subscribe to kitchen events
    const unsubscribeKots = subscribe('new_kot', (data) => {
      setKots(prev => [...prev, data]);
      notify(`New Order: #${data.order_number}`, 'info', 'audio');
    });

    const unsubscribeUpdate = subscribe('kot_item_update', (data) => {
      setKots(prev => prev.map(kot => 
        kot.id === data.kot_id 
          ? { ...kot, items: kot.items.map(item => 
              item.id === data.item_id 
                ? { ...item, status: data.status } 
                : item
            )}
          : kot
      ));
    });

    return () => {
      unsubscribeKots();
      unsubscribeUpdate();
    };
  }, [subscribe, unsubscribe, notify]);

  const filteredKots = kots.filter(kot => {
    if (filter === 'pending') return kot.items.some(i => i.status === 'pending');
    if (filter === 'in_progress') return kot.items.some(i => i.status === 'in_progress');
    return kot.items.every(i => i.status === 'ready');
  });

  return (
    <div className={styles.kitchenDisplay}>
      <div className={styles.header}>
        <h1>Kitchen Display System</h1>
        <div className={styles.filters}>
          <button 
            className={filter === 'pending' ? styles.active : ''}
            onClick={() => setFilter('pending')}
          >
            Pending ({kots.filter(k => k.items.some(i => i.status === 'pending')).length})
          </button>
          <button 
            className={filter === 'in_progress' ? styles.active : ''}
            onClick={() => setFilter('in_progress')}
          >
            In Progress
          </button>
          <button 
            className={filter === 'completed' ? styles.active : ''}
            onClick={() => setFilter('completed')}
          >
            Ready
          </button>
        </div>
      </div>

      <div className={styles.kotsContainer}>
        {filteredKots.length === 0 ? (
          <p className={styles.empty}>No orders to display</p>
        ) : (
          filteredKots.map(kot => (
            <KOTCard key={kot.id} kot={kot} onUpdate={(updatedKot) => {
              setKots(prev => prev.map(k => k.id === updatedKot.id ? updatedKot : k));
            }} />
          ))
        )}
      </div>
    </div>
  );
}
```

### 2.3 TableGrid Component

**Purpose:** Visual table management for dine-in orders

```jsx
// components/Tables/TableGrid.jsx
import React, { useContext, useEffect, useState } from 'react';
import { AuthContext } from '../../context/AuthContext';
import TableCard from './TableCard';
import tableService from '../../services/api/tableService';
import styles from './TableGrid.module.css';

export default function TableGrid() {
  const { user } = useContext(AuthContext);
  const [tables, setTables] = useState([]);
  const [floors, setFloors] = useState([]);
  const [selectedFloor, setSelectedFloor] = useState(null);

  useEffect(() => {
    loadTables();
  }, []);

  const loadTables = async () => {
    try {
      const response = await tableService.getTables(user.outlet_id);
      setTables(response.data);
      const uniqueFloors = [...new Set(response.data.map(t => t.floor_name))];
      setFloors(uniqueFloors);
      if (uniqueFloors.length > 0) setSelectedFloor(uniqueFloors[0]);
    } catch (error) {
      console.error('Error loading tables:', error);
    }
  };

  const filteredTables = selectedFloor 
    ? tables.filter(t => t.floor_name === selectedFloor)
    : tables;

  return (
    <div className={styles.tableGrid}>
      <div className={styles.header}>
        <h1>Table Management</h1>
        <div className={styles.floorFilter}>
          {floors.map(floor => (
            <button
              key={floor}
              className={selectedFloor === floor ? styles.active : ''}
              onClick={() => setSelectedFloor(floor)}
            >
              {floor}
            </button>
          ))}
        </div>
      </div>

      <div className={styles.tablesLayout}>
        {filteredTables.map(table => (
          <TableCard
            key={table.id}
            table={table}
            onStatusChange={(newStatus) => {
              setTables(prev => prev.map(t => 
                t.id === table.id ? { ...t, status: newStatus } : t
              ));
            }}
          />
        ))}
      </div>

      <div className={styles.legend}>
        <span className={styles.free}>Free</span>
        <span className={styles.running}>Running</span>
        <span className={styles.billed}>Billed</span>
      </div>
    </div>
  );
}
```

---

## 3. Context & State Management

### 3.1 OrderContext

```jsx
// context/OrderContext.js
import React, { createContext, useReducer } from 'react';
import orderReducer from './reducers/orderReducer';

export const OrderContext = createContext();

const initialState = {
  currentOrder: {
    id: null,
    items: [],
    orderType: 'dine-in',
    table_id: null,
    discounts: [],
    subtotal: 0,
    tax: 0,
    total: 0,
  },
  orders: [],
  heldOrders: [],
};

export function OrderProvider({ children }) {
  const [state, dispatch] = useReducer(orderReducer, initialState);

  const addItem = (item, variant, addons, quantity) => {
    dispatch({
      type: 'ADD_ITEM',
      payload: { item, variant, addons, quantity },
    });
  };

  const removeItem = (itemId) => {
    dispatch({ type: 'REMOVE_ITEM', payload: { itemId } });
  };

  const applyDiscount = (discountData) => {
    dispatch({ type: 'APPLY_DISCOUNT', payload: discountData });
  };

  const holdOrder = () => {
    dispatch({ type: 'HOLD_ORDER' });
  };

  const resumeOrder = (orderId) => {
    dispatch({ type: 'RESUME_ORDER', payload: { orderId } });
  };

  const finalizeOrder = () => {
    dispatch({ type: 'FINALIZE_ORDER' });
  };

  const value = {
    ...state,
    addItem,
    removeItem,
    applyDiscount,
    holdOrder,
    resumeOrder,
    finalizeOrder,
  };

  return (
    <OrderContext.Provider value={value}>{children}</OrderContext.Provider>
  );
}
```

### 3.2 WebSocketContext

```jsx
// context/WebSocketContext.js
import React, { createContext, useCallback, useEffect, useRef } from 'react';

export const WebSocketContext = createContext();

export function WebSocketProvider({ children, url, outletId }) {
  const wsRef = useRef(null);
  const subscribersRef = useRef({});

  useEffect(() => {
    const ws = new WebSocket(`${url}/ws/kitchen/${outletId}`);
    
    ws.onopen = () => console.log('WebSocket connected');
    
    ws.onmessage = (event) => {
      const data = JSON.parse(event.data);
      const { event: eventName, payload } = data;
      
      if (subscribersRef.current[eventName]) {
        subscribersRef.current[eventName].forEach(callback => callback(payload));
      }
    };
    
    ws.onerror = (error) => console.error('WebSocket error:', error);
    ws.onclose = () => console.log('WebSocket disconnected');

    wsRef.current = ws;

    return () => {
      if (wsRef.current) wsRef.current.close();
    };
  }, [url, outletId]);

  const subscribe = useCallback((eventName, callback) => {
    if (!subscribersRef.current[eventName]) {
      subscribersRef.current[eventName] = [];
    }
    subscribersRef.current[eventName].push(callback);

    // Return unsubscribe function
    return () => {
      subscribersRef.current[eventName] = subscribersRef.current[eventName].filter(
        cb => cb !== callback
      );
    };
  }, []);

  const publish = useCallback((eventName, payload) => {
    if (wsRef.current && wsRef.current.readyState === WebSocket.OPEN) {
      wsRef.current.send(JSON.stringify({ event: eventName, payload }));
    }
  }, []);

  return (
    <WebSocketContext.Provider value={{ subscribe, publish }}>
      {children}
    </WebSocketContext.Provider>
  );
}
```

---

## 4. Services

### 4.1 API Client Setup

```js
// services/api/apiClient.js
import axios from 'axios';

const apiClient = axios.create({
  baseURL: process.env.REACT_APP_API_URL || 'http://localhost:8000/api/v1',
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor - add auth token
apiClient.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Response interceptor - handle errors
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default apiClient;
```

### 4.2 Order Service

```js
// services/api/orderService.js
import apiClient from './apiClient';

const orderService = {
  createOrder: (outletId, orderData) =>
    apiClient.post('/orders', { outlet_id: outletId, ...orderData }),

  addItemToOrder: (orderId, itemData) =>
    apiClient.post(`/orders/${orderId}/items`, itemData),

  removeItemFromOrder: (orderId, itemId) =>
    apiClient.delete(`/orders/${orderId}/items/${itemId}`),

  getActiveOrders: (outletId, orderType = null) =>
    apiClient.get('/orders/active', {
      params: { outlet_id: outletId, order_type: orderType },
    }),

  splitBill: (orderId, itemDistribution) =>
    apiClient.post(`/orders/${orderId}/split`, { items: itemDistribution }),

  mergeBills: (billIds) =>
    apiClient.post('/orders/merge', { bill_ids: billIds }),

  holdOrder: (orderId) =>
    apiClient.post(`/orders/${orderId}/hold`),

  resumeOrder: (orderId) =>
    apiClient.post(`/orders/${orderId}/resume`),

  cancelOrder: (orderId, reason) =>
    apiClient.post(`/orders/${orderId}/cancel`, { reason }),
};

export default orderService;
```

---

## 5. Key Hooks

### 5.1 useAuth Hook

```js
// hooks/useAuth.js
import { useContext, useCallback } from 'react';
import { AuthContext } from '../context/AuthContext';
import authService from '../services/api/authService';

export function useAuth() {
  const { user, token, login, logout } = useContext(AuthContext);

  const loginUser = useCallback(async (username, password) => {
    try {
      const response = await authService.login(username, password);
      login(response.data.user, response.data.token);
      return { success: true };
    } catch (error) {
      return { success: false, error: error.response?.data?.detail };
    }
  }, [login]);

  const logoutUser = useCallback(() => {
    logout();
  }, [logout]);

  return { user, token, loginUser, logoutUser };
}
```

### 5.2 useWebSocket Hook

```js
// hooks/useWebSocket.js
import { useContext, useEffect, useCallback } from 'react';
import { WebSocketContext } from '../context/WebSocketContext';

export function useWebSocket(events = []) {
  const { subscribe, publish } = useContext(WebSocketContext);
  const unsubscribersRef = [];

  useEffect(() => {
    events.forEach(({ name, handler }) => {
      const unsubscribe = subscribe(name, handler);
      unsubscribersRef.push(unsubscribe);
    });

    return () => {
      unsubscribersRef.forEach(unsub => unsub());
    };
  }, [events, subscribe]);

  return { publish };
}
```

---

## 6. Styling Strategy

### 6.1 CSS Variables (theme.css)

```css
:root {
  /* Colors */
  --color-primary: #2563eb;
  --color-success: #10b981;
  --color-danger: #ef4444;
  --color-warning: #f59e0b;
  --color-bg: #ffffff;
  --color-text: #1f2937;
  --color-border: #e5e7eb;

  /* Spacing */
  --spacing-xs: 4px;
  --spacing-sm: 8px;
  --spacing-md: 16px;
  --spacing-lg: 24px;
  --spacing-xl: 32px;

  /* Font sizes */
  --font-size-sm: 12px;
  --font-size-md: 14px;
  --font-size-lg: 16px;
  --font-size-xl: 20px;
  --font-size-2xl: 24px;

  /* Transitions */
  --transition-fast: 150ms ease-in-out;
  --transition-normal: 300ms ease-in-out;
}
```

---

## 7. Key Features Implementation

### 7.1 Real-time Bill Calculation

```jsx
// Automatically calculate bill totals
const calculateBill = (items, taxRate = 0.18, serviceCharge = 0) => {
  const subtotal = items.reduce((sum, item) => sum + item.total, 0);
  const tax = subtotal * taxRate;
  const total = subtotal + tax + serviceCharge;
  
  return { subtotal, tax, total };
};
```

### 7.2 Thermal Printer Integration

```js
// utils/escPos.js - ESC/POS commands
export const generateEscPosCommands = (billData) => {
  let commands = [];
  
  // Initialize printer
  commands.push('\x1B\x40'); // RESET
  
  // Set font size
  commands.push('\x1B\x21\x00'); // Normal
  
  // Print header
  commands.push('\x1B\x45\x01'); // Bold ON
  commands.push('INVOICE\n');
  commands.push('\x1B\x45\x00'); // Bold OFF
  
  // Print details
  commands.push(`Bill #: ${billData.bill_number}\n`);
  commands.push(`Date: ${billData.date}\n\n`);
  
  // Items
  billData.items.forEach(item => {
    commands.push(`${item.name} x${item.qty} = Rs.${item.total}\n`);
  });
  
  commands.push('\x1B\x2D\x01'); // Underline ON
  commands.push(`Total: Rs.${billData.total}\n`);
  commands.push('\x1B\x2D\x00'); // Underline OFF
  
  // Cut paper
  commands.push('\x1D\x56\x41\x00');
  
  return commands.join('');
};
```

---

## 8. Build & Deployment

### 8.1 Environment Variables (.env)

```
REACT_APP_API_URL=http://localhost:8000/api/v1
REACT_APP_WS_URL=ws://localhost:8000
REACT_APP_OUTLET_ID=1
REACT_APP_ENVIRONMENT=development
```

### 8.2 Package.json Scripts

```json
{
  "scripts": {
    "dev": "vite",
    "build": "vite build",
    "preview": "vite preview",
    "lint": "eslint src",
    "format": "prettier --write src"
  }
}
```

---

## 9. Performance Optimizations

- **Code Splitting:** Lazy load pages using React.lazy()
- **Memoization:** Use React.memo() for expensive components
- **Context Splitting:** Separate contexts for different concerns
- **Debouncing:** Debounce search, filter inputs
- **Virtual Scrolling:** For large lists (orders, inventory)
- **Caching:** Cache API responses in context/reducer

---

**End of React Frontend Architecture**