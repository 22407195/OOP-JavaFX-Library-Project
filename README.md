# Library Management System — CMPE313 / ISYE313 Term Project

JavaFX desktop application for managing library operations without a database (pure Java + JavaFX, CSV file persistence).

## Team Members & Modules

| Member | Student ID | Name | Module | Status |
| :--- | :--- | :--- | :--- | :--- |
| Member 1 | 22407195 | Iliya Ahmadi Poorzadeh | Module 1: Catalog Items (`LibraryItem`, `Book`, `Magazine`) | Implemented |
| Member 2 | 22405965 | Najmeh Alsadat Hashemizadeh Haghighi | Module 2: Patrons / Members (`LibraryMember`, `StudentMember`, `FacultyMember`) | Implemented |
| Member 3 | 22401842 | Parsa Roustaei | Module 3: Employees / Staff (`Staff`, `Librarian`, `LibraryAssistant`) | Implemented |
| Member 4 | 22407201 | Sepeher Eydi Dalir | Module 4: E-Resources (`DigitalResource`, `EBookLicense`, `DatabaseSubscription`) | Implemented |
| Member 5 | 22117727 | Yasin Hadavand | Module 5: Study Space Bookings (`RoomBooking`, `QuietPodBooking`, `GroupRoomBooking`) | Implemented |

---

## Implemented Modules Overview

### Module 1: Catalog Items
- `models/LibraryItem.java` *(abstract, implements `Exportable`)*, `models/Book.java`, `models/Magazine.java`
- `models/InvalidItemException.java`, `models/LibraryItemFactory.java`
- `views/ItemTab.java`, `controllers/ItemController.java`, `data/items.csv`

### Module 2: Patrons / Members
- `models/LibraryMember.java` *(abstract, implements `Exportable` and `Chargeable`)*, `models/StudentMember.java`, `models/FacultyMember.java`
- `models/Chargeable.java`, `models/InvalidMemberException.java`, `models/LibraryMemberFactory.java`
- `views/MemberTab.java`, `controllers/MemberController.java`, `data/members.csv`

### Module 3: Employees / Staff
- `models/Staff.java` *(abstract, implements `Exportable`)*, `models/Librarian.java`, `models/LibraryAssistant.java`
- `models/InvalidStaffException.java`, `models/StaffFactory.java`
- `views/StaffTab.java`, `controllers/StaffController.java`, `data/staff.csv`

### Module 4: E-Resources (Digital Resources)
- `models/DigitalResource.java` *(abstract, implements `Exportable` and `Chargeable`)*, `models/EBookLicense.java`, `models/DatabaseSubscription.java`
- `models/Chargeable.java`, `models/InvalidResourceException.java`, `models/DigitalResourceFactory.java`
- `views/DigitalResourceTab.java`, `controllers/DigitalResourceController.java`, `data/eresources.csv`

### Module 5: Study Space Bookings
- `models/RoomBooking.java` *(abstract, implements `Exportable` and `Chargeable`)*, `models/QuietPodBooking.java`, `models/GroupRoomBooking.java`
- `models/Chargeable.java`, `models/InvalidBookingException.java`, `models/RoomBookingFactory.java`
- `views/BookingTab.java`, `controllers/BookingController.java`, `data/bookings.csv`

---

## Requirement Map (R1–R11)

| Req. | Requirement | Where / Current Status |
| :--- | :--- | :--- |
| **R1** | Encapsulation | `LibraryItem` (`Book`, `Magazine`), `LibraryMember` (`StudentMember`, `FacultyMember`), `Staff` (`Librarian`, `LibraryAssistant`), `DigitalResource` (`EBookLicense`, `DatabaseSubscription`), and `RoomBooking` (`QuietPodBooking`, `GroupRoomBooking`): all fields are `private`; constructors and setters validate inputs. |
| **R2** | Inheritance & Abstraction | `LibraryItem` (`Book`, `Magazine`), `LibraryMember` (`StudentMember`, `FacultyMember`), `Staff` (`Librarian`, `LibraryAssistant`), `DigitalResource` (`EBookLicense`, `DatabaseSubscription`), and `RoomBooking` (`QuietPodBooking`, `GroupRoomBooking`) call `super(...)` and override `calculateLateFee(int)`, `calculateAnnualFee()`, `calculateMonthlySalary()`, `calculateAnnualCost()`, and `calculateBookingFee()` with distinct logic. |
| **R3** | Polymorphism | `ItemController.calcAllTotalFees()` loops over `List<LibraryItem>`; `MemberController.updateTotalFees()` loops over `List<LibraryMember>`; `StaffController.calcTotalSalaries()` loops over `List<Staff>`; `DigitalResourceController.updateTotalCosts()` loops over `List<DigitalResource>`; `BookingController.updateTotalFees()` loops over `List<RoomBooking>` and displays totals in the GUI. |
| **R4** | Interface | `models/Exportable.java` implemented across `LibraryItem`, `LibraryMember`, `Staff`, `DigitalResource`, and `RoomBooking`; `models/Chargeable.java` implemented by `LibraryMember`, `DigitalResource`, and `RoomBooking`. |
| **R5** | Collections & Generics | `models/DataStore.java` stores `List<LibraryItem>`, `List<LibraryMember>`, `List<Staff>`, `List<DigitalResource>`, `List<RoomBooking>`, and `List<DataChangeListener>` using generic `ArrayList` collections (zero raw types). |
| **R6** | Custom Exceptions | `InvalidItemException` (Module 1), `InvalidMemberException` (Module 2), `InvalidStaffException` (Module 3), `InvalidResourceException` (Module 4), and `InvalidBookingException` (Module 5); thrown in models, caught in GUI controllers, and displayed via JavaFX `Alert`. |
| **R7** | File I/O | `ItemController` (`data/items.csv` via `LibraryItemFactory`), `MemberController` (`data/members.csv` via `LibraryMemberFactory`), `StaffController` (`data/staff.csv` via `StaffFactory`), `DigitalResourceController` (`data/eresources.csv` via `DigitalResourceFactory`), and `BookingController` (`data/bookings.csv` via `RoomBookingFactory`) auto-load on startup without crashing on missing files, save via `Exportable.toCsvRow()`, and auto-save on window close in `LibraryMain`. |
| **R8** | JavaFX GUI & Lambdas | `LibraryMain.java` (`TabPane`), `views/ItemTab.java`, `views/MemberTab.java`, `views/StaffTab.java`, `views/DigitalResourceTab.java`, `views/BookingTab.java`, and lambda handlers (`e -> ...`) in all 5 controllers. |
| **R9** | MVC Separation | Model classes in `models/` have zero `javafx` imports; GUI tabs live in `views/` and controllers in `controllers/`. |
| **R10** | Singleton & Observer | `models/DataStore.java` (`private` constructor + `getInstance()`) notifies registered `DataChangeListener` controllers (`onDataChanged()`). |
| **R11** | UML Diagram & README | `README.md` updated with Modules 1–5 and the requirement map. UML Diagram added in [`UMLDIAGRAM.svg`](UMLDIAGRAM.svg) and [`UMLDIAGRAM.pdf`](UMLDIAGRAM.pdf). |

---

## How to Run

```bash
mvn clean javafx:run
```

---

## UML Diagram

The complete project UML class diagram is available in [`UMLDIAGRAM.svg`](UMLDIAGRAM.svg) and [`UMLDIAGRAM.pdf`](UMLDIAGRAM.pdf).

![UML Class Diagram](UMLDIAGRAM.svg)
