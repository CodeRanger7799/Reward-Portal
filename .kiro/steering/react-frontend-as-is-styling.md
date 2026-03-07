---
inclusion: fileMatch
fileMatchPattern: 'reward-portal-frontend/**/*'
---

# AS-IS Application Styling Requirements for React Frontend

## CRITICAL REQUIREMENT

The React application MUST match the exact look and feel of the legacy Struts 2 application. This document captures all styling details from the AS-IS application to ensure pixel-perfect replication.

## Color Scheme (from `src/main/webapp/css/styles.css`)

```css
Trust Blue:   #0066CC  /* Primary color, header, buttons, links */
Success Green: #28A745  /* Success states, positive actions */
Reward Gold:  #FFC107  /* Points badges, highlights */
Error Red:    #DC3545  /* Errors, warnings */
Background:   #F8F9FA  /* Page background */
Text:         #212529  /* Primary text */
Border:       #DEE2E6  /* Borders, dividers */
Footer:       #212529  /* Footer background */
Secondary:    #6c757d  /* Secondary buttons, muted text */
```

## Typography

- **Font Family**: 'Roboto', sans-serif
- **Monospace Font**: 'Roboto Mono', monospace (for transaction IDs)
- **Font Weights**: 400 (normal), 700 (bold)
- **Base Font Size**: 16px
- **Line Height**: 1.5

### Heading Sizes
- h1: 2rem (32px), font-weight: 700
- h2: 1.5rem (24px), font-weight: 700
- h3: 1.25rem (20px), font-weight: 700

## Header / Navigation

### Site Header
- Background: `#0066CC` (Trust Blue)
- Height: 60px
- Box Shadow: `0 2px 4px rgba(0,0,0,0.15)`
- Position: sticky, top: 0
- Padding: 0 1.5rem
- Display: flex, justify-content: space-between

### Logo
- Display: flex with 0.5rem gap
- Font Size: 1.1rem
- Font Weight: 700
- Color: white

### Logo Icon
- Width/Height: 36px
- Background: `#FFC107` (Reward Gold)
- Border Radius: 50% (circle)
- Contains: "R" character
- Color: `#212529`
- Font Size: 1rem
- Font Weight: 700

### Navigation Links
- Color: `rgba(255,255,255,0.85)`
- Padding: 0.4rem 0.75rem
- Border Radius: 4px
- Font Size: 0.95rem
- Hover/Active: background `rgba(255,255,255,0.15)`, color white

### Points Badge
- Background: `#FFC107` (Reward Gold)
- Color: `#212529`
- Font Weight: 700
- Font Size: 0.85rem
- Padding: 0.25rem 0.65rem
- Border Radius: 20px

### User Dropdown
- Button Background: `rgba(255,255,255,0.15)`
- Button Border: `1px solid rgba(255,255,255,0.3)`
- Button Padding: 0.35rem 0.75rem
- Dropdown: white background, border `#DEE2E6`, shadow `0 4px 12px rgba(0,0,0,0.12)`

## Main Content

### Site Main
- Max Width: 1200px
- Padding: 2rem 1.5rem
- Margin: 0 auto

### Page Title
- Font Size: 1.75rem
- Font Weight: 700
- Margin Bottom: 1.5rem

## Cards

### Card Base
- Background: white
- Border: `1px solid #DEE2E6`
- Border Radius: 6px
- Padding: 1.5rem
- Box Shadow: `0 1px 3px rgba(0,0,0,0.06)`

### Card Title
- Font Size: 1rem
- Font Weight: 700
- Text Transform: uppercase
- Letter Spacing: 0.05em
- Color: `#0066CC`
- Margin Bottom: 1rem
- Padding Bottom: 0.5rem
- Border Bottom: `2px solid #DEE2E6`

### Card Grid
- Display: grid
- Grid Template Columns: `repeat(auto-fill, minmax(200px, 1fr))`
- Gap: 1rem

### Item Card
- Background: white
- Border: `1px solid #DEE2E6`
- Border Radius: 6px
- Hover: box-shadow `0 4px 12px rgba(0,0,0,0.1)`
- Image Height: 140px
- Padding: 1rem

### Item Card Name
- Font Weight: 700
- Font Size: 0.95rem

### Item Card Points
- Color: `#0066CC`
- Font Weight: 700
- Font Size: 1rem

## Balance Card (Dashboard)

- Background: `linear-gradient(135deg, #0066CC 0%, #004fa3 100%)`
- Color: white
- Border Radius: 8px
- Padding: 2rem
- Text Align: center
- Margin Bottom: 1.5rem

### Balance Label
- Font Size: 0.85rem
- Text Transform: uppercase
- Letter Spacing: 0.1em
- Opacity: 0.85

### Balance Amount
- Font Size: 3rem
- Font Weight: 700
- Color: `#FFC107` (Reward Gold)
- Line Height: 1

### Balance Updated
- Font Size: 0.8rem
- Opacity: 0.75

## Buttons

### Button Base
- Padding: 0.5rem 1.25rem
- Border Radius: 4px
- Font Size: 0.95rem
- Font Weight: 700
- Transition: `background-color 0.15s, opacity 0.15s`
- Text Transform: uppercase (implicit in legacy)

### Button Sizes
- Small: padding `0.3rem 0.75rem`, font-size `0.85rem`
- Large: padding `0.75rem 2rem`, font-size `1.1rem`
- Block: width 100%

### Button Colors
- Primary: bg `#0066CC`, hover `#0055aa`
- Success: bg `#28A745`, hover `#218838`
- Warning: bg `#FFC107`, hover `#e0a800`, text `#212529`
- Danger: bg `#DC3545`, hover `#c82333`
- Secondary: bg `#6c757d`, hover `#5a6268`

### Button Disabled
- Opacity: 0.55
- Cursor: not-allowed
- Pointer Events: none

## Forms

### Form Group
- Margin Bottom: 1.25rem

### Form Label
- Display: block
- Font Weight: 700
- Margin Bottom: 0.35rem
- Font Size: 0.9rem

### Form Control (Input)
- Width: 100%
- Padding: 0.5rem 0.75rem
- Font Size: 1rem
- Border: `1px solid #DEE2E6`
- Border Radius: 4px
- Transition: `border-color 0.15s, box-shadow 0.15s`

### Form Control Focus
- Border Color: `#0066CC`
- Box Shadow: `0 0 0 3px rgba(0,102,204,0.2)`

### Form Card (Login)
- Background: white
- Border: `1px solid #DEE2E6`
- Border Radius: 8px
- Padding: 2rem
- Max Width: 440px
- Box Shadow: `0 2px 8px rgba(0,0,0,0.08)`

## Alerts

### Alert Base
- Padding: 0.85rem 1rem
- Border Radius: 4px
- Margin Bottom: 1rem
- Font Size: 0.95rem
- Border: 1px solid transparent

### Alert Colors
- Danger: bg `#f8d7da`, border `#f5c6cb`, text `#721c24`
- Warning: bg `#fff3cd`, border `#ffeeba`, text `#856404`
- Success: bg `#d4edda`, border `#c3e6cb`, text `#155724`
- Info: bg `#d1ecf1`, border `#bee5eb`, text `#0c5460`

## Tables

### Data Table
- Width: 100%
- Border Collapse: collapse
- Font Size: 0.95rem

### Table Header
- Background: `#0066CC`
- Color: white
- Font Weight: 700
- Padding: 0.75rem 1rem
- Text Align: left

### Table Cell
- Padding: 0.65rem 1rem
- Border Bottom: `1px solid #DEE2E6`

### Table Row Hover
- Background: `#f0f6ff`

## Footer

- Background: `#212529`
- Color: `rgba(255,255,255,0.6)`
- Text Align: center
- Padding: 1rem 1.5rem
- Font Size: 0.85rem

## Login Page

### Login Page Layout
- Min Height: 100vh
- Display: flex, flex-direction: column
- Align Items: center
- Justify Content: center
- Background: `#F8F9FA`
- Padding: 2rem 1rem

### Login Logo Icon
- Width/Height: 56px
- Background: `#0066CC`
- Border Radius: 50%
- Color: `#FFC107`
- Font Size: 1.5rem
- Font Weight: 700
- Contains: "R" character

### Login Title
- Font Size: 1.4rem
- Text Align: center

## Catalog Page

### Category Sidebar
- Width: 200px
- Background: white
- Border: `1px solid #DEE2E6`
- Border Radius: 6px
- Box Shadow: `0 1px 3px rgba(0,0,0,0.06)`

### Category Link
- Padding: 0.65rem 1rem
- Font Size: 0.9rem
- Border Bottom: `1px solid #DEE2E6`
- Hover: background `#f0f6ff`

### Category Active
- Background: `#e8f0fe`
- Color: `#0066CC`
- Font Weight: 700
- Border Left: `3px solid #0066CC`
- Padding Left: calc(1rem - 3px)

### Catalog Grid
- Grid Template Columns: `repeat(3, 1fr)` (3 columns for catalog)

## Item Details Page

### Breadcrumb
- Font Size: 0.9rem
- Color: `#6c757d`
- Separator: `›` with margin `0 0.4rem`

### Category Tag
- Display: inline-block
- Background: `#e8f0fe`
- Color: `#0066CC`
- Font Size: 0.78rem
- Font Weight: 700
- Text Transform: uppercase
- Letter Spacing: 0.05em
- Padding: 0.2rem 0.6rem
- Border Radius: 20px

### Item Image
- Width: 360px (fixed)
- Border Radius: 8px
- Border: `1px solid #DEE2E6`
- Box Shadow: `0 2px 8px rgba(0,0,0,0.08)`

### Points Summary Box
- Card with padding 1.25rem
- Rows with flex justify-between
- Border bottom between rows: `1px solid #DEE2E6`
- Points required: font-size 1.4rem, color `#0066CC`
- Balance: font-size 1.1rem
- After redemption: color `#28A745` (green)
- Points needed: color `#DC3545` (red)

## Redemption Confirmation

### Confirmation Card
- Max Width: 520px
- Margin: 2rem auto
- Padding: 2rem
- Text Align: center

### Emoji Icon
- Font Size: 3rem
- Margin Bottom: 1rem

### Summary Box
- Background: `#f8f9fa`
- Border: `1px solid #DEE2E6`
- Border Radius: 6px
- Padding: 1.25rem
- Text Align: left

## Error Pages

### Error Code
- Font Size: 6rem
- Font Weight: 700
- Color: `#DEE2E6`
- Line Height: 1

### Error Page Layout
- Display: flex, flex-direction: column
- Align Items: center
- Justify Content: center
- Text Align: center
- Padding: 4rem 2rem

## Responsive Breakpoints

- Mobile: < 600px
- Tablet: 600px - 959px
- Desktop: >= 960px

### Mobile Adjustments
- Header: Show hamburger menu below 960px
- Catalog: Single column grid on mobile
- Item cards: Stack vertically
- Tables: Horizontal scroll

## Utility Classes

- `.text-muted`: color `#6c757d`
- `.text-danger`: color `#DC3545`
- `.text-success`: color `#28A745`
- `.text-primary`: color `#0066CC`
- `.mono`: font-family 'Roboto Mono'

## Implementation Notes

1. Use Material-UI theme to override default colors with legacy colors
2. Use `sx` prop or styled components to match exact spacing and sizing
3. Import Google Fonts: Roboto (400, 700) and Roboto Mono
4. Ensure all hover states match legacy (opacity 0.9 or background darkening)
5. Ensure all focus states match legacy (blue outline with rgba shadow)
6. Use exact border-radius values (4px for buttons/inputs, 6px for cards, 8px for special cards, 20px for badges)
7. Match exact padding and margin values from legacy CSS
8. Use exact box-shadow values from legacy CSS
9. Ensure gradient on balance card matches exactly
10. Use emoji placeholders for category icons (🛍️ 🌿 💻 🎁)

## Reference Files

- Legacy CSS: `src/main/webapp/css/styles.css`
- Legacy JSP pages: `src/main/webapp/WEB-INF/views/*.jsp`
- Spec documents: `.kiro/specs/react-frontend-material-ui/`
