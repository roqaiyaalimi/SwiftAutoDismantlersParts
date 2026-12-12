
# Swift Auto Parts & Dismantlers

### Native Android Development | Automotive Marketplace | Database Management

![Kotlin](https://img.shields.io/badge/Kotlin-Programming-purple)
![Android](https://img.shields.io/badge/Android-Mobile-green)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-UI-blue)
![Room](https://img.shields.io/badge/Room-Database-orange)
![SQLite](https://img.shields.io/badge/SQLite-Storage-blue)
![Coroutines](https://img.shields.io/badge/Coroutines-Asynchronous-purple)

## Project Overview

SwiftAutoDismantlersParts is a native Android automotive marketplace and inventory management prototype developed for Swift Auto Parts & Dismantlers Limited.

The application addresses a practical business requirement by providing customers with an interface for finding used automotive parts, managing shopping carts, requesting vehicle quotations and contacting the business.

It also provides business owners with inventory management functionality, including adding, viewing, updating and deleting automotive parts through a persistent local database.

| Category | Details |
|---|---|
| Project Type | Individual Academic and Business Application Prototype |
| University | Massey University |
| Course | Mobile Application Development |
| Year | 2026 |
| Programming Language | Kotlin |
| Development Environment | Android Studio |
| Database | Room / SQLite |
| Minimum Android API | 35 |
| Target Android API | 36 |
| Compile SDK | 37 |

## Business Objectives

- Simplify the process of finding used automotive parts.
- Provide customers with an accessible mobile interface.
- Support vehicle quotation requests.
- Improve local automotive inventory management.
- Provide a foundation for future e-commerce functionality.
- Reduce reliance on manual inventory records.

## Key Features

### Customer Functionality

- Automotive marketplace home screen.
- Vehicle manufacturer selection.
- Three-stage automotive parts search.
- Search by part name, vehicle make, model and year.
- Dynamic vehicle model selection.
- Available-stock filtering.
- Search results with pricing and availability.
- Shopping cart management.
- Quantity adjustment and item removal.
- Automatic subtotal and total calculations.
- Stock-based cart quantity restrictions.
- Vehicle quotation request form.
- Email-based quotation request preparation.
- Direct telephone integration.
- Email and map application integration.

### Business Owner Functionality

- Prototype password-based owner access.
- Add new automotive parts.
- View existing inventory.
- Edit automotive part information.
- Update prices and quantities.
- Delete inventory records.
- Display in-stock and sold-out status.
- Persistent local database storage.
- Inventory input validation.
- Reactive inventory updates.

## Technology Stack

| Technology | Purpose |
|---|---|
| Kotlin | Application logic |
| Jetpack Compose | Declarative user interface |
| Material Design 3 | UI components and styling |
| Room Database | Local database abstraction |
| SQLite | Persistent relational storage |
| SQL | Database queries and operations |
| Kotlin Flow | Reactive inventory data |
| Kotlin Coroutines | Asynchronous operations |
| Dispatchers.IO | Background database operations |
| Compose State | Reactive UI state management |
| Android Intents | Phone, email and map integration |
| Activity Result API | Runtime permission management |
| KSP | Room code generation |
| Gradle Kotlin DSL | Build configuration |
| Android Studio | Application development |

## Application Architecture

```mermaid
flowchart TD
    A[Android Application] --> B[Jetpack Compose UI]
    B --> C[Customer Interface]
    B --> D[Owner Interface]

    C --> E[Parts Search]
    C --> F[Shopping Cart]
    C --> G[Quotation Form]
    C --> H[Contact Screen]

    D --> I[Add Inventory]
    D --> J[Manage Inventory]

    E --> K[CarPartDao]
    I --> K
    J --> K

    K --> L[Room Database]
    L --> M[(SQLite Database)]

    G --> N[Email Application]
    H --> O[Phone Email and Maps]
```

## Database Design

The application uses Room Database to provide persistent local storage for automotive inventory.

### Entity Relationship Structure

```mermaid
erDiagram
    CAR_PART {
        long id PK
        string name
        string make
        string model
        string year
        int price
        int quantity
    }
```

### Database Components

| Component | Responsibility |
|---|---|
| CarPart | Automotive inventory entity |
| CarPartDao | Database access and CRUD operations |
| CarPartDatabase | Room database configuration and instance management |
| SQLite | Persistent local data storage |

### Database Operations

| Operation | Implementation |
|---|---|
| Create | Insert new automotive parts |
| Read | Retrieve inventory using Kotlin Flow |
| Update | Modify existing inventory records |
| Delete | Remove inventory records using their unique ID |

Each automotive part has an automatically generated primary key.

## Technical Implementation

### 1. Local Database Management

Implemented a Room database containing automotive inventory records.

The database stores:

- Unique part identifier.
- Part name.
- Vehicle manufacturer.
- Vehicle model.
- Manufacturing year.
- Price.
- Available quantity.

Implemented SQL-based retrieval, update and deletion operations through the Data Access Object.

A shared database instance is maintained using a singleton implementation with synchronized initialization.

### 2. Reactive Data Management

Used Kotlin Flow to observe inventory records.

Compose collectAsState converts database updates into observable UI state, allowing inventory screens to respond to changes in stored data.

### 3. Asynchronous Programming

Implemented Kotlin Coroutines and Dispatchers.IO for inventory insertion, update and deletion operations.

This separates database write operations from the main UI thread.

### 4. Automotive Parts Search

Implemented a three-stage search workflow:

1. Enter the required automotive part.
2. Select vehicle make, model and manufacturing year.
3. Display matching available parts.

Search logic supports case-insensitive part-name matching, vehicle-specific filtering and available-stock filtering.

Vehicle model options change according to the selected manufacturer.

### 5. Shopping Cart Management

Implemented a shared observable shopping cart using SnapshotStateList.

The cart supports:

- Adding automotive parts.
- Increasing and decreasing quantities.
- Removing items.
- Calculating item subtotals.
- Calculating the overall cart total.
- Restricting quantities according to recorded stock.

Cart data is maintained in application memory.

### 6. Inventory Management

Implemented owner-facing interfaces for creating and maintaining automotive inventory.

The owner can modify part information, prices and available quantities.

Inventory records are stored persistently using Room Database.

### 7. Input Validation

Implemented validation for inventory creation and modification.

Validation includes:

- Required automotive part information.
- Numeric price and quantity conversion.
- Non-negative prices.
- Non-negative stock quantities.
- Required quotation form fields.

### 8. Vehicle Quotation Requests

Implemented a quotation form that collects customer and vehicle information, including:

- Customer name and contact details.
- Vehicle make and model.
- Registration number.
- Location.
- Asking price.
- Vehicle condition and additional details.

The application prepares a quotation email using an Android Intent and opens a compatible email application for the customer to send it.

### 9. Android System Integration

Implemented Android Intents for:

- Direct telephone calls.
- Telephone dialler fallback.
- Email composition.
- Map location lookup.

Direct calling uses Android runtime permission handling through ActivityResultContracts.RequestPermission.

### 10. User Interface and Navigation

Implemented reusable Jetpack Compose components, including:

- Buttons.
- Cards.
- Text input fields.
- Dropdown menus.
- Dialogs.
- Scrollable screens.
- Navigation controls.
- Password-masked input.

Screen navigation and application state are managed through Compose state.

## Application Components

| Component | Responsibility |
|---|---|
| MainActivity | Application entry point |
| AppHome | Screen navigation and shared cart state |
| PartsScreen | Automotive parts search |
| AllPartsScreen | Available inventory display |
| CartScreen | Shopping cart and price calculations |
| QuoteScreen | Vehicle quotation form |
| ContactScreen | Business contact integration |
| OwnerScreen | Inventory management navigation |
| InventoryScreen | New inventory creation |
| InventoryListScreen | Inventory editing and deletion |
| CarPart | Database entity |
| CarPartDao | Database operations |
| CarPartDatabase | Persistent database configuration |

## Engineering Design Decisions

- Local relational storage using Room and SQLite.
- Reactive database observation using Kotlin Flow.
- Background database operations using Coroutines.
- Reusable Compose UI components.
- Separate customer and owner workflows.
- Vehicle-specific inventory filtering.
- Stock-aware shopping cart controls.
- Android system integration through Intents.
- Persistent inventory storage without requiring a remote server.

## Technical Competencies Demonstrated

- Native Android application development
- Kotlin programming
- Relational database design
- SQL query development
- Room and SQLite integration
- CRUD operations
- Data Access Object design
- Singleton database management
- Asynchronous programming
- Reactive programming
- State management
- Declarative UI development
- Input validation
- Business logic implementation
- Search and filtering algorithms
- Shopping cart calculations
- Runtime permission management
- Android system integration
- Business requirements translation
- Reusable component development

## Current Limitations

This application is a functional academic prototype rather than a production-ready commercial platform.

- Inventory is stored locally on the device.
- Owner access uses a demonstration password rather than production authentication.
- Shopping cart data is maintained in memory.
- Checkout and online payments are not implemented.
- Quotation requests rely on an external email application.
- Cloud synchronisation and multi-user inventory management are not implemented.
- Feature-specific automated testing remains a future improvement.

## Future Enhancements

- Secure owner authentication and authorisation.
- Cloud-hosted inventory database.
- Backend REST API integration.
- Customer accounts.
- Persistent shopping carts.
- Online checkout and payment integration.
- Order processing and tracking.
- Automatic inventory updates after purchases.
- Direct quotation request submission.
- Automotive part photographs.
- Improved search and filtering.
- Automated unit and integration testing.
- Production security and privacy improvements.



## Application Screenshots

### Customer Interface

| Home Screen | Navigation |
|:---:|:---:|
| <img src="home-screen.png" width="280"> | <img src="home-navigation.png" width="280"> |

### Automotive Parts Search

| Part Search | Vehicle Selection |
|:---:|:---:|
| <img src="part-search.png" width="280"> | <img src="vehicle-selection.png" width="280"> |

### Inventory and Search Results

| Available Parts | Search Results |
|:---:|:---:|
| <img src="available-parts.png" width="280"> | <img src="search-results.png" width="280"> |

### Shopping Cart

<img src="shopping-cart.png" width="280">

Stock-aware quantity management and automatic price calculations.




### Contact Us

<img src="https://raw.githubusercontent.com/roqaiyaalimi/SwiftAutoDismantlersParts/main/ContacUs.png" width="280" alt="Contact Us">

Business contact interface with phone, email and map integration.

*Contact details partially masked for privacy.*






## Repository Purpose

This public repository documents the application's architecture, functionality, engineering decisions and technical implementation as part of my software engineering portfolio.

The application source code is maintained separately in a private repository.

## Author

**Roqaiya Alimi**

Computer Science Graduate | Software Engineering Student

[GitHub](https://github.com/roqaiyaalimi) | [LinkedIn](https://www.linkedin.com/in/roqaiya-alimi-b9556a252)

*Engineering reliable solutions. Driving innovation. Pursuing excellence.*
