# Library Management System — CMPE313 / ISYE313 Term Project

JavaFX desktop application for managing library operations without a database (pure Java + JavaFX, CSV file persistence).

## Team Members & Modules

| Member | Student ID | Name | Module | Status |
| :--- | :--- | :--- | :--- | :--- |
| Member 1 | 22407195 | Iliya Ahmadi Poorzadeh | Module 1: Catalog Items (`LibraryItem`, `Book`, `Magazine`) | Implemented |
| Member 2 | *(Enter Student ID)* | *(Enter Name)* | Module 2: Patrons / Members (`LibraryMember`) | Pending |
| Member 3 | *(Enter Student ID)* | *(Enter Name)* | Module 3: Employees / Staff (`Staff`) | Pending |
| Member 4 | *(Enter Student ID)* | *(Enter Name)* | Module 4: E-Resources (`DigitalResource`) | Pending |
| Member 5 | *(Enter Student ID)* | *(Enter Name)* | Module 5: Study Space Bookings (`RoomBooking`) | Pending |

---

## Module 1 Documentation: Catalog Items

### Package & Class Overview

- **`models/LibraryItem.java`** *(abstract)*: Base class for all physical catalog items.
  - Private fields: `itemId` (`String`), `title` (`String`), `baseValue` (`double`), `yearPublished` (`int`).
  - Validation helpers: `requireSafeText(...)` (rejects null/blank and `;` characters) and `requireNonNegativeDays(...)`.
  - Abstract methods: `calculateLateFee(int daysLate)`, `getItemType()`, `getDetailsSummary()`.
  - Implements `Exportable`.
- **`models/Book.java`** *(extends `LibraryItem`)*:
  - Private fields: `author` (`String`), `isbn` (`String`, 10-digit ending in digit/`X` or 13-digit), `pages` (`int` > 0).
  - `calculateLateFee(int daysLate)`: 3-day grace period, `$0.50/day` after grace, capped at `baseValue`.
- **`models/Magazine.java`** *(extends `LibraryItem`)*:
  - Private fields: `issueNumber` (`int` > 0), `month` (`String`, full month name), `archived` (`boolean`).
  - `calculateLateFee(int daysLate)`: `0.0` if `daysLate == 0`; otherwise `$1.50` handling fee + `$0.75/day`, doubled if `archived` is `true`.
- **`models/Exportable.java`** *(interface)*: Declares `String toCsvRow()`.
- **`models/InvalidItemException.java`** *(exception)*: Custom checked `Exception` thrown on invalid item fields, late days, or CSV rows.
- **`models/LibraryItemFactory.java`** *(factory)*: `fromCsvRow(String line)` parses `;`-delimited CSV lines (`BOOK;...` or `MAGAZINE;...`) into concrete `LibraryItem` instances.
- **`models/DataStore.java`** *(singleton)*: Holds `List<LibraryItem>` (`ArrayList<LibraryItem>`) and `List<DataChangeListener>`, enforces unique item IDs, and notifies observers on changes.
- **`models/DataChangeListener.java`** *(observer interface)*: Declares `void onDataChanged()`.
- **`views/ItemTab.java`** *(JavaFX `Tab`)*: Form for `BOOK`/`MAGAZINE`, `ListView<LibraryItem>`, `Add`, `Delete`, `Save`, `Load`, `Calc Late Fee`, and `Calc Total Late` controls.
- **`controllers/ItemController.java`**: Implements `DataChangeListener`; connects `ItemTab` UI events (via lambdas) to `DataStore` and CSV persistence (`data/items.csv`).
- **`LibraryMain.java`**: JavaFX `Application` entry point hosting `TabPane` with `ItemTab`.

---

## Requirement Map (R1–R11)

| Req. | Requirement | Where / Current Status |
| :--- | :--- | :--- |
| **R1** | Encapsulation | `models/LibraryItem.java`, `models/Book.java`, `models/Magazine.java`: all fields are `private`; constructors and setters validate inputs. |
| **R2** | Inheritance & Abstraction | `models/LibraryItem.java` (abstract) with subclasses `models/Book.java` and `models/Magazine.java` calling `super(...)` and overriding `calculateLateFee(int)` with distinct rules. |
| **R3** | Polymorphism | `controllers/ItemController.java`, `calcAllTotalFees()`: loops over `List<LibraryItem>` from `DataStore` and calls `calculateLateFee(days)`. |
| **R4** | Interface | `models/Exportable.java`, implemented by `models/LibraryItem.java` (`Book`, `Magazine`). **Pending:** Must also be implemented by at least one other module. |
| **R5** | Collections & Generics | `models/DataStore.java` stores `List<LibraryItem>` (`ArrayList<LibraryItem>`) and `List<DataChangeListener>` with generic types (no raw types). |
| **R6** | Custom Exceptions | `models/InvalidItemException.java`; thrown in `LibraryItem`, `Book`, `Magazine`, and `LibraryItemFactory`; caught in `controllers/ItemController.java` (`addItem()`, `calcTotalFees()`, `calcAllTotalFees()`, `loadCsv()`) and displayed via JavaFX `Alert`. |
| **R7** | File I/O | `controllers/ItemController.java`, `saveCsv()` and `loadCsv()` reading/writing `data/items.csv`; missing file does not crash the app. Sample data in `data/items.csv`. |
| **R8** | JavaFX GUI & Lambdas | `LibraryMain.java` (`TabPane`), `views/ItemTab.java` (form, `ListView`, `Add`/`Delete`/`Save`/`Load` buttons), `controllers/ItemController.java` (lambda event handlers `e -> ...`). **Pending:** Other 4 module tabs. |
| **R9** | MVC Separation | Model classes in `models/` have zero `javafx` imports; GUI in `views/` and `controllers/`. |
| **R10** | Singleton & Observer | `models/DataStore.java` (private constructor, `getInstance()`) and `models/DataChangeListener.java`, implemented by `controllers/ItemController.java` (`onDataChanged()`). |
| **R11** | UML Diagram & README | `README.md` created. **Pending:** Final team UML class diagram (`.png` or `.pdf`) and full team member details. |

---

## How to Run

### Using Maven
```bash
mvn javafx:run
```

### Sample Data
Pre-populated catalog items are stored in `data/items.csv` (semicolon-delimited `;`).
