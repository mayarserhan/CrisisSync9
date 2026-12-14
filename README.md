\# CrisisSync — Group 9



\*\*CrisisSync\*\* is an emergency and crisis management system designed to coordinate incident response, atomic resource-package reservations, real-time task execution tracking, and SLA (Service Level Agreement) performance reporting.



This repository contains the software engineering artifacts, models, requirements documentation, and version history for the CrisisSync course project.



\## Team Members



| Name | ID Number | College Email |

|---|---|---|

| Mayar Serhan | 325475440 | Mayar.Serhan@e.braude.ac.il |

| Firas Ghaziani | 325486645 | Firas.ghaziani@e.braude.ac.il |

| Ahmad Tkatka | 212790125 | Ahmad.Tkatka@e.braude.ac.il |

| Osama Asdi | 324238559 | Osama.Asdi@e.braude.ac.il |

| Nadeer Faris | 327636817 | Nadeer.faris@e.braude.ac.il |



\## Repository Structure



\- `README.md` — Project overview and repository index.

\- `REQUIREMENTS.md` — Assignment 1 functional requirements (FR), measurable non-functional requirements (NFR), Requirements Traceability Matrix (RTM), and BDD acceptance tests (`Given-When-Then`).

\- `G9\_Assignment1.vpp` — Visual Paradigm (v18.1) Use Case model, including system boundary, actors, relationships (`include` / `extend`), and full Use Case specifications.

\- Engineering text / PlantUML source files — Text-based diagram sources tracked for version control.



\## Assignment 1 Scope



1\. \*\*Use Case Modeling (Visual Paradigm 18.1):\*\* Complete operational modeling of the CrisisSync system, covering normal flows, error handling, and failure recovery scenarios.

2\. \*\*Requirements Engineering \& Acceptance Testing (`REQUIREMENTS.md`):\*\*

&#x20;  - Resource package reservation (manual and automatic allocation) and task completion reporting.

&#x20;  - Monthly scheduled and on-demand SLA report generation.



\## Tools \& Standards



\- \*\*Modeling:\*\* Visual Paradigm 18.1, PlantUML

\- \*\*Documentation-as-Code:\*\* Markdown in IntelliJ IDEA

\- \*\*Version Control:\*\* Git \& GitHub



---

## Assignment 2 — Distributed Prototype

The CrisisSync prototype demonstrates real-time equipment management
using a distributed Client-Server architecture.

### Technologies

- Java 25
- BellSoft Liberica Full JDK 25
- JavaFX
- OCSF Plus 2.0.0
- MySQL 8
- JDBC
- Maven
- Optimistic Locking

### Project Components

- `client/CrisisSync-Client/` — JavaFX client application.
- `server/CrisisSync-Server/` — OCSF server and JavaFX monitoring application.
- `braude-ocsf-plus/` — Shared communication framework.
- `database/` — MySQL database scripts.
- `docs/` — Project documentation.
- `diagrams/` — System design artifacts.

### Implemented Prototype Features

- Dynamic server IP address and port configuration.
- Equipment retrieval from MySQL through the server.
- Equipment status and station updates.
- Real-time OCSF Broadcast to connected clients.
- Optimistic locking using equipment version numbers.
- Prevention of conflicting equipment reservations.
- Client connection and disconnection monitoring.
- Server-side Concurrency and Audit Log.
- Transaction commit and rollback.
- Executable Client and Server JAR files.

### Prerequisites

1. Install BellSoft Liberica Full JDK 25.
2. Install and start MySQL Server on the server computer.
3. Create the database using `database/equipment_setup.sql`.
4. Ensure TCP port 5555 is available.

### Running the Server

Open PowerShell in the folder containing the Server JAR.

Configure the database credentials:

```powershell
$env:DB_USER = "root"
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "MySQL password" -AsSecureString)).Password
```

Launch the server:

```powershell
& "C:\Program Files\BellSoft\LibericaJDK-25-Full\bin\java.exe" --enable-native-access=javafx.graphics -jar .\G09_Prototype_Server.jar
```

The JavaFX Server Monitor should display:

- Server Status: RUNNING
- Database: CONNECTED
- Server Port: 5555
- Connected Clients: 0

### Running the Client

Open PowerShell in the folder containing the Client JAR.

```powershell
& "C:\Program Files\BellSoft\LibericaJDK-25-Full\bin\java.exe" --enable-native-access=javafx.graphics -jar .\G09_Prototype_Client.jar
```

Enter the server IP address and port.

For local testing:

- IP: 127.0.0.1
- Port: 5555

For distributed testing, use the server computer's LAN IPv4 address.
All computers must be able to reach the server through TCP port 5555.

Adjust the Java installation path if necessary.

### Distributed Demonstration

1. Start the server on the first computer.
2. Start one client on each of three additional computers.
3. Connect all clients to the server.
4. Verify equipment retrieval.
5. Update an equipment item from one client.
6. Verify automatic updates on the remaining clients.
7. Select the same available equipment item on all clients.
8. Prepare competing reservations using the same equipment version.
9. Submit the reservation requests.
10. Verify exactly one successful reservation.
11. Verify conflict alerts on the remaining clients.
12. Verify the winning update in MySQL.
13. Disconnect and reconnect a client.
14. Verify connection status changes in the Server Monitor.

### Local Verification Results

| Test | Result |
|---|---|
| Server JAR execution | PASS |
| Client JAR execution | PASS |
| MySQL connectivity | PASS |
| Three local client connections | PASS |
| Equipment retrieval | PASS |
| Equipment update | PASS |
| Live Broadcast | PASS |
| Conflict handling | PASS |
| Optimistic locking | PASS |
| Database consistency | PASS |
| Automated three-thread DAO concurrency test | PASS |
| Four-computer distributed demonstration | PENDING |

The automated concurrency test produced:

- Successful updates: 1
- Conflicts: 2
- RACE CONDITION TEST PASSED

### Security Notes

- Database credentials are supplied through environment variables.
- Clients communicate with the server rather than directly with MySQL.
- Database passwords must not be committed to GitHub.
- The prototype should be demonstrated on a trusted local network.

### Prototype Deliverables

- `G09_Prototype_Server.jar`
- `G09_Prototype_Client.jar`

The prototype demonstrates the core equipment-management and
concurrency requirements. It is not the complete production system
described in REQUIREMENTS.md.

## Architecture Refactoring – December 13, 2026

### ECB Architecture Alignment

- Moved Main, EquipmentDashboard, and NetworkEquipmentDashboard into the `com.crisissync.client.boundary` package.
- Updated ClientLauncher to reference the new package.
- Removed direct SQL and DAO access from ServerMonitor.
- Delegated database connectivity checks to ServerMonitorControl.
- Preserved the existing OCSF Plus communication protocol, broadcast mechanism, and optimistic locking implementation.

### Post-Refactoring Validation

- [x] Server Maven build successful.
- [x] Client Maven build successful.
- [x] Executable Client and Server JAR files tested.
- [x] MySQL connectivity verified.
- [x] Three local clients connected successfully.
- [x] Live broadcast verified.
- [x] Conflict alerts verified.
- [x] Double reservation prevented.
- [x] Database consistency verified.
- [x] Automated concurrency test passed: one successful reservation and two conflicts.
- [x] Distributed integration testing completed successfully on five separate physical computers on December 14, 2026.
All completed validation tests passed after the architecture refactoring.
