# Implementation Plan: React Frontend with Material-UI

## Overview

This implementation plan breaks down the React frontend development into discrete, manageable tasks. The application will be built using React 18, Material-UI v5, and React Router v6, following the iso-functional pattern with only functional components. Each task builds incrementally on previous work, with testing integrated throughout to catch errors early.

**CRITICAL**: This React application must match the exact look and feel of the legacy Struts 2 application. Reference documents:
- `.kiro/steering/react-frontend-as-is-styling.md` - Complete styling specifications (colors, fonts, spacing, shadows)
- `.kiro/steering/react-frontend-ui-mapping.md` - Page-by-page mapping from legacy JSP to React components
- Legacy source files: `src/main/webapp/WEB-INF/views/*.jsp` and `src/main/webapp/css/styles.css`

These steering files will be automatically included in context when working on React frontend files.

## Tasks

- [ ] 1. Initialize project structure and core configuration
  - Use Create React App to bootstrap the project in `reward-portal-frontend/` directory
  - Install dependencies: Material-UI v5, React Router v6, Axios, fast-check (for testing)
  - Create folder structure: components/, pages/, contexts/, hooks/, services/, utils/, theme/
  - Set up environment variables (.env.development, .env.production, .env.example)
  - Configure ESLint and Prettier for code quality
  - _Requirements: 16.1-16.9, 19.1, 20.1-20.8_

- [ ] 2. Create Material-UI theme and base layout
  - [ ] 2.1 Implement Material-UI theme configuration
    - **CRITICAL**: Match exact styling from AS-IS application (see `.kiro/steering/react-frontend-as-is-styling.md`)
    - Create theme.js with legacy colors: Trust Blue (#0066CC), Success Green (#28A745), Reward Gold (#FFC107), Error Red (#DC3545)
    - Use Roboto font family (400, 700 weights) and Roboto Mono for transaction IDs
    - Define component style overrides for Button, Card, TextField, AppBar to match legacy styles
    - Configure responsive breakpoints (xs: 0, sm: 600, md: 960, lg: 1280, xl: 1920)
    - Match exact border-radius, padding, shadows, and hover states from legacy CSS
    - _Requirements: 19.1-19.7_
    - _Reference: `.kiro/steering/react-frontend-as-is-styling.md`_
  
  - [ ] 2.2 Create ErrorBoundary component
    - Implement class component with getDerivedStateFromError and componentDidCatch
    - Display user-friendly error message with reload button
    - Log errors to console for debugging
    - _Requirements: 17.1-17.7_
  
  - [ ] 2.3 Set up App root component
    - Wrap app with ErrorBoundary, ThemeProvider, and CssBaseline
    - Configure basic routing structure with React Router v6
    - _Requirements: 17.1, 19.3_

- [ ] 3. Implement API client and service layer
  - [ ] 3.1 Create Axios API client with interceptors
    - Configure base URL from environment variables (http://localhost:8080)
    - Add request interceptor to include JWT token in Authorization header
    - Add response interceptor for error handling (401, 400, 403, 404, 500, network errors)
    - Implement 30-second timeout with timeout error handling
    - _Requirements: 14.1-14.7, 10.1-10.6_
  
  - [ ] 3.2 Implement authentication service
    - Create authService.js with login() and logout() methods
    - Both methods call appropriate API endpoints
    - _Requirements: 1.1, 2.5_
  
  - [ ] 3.3 Implement catalog service
    - Create catalogService.js with getCategories(), getItemsByCategory(), getItemById()
    - All methods use the configured Axios client
    - _Requirements: 4.1, 4.3, 6.2_
  
  - [ ] 3.4 Implement user service
    - Create userService.js with getUserInfo() and getRedemptionHistory(page, size)
    - _Requirements: 3.1, 3.3, 8.1_
  
  - [ ] 3.5 Implement redemption service
    - Create redemptionService.js with redeemItem(itemId)
    - _Requirements: 7.3_

- [ ] 4. Create authentication context and hooks
  - [ ] 4.1 Implement AuthContext and AuthProvider
    - Create context with user, token, isAuthenticated, loading state
    - Implement login(username, password) method that stores token in localStorage
    - Implement logout() method that clears token and calls logout API
    - Implement refreshUser() method to fetch updated user info
    - Implement checkAuth() on mount to restore session from localStorage
    - Handle 401 responses by clearing session and redirecting to login
    - _Requirements: 1.1-1.4, 2.1-2.7, 15.1-15.7_
  
  - [ ] 4.2 Create useAuth custom hook
    - Export hook that accesses AuthContext
    - Throw error if used outside AuthProvider
    - _Requirements: 15.7_
  
  - [ ]* 4.3 Write property tests for authentication
    - **Property 2: Token Storage After Login**
    - **Validates: Requirements 1.2**
    - **Property 7: Token Check on App Load**
    - **Validates: Requirements 2.1**
    - **Property 9: Invalid Token Cleanup**
    - **Validates: Requirements 2.3, 2.7, 10.3**

- [ ] 5. Implement utility hooks
  - [ ] 5.1 Create useDebounce hook
    - Implement debouncing with configurable delay
    - Return debounced value after delay
    - _Requirements: 18.4_
  
  - [ ] 5.2 Create useApi hook (optional)
    - Provide data, loading, error state and execute function
    - Simplify API call patterns in components
    - _Requirements: 15.5_

- [ ] 6. Build common UI components
  - [ ] 6.1 Create LoadingSpinner component
    - Display centered CircularProgress for full-page loading
    - _Requirements: 11.2, 11.3_
  
  - [ ] 6.2 Create ErrorMessage component
    - Display error message in Paper with error icon
    - Include optional retry button
    - _Requirements: 10.7_
  
  - [ ] 6.3 Create ProtectedRoute component
    - Check authentication status from useAuth
    - Show loading spinner while checking auth
    - Redirect to /login if not authenticated, otherwise render Outlet
    - _Requirements: 1.7_

- [ ] 7. Implement login page
  - [ ] 7.1 Create LoginPage component
    - Build form with username and password TextField components
    - Implement form submission with login() from useAuth
    - Disable submit button during API call
    - Display error messages using Alert component
    - Navigate to /dashboard on successful login
    - _Requirements: 1.1-1.7_
  
  - [ ]* 7.2 Write unit tests for LoginPage
    - Test form rendering, submission, error display, button disabled state
    - _Requirements: 1.1-1.7_
  
  - [ ]* 7.3 Write property tests for login flow
    - **Property 1: Login API Call**
    - **Validates: Requirements 1.1**
    - **Property 3: Navigation After Successful Login**
    - **Validates: Requirements 1.3**
    - **Property 5: Submit Button Disabled During Login**
    - **Validates: Requirements 1.6**

- [ ] 8. Build app layout and navigation
  - [ ] 8.1 Create AppBar component
    - Display logo/title, navigation links (desktop), user info, user menu button
    - Show hamburger menu button on mobile (< 960px)
    - Display user's points balance from useAuth
    - _Requirements: 9.1-9.4, 9.7_
  
  - [ ] 8.2 Create NavigationMenu component
    - Render navigation buttons for Dashboard, Catalog, History
    - Highlight active route using useLocation
    - Hide on mobile (display: none below md breakpoint)
    - _Requirements: 9.2, 9.5, 9.6_
  
  - [ ] 8.3 Create UserMenu component
    - Display user info and logout option in Menu component
    - Call logout() from useAuth on logout click
    - _Requirements: 9.4_
  
  - [ ] 8.4 Create MobileDrawer component
    - Display Drawer with navigation links and logout button
    - Include user info header
    - _Requirements: 9.7-9.9_
  
  - [ ] 8.5 Create AppLayout component
    - Combine AppBar, MobileDrawer, and main content area
    - Manage mobile drawer open/close state
    - Render Outlet for nested routes
    - _Requirements: 9.1-9.9_
  
  - [ ]* 8.6 Write property tests for navigation
    - **Property 47: Navigation Link Routing**
    - **Validates: Requirements 9.5**
    - **Property 49: Responsive Mobile Menu Display**
    - **Validates: Requirements 9.7**

- [ ] 9. Checkpoint - Ensure authentication and navigation work
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 10. Implement dashboard page
  - [ ] 10.1 Create UserInfoCard component
    - Display username and bank name from user object
    - Use Card, CardContent, Typography components
    - _Requirements: 3.2_
  
  - [ ] 10.2 Create PointsBalanceCard component
    - Display points balance prominently
    - Use Card with large Typography variant
    - _Requirements: 3.6_
  
  - [ ] 10.3 Create RecentRedemptionsCard component
    - Display list of recent redemptions (up to 5)
    - Show item name, points deducted, date for each
    - Handle empty state with "No redemptions yet" message
    - _Requirements: 3.4, 3.5_
  
  - [ ] 10.4 Create DashboardPage component
    - Fetch user info and recent redemptions in parallel on mount
    - Display loading skeletons while fetching
    - Render UserInfoCard, PointsBalanceCard, RecentRedemptionsCard in responsive Grid
    - Handle errors with ErrorMessage component
    - _Requirements: 3.1-3.8_
  
  - [ ]* 10.5 Write property tests for dashboard
    - **Property 13: Dashboard User Info Fetch**
    - **Validates: Requirements 3.1**
    - **Property 15: Dashboard Recent Redemptions Fetch**
    - **Validates: Requirements 3.3**
    - **Property 18: Async Loading Indicators**
    - **Validates: Requirements 3.8, 11.1, 11.6**

- [ ] 11. Build catalog browsing functionality
  - [ ] 11.1 Create CategoryTabs component
    - Display categories as Material-UI Tabs
    - Highlight selected category
    - Call onChange handler when category clicked
    - _Requirements: 4.2, 4.7_
  
  - [ ] 11.2 Create SearchBar component
    - Render TextField with search icon
    - Display result count
    - Include clear button to reset search
    - _Requirements: 5.1, 5.4, 5.6_
  
  - [ ] 11.3 Create ItemCard component
    - Display item image, name, description snippet, points required
    - Show availability status with Chip
    - Navigate to item details on click
    - Add hover effect for better UX
    - _Requirements: 4.4_
  
  - [ ] 11.4 Create ItemGrid component
    - Render items in responsive Grid (1 col mobile, 2 col tablet, 3-4 col desktop)
    - Handle empty state with "No items available" message
    - _Requirements: 4.8, 12.5_
  
  - [ ] 11.5 Create CatalogPage component
    - Fetch categories on mount, auto-select first category
    - Fetch items when selected category changes
    - Implement client-side search filtering with useDebounce (300ms)
    - Filter items by name or description (case-insensitive)
    - Display loading states and errors appropriately
    - _Requirements: 4.1-4.8, 5.1-5.7_
  
  - [ ]* 11.6 Write property tests for catalog
    - **Property 20: Catalog Categories Fetch**
    - **Validates: Requirements 4.1**
    - **Property 25: Client-Side Search Filtering**
    - **Validates: Requirements 5.2, 5.3**
    - **Property 28: Case-Insensitive Search**
    - **Validates: Requirements 5.7**
    - **Property 85: Search Input Debouncing**
    - **Validates: Requirements 18.4**

- [ ] 12. Implement item details and redemption
  - [ ] 12.1 Create ItemImage component
    - Display item image with lazy loading
    - Show skeleton placeholder while loading
    - Handle missing images with placeholder
    - _Requirements: 6.3_
  
  - [ ] 12.2 Create ItemInfo component
    - Display item name, description, category, points required
    - Show user's current points balance
    - _Requirements: 6.3, 6.6_
  
  - [ ] 12.3 Create RedemptionDialog component
    - Display confirmation dialog with item details
    - Show points breakdown: required, current, remaining
    - Color remaining balance (green if positive)
    - Disable confirm button during redemption
    - Display errors within dialog
    - _Requirements: 7.1, 7.2, 7.7_
  
  - [ ] 12.4 Create ItemDetailsPage component
    - Fetch item details using ID from useParams
    - Display ItemImage and ItemInfo in two-column layout (responsive)
    - Show Redeem button, disabled if insufficient points or unavailable
    - Open RedemptionDialog on button click
    - Handle redemption: call API, refresh user, navigate to /redemptions
    - Handle errors and loading states
    - _Requirements: 6.1-6.8, 7.1-7.8_
  
  - [ ]* 12.5 Write property tests for redemption
    - **Property 32: Redeem Button Disabled for Insufficient Points**
    - **Validates: Requirements 6.5**
    - **Property 35: Redemption API Call**
    - **Validates: Requirements 7.3**
    - **Property 37: Points Balance Refresh After Redemption**
    - **Validates: Requirements 7.5**
    - **Property 40: Cancel Dialog Without API Call**
    - **Validates: Requirements 7.8**

- [ ] 13. Build redemption history page
  - [ ] 13.1 Create RedemptionTable component
    - Display redemptions in Material-UI Table
    - Columns: Transaction ID, Item Name, Points Deducted, Date
    - Format dates using toLocaleDateString()
    - Enable horizontal scroll on mobile
    - _Requirements: 8.2, 8.3, 12.7_
  
  - [ ] 13.2 Create RedemptionHistoryPage component
    - Fetch redemptions with pagination (page state, size=10)
    - Display total redemptions count
    - Render RedemptionTable with data
    - Add Material-UI Pagination component
    - Handle page changes by updating state and fetching new data
    - Show loading states and handle errors
    - Display "No redemptions yet" for empty state
    - _Requirements: 8.1-8.10_
  
  - [ ]* 13.3 Write property tests for redemption history
    - **Property 41: Redemption History Fetch**
    - **Validates: Requirements 8.1**
    - **Property 44: Pagination Controls Trigger API Calls**
    - **Validates: Requirements 8.4, 8.5, 8.6**

- [ ] 14. Checkpoint - Ensure all pages and flows work
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 15. Implement responsive design and accessibility
  - [ ] 15.1 Add responsive breakpoints to all components
    - Verify Grid components use xs, sm, md, lg, xl props correctly
    - Test layouts at 320px, 600px, 960px, 1280px widths
    - Ensure mobile drawer appears below 960px
    - _Requirements: 12.1-12.9_
  
  - [ ] 15.2 Add ARIA labels and accessibility attributes
    - Add aria-label to all interactive elements without visible text
    - Ensure all form inputs have associated labels
    - Add alt text to all images
    - Verify focus indicators are visible
    - Test keyboard navigation (tab order, enter/space activation)
    - _Requirements: 13.1-13.9_
  
  - [ ] 15.3 Ensure touch targets meet minimum size
    - Verify all buttons and interactive elements are at least 48x48px on mobile
    - _Requirements: 12.9_
  
  - [ ]* 15.4 Write property tests for responsive design
    - **Property 58: Responsive Layout Adaptation**
    - **Validates: Requirements 12.1-12.4**
    - **Property 63: Touch Target Minimum Size**
    - **Validates: Requirements 12.9**

- [ ] 16. Add error handling and loading states
  - [ ] 16.1 Create ErrorSnackbar component
    - Display errors using Snackbar with Alert
    - Auto-dismiss after 6 seconds
    - Include close button for manual dismissal
    - Position at top center
    - _Requirements: 10.7-10.9_
  
  - [ ] 16.2 Add error handling to all pages
    - Integrate ErrorSnackbar into pages that make API calls
    - Display appropriate error messages based on status codes
    - _Requirements: 10.1-10.9_
  
  - [ ] 16.3 Add skeleton loaders for content sections
    - Use Skeleton components for dashboard cards, item cards, table rows
    - Match skeleton layout to actual content
    - _Requirements: 11.4_
  
  - [ ]* 16.4 Write property tests for error handling
    - **Property 19: API Error Display**
    - **Validates: Requirements 3.7, 4.6, 6.8, 8.9, 10.2**
    - **Property 52: Error Message Snackbar Display**
    - **Validates: Requirements 10.7**
    - **Property 53: Error Message Auto-Dismiss**
    - **Validates: Requirements 10.8**

- [ ] 17. Implement performance optimizations
  - [ ] 17.1 Add route-based code splitting
    - Wrap page components with React.lazy()
    - Add Suspense with LoadingSpinner fallback
    - _Requirements: 18.1, 18.2_
  
  - [ ] 17.2 Add React.memo to frequently rendered components
    - Memoize ItemCard, RedemptionTable row components
    - Use useMemo for filtered/computed values
    - Use useCallback for event handlers passed as props
    - _Requirements: 15.4_
  
  - [ ] 17.3 Optimize Material-UI imports
    - Ensure all imports use specific component imports (not barrel imports)
    - Example: `import Button from '@mui/material/Button'`
    - _Requirements: 18.6_
  
  - [ ]* 17.4 Write property tests for performance
    - **Property 84: Route-Based Code Splitting**
    - **Validates: Requirements 18.1, 18.2**

- [ ] 18. Create 404 page and finalize routing
  - [ ] 18.1 Create NotFoundPage component
    - Display 404 message with link back to dashboard
    - _Requirements: Routing structure_
  
  - [ ] 18.2 Wire up all routes in App.jsx
    - Configure public route: /login
    - Configure protected routes with AppLayout: /, /dashboard, /catalog, /items/:id, /redemptions
    - Add catch-all route for 404
    - Add redirect from / to /dashboard
    - _Requirements: 1.7, 9.1_

- [ ] 19. Add final polish and documentation
  - [ ] 19.1 Create README.md
    - Document setup instructions, available scripts, environment variables
    - Include development and build instructions
    - _Requirements: 20.8_
  
  - [ ] 19.2 Verify all environment variables are documented
    - Ensure .env.example includes all required variables
    - _Requirements: 20.6_
  
  - [ ] 19.3 Run final accessibility audit
    - Use jest-axe to check for violations
    - Manually test keyboard navigation
    - _Requirements: 13.1-13.9_
  
  - [ ] 19.4 Run bundle size analysis
    - Use webpack-bundle-analyzer or source-map-explorer
    - Verify bundle size is reasonable
    - _Requirements: 18.6_

- [ ] 20. Final checkpoint - Complete testing and validation
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- **CRITICAL**: The React application MUST match the exact look and feel of the legacy Struts 2 application
- See `.kiro/steering/react-frontend-as-is-styling.md` for complete styling specifications from the legacy application
- See `.kiro/steering/react-frontend-ui-mapping.md` for page-by-page component mapping
- All colors, fonts, spacing, shadows, and visual elements must match the legacy CSS exactly
- These steering files will be automatically included in context when working on React frontend files
- Tasks marked with `*` are optional testing tasks and can be skipped for faster MVP delivery
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation throughout development
- Property tests validate universal correctness properties from the design document
- Unit tests validate specific examples and edge cases
- The implementation uses JavaScript/JSX with React functional components only (iso-functional pattern)
- All API calls should include proper error handling and loading states
- Responsive design should be tested at multiple breakpoints
- Accessibility should be verified with keyboard navigation and screen readers
