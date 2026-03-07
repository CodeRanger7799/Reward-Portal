---
inclusion: fileMatch
fileMatchPattern: 'reward-portal-frontend/**/*'
---

# UI Component Mapping: Legacy JSP to React Components

This document maps the legacy Struts 2 JSP pages to React components, ensuring exact visual replication.

## Common Patterns

### Emoji Placeholders
- Shopping/Voucher: 🛍️
- Lifestyle/Dining/Travel: 🌿
- Electronics/Tech: 💻
- Default: 🎁

### Color Usage
- Primary actions: `#0066CC` (Trust Blue)
- Success/Positive: `#28A745` (Success Green)
- Highlights/Badges: `#FFC107` (Reward Gold)
- Errors/Negative: `#DC3545` (Error Red)
- Muted text: `#6c757d`

### Spacing
- Card padding: 1.5rem
- Form group margin: 1.25rem
- Button padding: 0.5rem 1.25rem (normal), 0.75rem 2rem (large)
- Grid gap: 1rem

### Border Radius
- Buttons/Inputs: 4px
- Cards: 6px
- Special cards (login, item image): 8px
- Badges/Tags: 20px
- Logo icon: 50% (circle)

### Shadows
- Card: `0 1px 3px rgba(0,0,0,0.06)`
- Card hover: `0 4px 12px rgba(0,0,0,0.1)`
- Header: `0 2px 4px rgba(0,0,0,0.15)`
- Dropdown: `0 4px 12px rgba(0,0,0,0.12)`
- Form card: `0 2px 8px rgba(0,0,0,0.08)`

### Focus States
- Border color: `#0066CC`
- Box shadow: `0 0 0 3px rgba(0,102,204,0.2)`

### Hover States
- Buttons: opacity 0.9 or background color darkening
- Cards: shadow increase
- Links: underline
- Nav items: background `rgba(255,255,255,0.15)`

## Page-by-Page Component Mapping

### 1. Login Page (`login.jsp` → `LoginPage.jsx`)

**Key Elements:**
- Logo icon: 56px circle, `#0066CC` background, `#FFC107` text, contains "R"
- Form card: max-width 440px, padding 2rem, border-radius 8px
- Button: uppercase text, `#0066CC` background, full width, large size
- Alert messages for errors and warnings
- Footer links: "Forgot Password?" | "Contact Support"

**Material-UI Components:**
- `TextField` for username and password
- `Button` for submit
- `Alert` for error messages
- `Box` for layout containers
- `Typography` for headings and text

### 2. Header (`header.jsp` → `AppBar.jsx`, `NavigationMenu.jsx`, `UserMenu.jsx`, `MobileDrawer.jsx`)

**Key Elements:**
- Header: `#0066CC` background, 60px height, sticky position
- Logo icon: 36px circle, `#FFC107` background, contains "R"
- Nav links: `rgba(255,255,255,0.85)`, active state with `rgba(255,255,255,0.15)` background
- Points badge: `#FFC107` background, `#212529` text, 20px border-radius
- User dropdown: white background, border `#DEE2E6`, shadow

**Material-UI Components:**
- `AppBar` for header
- `Toolbar` for header content
- `Button` or `Link` for navigation
- `Menu` and `MenuItem` for user dropdown
- `Drawer` for mobile menu
- `IconButton` for hamburger menu

### 3. Dashboard (`dashboard.jsp` → `DashboardPage.jsx`)

**Key Elements:**
- Welcome message with username
- Balance card: linear gradient `#0066CC` to `#004fa3`, gold amount (3rem, `#FFC107`)
- Category cards: grid layout, emoji placeholders, browse buttons
- Recent redemptions table: `#0066CC` header, white text, hover `#f0f6ff`
- Points deducted: `#DC3545` color with minus sign
- Transaction IDs: Roboto Mono font

**Material-UI Components:**
- `Card` and `CardContent` for sections
- `Grid` for responsive layout
- `Table`, `TableHead`, `TableBody`, `TableRow`, `TableCell` for redemptions
- `Typography` for text
- `Button` for browse buttons

### 4. Catalog (`catalog.jsp` → `CatalogPage.jsx`)

**Key Elements:**
- Two-column layout: 200px sidebar + flex main content
- Sidebar: white background, border `#DEE2E6`, category list
- Active category: `#e8f0fe` background, `#0066CC` text, 3px left border
- Item grid: 3 columns on desktop, 2 on tablet, 1 on mobile
- Item cards: 140px image height, hover shadow
- Item points: `#0066CC` color, font-weight 700

**Material-UI Components:**
- `Box` or `Grid` for two-column layout
- `List` and `ListItem` for category sidebar (or custom nav)
- `Card` for item cards
- `CardMedia` for images
- `CardContent` for item details
- `Button` for view buttons

### 5. Item Details (`item-detail.jsp` → `ItemDetailsPage.jsx`)

**Key Elements:**
- Breadcrumb: font-size 0.9rem, color `#6c757d`, separator `›`
- Category tag: `#e8f0fe` background, `#0066CC` text, 20px border-radius, uppercase
- Image: 360px fixed width, border-radius 8px, shadow
- Points summary: card with flex rows, border-bottom between rows
- Points required: font-size 1.4rem, color `#0066CC`
- After redemption: color `#28A745` (green)
- Points needed: color `#DC3545` (red)
- Redeem button: `#28A745` background, full width, large size

**Material-UI Components:**
- `Breadcrumbs` for navigation
- `Chip` for category tag
- `Box` or `Grid` for two-column layout
- `Card` for points summary
- `Button` for redeem button
- `Dialog` for redemption confirmation

### 6. Redemption Confirmation (`redemption-confirm.jsp` → `RedemptionDialog.jsx`)

**Key Elements:**
- Dialog max-width: 520px
- Emoji: 3rem font-size (🎁)
- Summary box: `#f8f9fa` background, `#DEE2E6` border, 6px border-radius
- Points to deduct: `#DC3545` color with minus sign
- Balance after: `#28A745` color (green)
- Confirm button: `#28A745` background, full width, large
- Cancel button: `#6c757d` background, full width

**Material-UI Components:**
- `Dialog` for modal
- `DialogTitle` for heading
- `DialogContent` for content
- `DialogActions` for buttons
- `Box` for summary box
- `Button` for confirm and cancel

### 7. Redemption History (`history.jsp` → `RedemptionHistoryPage.jsx`)

**Key Elements:**
- Page title: font-size 1.75rem, font-weight 700
- Table header: `#0066CC` background, white text, 0.75rem padding
- Table cell: 0.65rem padding, border-bottom `#DEE2E6`
- Row hover: `#f0f6ff` background
- Transaction ID: Roboto Mono font, 0.8rem size
- Points deducted: `#DC3545` color with minus sign
- Pagination: centered, gap 0.25rem, border `#DEE2E6`, active `#0066CC`

**Material-UI Components:**
- `Table`, `TableHead`, `TableBody`, `TableRow`, `TableCell`
- `TableContainer` for responsive wrapper
- `Pagination` for page navigation
- `Typography` for title and text

### 8. Footer (`footer.jsp` → `Footer.jsx`)

**Key Elements:**
- Background: `#212529`
- Color: `rgba(255,255,255,0.6)`
- Text align: center
- Padding: 1rem 1.5rem
- Font size: 0.85rem

**Material-UI Components:**
- `Box` for footer container
- `Typography` for copyright text

### 9. 404 Page (`404.jsp` → `NotFoundPage.jsx`)

**Key Elements:**
- Error code: 6rem font-size, `#DEE2E6` color, font-weight 700
- Centered: flex column, align center, justify center
- Padding: 4rem 2rem
- Button: `#0066CC` background

**Material-UI Components:**
- `Box` for centered layout
- `Typography` for error code and message
- `Button` for return home link

## Implementation Checklist

- [ ] Import Google Fonts: Roboto (400, 700) and Roboto Mono
- [ ] Configure Material-UI theme with exact legacy colors
- [ ] Override Material-UI component styles to match legacy
- [ ] Use `sx` prop for component-specific styling
- [ ] Match exact spacing (padding, margin) from legacy
- [ ] Match exact border-radius values
- [ ] Match exact box-shadow values
- [ ] Match exact font sizes and weights
- [ ] Implement hover states exactly as legacy
- [ ] Implement focus states exactly as legacy
- [ ] Use emoji placeholders for category icons
- [ ] Ensure responsive breakpoints match (960px for mobile)
- [ ] Test all pages side-by-side with legacy application

## Reference Files

- Legacy JSP pages: `src/main/webapp/WEB-INF/views/*.jsp`
- Legacy CSS: `src/main/webapp/css/styles.css`
- Styling requirements: `.kiro/steering/react-frontend-as-is-styling.md`
