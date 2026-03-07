# Design Document: React Frontend with Material-UI

## Overview

This document provides a comprehensive technical design for the Reward Portal frontend application. The application is a modern, responsive single-page application (SPA) built with React 18, Material-UI v5, and React Router v6. It follows the iso-functional pattern using only functional components with React hooks.

### Technology Stack

- **React 18.2+**: Core UI library with concurrent features
- **Material-UI v5**: Component library and design system
- **React Router v6**: Client-side routing
- **Axios**: HTTP client for API communication
- **React Context API**: Global state management for authentication
- **Create React App**: Build tooling and development server

### Design Principles

1. **Iso-Functional Pattern**: All components are functional components using hooks (no class components)
2. **Separation of Concerns**: Clear separation between UI, business logic, and API communication
3. **Responsive First**: Mobile-first design that scales to desktop
4. **Accessibility**: WCAG 2.1 AA compliance with keyboard navigation and screen reader support
5. **Performance**: Code splitting, lazy loading, and optimized rendering
6. **Error Resilience**: Comprehensive error handling at all layers

## Architecture

### High-Level Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                     Browser (Client)                         │
│                                                              │
│  ┌────────────────────────────────────────────────────┐    │
│  │              React Application                      │    │
│  │                                                     │    │
│  │  ┌──────────────────────────────────────────┐     │    │
│  │  │         Presentation Layer               │     │    │
│  │  │  (Pages, Components, Material-UI)        │     │    │
│  │  └──────────────────────────────────────────┘     │    │
│  │                      ↕                             │    │
│  │  ┌──────────────────────────────────────────┐     │    │
│  │  │         State Management Layer           │     │    │
│  │  │  (Context API, Custom Hooks)             │     │    │
│  │  └──────────────────────────────────────────┘     │    │
│  │                      ↕                             │    │
│  │  ┌──────────────────────────────────────────┐     │    │
│  │  │         Service Layer                    │     │    │
│  │  │  (API Client, Auth Service)              │     │    │
│  │  └──────────────────────────────────────────┘     │    │
│  │                                                     │    │
│  └────────────────────────────────────────────────────┘    │
│                          ↕                                   │
│                    HTTP/HTTPS                               │
└─────────────────────────────────────────────────────────────┘
                           ↕
┌─────────────────────────────────────────────────────────────┐
│              Spring Boot REST API Backend                    │
│                  (localhost:8080)                            │
└─────────────────────────────────────────────────────────────┘
```

### Component Hierarchy

```
App (ErrorBoundary wrapper)
├── ThemeProvider (Material-UI)
├── AuthProvider (Context)
└── Router
    ├── PublicRoute: /login
    │   └── LoginPage
    │       └── LoginForm
    │
    └── ProtectedRoutes (requires authentication)
        ├── AppLayout (AppBar + Navigation + Content)
        │   ├── AppBar
        │   │   ├── NavigationMenu
        │   │   ├── UserMenu
        │   │   └── MobileDrawer
        │   │
        │   └── Content Area
        │       ├── /dashboard → DashboardPage
        │       │   ├── UserInfoCard
        │       │   ├── PointsBalanceCard
        │       │   └── RecentRedemptionsCard
        │       │
        │       ├── /catalog → CatalogPage
        │       │   ├── CategoryTabs
        │       │   ├── SearchBar
        │       │   └── ItemGrid
        │       │       └── ItemCard (multiple)
        │       │
        │       ├── /items/:id → ItemDetailsPage
        │       │   ├── ItemImage
        │       │   ├── ItemInfo
        │       │   ├── RedeemButton
        │       │   └── RedemptionDialog
        │       │
        │       └── /redemptions → RedemptionHistoryPage
        │           ├── RedemptionTable
        │           └── Pagination
        │
        └── NotFoundPage (404)
```

### Folder Structure

```
reward-portal-frontend/
├── public/
│   ├── index.html
│   ├── favicon.ico
│   └── manifest.json
│
├── src/
│   ├── components/           # Reusable UI components
│   │   ├── common/
│   │   │   ├── ErrorBoundary.jsx
│   │   │   ├── LoadingSpinner.jsx
│   │   │   ├── ErrorMessage.jsx
│   │   │   └── ProtectedRoute.jsx
│   │   │
│   │   ├── layout/
│   │   │   ├── AppLayout.jsx
│   │   │   ├── AppBar.jsx
│   │   │   ├── NavigationMenu.jsx
│   │   │   ├── UserMenu.jsx
│   │   │   └── MobileDrawer.jsx
│   │   │
│   │   ├── dashboard/
│   │   │   ├── UserInfoCard.jsx
│   │   │   ├── PointsBalanceCard.jsx
│   │   │   └── RecentRedemptionsCard.jsx
│   │   │
│   │   ├── catalog/
│   │   │   ├── CategoryTabs.jsx
│   │   │   ├── SearchBar.jsx
│   │   │   ├── ItemGrid.jsx
│   │   │   └── ItemCard.jsx
│   │   │
│   │   ├── items/
│   │   │   ├── ItemImage.jsx
│   │   │   ├── ItemInfo.jsx
│   │   │   └── RedemptionDialog.jsx
│   │   │
│   │   └── redemptions/
│   │       ├── RedemptionTable.jsx
│   │       └── RedemptionPagination.jsx
│   │
│   ├── pages/                # Page-level components
│   │   ├── LoginPage.jsx
│   │   ├── DashboardPage.jsx
│   │   ├── CatalogPage.jsx
│   │   ├── ItemDetailsPage.jsx
│   │   ├── RedemptionHistoryPage.jsx
│   │   └── NotFoundPage.jsx
│   │
│   ├── contexts/             # React Context providers
│   │   └── AuthContext.jsx
│   │
│   ├── hooks/                # Custom React hooks
│   │   ├── useAuth.js
│   │   ├── useApi.js
│   │   └── useDebounce.js
│   │
│   ├── services/             # API and business logic
│   │   ├── api.js           # Axios instance configuration
│   │   ├── authService.js   # Authentication API calls
│   │   ├── catalogService.js # Catalog API calls
│   │   ├── redemptionService.js # Redemption API calls
│   │   └── userService.js   # User API calls
│   │
│   ├── utils/                # Utility functions
│   │   ├── formatters.js    # Date, number formatting
│   │   ├── validators.js    # Input validation
│   │   └── constants.js     # App constants
│   │
│   ├── theme/                # Material-UI theme
│   │   └── theme.js
│   │
│   ├── App.jsx               # Root component
│   ├── index.jsx             # Entry point
│   └── setupTests.js         # Test configuration
│
├── .env.example              # Environment variables template
├── .env.development          # Development environment
├── .env.production           # Production environment
├── .gitignore
├── package.json
└── README.md
```

## Components and Interfaces

### Core Components

#### 1. App Component

**File**: `src/App.jsx`

**Purpose**: Root component that sets up providers and routing

**Structure**:
```jsx
function App() {
  return (
    <ErrorBoundary>
      <ThemeProvider theme={theme}>
        <CssBaseline />
        <AuthProvider>
          <Router>
            <Routes>
              <Route path="/login" element={<LoginPage />} />
              <Route element={<ProtectedRoute />}>
                <Route element={<AppLayout />}>
                  <Route path="/" element={<Navigate to="/dashboard" />} />
                  <Route path="/dashboard" element={<DashboardPage />} />
                  <Route path="/catalog" element={<CatalogPage />} />
                  <Route path="/items/:id" element={<ItemDetailsPage />} />
                  <Route path="/redemptions" element={<RedemptionHistoryPage />} />
                </Route>
              </Route>
              <Route path="*" element={<NotFoundPage />} />
            </Routes>
          </Router>
        </AuthProvider>
      </ThemeProvider>
    </ErrorBoundary>
  );
}
```

**Dependencies**: ErrorBoundary, ThemeProvider, AuthProvider, Router

#### 2. ErrorBoundary Component

**File**: `src/components/common/ErrorBoundary.jsx`

**Purpose**: Catch and handle React component errors

**State**:
- `hasError`: boolean
- `error`: Error object

**Methods**:
- `static getDerivedStateFromError(error)`: Update state when error occurs
- `componentDidCatch(error, errorInfo)`: Log error details

**Render**: Error UI with reload button or children if no error

#### 3. ProtectedRoute Component

**File**: `src/components/common/ProtectedRoute.jsx`

**Purpose**: Wrapper for routes requiring authentication

**Props**: None (uses Outlet)

**Logic**:
```jsx
function ProtectedRoute() {
  const { isAuthenticated, loading } = useAuth();
  
  if (loading) {
    return <LoadingSpinner />;
  }
  
  return isAuthenticated ? <Outlet /> : <Navigate to="/login" replace />;
}
```

**Dependencies**: useAuth hook, Navigate, Outlet

### Layout Components

#### 4. AppLayout Component

**File**: `src/components/layout/AppLayout.jsx`

**Purpose**: Main layout wrapper for authenticated pages

**Structure**:
```jsx
function AppLayout() {
  const [mobileOpen, setMobileOpen] = useState(false);
  
  return (
    <Box sx={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
      <AppBar onMenuClick={() => setMobileOpen(true)} />
      <MobileDrawer open={mobileOpen} onClose={() => setMobileOpen(false)} />
      <Container component="main" sx={{ flexGrow: 1, py: 3 }}>
        <Outlet />
      </Container>
    </Box>
  );
}
```

**State**:
- `mobileOpen`: boolean for mobile drawer

**Dependencies**: AppBar, MobileDrawer, Outlet

#### 5. AppBar Component

**File**: `src/components/layout/AppBar.jsx`

**Purpose**: Top navigation bar with menu and user info

**Props**:
- `onMenuClick`: function - Handler for mobile menu button

**Structure**:
- Logo/Title
- Navigation links (Desktop)
- User info display (points balance)
- User menu button
- Mobile menu button (< 960px)

**State**:
- `anchorEl`: Element for user menu popover

**Dependencies**: NavigationMenu, UserMenu, useAuth

#### 6. NavigationMenu Component

**File**: `src/components/layout/NavigationMenu.jsx`

**Purpose**: Navigation links for desktop view

**Props**: None

**Structure**:
```jsx
function NavigationMenu() {
  const location = useLocation();
  
  const navItems = [
    { label: 'Dashboard', path: '/dashboard', icon: <DashboardIcon /> },
    { label: 'Catalog', path: '/catalog', icon: <ShoppingCartIcon /> },
    { label: 'History', path: '/redemptions', icon: <HistoryIcon /> }
  ];
  
  return (
    <Box sx={{ display: { xs: 'none', md: 'flex' }, gap: 1 }}>
      {navItems.map(item => (
        <Button
          key={item.path}
          component={Link}
          to={item.path}
          startIcon={item.icon}
          color={location.pathname === item.path ? 'primary' : 'inherit'}
        >
          {item.label}
        </Button>
      ))}
    </Box>
  );
}
```

**Dependencies**: Link, useLocation

#### 7. UserMenu Component

**File**: `src/components/layout/UserMenu.jsx`

**Purpose**: User dropdown menu with logout

**Props**:
- `anchorEl`: Element - Anchor for menu
- `open`: boolean - Menu open state
- `onClose`: function - Close handler

**Structure**:
- User info display
- Logout menu item

**Dependencies**: useAuth, Menu, MenuItem

#### 8. MobileDrawer Component

**File**: `src/components/layout/MobileDrawer.jsx`

**Purpose**: Mobile navigation drawer

**Props**:
- `open`: boolean
- `onClose`: function

**Structure**:
- User info header
- Navigation list items
- Logout button

**Dependencies**: Drawer, List, ListItem, useAuth

### Page Components

#### 9. LoginPage Component

**File**: `src/pages/LoginPage.jsx`

**Purpose**: User authentication page

**State**:
- `username`: string
- `password`: string
- `loading`: boolean
- `error`: string | null

**Methods**:
- `handleSubmit(e)`: Submit login form

**Structure**:
```jsx
function LoginPage() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const { login } = useAuth();
  const navigate = useNavigate();
  
  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError(null);
    
    try {
      await login(username, password);
      navigate('/dashboard');
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };
  
  return (
    <Container maxWidth="sm">
      <Paper elevation={3} sx={{ p: 4, mt: 8 }}>
        <Typography variant="h4" align="center" gutterBottom>
          Reward Portal Login
        </Typography>
        <form onSubmit={handleSubmit}>
          <TextField
            fullWidth
            label="Username"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            margin="normal"
            required
            autoFocus
          />
          <TextField
            fullWidth
            label="Password"
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            margin="normal"
            required
          />
          {error && <Alert severity="error" sx={{ mt: 2 }}>{error}</Alert>}
          <Button
            type="submit"
            fullWidth
            variant="contained"
            size="large"
            disabled={loading}
            sx={{ mt: 3 }}
          >
            {loading ? <CircularProgress size={24} /> : 'Login'}
          </Button>
        </form>
      </Paper>
    </Container>
  );
}
```

**Dependencies**: useAuth, useNavigate, Material-UI components

#### 10. DashboardPage Component

**File**: `src/pages/DashboardPage.jsx`

**Purpose**: User dashboard with overview information

**State**:
- `userInfo`: object | null
- `recentRedemptions`: array
- `loading`: boolean
- `error`: string | null

**Effects**:
- Fetch user info on mount
- Fetch recent redemptions on mount

**Structure**:
```jsx
function DashboardPage() {
  const [userInfo, setUserInfo] = useState(null);
  const [recentRedemptions, setRecentRedemptions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  
  useEffect(() => {
    const fetchData = async () => {
      try {
        const [user, redemptions] = await Promise.all([
          userService.getUserInfo(),
          userService.getRedemptionHistory(0, 5)
        ]);
        setUserInfo(user);
        setRecentRedemptions(redemptions.content);
      } catch (err) {
        setError(err.message);
      } finally {
        setLoading(false);
      }
    };
    
    fetchData();
  }, []);
  
  if (loading) return <LoadingSpinner />;
  if (error) return <ErrorMessage message={error} />;
  
  return (
    <Grid container spacing={3}>
      <Grid item xs={12} md={6}>
        <UserInfoCard userInfo={userInfo} />
      </Grid>
      <Grid item xs={12} md={6}>
        <PointsBalanceCard points={userInfo.rewardPoints} />
      </Grid>
      <Grid item xs={12}>
        <RecentRedemptionsCard redemptions={recentRedemptions} />
      </Grid>
    </Grid>
  );
}
```

**Dependencies**: userService, UserInfoCard, PointsBalanceCard, RecentRedemptionsCard


#### 11. CatalogPage Component

**File**: `src/pages/CatalogPage.jsx`

**Purpose**: Browse and search reward items by category

**State**:
- `categories`: array
- `selectedCategory`: number | null
- `items`: array
- `searchQuery`: string
- `loading`: boolean
- `error`: string | null

**Computed**:
- `filteredItems`: Items filtered by search query

**Effects**:
- Fetch categories on mount
- Fetch items when category changes

**Methods**:
- `handleCategoryChange(categoryId)`: Load items for category
- `handleSearchChange(query)`: Update search query

**Structure**:
```jsx
function CatalogPage() {
  const [categories, setCategories] = useState([]);
  const [selectedCategory, setSelectedCategory] = useState(null);
  const [items, setItems] = useState([]);
  const [searchQuery, setSearchQuery] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  
  const debouncedSearch = useDebounce(searchQuery, 300);
  
  const filteredItems = useMemo(() => {
    if (!debouncedSearch) return items;
    const query = debouncedSearch.toLowerCase();
    return items.filter(item =>
      item.name.toLowerCase().includes(query) ||
      item.description?.toLowerCase().includes(query)
    );
  }, [items, debouncedSearch]);
  
  useEffect(() => {
    catalogService.getCategories()
      .then(data => {
        setCategories(data);
        if (data.length > 0) {
          setSelectedCategory(data[0].id);
        }
      })
      .catch(err => setError(err.message))
      .finally(() => setLoading(false));
  }, []);
  
  useEffect(() => {
    if (!selectedCategory) return;
    
    setLoading(true);
    catalogService.getItemsByCategory(selectedCategory)
      .then(setItems)
      .catch(err => setError(err.message))
      .finally(() => setLoading(false));
  }, [selectedCategory]);
  
  return (
    <Box>
      <Typography variant="h4" gutterBottom>Reward Catalog</Typography>
      <CategoryTabs
        categories={categories}
        selected={selectedCategory}
        onChange={setSelectedCategory}
      />
      <SearchBar
        value={searchQuery}
        onChange={setSearchQuery}
        resultCount={filteredItems.length}
      />
      {loading ? (
        <LoadingSpinner />
      ) : error ? (
        <ErrorMessage message={error} />
      ) : (
        <ItemGrid items={filteredItems} />
      )}
    </Box>
  );
}
```

**Dependencies**: catalogService, CategoryTabs, SearchBar, ItemGrid, useDebounce


#### 12. ItemDetailsPage Component

**File**: `src/pages/ItemDetailsPage.jsx`

**Purpose**: Display detailed item information and redemption

**State**:
- `item`: object | null
- `loading`: boolean
- `error`: string | null
- `dialogOpen`: boolean
- `redeeming`: boolean

**Effects**:
- Fetch item details on mount or when ID changes

**Methods**:
- `handleRedeemClick()`: Open confirmation dialog
- `handleConfirmRedeem()`: Execute redemption
- `handleCancelRedeem()`: Close dialog

**Structure**:
```jsx
function ItemDetailsPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user, refreshUser } = useAuth();
  const [item, setItem] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [redeeming, setRedeeming] = useState(false);
  
  useEffect(() => {
    catalogService.getItemById(id)
      .then(setItem)
      .catch(err => setError(err.message))
      .finally(() => setLoading(false));
  }, [id]);
  
  const handleConfirmRedeem = async () => {
    setRedeeming(true);
    try {
      await redemptionService.redeemItem(item.id);
      await refreshUser();
      navigate('/redemptions');
    } catch (err) {
      setError(err.message);
    } finally {
      setRedeeming(false);
      setDialogOpen(false);
    }
  };
  
  if (loading) return <LoadingSpinner />;
  if (error) return <ErrorMessage message={error} />;
  if (!item) return <NotFoundPage />;
  
  const canRedeem = user.rewardPoints >= item.pointsRequired && item.available;
  
  return (
    <Container maxWidth="md">
      <Grid container spacing={3}>
        <Grid item xs={12} md={6}>
          <ItemImage src={item.imageUrl} alt={item.name} />
        </Grid>
        <Grid item xs={12} md={6}>
          <ItemInfo item={item} userPoints={user.rewardPoints} />
          <Button
            variant="contained"
            size="large"
            fullWidth
            disabled={!canRedeem}
            onClick={() => setDialogOpen(true)}
            sx={{ mt: 2 }}
          >
            Redeem for {item.pointsRequired} Points
          </Button>
        </Grid>
      </Grid>
      <RedemptionDialog
        open={dialogOpen}
        item={item}
        userPoints={user.rewardPoints}
        onConfirm={handleConfirmRedeem}
        onCancel={() => setDialogOpen(false)}
        loading={redeeming}
      />
    </Container>
  );
}
```

**Dependencies**: catalogService, redemptionService, useAuth, useParams, useNavigate


#### 13. RedemptionHistoryPage Component

**File**: `src/pages/RedemptionHistoryPage.jsx`

**Purpose**: Display paginated redemption history

**State**:
- `redemptions`: array
- `page`: number
- `totalPages`: number
- `totalElements`: number
- `pageSize`: number
- `loading`: boolean
- `error`: string | null

**Effects**:
- Fetch redemptions when page changes

**Methods**:
- `handlePageChange(newPage)`: Load different page

**Structure**:
```jsx
function RedemptionHistoryPage() {
  const [redemptions, setRedemptions] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [pageSize] = useState(10);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  
  useEffect(() => {
    setLoading(true);
    userService.getRedemptionHistory(page, pageSize)
      .then(data => {
        setRedemptions(data.content);
        setTotalPages(data.totalPages);
        setTotalElements(data.totalElements);
      })
      .catch(err => setError(err.message))
      .finally(() => setLoading(false));
  }, [page, pageSize]);
  
  if (loading) return <LoadingSpinner />;
  if (error) return <ErrorMessage message={error} />;
  
  return (
    <Box>
      <Typography variant="h4" gutterBottom>
        Redemption History
      </Typography>
      <Typography variant="body2" color="text.secondary" gutterBottom>
        Total Redemptions: {totalElements}
      </Typography>
      {redemptions.length === 0 ? (
        <Paper sx={{ p: 4, textAlign: 'center' }}>
          <Typography variant="h6" color="text.secondary">
            No redemptions yet
          </Typography>
        </Paper>
      ) : (
        <>
          <RedemptionTable redemptions={redemptions} />
          <Box sx={{ display: 'flex', justifyContent: 'center', mt: 3 }}>
            <Pagination
              count={totalPages}
              page={page + 1}
              onChange={(e, value) => setPage(value - 1)}
              color="primary"
            />
          </Box>
        </>
      )}
    </Box>
  );
}
```

**Dependencies**: userService, RedemptionTable, Pagination

### Feature Components

#### 14. ItemCard Component

**File**: `src/components/catalog/ItemCard.jsx`

**Purpose**: Display item summary in catalog grid

**Props**:
- `item`: object - Item data
  - `id`: number
  - `name`: string
  - `description`: string
  - `imageUrl`: string
  - `pointsRequired`: number
  - `available`: boolean

**Structure**:
```jsx
function ItemCard({ item }) {
  const navigate = useNavigate();
  
  return (
    <Card
      sx={{
        height: '100%',
        display: 'flex',
        flexDirection: 'column',
        cursor: 'pointer',
        '&:hover': { boxShadow: 6 }
      }}
      onClick={() => navigate(`/items/${item.id}`)}
    >
      <CardMedia
        component="img"
        height="200"
        image={item.imageUrl || '/placeholder.png'}
        alt={item.name}
      />
      <CardContent sx={{ flexGrow: 1 }}>
        <Typography variant="h6" gutterBottom>
          {item.name}
        </Typography>
        <Typography variant="body2" color="text.secondary" noWrap>
          {item.description}
        </Typography>
      </CardContent>
      <CardActions>
        <Chip
          label={`${item.pointsRequired} Points`}
          color="primary"
          size="small"
        />
        {!item.available && (
          <Chip label="Unavailable" color="error" size="small" />
        )}
      </CardActions>
    </Card>
  );
}
```

**Dependencies**: useNavigate, Material-UI Card components


#### 15. RedemptionDialog Component

**File**: `src/components/items/RedemptionDialog.jsx`

**Purpose**: Confirmation dialog for item redemption

**Props**:
- `open`: boolean
- `item`: object
- `userPoints`: number
- `onConfirm`: function
- `onCancel`: function
- `loading`: boolean

**Structure**:
```jsx
function RedemptionDialog({ open, item, userPoints, onConfirm, onCancel, loading }) {
  const remainingPoints = userPoints - item.pointsRequired;
  
  return (
    <Dialog open={open} onClose={onCancel} maxWidth="sm" fullWidth>
      <DialogTitle>Confirm Redemption</DialogTitle>
      <DialogContent>
        <Typography variant="body1" gutterBottom>
          Are you sure you want to redeem <strong>{item.name}</strong>?
        </Typography>
        <Box sx={{ mt: 2 }}>
          <Typography variant="body2">
            Points Required: <strong>{item.pointsRequired}</strong>
          </Typography>
          <Typography variant="body2">
            Current Balance: <strong>{userPoints}</strong>
          </Typography>
          <Typography variant="body2" color={remainingPoints >= 0 ? 'success.main' : 'error.main'}>
            Remaining Balance: <strong>{remainingPoints}</strong>
          </Typography>
        </Box>
      </DialogContent>
      <DialogActions>
        <Button onClick={onCancel} disabled={loading}>
          Cancel
        </Button>
        <Button
          onClick={onConfirm}
          variant="contained"
          disabled={loading}
          startIcon={loading && <CircularProgress size={20} />}
        >
          Confirm
        </Button>
      </DialogActions>
    </Dialog>
  );
}
```

**Dependencies**: Material-UI Dialog components

#### 16. RedemptionTable Component

**File**: `src/components/redemptions/RedemptionTable.jsx`

**Purpose**: Display redemption history in table format

**Props**:
- `redemptions`: array of redemption objects

**Structure**:
```jsx
function RedemptionTable({ redemptions }) {
  return (
    <TableContainer component={Paper}>
      <Table>
        <TableHead>
          <TableRow>
            <TableCell>Transaction ID</TableCell>
            <TableCell>Item Name</TableCell>
            <TableCell align="right">Points Deducted</TableCell>
            <TableCell>Date</TableCell>
          </TableRow>
        </TableHead>
        <TableBody>
          {redemptions.map((redemption) => (
            <TableRow key={redemption.id}>
              <TableCell>
                <Typography variant="body2" fontFamily="monospace">
                  {redemption.transactionId}
                </Typography>
              </TableCell>
              <TableCell>{redemption.itemName}</TableCell>
              <TableCell align="right">
                <Chip
                  label={redemption.pointsDeducted}
                  size="small"
                  color="primary"
                />
              </TableCell>
              <TableCell>
                {new Date(redemption.redeemedAt).toLocaleDateString()}
              </TableCell>
            </TableRow>
          ))}
        </TableBody>
      </Table>
    </TableContainer>
  );
}
```

**Dependencies**: Material-UI Table components

## Routing Structure

### Route Configuration

```jsx
// src/App.jsx
<Routes>
  {/* Public Routes */}
  <Route path="/login" element={<LoginPage />} />
  
  {/* Protected Routes */}
  <Route element={<ProtectedRoute />}>
    <Route element={<AppLayout />}>
      <Route path="/" element={<Navigate to="/dashboard" replace />} />
      <Route path="/dashboard" element={<DashboardPage />} />
      <Route path="/catalog" element={<CatalogPage />} />
      <Route path="/items/:id" element={<ItemDetailsPage />} />
      <Route path="/redemptions" element={<RedemptionHistoryPage />} />
    </Route>
  </Route>
  
  {/* 404 Not Found */}
  <Route path="*" element={<NotFoundPage />} />
</Routes>
```

### Route Details

| Path | Component | Auth Required | Description |
|------|-----------|---------------|-------------|
| `/login` | LoginPage | No | User authentication |
| `/` | Redirect to `/dashboard` | Yes | Root redirect |
| `/dashboard` | DashboardPage | Yes | User dashboard |
| `/catalog` | CatalogPage | Yes | Browse items by category |
| `/items/:id` | ItemDetailsPage | Yes | Item details and redemption |
| `/redemptions` | RedemptionHistoryPage | Yes | Redemption history |
| `*` | NotFoundPage | No | 404 error page |

### Protected Route Implementation

The ProtectedRoute component checks authentication status and redirects to login if not authenticated:

```jsx
function ProtectedRoute() {
  const { isAuthenticated, loading } = useAuth();
  
  if (loading) {
    return (
      <Box display="flex" justifyContent="center" alignItems="center" minHeight="100vh">
        <CircularProgress />
      </Box>
    );
  }
  
  return isAuthenticated ? <Outlet /> : <Navigate to="/login" replace />;
}
```


## State Management

### Authentication Context

**File**: `src/contexts/AuthContext.jsx`

**Purpose**: Manage global authentication state

**State**:
```javascript
{
  user: {
    id: number,
    username: string,
    rewardPoints: number,
    bankName: string,
    accountLocked: boolean
  } | null,
  token: string | null,
  isAuthenticated: boolean,
  loading: boolean
}
```

**Methods**:
- `login(username, password)`: Authenticate user and store token
- `logout()`: Clear session and redirect to login
- `refreshUser()`: Fetch updated user information
- `checkAuth()`: Validate existing token on app load

**Implementation**:
```jsx
const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [token, setToken] = useState(localStorage.getItem('token'));
  const [loading, setLoading] = useState(true);
  
  const isAuthenticated = !!token && !!user;
  
  // Check authentication on mount
  useEffect(() => {
    const checkAuth = async () => {
      const storedToken = localStorage.getItem('token');
      if (!storedToken) {
        setLoading(false);
        return;
      }
      
      try {
        const userInfo = await userService.getUserInfo();
        setUser(userInfo);
        setToken(storedToken);
      } catch (error) {
        localStorage.removeItem('token');
        setToken(null);
      } finally {
        setLoading(false);
      }
    };
    
    checkAuth();
  }, []);
  
  const login = async (username, password) => {
    const response = await authService.login(username, password);
    localStorage.setItem('token', response.token);
    setToken(response.token);
    
    const userInfo = await userService.getUserInfo();
    setUser(userInfo);
  };
  
  const logout = async () => {
    try {
      await authService.logout();
    } finally {
      localStorage.removeItem('token');
      setToken(null);
      setUser(null);
    }
  };
  
  const refreshUser = async () => {
    const userInfo = await userService.getUserInfo();
    setUser(userInfo);
  };
  
  const value = {
    user,
    token,
    isAuthenticated,
    loading,
    login,
    logout,
    refreshUser
  };
  
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within AuthProvider');
  }
  return context;
}
```

### Custom Hooks

#### useAuth Hook

**File**: `src/hooks/useAuth.js`

**Purpose**: Access authentication context

**Returns**: AuthContext value

**Usage**:
```jsx
const { user, isAuthenticated, login, logout } = useAuth();
```

#### useDebounce Hook

**File**: `src/hooks/useDebounce.js`

**Purpose**: Debounce rapidly changing values (e.g., search input)

**Parameters**:
- `value`: any - Value to debounce
- `delay`: number - Delay in milliseconds

**Returns**: Debounced value

**Implementation**:
```jsx
function useDebounce(value, delay) {
  const [debouncedValue, setDebouncedValue] = useState(value);
  
  useEffect(() => {
    const handler = setTimeout(() => {
      setDebouncedValue(value);
    }, delay);
    
    return () => {
      clearTimeout(handler);
    };
  }, [value, delay]);
  
  return debouncedValue;
}
```

**Usage**:
```jsx
const [searchQuery, setSearchQuery] = useState('');
const debouncedSearch = useDebounce(searchQuery, 300);
```

#### useApi Hook

**File**: `src/hooks/useApi.js`

**Purpose**: Simplify API calls with loading and error states

**Parameters**:
- `apiFunc`: function - API function to call

**Returns**:
```javascript
{
  data: any,
  loading: boolean,
  error: string | null,
  execute: function
}
```

**Implementation**:
```jsx
function useApi(apiFunc) {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  
  const execute = useCallback(async (...args) => {
    setLoading(true);
    setError(null);
    
    try {
      const result = await apiFunc(...args);
      setData(result);
      return result;
    } catch (err) {
      setError(err.message);
      throw err;
    } finally {
      setLoading(false);
    }
  }, [apiFunc]);
  
  return { data, loading, error, execute };
}
```

**Usage**:
```jsx
const { data, loading, error, execute } = useApi(catalogService.getCategories);

useEffect(() => {
  execute();
}, [execute]);
```

### Local State Patterns

#### Component State

Use `useState` for component-specific state:
```jsx
const [open, setOpen] = useState(false);
const [selectedId, setSelectedId] = useState(null);
```

#### Derived State

Use `useMemo` for computed values:
```jsx
const filteredItems = useMemo(() => {
  return items.filter(item => item.name.includes(searchQuery));
}, [items, searchQuery]);
```

#### Side Effects

Use `useEffect` for data fetching and subscriptions:
```jsx
useEffect(() => {
  const fetchData = async () => {
    const result = await apiCall();
    setState(result);
  };
  fetchData();
}, [dependencies]);
```


## API Integration

### Axios Configuration

**File**: `src/services/api.js`

**Purpose**: Centralized HTTP client with interceptors

**Configuration**:
```javascript
import axios from 'axios';

const api = axios.create({
  baseURL: process.env.REACT_APP_API_BASE_URL || 'http://localhost:8080',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
});

// Request interceptor - Add JWT token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor - Handle errors
api.interceptors.response.use(
  (response) => {
    return response.data;
  },
  (error) => {
    if (error.response) {
      // Server responded with error status
      const { status, data } = error.response;
      
      if (status === 401) {
        // Unauthorized - clear session and redirect
        localStorage.removeItem('token');
        window.location.href = '/login';
        return Promise.reject(new Error('Session expired. Please login again.'));
      }
      
      // Extract error message from response
      const message = data.message || getDefaultErrorMessage(status);
      return Promise.reject(new Error(message));
    } else if (error.request) {
      // Request made but no response
      return Promise.reject(new Error('Unable to connect to server. Please check your internet connection.'));
    } else {
      // Something else happened
      return Promise.reject(new Error('An unexpected error occurred.'));
    }
  }
);

function getDefaultErrorMessage(status) {
  switch (status) {
    case 400:
      return 'Invalid request. Please check your input.';
    case 403:
      return "You don't have permission to perform this action.";
    case 404:
      return 'The requested resource was not found.';
    case 500:
      return 'A server error occurred. Please try again later.';
    default:
      return 'An error occurred. Please try again.';
  }
}

export default api;
```

### Service Layer

#### Authentication Service

**File**: `src/services/authService.js`

**Purpose**: Authentication API calls

**Methods**:
```javascript
import api from './api';

const authService = {
  login: async (username, password) => {
    return await api.post('/api/auth/login', { username, password });
  },
  
  logout: async () => {
    return await api.post('/api/auth/logout');
  }
};

export default authService;
```

#### Catalog Service

**File**: `src/services/catalogService.js`

**Purpose**: Catalog browsing API calls

**Methods**:
```javascript
import api from './api';

const catalogService = {
  getCategories: async () => {
    return await api.get('/api/categories');
  },
  
  getItemsByCategory: async (categoryId) => {
    return await api.get(`/api/categories/${categoryId}/items`);
  },
  
  getItemById: async (itemId) => {
    return await api.get(`/api/items/${itemId}`);
  }
};

export default catalogService;
```

#### Redemption Service

**File**: `src/services/redemptionService.js`

**Purpose**: Redemption API calls

**Methods**:
```javascript
import api from './api';

const redemptionService = {
  redeemItem: async (itemId) => {
    return await api.post('/api/redemptions', { itemId });
  }
};

export default redemptionService;
```

#### User Service

**File**: `src/services/userService.js`

**Purpose**: User information API calls

**Methods**:
```javascript
import api from './api';

const userService = {
  getUserInfo: async () => {
    return await api.get('/api/users/me');
  },
  
  getRedemptionHistory: async (page = 0, size = 10) => {
    return await api.get('/api/users/me/redemptions', {
      params: { page, size }
    });
  }
};

export default userService;
```

### Error Handling Strategy

#### API Error Handling

1. **Network Errors**: Display "Unable to connect to server" message
2. **401 Unauthorized**: Clear session and redirect to login
3. **400 Bad Request**: Display specific error message from API
4. **403 Forbidden**: Display permission denied message
5. **404 Not Found**: Display resource not found message
6. **500 Server Error**: Display generic server error message

#### Error Display

Use Material-UI Snackbar for non-blocking error messages:

```jsx
import { Snackbar, Alert } from '@mui/material';

function ErrorSnackbar({ error, onClose }) {
  return (
    <Snackbar
      open={!!error}
      autoHideDuration={6000}
      onClose={onClose}
      anchorOrigin={{ vertical: 'top', horizontal: 'center' }}
    >
      <Alert onClose={onClose} severity="error" sx={{ width: '100%' }}>
        {error}
      </Alert>
    </Snackbar>
  );
}
```

#### Component-Level Error Handling

```jsx
function MyComponent() {
  const [error, setError] = useState(null);
  
  const handleAction = async () => {
    try {
      await someApiCall();
    } catch (err) {
      setError(err.message);
    }
  };
  
  return (
    <>
      {/* Component content */}
      <ErrorSnackbar error={error} onClose={() => setError(null)} />
    </>
  );
}
```


## Material-UI Integration

### Theme Configuration

**File**: `src/theme/theme.js`

**Purpose**: Define consistent design system

**Configuration**:
```javascript
import { createTheme } from '@mui/material/styles';

const theme = createTheme({
  palette: {
    primary: {
      main: '#1976d2',
      light: '#42a5f5',
      dark: '#1565c0',
      contrastText: '#fff'
    },
    secondary: {
      main: '#9c27b0',
      light: '#ba68c8',
      dark: '#7b1fa2',
      contrastText: '#fff'
    },
    error: {
      main: '#d32f2f'
    },
    warning: {
      main: '#ed6c02'
    },
    info: {
      main: '#0288d1'
    },
    success: {
      main: '#2e7d32'
    },
    background: {
      default: '#f5f5f5',
      paper: '#ffffff'
    }
  },
  typography: {
    fontFamily: '"Roboto", "Helvetica", "Arial", sans-serif',
    h1: {
      fontSize: '2.5rem',
      fontWeight: 500
    },
    h2: {
      fontSize: '2rem',
      fontWeight: 500
    },
    h3: {
      fontSize: '1.75rem',
      fontWeight: 500
    },
    h4: {
      fontSize: '1.5rem',
      fontWeight: 500
    },
    h5: {
      fontSize: '1.25rem',
      fontWeight: 500
    },
    h6: {
      fontSize: '1rem',
      fontWeight: 500
    },
    body1: {
      fontSize: '1rem'
    },
    body2: {
      fontSize: '0.875rem'
    },
    button: {
      textTransform: 'none',
      fontWeight: 500
    }
  },
  spacing: 8,
  breakpoints: {
    values: {
      xs: 0,
      sm: 600,
      md: 960,
      lg: 1280,
      xl: 1920
    }
  },
  shape: {
    borderRadius: 8
  },
  components: {
    MuiButton: {
      styleOverrides: {
        root: {
          borderRadius: 8,
          padding: '8px 16px'
        },
        sizeLarge: {
          padding: '12px 24px',
          fontSize: '1rem'
        }
      }
    },
    MuiCard: {
      styleOverrides: {
        root: {
          borderRadius: 12,
          boxShadow: '0 2px 8px rgba(0,0,0,0.1)'
        }
      }
    },
    MuiTextField: {
      defaultProps: {
        variant: 'outlined'
      }
    },
    MuiAppBar: {
      styleOverrides: {
        root: {
          boxShadow: '0 2px 4px rgba(0,0,0,0.1)'
        }
      }
    }
  }
});

export default theme;
```

### Component Usage Patterns

#### Layout Components

```jsx
import { Container, Box, Grid, Paper } from '@mui/material';

// Container for page content
<Container maxWidth="lg">
  {/* Content */}
</Container>

// Flexbox layout
<Box display="flex" justifyContent="space-between" alignItems="center">
  {/* Content */}
</Box>

// Grid layout
<Grid container spacing={3}>
  <Grid item xs={12} md={6}>
    {/* Content */}
  </Grid>
</Grid>

// Paper for elevated surfaces
<Paper elevation={2} sx={{ p: 3 }}>
  {/* Content */}
</Paper>
```

#### Typography

```jsx
import { Typography } from '@mui/material';

<Typography variant="h4" gutterBottom>
  Page Title
</Typography>

<Typography variant="body1" color="text.secondary">
  Body text
</Typography>
```

#### Buttons

```jsx
import { Button } from '@mui/material';

<Button variant="contained" color="primary" size="large">
  Primary Action
</Button>

<Button variant="outlined" color="secondary">
  Secondary Action
</Button>

<Button variant="text">
  Text Button
</Button>
```

#### Forms

```jsx
import { TextField, FormControl, InputLabel, Select, MenuItem } from '@mui/material';

<TextField
  fullWidth
  label="Username"
  value={username}
  onChange={(e) => setUsername(e.target.value)}
  margin="normal"
  required
/>

<FormControl fullWidth margin="normal">
  <InputLabel>Category</InputLabel>
  <Select value={category} onChange={(e) => setCategory(e.target.value)}>
    <MenuItem value={1}>Electronics</MenuItem>
    <MenuItem value={2}>Travel</MenuItem>
  </Select>
</FormControl>
```

#### Loading States

```jsx
import { CircularProgress, Skeleton } from '@mui/material';

// Spinner
<Box display="flex" justifyContent="center" p={4}>
  <CircularProgress />
</Box>

// Skeleton placeholders
<Skeleton variant="rectangular" width="100%" height={200} />
<Skeleton variant="text" width="80%" />
<Skeleton variant="circular" width={40} height={40} />
```

#### Feedback Components

```jsx
import { Alert, Snackbar, Dialog } from '@mui/material';

// Alert
<Alert severity="error" onClose={handleClose}>
  Error message
</Alert>

// Snackbar
<Snackbar open={open} autoHideDuration={6000} onClose={handleClose}>
  <Alert severity="success">Success message</Alert>
</Snackbar>

// Dialog
<Dialog open={open} onClose={handleClose}>
  <DialogTitle>Title</DialogTitle>
  <DialogContent>Content</DialogContent>
  <DialogActions>
    <Button onClick={handleClose}>Cancel</Button>
    <Button onClick={handleConfirm}>Confirm</Button>
  </DialogActions>
</Dialog>
```

### Responsive Design with Material-UI

#### Breakpoint Usage

```jsx
import { useTheme, useMediaQuery } from '@mui/material';

function MyComponent() {
  const theme = useTheme();
  const isMobile = useMediaQuery(theme.breakpoints.down('sm'));
  const isTablet = useMediaQuery(theme.breakpoints.between('sm', 'md'));
  const isDesktop = useMediaQuery(theme.breakpoints.up('md'));
  
  return (
    <Box>
      {isMobile && <MobileView />}
      {isDesktop && <DesktopView />}
    </Box>
  );
}
```

#### Responsive Styling

```jsx
// Using sx prop
<Box
  sx={{
    display: { xs: 'block', md: 'flex' },
    flexDirection: { xs: 'column', md: 'row' },
    padding: { xs: 2, sm: 3, md: 4 }
  }}
>
  {/* Content */}
</Box>

// Grid responsive columns
<Grid container spacing={2}>
  <Grid item xs={12} sm={6} md={4}>
    {/* Full width on mobile, half on tablet, third on desktop */}
  </Grid>
</Grid>
```


## Key Screens Design

### Login Screen

**Route**: `/login`

**Layout**:
- Centered card on page
- Logo/title at top
- Username and password fields
- Login button
- Error message display area

**Responsive Behavior**:
- Mobile: Full width with padding
- Desktop: Max width 500px, centered

**Validation**:
- Required fields
- Disable submit during API call
- Display API errors

**Wireframe**:
```
┌─────────────────────────────────────┐
│                                     │
│     ┌─────────────────────────┐    │
│     │  Reward Portal Login    │    │
│     │                         │    │
│     │  ┌───────────────────┐  │    │
│     │  │ Username          │  │    │
│     │  └───────────────────┘  │    │
│     │                         │    │
│     │  ┌───────────────────┐  │    │
│     │  │ Password          │  │    │
│     │  └───────────────────┘  │    │
│     │                         │    │
│     │  [  Login Button  ]     │    │
│     │                         │    │
│     └─────────────────────────┘    │
│                                     │
└─────────────────────────────────────┘
```

### Dashboard Screen

**Route**: `/dashboard`

**Layout**:
- App bar with navigation
- Grid of information cards:
  - User info card (username, bank name)
  - Points balance card (large display)
  - Recent redemptions card (last 5)

**Responsive Behavior**:
- Mobile: Single column, stacked cards
- Tablet: 2 columns
- Desktop: 2 columns with wider layout

**Data Loading**:
- Parallel fetch of user info and redemptions
- Skeleton loaders during fetch
- Error handling per card

**Wireframe**:
```
┌─────────────────────────────────────────────────────┐
│ [≡] Reward Portal    Dashboard  Catalog  History  [👤]│
├─────────────────────────────────────────────────────┤
│                                                     │
│  ┌──────────────────┐  ┌──────────────────┐       │
│  │ User Info        │  │ Points Balance   │       │
│  │                  │  │                  │       │
│  │ John Doe         │  │    8,500         │       │
│  │ First Bank       │  │    Points        │       │
│  └──────────────────┘  └──────────────────┘       │
│                                                     │
│  ┌──────────────────────────────────────┐         │
│  │ Recent Redemptions                   │         │
│  │                                      │         │
│  │ • Wireless Headphones    -5000 pts  │         │
│  │ • Gift Card              -2500 pts  │         │
│  │ • Travel Voucher         -10000 pts │         │
│  └──────────────────────────────────────┘         │
│                                                     │
└─────────────────────────────────────────────────────┘
```

### Catalog Screen

**Route**: `/catalog`

**Layout**:
- Category tabs at top
- Search bar below tabs
- Grid of item cards
- Each card shows: image, name, description snippet, points

**Responsive Behavior**:
- Mobile: 1 column
- Tablet: 2 columns
- Desktop: 3-4 columns

**Interactions**:
- Click category tab to filter
- Type in search to filter items
- Click item card to view details

**Features**:
- Client-side search with debouncing
- Result count display
- Empty state messages

**Wireframe**:
```
┌─────────────────────────────────────────────────────┐
│ [≡] Reward Portal    Dashboard  Catalog  History  [👤]│
├─────────────────────────────────────────────────────┤
│                                                     │
│  Reward Catalog                                     │
│                                                     │
│  [Electronics] [Travel] [Gift Cards] [Merchandise] │
│                                                     │
│  ┌─────────────────────────────────────────┐       │
│  │ 🔍 Search items...                      │       │
│  └─────────────────────────────────────────┘       │
│                                                     │
│  ┌────────┐  ┌────────┐  ┌────────┐              │
│  │ [IMG]  │  │ [IMG]  │  │ [IMG]  │              │
│  │        │  │        │  │        │              │
│  │ Item 1 │  │ Item 2 │  │ Item 3 │              │
│  │ 5000pt │  │ 3000pt │  │ 7500pt │              │
│  └────────┘  └────────┘  └────────┘              │
│                                                     │
└─────────────────────────────────────────────────────┘
```

### Item Details Screen

**Route**: `/items/:id`

**Layout**:
- Two-column layout (image left, details right)
- Item image (large)
- Item name, description
- Category badge
- Points required (prominent)
- Current user balance
- Redeem button
- Availability indicator

**Responsive Behavior**:
- Mobile: Single column, image on top
- Desktop: Two columns side-by-side

**Interactions**:
- Redeem button opens confirmation dialog
- Button disabled if insufficient points or unavailable
- Back navigation to catalog

**Validation**:
- Check points balance
- Check item availability
- Confirm before redemption

**Wireframe**:
```
┌─────────────────────────────────────────────────────┐
│ [≡] Reward Portal    Dashboard  Catalog  History  [👤]│
├─────────────────────────────────────────────────────┤
│                                                     │
│  ┌──────────────┐  ┌──────────────────────────┐   │
│  │              │  │ Wireless Headphones      │   │
│  │              │  │                          │   │
│  │   [IMAGE]    │  │ Premium noise-cancelling │   │
│  │              │  │ headphones with 30-hour  │   │
│  │              │  │ battery life.            │   │
│  │              │  │                          │   │
│  └──────────────┘  │ Category: Electronics    │   │
│                    │                          │   │
│                    │ Points Required: 5,000   │   │
│                    │ Your Balance: 8,500      │   │
│                    │                          │   │
│                    │ [  Redeem for 5000 pts ] │   │
│                    └──────────────────────────┘   │
│                                                     │
└─────────────────────────────────────────────────────┘
```

### Redemption History Screen

**Route**: `/redemptions`

**Layout**:
- Page title and total count
- Table with columns:
  - Transaction ID
  - Item Name
  - Points Deducted
  - Date
- Pagination controls at bottom

**Responsive Behavior**:
- Mobile: Horizontal scroll for table
- Desktop: Full table display

**Features**:
- Paginated results (10 per page)
- Date formatting
- Empty state message
- Loading skeleton

**Wireframe**:
```
┌─────────────────────────────────────────────────────┐
│ [≡] Reward Portal    Dashboard  Catalog  History  [👤]│
├─────────────────────────────────────────────────────┤
│                                                     │
│  Redemption History                                 │
│  Total Redemptions: 25                              │
│                                                     │
│  ┌─────────────────────────────────────────────┐   │
│  │ Transaction ID  │ Item      │ Points │ Date │   │
│  ├─────────────────────────────────────────────┤   │
│  │ TXN2024...      │ Headphone │ 5000   │ 1/15 │   │
│  │ TXN2024...      │ Gift Card │ 2500   │ 1/10 │   │
│  │ TXN2024...      │ Voucher   │ 10000  │ 1/05 │   │
│  └─────────────────────────────────────────────┘   │
│                                                     │
│              [<] 1 2 3 [>]                          │
│                                                     │
└─────────────────────────────────────────────────────┘
```

### Redemption Confirmation Dialog

**Trigger**: Click "Redeem" button on item details

**Layout**:
- Dialog title: "Confirm Redemption"
- Item name
- Points breakdown:
  - Points required
  - Current balance
  - Remaining balance (calculated)
- Cancel and Confirm buttons

**Validation**:
- Show remaining balance in green if positive
- Disable confirm during API call
- Display errors in dialog

**Wireframe**:
```
        ┌─────────────────────────┐
        │ Confirm Redemption      │
        ├─────────────────────────┤
        │                         │
        │ Redeem Wireless         │
        │ Headphones?             │
        │                         │
        │ Points Required: 5,000  │
        │ Current Balance: 8,500  │
        │ Remaining: 3,500        │
        │                         │
        │  [Cancel]  [Confirm]    │
        └─────────────────────────┘
```


## Data Flow Diagrams

### Authentication Flow

```mermaid
sequenceDiagram
    participant User
    participant LoginPage
    participant AuthContext
    participant AuthService
    participant API
    participant LocalStorage
    
    User->>LoginPage: Enter credentials
    User->>LoginPage: Click Login
    LoginPage->>AuthContext: login(username, password)
    AuthContext->>AuthService: login(username, password)
    AuthService->>API: POST /api/auth/login
    API-->>AuthService: {token, userId, username}
    AuthService-->>AuthContext: Login response
    AuthContext->>LocalStorage: Store token
    AuthContext->>UserService: getUserInfo()
    UserService->>API: GET /api/users/me
    API-->>UserService: User info
    UserService-->>AuthContext: User data
    AuthContext-->>LoginPage: Success
    LoginPage->>Router: Navigate to /dashboard
```

### Dashboard Data Flow

```mermaid
sequenceDiagram
    participant User
    participant DashboardPage
    participant UserService
    participant API
    participant AuthContext
    
    User->>DashboardPage: Navigate to /dashboard
    DashboardPage->>UserService: getUserInfo()
    DashboardPage->>UserService: getRedemptionHistory(0, 5)
    
    par Parallel API Calls
        UserService->>API: GET /api/users/me
        API-->>UserService: User info
    and
        UserService->>API: GET /api/users/me/redemptions?page=0&size=5
        API-->>UserService: Redemption history
    end
    
    UserService-->>DashboardPage: User data
    UserService-->>DashboardPage: Recent redemptions
    DashboardPage->>DashboardPage: Render cards
```

### Catalog Browsing Flow

```mermaid
sequenceDiagram
    participant User
    participant CatalogPage
    participant CatalogService
    participant API
    
    User->>CatalogPage: Navigate to /catalog
    CatalogPage->>CatalogService: getCategories()
    CatalogService->>API: GET /api/categories
    API-->>CatalogService: Categories list
    CatalogService-->>CatalogPage: Categories
    CatalogPage->>CatalogPage: Select first category
    
    CatalogPage->>CatalogService: getItemsByCategory(categoryId)
    CatalogService->>API: GET /api/categories/{id}/items
    API-->>CatalogService: Items list
    CatalogService-->>CatalogPage: Items
    CatalogPage->>CatalogPage: Render item grid
    
    User->>CatalogPage: Type in search
    CatalogPage->>CatalogPage: Debounce input (300ms)
    CatalogPage->>CatalogPage: Filter items locally
    CatalogPage->>CatalogPage: Re-render filtered items
```

### Item Redemption Flow

```mermaid
sequenceDiagram
    participant User
    participant ItemDetailsPage
    participant RedemptionDialog
    participant RedemptionService
    participant API
    participant AuthContext
    participant Router
    
    User->>ItemDetailsPage: Click item in catalog
    ItemDetailsPage->>CatalogService: getItemById(id)
    CatalogService->>API: GET /api/items/{id}
    API-->>CatalogService: Item details
    CatalogService-->>ItemDetailsPage: Item data
    ItemDetailsPage->>ItemDetailsPage: Check if can redeem
    
    User->>ItemDetailsPage: Click Redeem button
    ItemDetailsPage->>RedemptionDialog: Open dialog
    RedemptionDialog->>RedemptionDialog: Show confirmation
    
    User->>RedemptionDialog: Click Confirm
    RedemptionDialog->>RedemptionService: redeemItem(itemId)
    RedemptionService->>API: POST /api/redemptions {itemId}
    API-->>RedemptionService: Redemption response
    RedemptionService-->>RedemptionDialog: Success
    
    RedemptionDialog->>AuthContext: refreshUser()
    AuthContext->>UserService: getUserInfo()
    UserService->>API: GET /api/users/me
    API-->>UserService: Updated user info
    UserService-->>AuthContext: Updated data
    
    RedemptionDialog->>Router: Navigate to /redemptions
```

### Session Management Flow

```mermaid
sequenceDiagram
    participant Browser
    participant App
    participant AuthContext
    participant LocalStorage
    participant API
    
    Browser->>App: Load application
    App->>AuthContext: Initialize
    AuthContext->>LocalStorage: Get token
    
    alt Token exists
        LocalStorage-->>AuthContext: Token
        AuthContext->>API: GET /api/users/me (with token)
        
        alt Token valid
            API-->>AuthContext: User info
            AuthContext->>AuthContext: Set authenticated state
        else Token invalid/expired
            API-->>AuthContext: 401 Unauthorized
            AuthContext->>LocalStorage: Remove token
            AuthContext->>Router: Redirect to /login
        end
    else No token
        LocalStorage-->>AuthContext: null
        AuthContext->>AuthContext: Set unauthenticated state
    end
    
    AuthContext-->>App: Auth state ready
    App->>Router: Render routes
```

### Error Handling Flow

```mermaid
sequenceDiagram
    participant Component
    participant Service
    participant API
    participant Interceptor
    participant ErrorHandler
    
    Component->>Service: API call
    Service->>API: HTTP request
    
    alt Success
        API-->>Service: 200 OK
        Service-->>Component: Data
    else Client Error (400, 404)
        API-->>Interceptor: Error response
        Interceptor->>Interceptor: Extract error message
        Interceptor-->>Service: Rejected promise
        Service-->>Component: Error
        Component->>ErrorHandler: Display error
    else Unauthorized (401)
        API-->>Interceptor: 401 response
        Interceptor->>LocalStorage: Clear token
        Interceptor->>Router: Redirect to /login
    else Server Error (500)
        API-->>Interceptor: 500 response
        Interceptor->>Interceptor: Generic error message
        Interceptor-->>Service: Rejected promise
        Service-->>Component: Error
        Component->>ErrorHandler: Display error
    else Network Error
        API-->>Interceptor: Network error
        Interceptor->>Interceptor: Connection error message
        Interceptor-->>Service: Rejected promise
        Service-->>Component: Error
        Component->>ErrorHandler: Display error
    end
```


## Data Models

### Frontend Data Types

#### User

```typescript
interface User {
  id: number;
  username: string;
  rewardPoints: number;
  accountLocked: boolean;
  lastLoginAt?: string;
  bankName?: string;
}
```

#### Category

```typescript
interface Category {
  id: number;
  name: string;
  description?: string;
  displayOrder: number;
}
```

#### Item

```typescript
interface Item {
  id: number;
  name: string;
  description?: string;
  imageUrl?: string;
  pointsRequired: number;
  available: boolean;
  category: {
    id: number;
    name: string;
    description?: string;
  };
}
```

#### Redemption

```typescript
interface Redemption {
  id: number;
  transactionId: string;
  itemId: number;
  itemName: string;
  pointsDeducted: number;
  redeemedAt: string;
  remainingPoints?: number;
}
```

#### RedemptionHistory

```typescript
interface RedemptionHistory {
  content: Redemption[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}
```

#### LoginResponse

```typescript
interface LoginResponse {
  token: string;
  userId: number;
  username: string;
  expiresIn: number;
}
```

#### ErrorResponse

```typescript
interface ErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  fieldErrors?: Record<string, string>;
}
```


## Error Handling Strategy

### Error Boundary Implementation

**Purpose**: Catch React component errors and prevent full app crash

**Implementation**:
```jsx
class ErrorBoundary extends React.Component {
  constructor(props) {
    super(props);
    this.state = { hasError: false, error: null };
  }
  
  static getDerivedStateFromError(error) {
    return { hasError: true, error };
  }
  
  componentDidCatch(error, errorInfo) {
    console.error('Error caught by boundary:', error, errorInfo);
  }
  
  handleReload = () => {
    window.location.reload();
  };
  
  render() {
    if (this.state.hasError) {
      return (
        <Container maxWidth="sm" sx={{ mt: 8, textAlign: 'center' }}>
          <Typography variant="h4" gutterBottom>
            Something went wrong
          </Typography>
          <Typography variant="body1" color="text.secondary" paragraph>
            We're sorry, but something unexpected happened. Please try reloading the page.
          </Typography>
          <Button variant="contained" onClick={this.handleReload}>
            Reload Page
          </Button>
        </Container>
      );
    }
    
    return this.props.children;
  }
}
```

### API Error Handling

#### Error Categories

1. **Network Errors**: No response from server
   - Message: "Unable to connect to server. Please check your internet connection."
   - Action: Display error, allow retry

2. **Authentication Errors (401)**:
   - Message: "Session expired. Please login again."
   - Action: Clear token, redirect to login

3. **Authorization Errors (403)**:
   - Message: "You don't have permission to perform this action."
   - Action: Display error, stay on page

4. **Validation Errors (400)**:
   - Message: From API response (e.g., "Insufficient points for redemption")
   - Action: Display specific error message

5. **Not Found Errors (404)**:
   - Message: "The requested resource was not found."
   - Action: Display error or redirect to 404 page

6. **Server Errors (500)**:
   - Message: "A server error occurred. Please try again later."
   - Action: Display error, allow retry

#### Error Display Components

**Snackbar for Non-Critical Errors**:
```jsx
<Snackbar
  open={!!error}
  autoHideDuration={6000}
  onClose={() => setError(null)}
  anchorOrigin={{ vertical: 'top', horizontal: 'center' }}
>
  <Alert severity="error" onClose={() => setError(null)}>
    {error}
  </Alert>
</Snackbar>
```

**Inline Error for Forms**:
```jsx
{error && (
  <Alert severity="error" sx={{ mt: 2 }}>
    {error}
  </Alert>
)}
```

**Full Page Error**:
```jsx
function ErrorMessage({ message, onRetry }) {
  return (
    <Paper sx={{ p: 4, textAlign: 'center' }}>
      <ErrorOutlineIcon sx={{ fontSize: 60, color: 'error.main', mb: 2 }} />
      <Typography variant="h6" gutterBottom>
        {message}
      </Typography>
      {onRetry && (
        <Button variant="contained" onClick={onRetry} sx={{ mt: 2 }}>
          Try Again
        </Button>
      )}
    </Paper>
  );
}
```

### Loading State Handling

#### Full Page Loading

```jsx
function LoadingSpinner() {
  return (
    <Box
      display="flex"
      justifyContent="center"
      alignItems="center"
      minHeight="400px"
    >
      <CircularProgress size={60} />
    </Box>
  );
}
```

#### Skeleton Loading

```jsx
function ItemCardSkeleton() {
  return (
    <Card>
      <Skeleton variant="rectangular" height={200} />
      <CardContent>
        <Skeleton variant="text" width="80%" />
        <Skeleton variant="text" width="60%" />
      </CardContent>
    </Card>
  );
}
```

#### Button Loading State

```jsx
<Button
  variant="contained"
  disabled={loading}
  startIcon={loading && <CircularProgress size={20} />}
>
  {loading ? 'Loading...' : 'Submit'}
</Button>
```

### User Feedback Strategy

1. **Immediate Feedback**: Show loading indicators immediately when action starts
2. **Success Feedback**: Display success message for 3-4 seconds
3. **Error Feedback**: Display error message for 6 seconds with manual dismiss option
4. **Progress Indication**: Use progress bars for multi-step operations
5. **Optimistic Updates**: Update UI immediately, rollback on error


## Performance Considerations

### Code Splitting and Lazy Loading

**Route-Based Code Splitting**:
```jsx
import { lazy, Suspense } from 'react';

const DashboardPage = lazy(() => import('./pages/DashboardPage'));
const CatalogPage = lazy(() => import('./pages/CatalogPage'));
const ItemDetailsPage = lazy(() => import('./pages/ItemDetailsPage'));
const RedemptionHistoryPage = lazy(() => import('./pages/RedemptionHistoryPage'));

function App() {
  return (
    <Suspense fallback={<LoadingSpinner />}>
      <Routes>
        <Route path="/dashboard" element={<DashboardPage />} />
        <Route path="/catalog" element={<CatalogPage />} />
        <Route path="/items/:id" element={<ItemDetailsPage />} />
        <Route path="/redemptions" element={<RedemptionHistoryPage />} />
      </Routes>
    </Suspense>
  );
}
```

**Benefits**:
- Smaller initial bundle size
- Faster initial page load
- Load pages on demand

### Optimization Techniques

#### 1. Memoization

**React.memo for Component Memoization**:
```jsx
const ItemCard = React.memo(({ item }) => {
  return (
    <Card>
      {/* Card content */}
    </Card>
  );
});
```

**useMemo for Expensive Computations**:
```jsx
const filteredItems = useMemo(() => {
  return items.filter(item =>
    item.name.toLowerCase().includes(searchQuery.toLowerCase())
  );
}, [items, searchQuery]);
```

**useCallback for Function Memoization**:
```jsx
const handleItemClick = useCallback((itemId) => {
  navigate(`/items/${itemId}`);
}, [navigate]);
```

#### 2. Debouncing

**Search Input Debouncing**:
```jsx
const debouncedSearch = useDebounce(searchQuery, 300);

useEffect(() => {
  // Perform search with debounced value
}, [debouncedSearch]);
```

#### 3. Virtualization

**For Large Lists (50+ items)**:
```jsx
import { FixedSizeList } from 'react-window';

function ItemList({ items }) {
  const Row = ({ index, style }) => (
    <div style={style}>
      <ItemCard item={items[index]} />
    </div>
  );
  
  return (
    <FixedSizeList
      height={600}
      itemCount={items.length}
      itemSize={200}
      width="100%"
    >
      {Row}
    </FixedSizeList>
  );
}
```

#### 4. Image Optimization

**Lazy Loading Images**:
```jsx
<img
  src={item.imageUrl}
  alt={item.name}
  loading="lazy"
  style={{ width: '100%', height: 'auto' }}
/>
```

**Placeholder Images**:
```jsx
const [imageLoaded, setImageLoaded] = useState(false);

<Box position="relative">
  {!imageLoaded && <Skeleton variant="rectangular" height={200} />}
  <img
    src={item.imageUrl}
    alt={item.name}
    onLoad={() => setImageLoaded(true)}
    style={{ display: imageLoaded ? 'block' : 'none' }}
  />
</Box>
```

#### 5. Bundle Size Optimization

**Tree Shaking Material-UI Imports**:
```jsx
// Good - imports only what's needed
import Button from '@mui/material/Button';
import TextField from '@mui/material/TextField';

// Avoid - imports entire library
import { Button, TextField } from '@mui/material';
```

**Environment-Based Code**:
```jsx
if (process.env.NODE_ENV === 'development') {
  // Development-only code
}
```

### Performance Metrics

**Target Metrics**:
- Initial page load: < 3 seconds
- Time to interactive: < 5 seconds
- First contentful paint: < 1.5 seconds
- Largest contentful paint: < 2.5 seconds

**Monitoring**:
- Use React DevTools Profiler
- Monitor bundle size with webpack-bundle-analyzer
- Use Lighthouse for performance audits

### Caching Strategy

#### 1. API Response Caching

**Component-Level Caching**:
```jsx
const [categories, setCategories] = useState(null);

useEffect(() => {
  if (categories) return; // Use cached data
  
  catalogService.getCategories()
    .then(setCategories);
}, [categories]);
```

#### 2. LocalStorage Caching

**Cache Non-Sensitive Data**:
```jsx
const getCachedCategories = () => {
  const cached = localStorage.getItem('categories');
  if (cached) {
    const { data, timestamp } = JSON.parse(cached);
    const age = Date.now() - timestamp;
    if (age < 5 * 60 * 1000) { // 5 minutes
      return data;
    }
  }
  return null;
};

const setCachedCategories = (data) => {
  localStorage.setItem('categories', JSON.stringify({
    data,
    timestamp: Date.now()
  }));
};
```

### Accessibility Performance

**Keyboard Navigation**:
- Ensure tab order is logical
- Provide skip links for navigation
- Use proper focus management

**Screen Reader Performance**:
- Use semantic HTML
- Provide ARIA labels
- Announce dynamic content changes

**Focus Management**:
```jsx
const dialogRef = useRef(null);

useEffect(() => {
  if (open) {
    dialogRef.current?.focus();
  }
}, [open]);
```


## Correctness Properties

A property is a characteristic or behavior that should hold true across all valid executions of a system-essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.

### Property Reflection

After analyzing all acceptance criteria, I identified the following redundancies and consolidations:

**Redundancy Analysis**:
1. Loading indicators (3.8, 4.5, 6.7, 8.8, 11.1) - Can be consolidated into one property about loading states during async operations
2. Error handling (3.7, 4.6, 6.8, 8.9, 10.2) - Can be consolidated into one property about error display
3. API calls on page load (3.1, 3.3, 4.1, 6.2, 8.1) - Each is specific to different pages, keep separate
4. Navigation after actions (1.3, 2.6, 7.6) - Each is specific to different flows, keep separate
5. Pagination (8.5, 8.6) - Can be consolidated into one property about pagination triggering API calls
6. Responsive breakpoints (12.2, 12.3, 12.4) - Can be consolidated into one property about responsive layout
7. Session management (2.1, 2.2, 2.3, 2.7, 10.3) - Some overlap, consolidate where possible
8. Button states during loading (1.6, 11.1) - Can be consolidated

**Consolidated Properties**:
- Async operations consistently show loading indicators
- API errors consistently display error messages
- Pagination controls trigger correct API calls
- Responsive layout adapts at defined breakpoints
- Invalid/expired tokens trigger session cleanup and redirect

### Properties


### Property 1: Login API Call

For any valid username and password combination, when submitted through the login form, the Auth_Manager should send a POST request to /api/auth/login with those credentials.

**Validates: Requirements 1.1**

### Property 2: Token Storage After Login

For any successful login response containing a JWT token, the Auth_Manager should store that token in localStorage.

**Validates: Requirements 1.2**

### Property 3: Navigation After Successful Login

For any successful login, the Router should redirect the user to the /dashboard route.

**Validates: Requirements 1.3**

### Property 4: Login Error Display

For any login API error response, the frontend should display the error message to the user.

**Validates: Requirements 1.4**

### Property 5: Submit Button Disabled During Login

For any login form submission, the submit button should be disabled while the API request is in progress.

**Validates: Requirements 1.6**

### Property 6: Protected Route Redirect

For any unauthenticated user attempting to access a protected route, the Router should redirect them to the /login page.

**Validates: Requirements 1.7**

### Property 7: Token Check on App Load

For any application initialization, the Auth_Manager should check localStorage for an existing JWT token.

**Validates: Requirements 2.1**

### Property 8: Session Restoration with Valid Token

For any valid JWT token found in localStorage on app load, the Auth_Manager should restore the user session by fetching user information.

**Validates: Requirements 2.2**

### Property 9: Invalid Token Cleanup

For any expired or invalid JWT token, the Auth_Manager should clear the token from localStorage and redirect to the login page.

**Validates: Requirements 2.3, 2.7, 10.3**

### Property 10: Logout Token Removal

For any logout action, the Auth_Manager should remove the JWT token from localStorage.

**Validates: Requirements 2.4**

### Property 11: Logout API Call

For any logout action, the Auth_Manager should send a POST request to /api/auth/logout.

**Validates: Requirements 2.5**

### Property 12: Navigation After Logout

For any completed logout, the Router should redirect the user to the /login page.

**Validates: Requirements 2.6**

### Property 13: Dashboard User Info Fetch

For any dashboard page load, the API_Client should fetch user information from /api/users/me.

**Validates: Requirements 3.1**

### Property 14: Dashboard User Data Display

For any dashboard with loaded user data, the page should display the user's username, points balance, and bank name.

**Validates: Requirements 3.2, 3.6**

### Property 15: Dashboard Recent Redemptions Fetch

For any dashboard page load, the API_Client should fetch recent redemptions from /api/users/me/redemptions with page=0 and size=5.

**Validates: Requirements 3.3**

### Property 16: Dashboard Redemptions Display

For any dashboard with loaded redemption data, the page should display up to 5 most recent redemptions.

**Validates: Requirements 3.4**

### Property 17: Dashboard Total Redemptions Display

For any dashboard with loaded redemption data, the page should calculate and display the total number of redemptions.

**Validates: Requirements 3.5**

### Property 18: Async Loading Indicators

For any component performing an API request, a loading indicator should be displayed while the request is in progress and removed within 100ms of completion.

**Validates: Requirements 3.8, 4.5, 6.7, 8.8, 11.1, 11.6**

### Property 19: API Error Display

For any failed API request, the frontend should display an error message to the user.

**Validates: Requirements 3.7, 4.6, 6.8, 8.9, 10.2**

### Property 20: Catalog Categories Fetch

For any catalog page load, the API_Client should fetch all categories from /api/categories.

**Validates: Requirements 4.1**

### Property 21: Categories Display as Interactive Elements

For any catalog with loaded categories, the page should display categories as clickable tabs or cards.

**Validates: Requirements 4.2**

### Property 22: Category Selection Items Fetch

For any category selection, the API_Client should fetch items from /api/categories/{id}/items using the selected category ID.

**Validates: Requirements 4.3**

### Property 23: Item Cards Display Required Information

For any catalog with loaded items, each item card should display the item's image, name, description, and points required.

**Validates: Requirements 4.4**

### Property 24: Selected Category Highlight

For any catalog with a selected category, that category should be visually highlighted.

**Validates: Requirements 4.7**

### Property 25: Client-Side Search Filtering

For any search query entered in the catalog, the displayed items should be filtered by name or description without making additional API calls.

**Validates: Requirements 5.2, 5.3**

### Property 26: Filtered Results Count Display

For any active search filter, the catalog should display the count of filtered results.

**Validates: Requirements 5.4**

### Property 27: Search Clear Button

For any catalog with an active search, clicking the clear button should reset the search filter and display all items.

**Validates: Requirements 5.6**

### Property 28: Case-Insensitive Search

For any search query, the filtering should match items regardless of the case of the search text.

**Validates: Requirements 5.7**

### Property 29: Item Card Navigation

For any item card click, the Router should navigate to the item details page at /items/{id}.

**Validates: Requirements 6.1**

### Property 30: Item Details Fetch

For any item details page load, the API_Client should fetch item details from /api/items/{id}.

**Validates: Requirements 6.2**

### Property 31: Item Details Display

For any item details page with loaded data, the page should display the item's image, name, full description, and points required.

**Validates: Requirements 6.3, 6.6**

### Property 32: Redeem Button Disabled for Insufficient Points

For any item details page where the user's points balance is less than the item's point cost, the Redeem button should be disabled.

**Validates: Requirements 6.5**

### Property 33: Redemption Confirmation Dialog Display

For any Redeem button click, the frontend should display a confirmation dialog.

**Validates: Requirements 7.1**

### Property 34: Confirmation Dialog Information Display

For any redemption confirmation dialog, it should show the item name, point cost, and calculated remaining balance after redemption.

**Validates: Requirements 7.2**

### Property 35: Redemption API Call

For any confirmed redemption, the API_Client should send a POST request to /api/redemptions with the item ID.

**Validates: Requirements 7.3**

### Property 36: Redemption Success Feedback

For any successful redemption API response, the frontend should display a success message.

**Validates: Requirements 7.4**

### Property 37: Points Balance Refresh After Redemption

For any successful redemption, the Auth_Manager should refresh the user's points balance by fetching updated user information.

**Validates: Requirements 7.5**

### Property 38: Navigation After Successful Redemption

For any successful redemption, the Router should navigate to the redemption history page at /redemptions.

**Validates: Requirements 7.6**

### Property 39: Redemption Error Display in Dialog

For any failed redemption API request, the error message should be displayed within the confirmation dialog.

**Validates: Requirements 7.7**

### Property 40: Cancel Dialog Without API Call

For any redemption dialog cancellation, the dialog should close without making an API call to /api/redemptions.

**Validates: Requirements 7.8**

### Property 41: Redemption History Fetch

For any redemption history page load, the API_Client should fetch redemptions from /api/users/me/redemptions with the current page and size parameters.

**Validates: Requirements 8.1**

### Property 42: Redemption History Display Format

For any redemption history with loaded data, the page should display redemptions in a table or list format.

**Validates: Requirements 8.2**

### Property 43: Redemption Entry Information Display

For any redemption entry in the history, it should show the transaction ID, item name, points deducted, and redemption date.

**Validates: Requirements 8.3**

### Property 44: Pagination Controls Trigger API Calls

For any pagination control click (next or previous), the API_Client should fetch the corresponding page of redemptions.

**Validates: Requirements 8.4, 8.5, 8.6**

### Property 45: Pagination Information Display

For any redemption history with pagination, the page should display the current page number and total pages.

**Validates: Requirements 8.7**

### Property 46: App Bar User Information Display

For any authenticated page, the app bar should display the user's username and points balance.

**Validates: Requirements 9.3**

### Property 47: Navigation Link Routing

For any navigation link click in the app bar, the Router should navigate to the corresponding page.

**Validates: Requirements 9.5**

### Property 48: Active Navigation Link Highlight

For any authenticated page, the app bar should highlight the navigation link corresponding to the current route.

**Validates: Requirements 9.6**

### Property 49: Responsive Mobile Menu Display

For any viewport width less than 960px, the app bar should display a hamburger menu icon instead of full navigation links.

**Validates: Requirements 9.7**

### Property 50: Mobile Drawer Display

For any hamburger menu click, the frontend should display a mobile navigation drawer.

**Validates: Requirements 9.8**

### Property 51: Mobile Drawer Navigation Options

For any mobile navigation drawer, it should include all navigation links and the logout option.

**Validates: Requirements 9.9**

### Property 52: Error Message Snackbar Display

For any error message, the frontend should display it using a Material-UI Snackbar component.

**Validates: Requirements 10.7**

### Property 53: Error Message Auto-Dismiss

For any error message displayed in a Snackbar, it should automatically dismiss after 6 seconds.

**Validates: Requirements 10.8**

### Property 54: Error Message Manual Dismiss

For any error message displayed in a Snackbar, it should include a close button for manual dismissal.

**Validates: Requirements 10.9**

### Property 55: Loading Indicator Component Types

For any loading state, the frontend should use Material-UI CircularProgress or Skeleton components.

**Validates: Requirements 11.2**

### Property 56: Full Page Loading Display

For any full page load, the frontend should display a centered loading spinner.

**Validates: Requirements 11.3**

### Property 57: Section Loading Skeleton Display

For any section loading within a page, the frontend should display skeleton placeholders matching the content layout.

**Validates: Requirements 11.4**

### Property 58: Responsive Layout Adaptation

For any viewport width, the layout should adapt appropriately: single column below 600px, two columns between 600px-960px, and multi-column at 960px and above.

**Validates: Requirements 12.1, 12.2, 12.3, 12.4**

### Property 59: Item Cards Responsive Layout

For any catalog item grid, cards should stack vertically on mobile (< 600px) and display in a grid on tablet and desktop (>= 600px).

**Validates: Requirements 12.5**

### Property 60: Dashboard Stats Responsive Layout

For any dashboard, stats cards should stack vertically on mobile (< 960px) and display horizontally on desktop (>= 960px).

**Validates: Requirements 12.6**

### Property 61: Table Horizontal Scroll on Mobile

For any redemption history table on mobile (< 600px), the table should scroll horizontally if content exceeds viewport width.

**Validates: Requirements 12.7**

### Property 62: App Bar Responsive Collapse

For any viewport width less than 960px, the app bar should collapse navigation links into a hamburger menu.

**Validates: Requirements 12.8**

### Property 63: Touch Target Minimum Size

For any interactive element on mobile devices, the touch target should be at least 48x48 pixels.

**Validates: Requirements 12.9**

### Property 64: ARIA Labels on Interactive Elements

For any interactive element, it should include appropriate ARIA labels for screen reader accessibility.

**Validates: Requirements 13.1**

### Property 65: Keyboard Navigation Support

For any functionality in the application, it should be accessible via keyboard navigation.

**Validates: Requirements 13.2**

### Property 66: Focus Indicator Visibility

For any element receiving keyboard focus, a clearly visible focus indicator should be displayed.

**Validates: Requirements 13.3, 13.9**

### Property 67: Logical Tab Order

For any page, the tab order should follow a logical sequence through interactive elements.

**Validates: Requirements 13.4**

### Property 68: Form Input Labels

For any form input, it should have an associated label element.

**Validates: Requirements 13.5**

### Property 69: Screen Reader Error Announcements

For any error message, it should be announced to screen readers using appropriate ARIA attributes.

**Validates: Requirements 13.6**

### Property 70: Image Alt Text

For any image, it should include descriptive alt text.

**Validates: Requirements 13.7**

### Property 71: Authorization Header with Token

For any API request when a JWT token exists, the API_Client should include it in the Authorization header as "Bearer {token}".

**Validates: Requirements 14.2**

### Property 72: Content-Type Header

For any API request, the API_Client should set the Content-Type header to "application/json".

**Validates: Requirements 14.3**

### Property 73: API Error Message Extraction

For any failed API request with a response, the API_Client should extract and return the error message from the response body.

**Validates: Requirements 14.4**

### Property 74: Request Timeout Error

For any API request that exceeds 30 seconds, the API_Client should return a timeout error message.

**Validates: Requirements 14.6**

### Property 75: Request and Response Interceptors

For any API client configuration, it should support request and response interceptors for cross-cutting concerns like authentication and error handling.

**Validates: Requirements 14.7**

### Property 76: User Context Accessibility

For any component needing user information, it should be accessible through the Auth Context.

**Validates: Requirements 15.3**

### Property 77: API Response Caching

For any API response, it should be cached in component state to avoid redundant requests for the same data.

**Validates: Requirements 15.5**

### Property 78: Context Update on Points Change

For any change in user points balance, the Auth_Manager should update the context value to reflect the new balance.

**Validates: Requirements 15.6**

### Property 79: Custom Hooks for State Access

For any component accessing shared authentication state, it should use the useAuth custom hook.

**Validates: Requirements 15.7**

### Property 80: Error Boundary Catches Component Errors

For any JavaScript error thrown in a child component, the Error_Boundary should catch the error and prevent app crash.

**Validates: Requirements 17.3**

### Property 81: Error Boundary User-Friendly Display

For any caught error, the Error_Boundary should display a user-friendly error message instead of the raw error.

**Validates: Requirements 17.4**

### Property 82: Error Boundary Reload Functionality

For any error boundary error display, clicking the "Reload Page" button should reload the application.

**Validates: Requirements 17.6**

### Property 83: Error Boundary Console Logging

For any caught error, the Error_Boundary should log error details to the console for debugging.

**Validates: Requirements 17.7**

### Property 84: Route-Based Code Splitting

For any page component, it should be loaded using code splitting (React.lazy) to reduce initial bundle size.

**Validates: Requirements 18.1, 18.2**

### Property 85: Search Input Debouncing

For any search input, changes should be debounced with a 300ms delay before triggering filter operations.

**Validates: Requirements 18.4**

### Property 86: List Virtualization for Large Lists

For any item list displaying more than 50 items, virtualization should be implemented to improve rendering performance.

**Validates: Requirements 18.5**


## Testing Strategy

### Overview

The testing strategy employs a dual approach combining unit tests and property-based tests to ensure comprehensive coverage. Unit tests verify specific examples, edge cases, and integration points, while property-based tests validate universal properties across all inputs.

### Testing Framework Selection

**Unit Testing**:
- **Jest**: Test runner and assertion library
- **React Testing Library**: Component testing with user-centric queries
- **MSW (Mock Service Worker)**: API mocking for integration tests

**Property-Based Testing**:
- **fast-check**: Property-based testing library for JavaScript/TypeScript
- Minimum 100 iterations per property test
- Each test tagged with reference to design document property

### Unit Testing Approach

#### Component Testing

**Focus Areas**:
1. Component rendering with various props
2. User interactions (clicks, form submissions)
3. Conditional rendering based on state
4. Integration with hooks and context
5. Error boundary behavior
6. Accessibility attributes

**Example Unit Tests**:

```javascript
// LoginPage.test.jsx
describe('LoginPage', () => {
  it('should render username and password fields', () => {
    render(<LoginPage />);
    expect(screen.getByLabelText(/username/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/password/i)).toBeInTheDocument();
  });
  
  it('should disable submit button during login', async () => {
    render(<LoginPage />);
    const submitButton = screen.getByRole('button', { name: /login/i });
    
    fireEvent.click(submitButton);
    expect(submitButton).toBeDisabled();
  });
  
  it('should display error message on login failure', async () => {
    server.use(
      rest.post('/api/auth/login', (req, res, ctx) => {
        return res(ctx.status(401), ctx.json({ message: 'Invalid credentials' }));
      })
    );
    
    render(<LoginPage />);
    fireEvent.click(screen.getByRole('button', { name: /login/i }));
    
    expect(await screen.findByText(/invalid credentials/i)).toBeInTheDocument();
  });
});
```

#### Hook Testing

```javascript
// useAuth.test.js
describe('useAuth', () => {
  it('should provide authentication state', () => {
    const { result } = renderHook(() => useAuth(), {
      wrapper: AuthProvider
    });
    
    expect(result.current).toHaveProperty('user');
    expect(result.current).toHaveProperty('isAuthenticated');
    expect(result.current).toHaveProperty('login');
    expect(result.current).toHaveProperty('logout');
  });
  
  it('should update user state after login', async () => {
    const { result } = renderHook(() => useAuth(), {
      wrapper: AuthProvider
    });
    
    await act(async () => {
      await result.current.login('testuser', 'password');
    });
    
    expect(result.current.isAuthenticated).toBe(true);
    expect(result.current.user).toBeTruthy();
  });
});
```

#### Service Testing

```javascript
// authService.test.js
describe('authService', () => {
  it('should call login endpoint with credentials', async () => {
    const credentials = { username: 'test', password: 'pass' };
    
    server.use(
      rest.post('/api/auth/login', (req, res, ctx) => {
        expect(req.body).toEqual(credentials);
        return res(ctx.json({ token: 'fake-token' }));
      })
    );
    
    await authService.login(credentials.username, credentials.password);
  });
});
```

### Property-Based Testing Approach

#### Property Test Configuration

Each property test must:
1. Run minimum 100 iterations
2. Include tag referencing design document property
3. Use fast-check generators for input data
4. Verify property holds for all generated inputs

**Property Test Template**:

```javascript
import fc from 'fast-check';

describe('Property Tests', () => {
  it('Property 28: Case-insensitive search', () => {
    // Feature: react-frontend-material-ui, Property 28: Case-insensitive search
    
    fc.assert(
      fc.property(
        fc.array(fc.record({
          id: fc.integer(),
          name: fc.string(),
          description: fc.string()
        })),
        fc.string(),
        (items, searchQuery) => {
          const lowerQuery = searchQuery.toLowerCase();
          const upperQuery = searchQuery.toUpperCase();
          
          const lowerResults = filterItems(items, lowerQuery);
          const upperResults = filterItems(items, upperQuery);
          
          // Results should be identical regardless of case
          expect(lowerResults).toEqual(upperResults);
        }
      ),
      { numRuns: 100 }
    );
  });
});
```

#### Key Property Tests

**Authentication Properties**:

```javascript
// Property 2: Token Storage After Login
it('Property 2: Token storage after login', () => {
  // Feature: react-frontend-material-ui, Property 2: Token storage after login
  
  fc.assert(
    fc.property(
      fc.record({
        token: fc.string(),
        userId: fc.integer(),
        username: fc.string()
      }),
      (loginResponse) => {
        localStorage.clear();
        
        // Simulate successful login
        handleLoginSuccess(loginResponse);
        
        // Token should be in localStorage
        expect(localStorage.getItem('token')).toBe(loginResponse.token);
      }
    ),
    { numRuns: 100 }
  );
});

// Property 9: Invalid Token Cleanup
it('Property 9: Invalid token cleanup', () => {
  // Feature: react-frontend-material-ui, Property 9: Invalid token cleanup
  
  fc.assert(
    fc.property(
      fc.string(),
      async (invalidToken) => {
        localStorage.setItem('token', invalidToken);
        
        // Mock 401 response
        server.use(
          rest.get('/api/users/me', (req, res, ctx) => {
            return res(ctx.status(401));
          })
        );
        
        await checkAuth();
        
        // Token should be cleared
        expect(localStorage.getItem('token')).toBeNull();
      }
    ),
    { numRuns: 100 }
  );
});
```

**Search and Filter Properties**:

```javascript
// Property 25: Client-Side Search Filtering
it('Property 25: Client-side search filtering', () => {
  // Feature: react-frontend-material-ui, Property 25: Client-side search filtering
  
  fc.assert(
    fc.property(
      fc.array(fc.record({
        id: fc.integer(),
        name: fc.string(),
        description: fc.string()
      })),
      fc.string(),
      (items, query) => {
        const apiCallCount = getApiCallCount();
        
        const filtered = filterItems(items, query);
        
        // No additional API calls should be made
        expect(getApiCallCount()).toBe(apiCallCount);
        
        // All filtered items should match query
        filtered.forEach(item => {
          const matchesName = item.name.toLowerCase().includes(query.toLowerCase());
          const matchesDesc = item.description.toLowerCase().includes(query.toLowerCase());
          expect(matchesName || matchesDesc).toBe(true);
        });
      }
    ),
    { numRuns: 100 }
  );
});

// Property 85: Search Input Debouncing
it('Property 85: Search input debouncing', async () => {
  // Feature: react-frontend-material-ui, Property 85: Search input debouncing
  
  fc.assert(
    fc.asyncProperty(
      fc.array(fc.string(), { minLength: 2, maxLength: 10 }),
      async (searchQueries) => {
        let filterCallCount = 0;
        const mockFilter = jest.fn(() => filterCallCount++);
        
        // Type all queries rapidly
        searchQueries.forEach(query => {
          handleSearchChange(query, mockFilter);
        });
        
        // Wait for debounce
        await new Promise(resolve => setTimeout(resolve, 350));
        
        // Filter should only be called once after debounce
        expect(filterCallCount).toBe(1);
      }
    ),
    { numRuns: 100 }
  );
});
```

**Responsive Layout Properties**:

```javascript
// Property 58: Responsive Layout Adaptation
it('Property 58: Responsive layout adaptation', () => {
  // Feature: react-frontend-material-ui, Property 58: Responsive layout adaptation
  
  fc.assert(
    fc.property(
      fc.integer({ min: 320, max: 2560 }),
      (viewportWidth) => {
        setViewportWidth(viewportWidth);
        
        const { container } = render(<CatalogPage />);
        const grid = container.querySelector('[data-testid="item-grid"]');
        
        if (viewportWidth < 600) {
          expect(grid).toHaveStyle({ gridTemplateColumns: '1fr' });
        } else if (viewportWidth < 960) {
          expect(grid).toHaveStyle({ gridTemplateColumns: 'repeat(2, 1fr)' });
        } else {
          expect(grid).toHaveStyle({ gridTemplateColumns: 'repeat(auto-fill, minmax(300px, 1fr))' });
        }
      }
    ),
    { numRuns: 100 }
  );
});
```

**Error Handling Properties**:

```javascript
// Property 19: API Error Display
it('Property 19: API error display', () => {
  // Feature: react-frontend-material-ui, Property 19: API error display
  
  fc.assert(
    fc.asyncProperty(
      fc.record({
        status: fc.integer({ min: 400, max: 599 }),
        message: fc.string()
      }),
      async (errorResponse) => {
        server.use(
          rest.get('/api/test', (req, res, ctx) => {
            return res(
              ctx.status(errorResponse.status),
              ctx.json({ message: errorResponse.message })
            );
          })
        );
        
        render(<TestComponent />);
        
        // Error message should be displayed
        expect(await screen.findByText(errorResponse.message)).toBeInTheDocument();
      }
    ),
    { numRuns: 100 }
  );
});
```

### Integration Testing

**API Integration Tests**:
- Test complete user flows with mocked API
- Verify request/response handling
- Test error scenarios
- Validate authentication flow

**Example**:
```javascript
describe('Redemption Flow Integration', () => {
  it('should complete full redemption flow', async () => {
    // Setup: Login user
    await loginUser('testuser', 'password');
    
    // Navigate to catalog
    fireEvent.click(screen.getByText(/catalog/i));
    
    // Select item
    const itemCard = await screen.findByText(/wireless headphones/i);
    fireEvent.click(itemCard);
    
    // Click redeem
    const redeemButton = await screen.findByText(/redeem/i);
    fireEvent.click(redeemButton);
    
    // Confirm redemption
    const confirmButton = await screen.findByText(/confirm/i);
    fireEvent.click(confirmButton);
    
    // Verify success and navigation
    expect(await screen.findByText(/redemption successful/i)).toBeInTheDocument();
    expect(window.location.pathname).toBe('/redemptions');
  });
});
```

### Accessibility Testing

**Tools**:
- jest-axe for automated accessibility testing
- Manual keyboard navigation testing
- Screen reader testing (manual)

**Example**:
```javascript
import { axe, toHaveNoViolations } from 'jest-axe';

expect.extend(toHaveNoViolations);

describe('Accessibility', () => {
  it('should have no accessibility violations', async () => {
    const { container } = render(<LoginPage />);
    const results = await axe(container);
    expect(results).toHaveNoViolations();
  });
  
  it('should support keyboard navigation', () => {
    render(<CatalogPage />);
    
    const firstItem = screen.getAllByRole('button')[0];
    firstItem.focus();
    
    expect(document.activeElement).toBe(firstItem);
    
    // Tab to next element
    userEvent.tab();
    expect(document.activeElement).not.toBe(firstItem);
  });
});
```

### Test Coverage Goals

**Minimum Coverage Targets**:
- Overall: 80%
- Critical paths (auth, redemption): 95%
- UI components: 75%
- Utility functions: 90%
- Service layer: 90%

### Continuous Integration

**CI Pipeline**:
1. Run all unit tests
2. Run all property-based tests
3. Generate coverage report
4. Run accessibility tests
5. Build production bundle
6. Run bundle size analysis

**Quality Gates**:
- All tests must pass
- Coverage must meet minimum thresholds
- No accessibility violations
- Bundle size within limits


## Security Considerations

### Authentication Security

**Token Management**:
- JWT tokens stored in localStorage (XSS risk mitigation through CSP)
- Tokens included in Authorization header for all authenticated requests
- Automatic token cleanup on expiration or 401 responses
- No sensitive data stored in tokens (only user ID and username)

**Session Security**:
- Automatic session invalidation on token expiration
- Logout clears all client-side session data
- No password storage in client memory after login

### API Security

**Request Security**:
- HTTPS only in production (enforced by backend)
- CORS headers validated by backend
- No API keys or secrets in frontend code
- All requests authenticated with JWT

**Input Validation**:
- Client-side validation for user inputs
- Server-side validation as primary security layer
- XSS prevention through React's automatic escaping
- No direct HTML injection

### Content Security Policy

**Recommended CSP Headers** (configured on server):
```
Content-Security-Policy: 
  default-src 'self';
  script-src 'self';
  style-src 'self' 'unsafe-inline';
  img-src 'self' data: https:;
  font-src 'self' data:;
  connect-src 'self' http://localhost:8080 https://api.rewardportal.com;
```

### Data Privacy

**Sensitive Data Handling**:
- No passwords stored in state or localStorage
- User data cleared on logout
- No logging of sensitive information
- Minimal data exposure in error messages

## Deployment Configuration

### Environment Variables

**Required Variables**:
```bash
# .env.development
REACT_APP_API_BASE_URL=http://localhost:8080

# .env.production
REACT_APP_API_BASE_URL=https://api.rewardportal.com
```

**Optional Variables**:
```bash
REACT_APP_ENABLE_ANALYTICS=false
REACT_APP_LOG_LEVEL=error
```

### Build Configuration

**Production Build**:
```bash
npm run build
```

**Build Output**:
- Minified JavaScript bundles
- CSS extracted and minified
- Source maps generated
- Assets optimized and hashed
- Service worker for caching (optional)

**Build Optimization**:
- Code splitting by route
- Tree shaking for unused code
- Image optimization
- Gzip compression

### Deployment Options

**Static Hosting**:
- Netlify
- Vercel
- AWS S3 + CloudFront
- GitHub Pages

**Server Deployment**:
- Nginx serving static files
- Apache with mod_rewrite
- Node.js with serve package

**Docker Deployment**:
```dockerfile
FROM node:18-alpine as build
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/build /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

### Nginx Configuration

```nginx
server {
    listen 80;
    server_name localhost;
    root /usr/share/nginx/html;
    index index.html;

    # Gzip compression
    gzip on;
    gzip_types text/plain text/css application/json application/javascript text/xml application/xml application/xml+rss text/javascript;

    # Cache static assets
    location /static/ {
        expires 1y;
        add_header Cache-Control "public, immutable";
    }

    # SPA routing
    location / {
        try_files $uri $uri/ /index.html;
    }

    # Security headers
    add_header X-Frame-Options "SAMEORIGIN" always;
    add_header X-Content-Type-Options "nosniff" always;
    add_header X-XSS-Protection "1; mode=block" always;
}
```

## Development Workflow

### Local Development Setup

**Prerequisites**:
- Node.js 18+ and npm 8+
- Backend API running on localhost:8080

**Setup Steps**:
```bash
# Clone repository
git clone <repository-url>
cd reward-portal-frontend

# Install dependencies
npm install

# Start development server
npm start
```

**Development Server**:
- Runs on http://localhost:3000
- Hot module replacement enabled
- Proxy API requests to backend
- Source maps for debugging

### Code Quality Tools

**ESLint Configuration**:
```json
{
  "extends": [
    "react-app",
    "react-app/jest"
  ],
  "rules": {
    "no-console": "warn",
    "no-unused-vars": "error",
    "react-hooks/exhaustive-deps": "warn"
  }
}
```

**Prettier Configuration**:
```json
{
  "semi": true,
  "trailingComma": "es5",
  "singleQuote": true,
  "printWidth": 100,
  "tabWidth": 2
}
```

**Git Hooks** (using husky):
```json
{
  "husky": {
    "hooks": {
      "pre-commit": "lint-staged",
      "pre-push": "npm test"
    }
  },
  "lint-staged": {
    "*.{js,jsx}": [
      "eslint --fix",
      "prettier --write"
    ]
  }
}
```

### Development Scripts

```json
{
  "scripts": {
    "start": "react-scripts start",
    "build": "react-scripts build",
    "test": "react-scripts test",
    "test:coverage": "react-scripts test --coverage --watchAll=false",
    "test:ci": "CI=true react-scripts test --coverage",
    "eject": "react-scripts eject",
    "lint": "eslint src/**/*.{js,jsx}",
    "lint:fix": "eslint src/**/*.{js,jsx} --fix",
    "format": "prettier --write src/**/*.{js,jsx,css}",
    "analyze": "source-map-explorer 'build/static/js/*.js'"
  }
}
```

## Monitoring and Observability

### Error Tracking

**Recommended Tools**:
- Sentry for error tracking
- LogRocket for session replay
- Google Analytics for usage metrics

**Error Tracking Setup**:
```javascript
import * as Sentry from '@sentry/react';

if (process.env.NODE_ENV === 'production') {
  Sentry.init({
    dsn: process.env.REACT_APP_SENTRY_DSN,
    environment: process.env.NODE_ENV,
    beforeSend(event) {
      // Filter sensitive data
      if (event.request) {
        delete event.request.cookies;
      }
      return event;
    }
  });
}
```

### Performance Monitoring

**Metrics to Track**:
- Page load time
- Time to interactive
- API response times
- Error rates
- User flows completion rates

**Web Vitals**:
```javascript
import { getCLS, getFID, getFCP, getLCP, getTTFB } from 'web-vitals';

function sendToAnalytics(metric) {
  // Send to analytics service
  console.log(metric);
}

getCLS(sendToAnalytics);
getFID(sendToAnalytics);
getFCP(sendToAnalytics);
getLCP(sendToAnalytics);
getTTFB(sendToAnalytics);
```

## Future Enhancements

### Potential Improvements

1. **Progressive Web App (PWA)**:
   - Service worker for offline support
   - Add to home screen capability
   - Push notifications for redemption confirmations

2. **Advanced Features**:
   - Item wishlist functionality
   - Points history tracking
   - Redemption recommendations
   - Social sharing of redemptions

3. **Performance Optimizations**:
   - Image lazy loading with intersection observer
   - Virtual scrolling for large lists
   - Prefetching for anticipated navigation
   - Service worker caching strategies

4. **Accessibility Enhancements**:
   - High contrast mode
   - Font size adjustment
   - Reduced motion support
   - Screen reader optimizations

5. **Internationalization**:
   - Multi-language support
   - Locale-specific formatting
   - RTL language support

6. **Advanced State Management**:
   - Consider Redux or Zustand for complex state
   - Implement optimistic updates
   - Add undo/redo functionality

## Conclusion

This design document provides a comprehensive blueprint for building a modern, accessible, and performant React frontend for the Reward Portal system. The architecture emphasizes:

- **Maintainability**: Clear separation of concerns and modular structure
- **Performance**: Code splitting, lazy loading, and optimization strategies
- **Accessibility**: WCAG 2.1 AA compliance and keyboard navigation
- **Testability**: Comprehensive testing strategy with unit and property-based tests
- **Security**: Proper authentication handling and input validation
- **User Experience**: Responsive design and intuitive navigation

The implementation should follow the iso-functional pattern using only functional components with React hooks, ensuring consistency and leveraging modern React features. All correctness properties defined in this document should be validated through property-based testing to ensure the application behaves correctly across all possible inputs.

