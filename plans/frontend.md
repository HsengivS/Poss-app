# Vue 3 + Vite Low-Level Design Architecture
## MG Restaurant POS Frontend

---

## 1. Project Initialization & Build Configuration

### 1.1 Project Structure Overview
```
mg-pos-frontend/
├── src/
│   ├── components/          # Reusable UI components (atomic design)
│   ├── views/               # Page-level containers (router components)
│   ├── stores/              # Pinia state management (domain slices)
│   ├── services/            # API clients & business logic layer
│   ├── composables/         # Vue 3 Composition API reusable logic
│   ├── router/              # Vue Router configuration & guards
│   ├── assets/              # Images, icons, fonts, global styles
│   ├── utils/               # Helpers, validators, constants, formatters
│   ├── types/               # TypeScript interfaces (if using TS)
│   ├── App.vue              # Root component
│   └── main.js              # Entry point
├── public/                  # Static assets (favicon, manifest)
├── index.html               # HTML template
├── vite.config.js           # Vite configuration
├── package.json             # Dependencies & scripts
├── .env.example             # Environment variables template
├── .gitignore
└── README.md
```

### 1.2 Vite Configuration
```javascript
// vite.config.js
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src'),
    },
  },
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8000', // FastAPI backend
    },
  },
  build: {
    rollupOptions: {
      output: {
        manualChunks: {
          'vendor': ['vue', 'pinia', 'socket.io-client'],
          'ui': ['primevue'],
        },
      },
    },
  },
})
```

### 1.3 Dependencies (package.json)
```json
{
  "name": "mg-pos-frontend",
  "version": "1.0.0",
  "type": "module",
  "scripts": {
    "dev": "vite",
    "build": "vite build",
    "preview": "vite preview",
    "lint": "eslint src"
  },
  "dependencies": {
    "vue": "^3.4.0",
    "vue-router": "^4.2.0",
    "pinia": "^2.1.0",
    "axios": "^1.6.0",
    "socket.io-client": "^4.7.0",
    "tailwindcss": "^3.4.0",
    "chart.js": "^4.4.0",
    "primevue": "^10.0.0",
    "zod": "^3.22.0"
  },
  "devDependencies": {
    "@vitejs/plugin-vue": "^5.0.0",
    "vite": "^5.0.0"
  }
}
```

---

## 2. Component Architecture & Hierarchy

### 2.1 Component Organization (Atomic Design)

```
components/
├── atoms/                   # Smallest building blocks
│   ├── Button.vue
│   ├── Input.vue
│   ├── Badge.vue
│   ├── Spinner.vue
│   └── Modal.vue
├── molecules/               # Simple component combinations
│   ├── FormField.vue
│   ├── SearchBar.vue
│   ├── DropdownMenu.vue
│   └── Card.vue
├── organisms/               # Complex combinations
│   ├── Navbar.vue
│   ├── Sidebar.vue
│   └── Header.vue
├── billing/                 # Feature-specific domain components
│   ├── BillingCart.vue
│   ├── ItemCard.vue
│   ├── DiscountForm.vue
│   ├── PaymentModal.vue
│   └── InvoicePreview.vue
├── kitchen/
│   ├── KOTCard.vue
│   ├── KOTList.vue
│   ├── OrderStatus.vue
│   └── KOTModifyForm.vue
├── tables/
│   ├── TableFloorplan.vue
│   ├── TableGrid.vue
│   ├── TableStatusBadge.vue
│   └── TableAssignModal.vue
├── inventory/
│   ├── InventoryDashboard.vue
│   ├── StockCard.vue
│   ├── LowStockAlert.vue
│   └── PurchaseForm.vue
└── reports/
    ├── SalesReport.vue
    ├── ChartContainer.vue
    ├── FilterPanel.vue
    └── ExportButton.vue
```

### 2.2 Component Hierarchy Diagram

```mermaid
graph TD
    App["App.vue<br/>(Root)"]
    
    App --> Layout["Layout.vue<br/>(Smart Container)"]
    
    Layout --> Navbar["Navbar.vue<br/>(Organisms)"]
    Layout --> Sidebar["Sidebar.vue<br/>(Organisms)"]
    Layout --> MainContent["MainContent<br/>(Router View)"]
    
    MainContent --> BillingView["BillingView<br/>(Page)"]
    MainContent --> KitchenView["KitchenView<br/>(Page)"]
    MainContent --> TableView["TableView<br/>(Page)"]
    MainContent --> InventoryView["InventoryView<br/>(Page)"]
    
    BillingView --> Cart["BillingCart<br/>(Organism)"]
    BillingView --> Menu["MenuGrid<br/>(Organism)"]
    
    Cart --> CartItem["CartItem<br/>(Molecule)"]
    CartItem --> Button["Button<br/>(Atom)"]
    CartItem --> Badge["Badge<br/>(Atom)"]
    
    Menu --> ItemCard["ItemCard<br/>(Molecule)"]
    ItemCard --> Image["Image<br/>(Atom)"]
    ItemCard --> Text["Text<br/>(Atom)"]
    
    KitchenView --> KOTList["KOTList<br/>(Organism)"]
    KOTList --> KOTCard["KOTCard<br/>(Molecule)"]
    KOTCard --> Status["Badge<br/>(Atom)"]
    
    style App fill:#ff6b6b
    style Layout fill:#ee5a6f
    style BillingView fill:#4ecdc4
    style KitchenView fill:#45b7d1
    style Cart fill:#96ceb4
    style Button fill:#ffeaa7
```

### 2.3 Smart vs Dumb Components

**Smart Components (Containers):**
- Connected to Pinia stores
- Handle business logic
- Fetch data via services
- Example: `BillingView.vue`, `KitchenView.vue`

**Dumb Components (Presentational):**
- Receive data via props
- Emit events up
- Pure UI rendering
- Example: `Button.vue`, `Badge.vue`, `CartItem.vue`

---

## 3. State Management (Pinia)

### 3.1 Store Structure

```
stores/
├── index.js                 # Store registration
├── auth.js                  # Authentication & user state
├── billing.js               # Orders, cart, invoices
├── kitchen.js               # KOT, cooking status
├── tables.js                # Table management
├── inventory.js             # Stock levels, materials
├── settings.js              # App configuration
└── notifications.js         # Toast/alert messages
```

### 3.2 Store Module Example

```javascript
// stores/billing.js
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as billingService from '@/services/billingService'

export const useBillingStore = defineStore('billing', () => {
  // State
  const currentBill = ref({
    id: null,
    items: [],
    discount: 0,
    tax: 0,
    serviceCharge: 0,
  })
  
  const bills = ref([])
  const isLoading = ref(false)
  const error = ref(null)

  // Computed
  const subtotal = computed(() =>
    currentBill.value.items.reduce((sum, item) => 
      sum + (item.price * item.quantity), 0
    )
  )

  const total = computed(() =>
    subtotal.value + currentBill.value.tax + 
    currentBill.value.serviceCharge - currentBill.value.discount
  )

  // Actions
  const addItem = (item) => {
    const existing = currentBill.value.items.find(i => i.id === item.id)
    if (existing) {
      existing.quantity++
    } else {
      currentBill.value.items.push({ ...item, quantity: 1 })
    }
  }

  const removeItem = (itemId) => {
    const index = currentBill.value.items.findIndex(i => i.id === itemId)
    if (index > -1) currentBill.value.items.splice(index, 1)
  }

  const updateQuantity = (itemId, quantity) => {
    const item = currentBill.value.items.find(i => i.id === itemId)
    if (item) item.quantity = quantity
  }

  const setDiscount = (amount) => {
    currentBill.value.discount = amount
  }

  const createBill = async (paymentMethod) => {
    isLoading.value = true
    try {
      const response = await billingService.createBill(currentBill.value)
      bills.value.push(response.data)
      resetBill()
      return response.data
    } catch (err) {
      error.value = err.message
    } finally {
      isLoading.value = false
    }
  }

  const resetBill = () => {
    currentBill.value = {
      id: null,
      items: [],
      discount: 0,
      tax: 0,
      serviceCharge: 0,
    }
  }

  return {
    // State
    currentBill,
    bills,
    isLoading,
    error,
    // Computed
    subtotal,
    total,
    // Actions
    addItem,
    removeItem,
    updateQuantity,
    setDiscount,
    createBill,
    resetBill,
  }
})
```

### 3.3 Store Architecture Diagram

```mermaid
graph LR
    Components["Vue Components"]
    
    Components -->|useStore| Pinia["Pinia Stores"]
    
    Pinia --> Auth["authStore<br/>(user, roles, token)"]
    Pinia --> Billing["billingStore<br/>(cart, bills, invoices)"]
    Pinia --> Kitchen["kitchenStore<br/>(KOT, orders)"]
    Pinia --> Tables["tablesStore<br/>(tables, status)"]
    Pinia --> Inventory["inventoryStore<br/>(stock, materials)"]
    
    Auth -->|mutate| AuthState["State: user<br/>permissions<br/>token"]
    Billing -->|mutate| BillingState["State: items<br/>discount<br/>payments"]
    
    AuthState -->|subscribe| Components
    BillingState -->|subscribe| Components
    
    style Pinia fill:#7c3aed
    style Auth fill:#6d28d9
    style Billing fill:#6d28d9
    style Components fill:#4f46e5
```

---

## 4. API Service Layer

### 4.1 Service Structure

```
services/
├── index.js                 # Service exports
├── api.js                   # Axios instance & interceptors
├── authService.js           # Login, logout, token refresh
├── billingService.js        # Bill creation, invoice generation
├── kitchenService.js        # KOT operations
├── tableService.js          # Table management
├── inventoryService.js      # Stock operations
├── reportService.js         # Report generation
└── webhookService.js        # Printer integration
```

### 4.2 Axios Configuration with Interceptors

```javascript
// services/api.js
import axios from 'axios'
import { useAuthStore } from '@/stores/auth'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8000/api',
  timeout: 10000,
})

// Request interceptor: Add JWT token
api.interceptors.request.use(
  (config) => {
    const authStore = useAuthStore()
    if (authStore.token) {
      config.headers.Authorization = `Bearer ${authStore.token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// Response interceptor: Handle errors & token refresh
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const authStore = useAuthStore()
    
    if (error.response?.status === 401) {
      // Token expired - attempt refresh
      try {
        await authStore.refreshToken()
        return api.request(error.config)
      } catch {
        authStore.logout()
      }
    }
    
    return Promise.reject(error)
  }
)

export default api
```

### 4.3 Service Example

```javascript
// services/billingService.js
import api from './api'

export const createBill = async (billData) => {
  return api.post('/bills', billData)
}

export const getBills = async (filters) => {
  return api.get('/bills', { params: filters })
}

export const generateInvoice = async (billId) => {
  return api.get(`/bills/${billId}/invoice`, {
    responseType: 'blob',
  })
}

export const printBill = async (billId) => {
  return api.post(`/bills/${billId}/print`)
}

export const sendInvoiceEmail = async (billId, email) => {
  return api.post(`/bills/${billId}/send-email`, { email })
}
```

### 4.4 Service Integration Diagram

```mermaid
graph TD
    Component["Vue Component"]
    Store["Pinia Store<br/>(Action)"]
    Service["billingService.js"]
    APIInterceptor["API Interceptors<br/>(JWT, Error Handling)"]
    Backend["FastAPI Backend"]
    
    Component -->|dispatch action| Store
    Store -->|call| Service
    Service -->|axios.post| APIInterceptor
    APIInterceptor -->|add auth header| APIInterceptor
    APIInterceptor -->|HTTP Request| Backend
    Backend -->|HTTP Response| APIInterceptor
    APIInterceptor -->|handle 401| APIInterceptor
    APIInterceptor -->|response| Service
    Service -->|return data| Store
    Store -->|mutate state| Store
    Store -->|subscribe| Component
    
    style Component fill:#4f46e5
    style Store fill:#7c3aed
    style Service fill:#6366f1
    style Backend fill:#059669
```

---

## 5. Real-Time Architecture (Socket.io)

### 5.1 Socket Configuration

```javascript
// services/socket.js
import { io } from 'socket.io-client'
import { useKitchenStore } from '@/stores/kitchen'
import { useTablesStore } from '@/stores/tables'
import { useInventoryStore } from '@/stores/inventory'

const socket = io(
  import.meta.env.VITE_SOCKET_URL || 'http://localhost:8000',
  {
    auth: {
      token: localStorage.getItem('auth_token'),
    },
    reconnection: true,
    reconnectionDelay: 1000,
    reconnectionDelayMax: 5000,
    reconnectionAttempts: 5,
  }
)

// Kitchen Events
socket.on('kot:new', (data) => {
  const kitchenStore = useKitchenStore()
  kitchenStore.addKOT(data)
})

socket.on('kot:updated', (data) => {
  const kitchenStore = useKitchenStore()
  kitchenStore.updateKOT(data)
})

// Table Events
socket.on('table:status-changed', (data) => {
  const tablesStore = useTablesStore()
  tablesStore.updateTableStatus(data)
})

// Inventory Events (Low Stock Alerts)
socket.on('inventory:low-stock', (data) => {
  const inventoryStore = useInventoryStore()
  inventoryStore.addAlert(data)
})

export const emitKOTComplete = (kotId) => {
  socket.emit('kot:mark-complete', { kotId })
}

export const subscribeToKitchen = () => {
  socket.emit('subscribe:kitchen')
}

export const unsubscribeFromKitchen = () => {
  socket.emit('unsubscribe:kitchen')
}

export default socket
```

### 5.2 Real-Time Event Flow Diagram

```mermaid
sequenceDiagram
    participant Client as Frontend<br/>Vue Component
    participant Socket as Socket.io<br/>Client
    participant Backend as FastAPI<br/>Backend
    participant Kitchen as Kitchen<br/>Display
    
    Client->>Socket: subscribeToKitchen()
    Socket->>Backend: subscribe:kitchen
    
    Backend->>Backend: New Bill Created
    Backend->>Socket: kot:new {kotId, items}
    Socket->>Socket: Handle 'kot:new' event
    Socket->>Client: Update Store
    Client->>Client: Re-render Kitchen View
    Kitchen->>Kitchen: Display KOT
    
    Kitchen->>Kitchen: Mark Item Complete
    Kitchen->>Socket: emit('kot:item-done', {kotId, itemId})
    Socket->>Backend: Update cooking status
    Backend->>Socket: Broadcast to all Kitchen displays
    Socket->>Client: Update Store (real-time)
    Client->>Kitchen: Update UI instantly
```

---

## 6. Router & Navigation

### 6.1 Route Configuration

```javascript
// router/index.js
import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes = [
  {
    path: '/',
    redirect: '/dashboard',
  },
  {
    path: '/login',
    component: () => import('@/views/auth/LoginView.vue'),
    meta: { requiresAuth: false },
  },
  {
    path: '/dashboard',
    component: () => import('@/views/DashboardView.vue'),
    meta: { requiresAuth: true, roles: ['owner', 'manager'] },
  },
  {
    path: '/billing',
    component: () => import('@/views/billing/BillingView.vue'),
    meta: { requiresAuth: true, roles: ['cashier', 'manager'] },
  },
  {
    path: '/kitchen',
    component: () => import('@/views/kitchen/KitchenView.vue'),
    meta: { requiresAuth: true, roles: ['kitchen', 'manager'] },
  },
  {
    path: '/tables',
    component: () => import('@/views/tables/TablesView.vue'),
    meta: { requiresAuth: true, roles: ['cashier', 'manager'] },
  },
  {
    path: '/inventory',
    component: () => import('@/views/inventory/InventoryView.vue'),
    meta: { requiresAuth: true, roles: ['manager', 'owner'] },
  },
  {
    path: '/reports',
    component: () => import('@/views/reports/ReportsView.vue'),
    meta: { requiresAuth: true, roles: ['manager', 'owner'] },
  },
  {
    path: '/:pathMatch(.*)*',
    component: () => import('@/views/NotFoundView.vue'),
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// Navigation Guard: Role-based access control
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  const requiresAuth = to.meta.requiresAuth !== false
  const requiredRoles = to.meta.roles || []

  if (requiresAuth && !authStore.isAuthenticated) {
    next('/login')
  } else if (requiredRoles.length && !requiredRoles.includes(authStore.user?.role)) {
    next('/dashboard')
  } else {
    next()
  }
})

export default router
```

### 6.2 Route Guard Diagram

```mermaid
graph TD
    User["User Navigates"]
    Guard["beforeEach Guard"]
    CheckAuth{"Is Auth Required?"}
    CheckToken{"Token Valid?"}
    CheckRole{"Has Role?"}
    Allow["Allow Navigation"]
    Redirect["Redirect to Login"]
    DenyRole["Redirect to Dashboard"]
    
    User --> Guard
    Guard --> CheckAuth
    CheckAuth -->|Yes| CheckToken
    CheckAuth -->|No| Allow
    CheckToken -->|No| Redirect
    CheckToken -->|Yes| CheckRole
    CheckRole -->|Yes| Allow
    CheckRole -->|No| DenyRole
    
    style Allow fill:#10b981
    style Redirect fill:#ef4444
    style DenyRole fill:#f97316
```

---

## 7. View Layer (Pages)

### 7.1 View Structure

```
views/
├── auth/
│   ├── LoginView.vue
│   └── RoleSelectionView.vue
├── BillingView.vue              # POS Billing (MVP)
├── KitchenView.vue              # Kitchen Display System (KDS)
├── TablesView.vue               # Table Management
├── InventoryView.vue            # Stock Management
├── ReportsView.vue              # Analytics Dashboard
└── DashboardView.vue            # Home/Overview
```

### 7.2 View Template (Example: BillingView)

```vue
<!-- views/billing/BillingView.vue -->
<template>
  <div class="billing-container">
    <!-- Header -->
    <BillingHeader 
      :current-bill-id="currentBill.id"
      @new-bill="resetBill"
      @hold-bill="holdBill"
    />
    
    <!-- Main Content Grid -->
    <div class="grid grid-cols-3 gap-4 p-4">
      <!-- Menu Section (2/3 width) -->
      <div class="col-span-2">
        <MenuCategoryTabs />
        <MenuGrid @item-selected="addItemToBill" />
      </div>
      
      <!-- Cart Section (1/3 width) -->
      <div class="col-span-1">
        <BillingCart 
          :items="currentBill.items"
          :subtotal="subtotal"
          :total="total"
          @remove-item="removeItem"
          @update-quantity="updateQuantity"
          @apply-discount="applyDiscount"
          @proceed-payment="showPaymentModal"
        />
      </div>
    </div>
    
    <!-- Payment Modal -->
    <PaymentModal 
      v-if="showPayment"
      :total="total"
      @payment-success="processBill"
      @cancel="showPayment = false"
    />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useBillingStore } from '@/stores/billing'
import BillingHeader from '@/components/billing/BillingHeader.vue'
import MenuCategoryTabs from '@/components/billing/MenuCategoryTabs.vue'
import MenuGrid from '@/components/billing/MenuGrid.vue'
import BillingCart from '@/components/billing/BillingCart.vue'
import PaymentModal from '@/components/billing/PaymentModal.vue'

const billingStore = useBillingStore()
const showPayment = ref(false)

const currentBill = computed(() => billingStore.currentBill)
const subtotal = computed(() => billingStore.subtotal)
const total = computed(() => billingStore.total)

const addItemToBill = (item) => {
  billingStore.addItem(item)
}

const removeItem = (itemId) => {
  billingStore.removeItem(itemId)
}

const updateQuantity = (itemId, quantity) => {
  billingStore.updateQuantity(itemId, quantity)
}

const applyDiscount = (amount) => {
  billingStore.setDiscount(amount)
}

const showPaymentModal = () => {
  showPayment.value = true
}

const processBill = async (paymentMethod) => {
  await billingStore.createBill(paymentMethod)
  showPayment.value = false
}

const resetBill = () => {
  billingStore.resetBill()
}

const holdBill = () => {
  // Save current bill without completing it
  billingStore.holdBill()
}
</script>

<style scoped>
.billing-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: #f9fafb;
}
</style>
```

---

## 8. Data Flow Architecture

### 8.1 Complete Data Flow Diagram

```mermaid
graph TB
    User["👤 User Action<br/>(Click Add Item)"]
    View["📄 View<br/>(BillingView.vue)"]
    Component["🧩 Component<br/>(MenuGrid.vue)"]
    Store["🏪 Pinia Store<br/>(billingStore)"]
    Service["🔌 Service<br/>(billingService.js)"]
    API["🌐 API Layer<br/>(Axios + Interceptors)"]
    Backend["⚙️ Backend<br/>(FastAPI)"]
    Socket["🔌 Socket.io"]
    KitchenView["👨‍🍳 Kitchen Display"]
    
    User -->|interact| View
    View -->|emit| Component
    Component -->|dispatch action| Store
    Store -->|call| Service
    Service -->|request| API
    API -->|POST /bills| Backend
    Backend -->|creates bill| Backend
    Backend -->|emit event| Socket
    Socket -->|broadcast| KitchenView
    
    Backend -->|response| API
    API -->|resolve| Service
    Service -->|returns| Store
    Store -->|mutation| Store
    Store -->|subscribe| View
    View -->|re-render| Component
    
    style User fill:#fbbf24
    style View fill:#60a5fa
    style Component fill:#34d399
    style Store fill:#a78bfa
    style Service fill:#fb7185
    style Backend fill:#10b981
    style Socket fill:#f59e0b
```

---

## 9. Performance Optimization

### 9.1 Code Splitting Strategy

```javascript
// router/index.js - Lazy Loading Views
const routes = [
  {
    path: '/billing',
    component: () => import(
      /* webpackChunkName: "billing" */
      '@/views/billing/BillingView.vue'
    ),
  },
  {
    path: '/kitchen',
    component: () => import(
      /* webpackChunkName: "kitchen" */
      '@/views/kitchen/KitchenView.vue'
    ),
  },
  // ... other routes
]
```

### 9.2 Bundle Analysis

| Module | Size (Gzipped) | Impact |
|--------|---------------|--------|
| Vue 3 Core | 35KB | Essential |
| Pinia | 6KB | Essential |
| Socket.io | 8KB | Real-time |
| Axios | 5KB | HTTP |
| PrimeVue | 200KB | Optional (tree-shake) |
| Chart.js | 40KB | Reports only |
| **Total (Optimized)** | **~100KB** | ✅ Excellent |

### 9.3 Performance Checklist

- [ ] Image optimization (WebP, lazy loading)
- [ ] Component lazy loading via router
- [ ] Virtual scrolling for long lists
- [ ] Debounce/throttle for frequent events
- [ ] Memoization for expensive computations
- [ ] Service Worker for offline support
- [ ] Compression gzip for production

---

## 10. Environment Configuration

### 10.1 .env Files

```bash
# .env.development
VITE_API_BASE_URL=http://localhost:8000/api
VITE_SOCKET_URL=http://localhost:8000
VITE_ENV=development

# .env.production
VITE_API_BASE_URL=https://api.myrestaurant.com/api
VITE_SOCKET_URL=https://myrestaurant.com
VITE_ENV=production
```

### 10.2 Environment Type Definition (TypeScript)

```typescript
// types/env.d.ts
interface ImportMetaEnv {
  readonly VITE_API_BASE_URL: string
  readonly VITE_SOCKET_URL: string
  readonly VITE_ENV: 'development' | 'production'
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}
```

---

## 11. Error Handling & Logging

### 11.1 Error Handler Setup

```javascript
// main.js
import { createApp } from 'vue'
import App from './App.vue'

const app = createApp(App)

app.config.errorHandler = (err, instance, info) => {
  console.error('Vue Error:', err, info)
  // Send to error tracking service (Sentry, etc.)
  // notificationStore.addError(err.message)
}

app.config.warnHandler = (msg, instance, info) => {
  console.warn('Vue Warning:', msg, info)
}

app.mount('#app')
```

### 11.2 Error Boundaries

```vue
<!-- components/ErrorBoundary.vue -->
<template>
  <div v-if="hasError" class="error-container">
    <h2>Something went wrong</h2>
    <p>{{ error }}</p>
    <button @click="reset">Try Again</button>
  </div>
  <slot v-else />
</template>

<script setup>
import { ref, onErrorCaptured } from 'vue'

const hasError = ref(false)
const error = ref(null)

onErrorCaptured((err) => {
  hasError.value = true
  error.value = err.message
  return false // Prevent propagation
})

const reset = () => {
  hasError.value = false
  error.value = null
}
</script>
```

---

## 12. Deployment Pipeline

### 12.1 Build & Deploy Steps

```bash
# 1. Install dependencies
npm install

# 2. Build for production
npm run build  # Output: dist/

# 3. Serve via Nginx
# nginx.conf proxies /api to FastAPI backend

# 4. Docker deployment
docker build -t mg-pos-frontend .
docker run -p 3000:80 mg-pos-frontend
```

### 12.2 Dockerfile

```dockerfile
# Build stage
FROM node:20-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

# Production stage
FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

---

## 13. Development Workflow

### 13.1 Component Development Checklist

- [ ] Create component file in appropriate folder
- [ ] Use Composition API with `<script setup>`
- [ ] Define props with TypeScript or PropTypes
- [ ] Emit events explicitly in emits object
- [ ] Add scoped styles with Tailwind
- [ ] Write JSDoc comments
- [ ] Test in Storybook or direct dev mode

### 13.2 Adding a New Feature (Checklist)

1. **Backend API**: Create FastAPI endpoint
2. **Service Layer**: Add axios call in services/
3. **Pinia Store**: Add actions/mutations/state
4. **View**: Create view component
5. **Components**: Build reusable sub-components
6. **Styling**: Add Tailwind classes
7. **Testing**: Test interactions
8. **Socket Events**: If real-time needed

---

## 14. Monitoring & Debugging

### 14.1 Devtools & Browser Extensions

- Vue DevTools (component inspection)
- Redux DevTools (store debugging)
- Network tab (API calls)
- Console logs (errors & warnings)

### 14.2 Performance Profiling

```javascript
// Vite plugin for analyzing bundle
// vite.config.js
import { visualizer } from 'rollup-plugin-visualizer'

export default {
  plugins: [
    visualizer({
      open: true,
      filename: 'dist/stats.html',
    }),
  ],
}
```

---

## 15. Security Considerations

### 15.1 Security Checklist

- [ ] XSS Prevention: Vue auto-escapes templates
- [ ] CSRF Protection: Use SameSite cookies
- [ ] JWT Storage: Use httpOnly cookies (not localStorage if possible)
- [ ] Input Validation: Zod schema validation
- [ ] Rate Limiting: Backend enforcement
- [ ] HTTPS Only: Use HTTPS in production
- [ ] Content Security Policy (CSP) headers
- [ ] Sanitize user inputs before display

### 15.2 JWT Token Storage

```javascript
// More secure: httpOnly cookie (set by backend)
// Less secure but practical: localStorage
const token = localStorage.getItem('auth_token')

// Best practice for PWA:
// Use sessionStorage for volatile sessions
```

---

## Summary & Next Steps

### What's Defined:
✅ Project structure & folder organization
✅ Component hierarchy (atomic design)
✅ Pinia state management patterns
✅ API service layer with interceptors
✅ Socket.io real-time architecture
✅ Vue Router with guards
✅ Data flow diagrams
✅ Performance optimization
✅ Deployment setup
✅ Security considerations

### Ready to Implement:
1. Initialize Vite project
2. Create folder structure
3. Set up Pinia stores
4. Build reusable components
5. Implement API services
6. Create views for each feature
7. Add Socket.io events
8. Test and optimize

---

**Low-Level Design Document v1.0**
*MG Restaurant POS Frontend - Vue 3 + Vite*
