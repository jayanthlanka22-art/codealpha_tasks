# CodeAlpha Java Programming Internship Tasks

A consolidated monorepo containing all three Core Java console applications built during my **CodeAlpha Java Programming Internship**. Each project focuses on clean object-oriented design, input validation, modular packaging, and native Java APIs without external framework dependencies.

---

## Projects Included

| # | Directory | Main Class | Highlights | Standalone Repo |
| :-: | :--- | :--- | :--- | :--- |
| 1 | [`Student Grade Tracker/`](./Student%20Grade%20Tracker) | `com.gradetracker.StudentGradeTrackerApp` | 10-point CGPA scale, Java Streams class statistics (avg/min/max/pass count), letter-grade bands, tabular summary report | [Student_Grade_Tracker](https://github.com/jayanthlanka22-art/Student_Grade_Tracker) |
| 2 | [`Stock Trading Platform/`](./Stock%20Trading%20Platform) | `com.stocktrading.platform.Main` | Simulated NSE/BSE market (`RELIANCE`, `TCS`, `INFY`, `HDFCBANK`, `ITC`), `BigDecimal` BUY/SELL engine, unrealized P&L analytics, CSV auto-save persistence | [Stock_Trading_Platform](https://github.com/jayanthlanka22-art/Stock_Trading_Platform) |
| 3 | [`hotel-reservation-system/`](./hotel-reservation-system) | `com.hotel.reservation.ui.Main` | Polymorphic room hierarchy (`StandardRoom`, `DeluxeRoom`, `SuiteRoom`), date-overlap conflict checks, INR billing with 12% GST + itemized receipts, CSV persistence | [hotel-reservation-system](https://github.com/jayanthlanka22-art/hotel-reservation-system) |

---

## Repository Structure

```text
codealpha_tasks/
├── Student Grade Tracker/
│   └── src/main/java/com/gradetracker/
│       ├── StudentGradeTrackerApp.java
│       ├── model/Student.java
│       ├── service/GradeStatisticsService.java
│       ├── report/GradeReportGenerator.java
│       └── util/InputValidator.java
├── Stock Trading Platform/
│   ├── data/                   # portfolio.csv, transactions.csv, user_profile.txt
│   └── src/main/java/com/stocktrading/platform/
│       ├── Main.java, Market.java, Stock.java, TradingEngine.java
│       ├── User.java, Portfolio.java, Holding.java, Transaction.java
│       └── TransactionType.java, PersistenceManager.java, ConsoleInput.java, CurrencyFormatter.java
└── hotel-reservation-system/
    ├── data/                   # rooms.csv, reservations.csv
    └── src/main/java/com/hotel/reservation/
        ├── model/              # Room, StandardRoom, DeluxeRoom, SuiteRoom, RoomType, Reservation, ReservationStatus
        ├── service/            # HotelService, PaymentService, FileStorageService
        ├── ui/Main.java
        └── util/CurrencyUtils.java
```

---

## Getting Started

### Prerequisites

- **Java Development Kit (JDK) 17 or higher**

### Running Each Project

#### 1. Student Grade Tracker

```bash
cd "Student Grade Tracker"
javac -d out $(find src/main/java -name "*.java")
java -cp out com.gradetracker.StudentGradeTrackerApp
```

#### 2. Stock Trading Platform

```bash
cd "Stock Trading Platform"
javac -d out src/main/java/com/stocktrading/platform/*.java
java -cp out com.stocktrading.platform.Main
```

#### 3. Hotel Reservation System

```bash
cd hotel-reservation-system
javac -d out $(find src/main/java -name "*.java")
java -cp out com.hotel.reservation.ui.Main
```

> **Windows PowerShell tip:** Replace `$(find src/main/java -name "*.java")` with `(Get-ChildItem -Recurse -Filter *.java src\main\java | ForEach-Object { $_.FullName })`.

---

*Built by [Jayanth Lanka](https://github.com/jayanthlanka22-art).*
