# Library Management System — CMPE313 / ISYE313 Term Project

JavaFX desktop application for managing library operations without a database (pure Java + JavaFX, CSV file persistence).

## Team Members & Modules

| Member | Student ID | Name | Module | Status |
| :--- | :--- | :--- | :--- | :--- |
| Member 1 | 22407195 | Iliya Ahmadi Poorzadeh | Module 1: Catalog Items (`LibraryItem`, `Book`, `Magazine`) | Implemented |
| Member 2 | 22405965 | Najmeh Alsadat Hashemizadeh Haghighi | Module 2: Patrons / Members (`LibraryMember`, `StudentMember`, `FacultyMember`) | Implemented |
| Member 3 | *(Enter Student ID)* | *(Enter Name)* | Module 3: Employees / Staff (`Staff`) | Pending |
| Member 4 | *(Enter Student ID)* | Sepeher Eydi Dalir | Module 4: E-Resources (`DigitalResource`, `EBookLicense`, `DatabaseSubscription`) | Implemented |
| Member 5 | *(Enter Student ID)* | Yasin Hadavand | Module 5: Study Space Bookings (`RoomBooking`) | In Progress |

---

## Implemented Modules Overview

### Module 1: Catalog Items
- `models/LibraryItem.java` *(abstract)*, `models/Book.java`, `models/Magazine.java`
- `models/InvalidItemException.java`, `models/LibraryItemFactory.java`
- `views/ItemTab.java`, `controllers/ItemController.java`, `data/items.csv`

### Module 2: Patrons / Members
- `models/LibraryMember.java` *(abstract, implements `Exportable` and `Chargeable`)*, `models/StudentMember.java`, `models/FacultyMember.java`
- `models/Chargeable.java`, `models/InvalidMemberException.java`, `models/LibraryMemberFactory.java`
- `views/MemberTab.java`, `controllers/MemberController.java`, `data/members.csv`

### Module 4: E-Resources (Digital Resources)
- `models/DigitalResource.java` *(abstract, implements `Exportable` and `Chargeable`)*, `models/EBookLicense.java`, `models/DatabaseSubscription.java`
- `models/Chargeable.java`, `models/InvalidResourceException.java`, `models/DigitalResourceFactory.java`
- `views/DigitalResourceTab.java`, `controllers/DigitalResourceController.java`, `data/eresources.csv`

---

## Requirement Map (R1–R11)

| Req. | Requirement | Where / Current Status |
| :--- | :--- | :--- |
| **R1** | Encapsulation | `LibraryItem`, `Book`, `Magazine`, `LibraryMember`, `StudentMember`, `FacultyMember`, `DigitalResource`, `EBookLicense`, `DatabaseSubscription`, `RoomBooking`, `QuietPodBooking`: all fields are `private`; constructors and setters validate inputs. |
| **R2** | Inheritance & Abstraction | `LibraryItem` (`Book`, `Magazine`), `LibraryMember` (`StudentMember`, `FacultyMember`), and `DigitalResource` (`EBookLicense`, `DatabaseSubscription`) call `super(...)` and override `calculateLateFee(int)`, `calculateAnnualFee()`, and `calculateAnnualCost()` with distinct logic. |
| **R3** | Polymorphism | `ItemController.calcAllTotalFees()` loops over `List<LibraryItem>`; `MemberController.updateTotalFees()` loops over `List<LibraryMember>`; `DigitalResourceController.updateTotalCosts()` loops over `List<DigitalResource>` and displays total annual cost in the GUI. |
| **R4** | Interface | `models/Exportable.java` implemented across `LibraryItem`, `LibraryMember`, `DigitalResource`, and `RoomBooking`; `models/Chargeable.java` implemented by `LibraryMember` and `DigitalResource`. |
| **R5** | Collections & Generics | `models/DataStore.java` stores `List<LibraryItem>`, `List<LibraryMember>`, `List<DigitalResource>`, and `List<DataChangeListener>` using generic `ArrayList` collections (zero raw types). |
| **R6** | Custom Exceptions | `InvalidItemException` (Module 1), `InvalidMemberException` (Module 2), `InvalidResourceException` (Module 4), and `InvalidBookingException` (Module 5); caught in GUI controllers and displayed via JavaFX `Alert`. |
| **R7** | File I/O | `ItemController` (`data/items.csv`), `MemberController` (`data/members.csv`), and `DigitalResourceController` (`data/eresources.csv`) auto-load on startup without crashing on missing files and save rows via `Exportable.toCsvRow()`. |
| **R8** | JavaFX GUI & Lambdas | `LibraryMain.java` (`TabPane`), `views/ItemTab.java`, `views/MemberTab.java`, `views/DigitalResourceTab.java`, and lambda handlers (`e -> ...`) in `ItemController`, `MemberController`, and `DigitalResourceController`. |
| **R9** | MVC Separation | Model classes in `models/` have zero `javafx` imports; GUI tabs live in `views/` and controllers in `controllers/`. |
| **R10** | Singleton & Observer | `models/DataStore.java` (`private` constructor + `getInstance()`) notifies registered `DataChangeListener` controllers (`onDataChanged()`). |
| **R11** | UML Diagram & README | `README.md` updated with Module 1, Module 2, and Module 4 map. UML Diagram: |

---

## How to Run

```bash
mvn clean javafx:run
```

---

## UML Diagram
