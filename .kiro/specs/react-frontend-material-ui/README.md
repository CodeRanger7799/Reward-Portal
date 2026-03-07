# React Frontend Material-UI Spec

## Overview

This spec defines the implementation of a React frontend that replaces the legacy Struts 2 JSP frontend while maintaining the exact same look and feel.

## Spec Documents

1. **requirements.md** - Functional requirements for the React frontend
2. **design.md** - Technical design including architecture, components, and testing strategy
3. **tasks.md** - Implementation tasks broken down into 20 major phases

## Steering Files (Auto-Included)

These files are automatically included in context when working on React frontend code:

1. **.kiro/steering/react-frontend-as-is-styling.md** - Complete styling specifications from the legacy application
   - Exact color scheme, typography, spacing
   - All component styles (header, cards, buttons, forms, tables)
   - Hover states, focus states, shadows, border-radius values

2. **.kiro/steering/react-frontend-ui-mapping.md** - Page-by-page mapping from legacy JSP to React components
   - Component structure for each page
   - Material-UI components to use
   - Key styling for each element

## Critical Requirements

**The React application MUST match the exact look and feel of the legacy Struts 2 application.**

This includes:
- Same colors (Trust Blue #0066CC, Success Green #28A745, Reward Gold #FFC107, etc.)
- Same fonts (Roboto, Roboto Mono)
- Same spacing, padding, margins
- Same shadows, border-radius values
- Same hover and focus states
- Same layout and component structure

## Technology Stack

- **React 18** - UI library
- **Material-UI v5** - Component library
- **React Router v6** - Routing
- **Axios** - HTTP client
- **Create React App** - Build tool
- **fast-check** - Property-based testing

## Architecture Pattern

- **ISO-FUNCTIONAL**: All components must be functional components using hooks
- **NO class components allowed**
- Use useState, useEffect, useContext, custom hooks

## Getting Started

1. Review the requirements document
2. Review the design document
3. Review the steering files for styling requirements
4. Start implementing tasks from tasks.md
5. Compare each page with the legacy application side-by-side

## Reference Files

- Legacy JSP pages: `src/main/webapp/WEB-INF/views/*.jsp`
- Legacy CSS: `src/main/webapp/css/styles.css`
- Backend API spec: `reward-portal-parent/reward-portal-api/src/main/resources/openapi.yaml`

## Implementation Status

- [x] Requirements phase complete
- [x] Design phase complete
- [x] Tasks phase complete
- [ ] Implementation (ready to start)

## Next Steps

Execute tasks from tasks.md:
- Start with Task 1: Initialize project structure
- Or run all tasks: "run all tasks"
