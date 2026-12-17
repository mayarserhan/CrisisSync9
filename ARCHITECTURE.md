# CrisisSync — Group 9 Architecture

**Course:** 61756 — Software Engineering Methods  
**Institution:** ORT Braude College of Engineering  
**Academic year:** 2026–2027  
**Deliverable:** Assignment 2 — UML design, distributed prototype and architecture documentation  
**Submission version:** 14 December 2026

## 1. Team and responsibility allocation

| Student | Name | Responsibility |
|---|---|---|
| A | Osama Asdi | Activity diagrams, package diagram and sprint backlog coordination |
| B | Mayar Serhan | ECB class diagram, design patterns and diagram exports |
| C | Ahmad Tkatka | Sequence diagrams and consistency between sequence messages and class operations |
| D | Nadeer Faris | OCSF server, MySQL, JDBC/DAO, transactions, concurrency control and server JAR |
| E | Firas Ghaziani | JavaFX client, IP/port configuration, OCSF integration, broadcast and conflict handling, server monitor and client JAR |

The team comprises five members. All members contribute to integration, review and preparation for the final defense. See [SPRINT_BACKLOG.md](SPRINT_BACKLOG.md) for the detailed work plan.

## 2. Purpose and scope

CrisisSync coordinates emergency incidents, task execution, personnel and equipment allocation, live operational status and SLA reporting. The full design follows the requirements established in Assignment 1 ([REQUIREMENTS.md](REQUIREMENTS.md)).

Assignment 2 has two distinct technical scopes:

- **Full system design:** UML 2.5 models describe the intended behavior, domain objects, application controls, user boundaries and deployment-related infrastructure.
- **Executable prototype:** A JavaFX client and an OCSF Plus server demonstrate equipment read/update operations, real-time synchronization and prevention of conflicting equipment reservations using a shared MySQL database.

The prototype is not the complete implementation of the incident-management, resource-package, task-completion or SLA-reporting workflows. In particular, the full-system requirements specify pessimistic locking for multi-resource transactions (FR-08–10, NFR-09–10), whereas the assignment prototype uses the permitted optimistic-locking option for individual equipment records.

## 3. Architectural overview

The intended four-layer architecture (NFR-20) separates presentation, network communication, business logic and persistence. ECB (Entity–Control–Boundary) defines responsibilities within the design.

```mermaid
flowchart LR
    subgraph Client[Client workstation]
        UI[JavaFX boundary]
        CC[Client control / OCSF client]
        UI --> CC
    end
    subgraph Server[Server workstation]
        NET[OCSF server]
        CTRL[Business controls]
        DAO[JDBC / DAO]
        MON[JavaFX server monitor]
        MC[Server monitor control]
        NET --> CTRL
        CTRL --> DAO
        MON --> MC
        MC --> DAO
    end
    CC <-->|TCP requests, responses and pushes| NET
    DAO --> DB[(MySQL)]
```

The diagram above is a supplementary architecture overview. The formal UML package diagram in Section 5 is the authoritative model of package dependencies.

| Layer | Responsibility | Main prototype components |
|---|---|---|
| Presentation | Display connection state, equipment data, update controls and user-facing errors | `Main`, `NetworkEquipmentDashboard`, `ServerMonitor` |
| Communication | Carry requests, correlated responses and server pushes over OCSF Plus | `CrisisSyncClient`, `CrisisSyncServer`, `MessageEnvelope` |
| Business logic | Coordinate equipment operations, conflicts and monitoring | `EquipmentControl`, `ServerMonitorControl` |
| Persistence | Execute parameterized SQL and manage transactions | `EquipmentDAO`, `DatabaseConnection`, MySQL |

Clients communicate with the server rather than directly with the database. MySQL is the authoritative store; the client table is a synchronized view. The server monitor observes connections, database health and operation outcomes.

### 3.1 ECB responsibilities

| ECB role | Full-design examples | Responsibility |
|---|---|---|
| Boundary | `DispatcherUI`, `IncidentStatusUI`, `FieldCommanderUI`, `SystemAdministratorUI`, `LoginUI` | Interaction with actors; collect input and display outcomes |
| Control | `ResourceReservationControl`, `AutomaticAllocationControl`, `TaskCompletionControl`, `LiveStatusControl`, `ReportControl`, `SLAReportControl` | Coordinate use cases, enforce rules and delegate persistence |
| Entity | `Incident`, `Task`, `Resource`, `Equipment`, `Personnel`, `ResourceReservation`, `ResourceRequirement`, `User`, `SLAReport`, `AuditLog` | Represent business information and domain state |

In the full design, boundaries delegate business operations to controls. Controls coordinate entities and persistence. A GUI must not execute SQL or import DAO/JDBC implementation classes. In the prototype, shared equipment records also serve as data transferred to and displayed by the client; this does not make the UI responsible for database transactions or business validation.

The refactoring of 13 December 2026 moved `Main`, `EquipmentDashboard` and `NetworkEquipmentDashboard` to `com.crisissync.client.boundary` and updated `ClientLauncher`. Database connectivity checking was moved from `ServerMonitor` to `ServerMonitorControl`, which delegates connection creation to `DatabaseConnection`. The wire protocol and equipment-update rules were preserved.

## 4. Technology and deployment

| Technology | Use |
|---|---|
| Visual Paradigm 18.1 / UML 2.5 / PlantUML | System design and model documentation |
| BellSoft Liberica Full JDK 25 | Java runtime and development environment, including JavaFX |
| JavaFX | Client dashboard and server monitoring interface |
| OCSF Plus 2.0.0 | Client/server TCP communication and asynchronous messages |
| MySQL and JDBC | Persistent equipment data and transactional updates |
| Maven and Maven Shade | Build and executable JAR packaging |
| Git and GitHub | Collaboration, version control and documentation-as-code |

The required deployment consists of one server and at least three clients on separate workstations. The team reported a successful distributed integration test on five physical computers on 14 December 2026, exceeding the four-workstation minimum. No detailed distributed-test log or screenshot was supplied, so the documented local test results are kept separate from this report. The server hosts MySQL and the OCSF listener (default port `5555`). Clients configure the server's LAN address and port. Only the server workstation needs database access and credentials.

## 5. UML design diagrams

The six Assignment 2 UML diagrams are included in the integrated Visual Paradigm 18.1 project [G09_Assignment2.vpp](diagrams/Assignement2Submission/G09_Assignment2.vpp). The corresponding PNG exports are embedded below.

### 5.1 Activity — Resource package reservation and task completion

![Resource package reservation and task completion](diagrams/Assignement2Submission/Activity_ResourcePackageReservation.png)

Model: `Activity_ResourcePackageReservation`.

The activity separates the Dispatcher, reservation and allocation controls, DBController, Field Commander, completion control and live status control into swimlanes. It covers manual/automatic selection, task eligibility, transaction start, task/resource locking and revalidation, atomic reservation, rollback on failure, bounded alternative selection, task completion, resource release, dependent-task promotion and post-commit parallel notifications. Related requirements: FR-01–16 and FR-20.

### 5.2 Activity — Monthly SLA calculation

![Monthly SLA calculation](diagrams/Assignement2Submission/Activity_SLACalculation.png)

Model: `Activity_SLACalculation`.

The activity covers the month-end scheduler and administrator-triggered requests, authorization, reporting-month validation, retrieval of qualifying incidents, grouping and average duration calculation, `N/A` for empty categories, persistence and audit logging, and failure handling including missed-month recovery. Related requirements: FR-17–20, NFR-12 and NFR-17.

### 5.3 Class — Entity–Control–Boundary

![CrisisSync ECB class diagram](diagrams/Assignement2Submission/ECB_CrisisSync.png)

Model: `CrisisSync`.

The class diagram describes domain entities, specialized controls, role-specific boundaries and OCSF, JavaFX and database infrastructure. `Incident` contains tasks; `Resource` is generalized into personnel and equipment. The reservation controls, live-status control and report controls organize the main business workflows. The full design includes functionality beyond the executable equipment prototype.

### 5.4 Sequence — Resource reservation, contention and completion

![Resource reservation sequence](diagrams/Assignement2Submission/sequence_reserve.png)

Model: `sequence_reserve`.

The interaction models Dispatcher A and Dispatcher B, client/server communication, reservation controls, task and database interactions, live status updates and Field Commander task completion. It represents successful reservation and competing requests as well as completion/cancellation-related coordination. The full-system transactional design is distinct from the prototype's single-equipment version check.

### 5.5 Sequence — SLA reporting

![SLA reporting sequence](diagrams/Assignement2Submission/sequence_sla_reporting.png)

Model: `sequence_sla_reporting`.

The interaction includes the System Administrator, Month-End Scheduler, administrator UI and client control, OCSF server, `ReportControl`, `SLAReportControl`, `DBController` and `SLAReport`. It describes the scheduled and user-triggered reporting paths and coordination of calculation and persistence.

### 5.6 Package — Layered modular architecture

![CrisisSync package diagram](diagrams/Assignement2Submission/G9_PackageDiagram.png)

Model: `G9_PackageDiagram`.

The integrated package diagram contains ten packages and twelve directed dependencies. Its dependencies, as recorded in the model, are:

| Source package | Dependency targets |
|---|---|
| `client.boundary` | `client.control`, `javafx` |
| `client.control` | `braude-ocsf-plus`, `common.protocol` |
| `common.protocol` | `common.entity` |
| `server.boundary` | `server.control`, `javafx` |
| `server.control` | `braude-ocsf-plus`, `common.protocol`, `server.dao` |
| `server.dao` | `common.entity`, `jdbc` |

The modeled dependency graph is acyclic. In particular, there is no boundary-to-DAO or client-to-JDBC dependency. Shared protocol/entity types define the common data contract rather than duplicating business rules across clients. The actual Java packages also contain launcher classes and shared record imports; the package model describes the principal architectural dependencies, not every Java import.

## 6. Design pattern and extensibility

### 6.1 Strategy — automatic resource allocation

**Requirement:** NFR-18; FR-11–13.

Automatic allocation must support different criteria for selecting eligible resource packages. The Strategy pattern separates the selection algorithm from the reservation transaction and permits additional allocation criteria without rewriting existing criteria.

The design includes `AllocationStrategy`, `NearestResourceCriterion`, `AutomaticAllocationControl` and `ResourceReservationControl`. The intended strategy contract is `selectResourcePackage()`. `NearestResourceCriterion` represents a proximity-based selection policy. The automatic allocation control coordinates candidate selection, retries and the reservation operation. A new criterion should implement the strategy contract and be activated through a registration or selection point; the database reservation rules remain unchanged.

The full design limits contention retries to two alternatives after the initial attempt (three attempts in total). Retry exhaustion, absence of eligible resources and timeout are distinct outcomes. Selection is not a substitute for authoritative in-transaction resource verification.

This pattern is part of the full UML design. The equipment prototype does not implement geographic allocation, multi-resource package selection or a production strategy registry.

### 6.2 Reporting extension point

**Requirement:** NFR-19.

`ReportGenerator`, `SLAReportControl`, `ResourceUtilizationReportControl` and `ReportControl` provide the intended reporting abstraction and coordination. Additional report types should be introduced through a new generator implementation and a registration point, without modifying the existing report algorithms. This is a design-level extension point, not an implemented reporting engine in the current prototype.

### 6.3 Data access and event notification in the prototype

`EquipmentDAO` encapsulates SQL and maps database records to shared `Equipment` values. Server push provides observer-like notification of committed changes: connected clients register listeners for equipment update events and update their displayed data when the server publishes a change. This complements the formal allocation Strategy; it does not imply that the full allocation or reporting design is implemented.

## 7. Prototype communication and data model

### 7.1 Communication protocol

OCSF Plus provides the network transport. `MessageEnvelope` carries an action, correlation identifier, response status, serializable payload and error information as appropriate. Asynchronous client requests are correlated with responses; unsolicited push messages are handled separately.

| Action | Direction | Purpose |
|---|---|---|
| `GET_EQUIPMENT` | Client → server | Request the equipment snapshot |
| `UPDATE_EQUIPMENT` | Client → server | Request an equipment status/station update with an expected version |
| `EQUIPMENT_UPDATED` | Server → connected clients | Publish the committed equipment record |

`EquipmentUpdateRequest` contains `equipmentId`, `newStatus`, `newStationId` and `expectedVersion`. A failed conditional update returns a conflict response with a human-readable explanation. The JavaFX client displays a conflict alert; successful changes update the table through the broadcast listener. GUI changes originating from the network are dispatched onto the JavaFX Application Thread as needed.

### 7.2 Equipment persistence

The prototype uses the `Equipment` table in the `crisissync_proto` MySQL schema.

| Column | Purpose |
|---|---|
| `equipment_id` | Primary identifier |
| `equipment_type` | Equipment category |
| `status` | `Available`, `Reserved` or `OutOfService` |
| `current_station_id` | Assigned resource station; not a client workstation identifier |
| `engine_hours` | Recorded operating hours |
| `last_status_update` | Timestamp of last status update |
| `version` | Optimistic concurrency token, initially 1 |

The shared `Equipment` record carries these fields; `EquipmentType` includes `Ambulance`, `FireTruck`, `Bulldozer`, `DecontaminationTent` and `Generator`. The prototype uses a limited set of equipment statuses and does not represent the complete task-resource relationship of the full model.

## 8. Race condition prevention — optimistic locking

### 8.1 Problem

Several clients can read the same available equipment record and attempt to reserve it for different stations. Without concurrency control, a later request could overwrite an earlier reservation, and more than one client could believe it successfully obtained the same item.

### 8.2 Implemented solution

The server applies an atomic conditional update at the database level. The client supplies the version it observed. `EquipmentDAO.tryUpdateAndGet(...)` starts a transaction with auto-commit disabled, uses a `PreparedStatement`, and executes the following SQL structure:

```sql
UPDATE Equipment
SET status = ?,
    current_station_id = ?,
    last_status_update = NOW(),
    version = version + 1
WHERE equipment_id = ?
  AND version = ?;
```

When `newStatus` is `Reserved`, the DAO appends the additional condition `AND status = 'Available'` to the statement (before execution, without a terminating semicolon). The bound values are the requested status, station, equipment ID and expected version.

- If the affected-row count is zero, the DAO rolls back and returns an empty result; the server rejects the update as a conflict.
- If one row is updated, the DAO reads the updated record using the same connection and transaction, commits, and returns that committed value.
- If an SQL or runtime exception occurs before completion, the DAO attempts rollback and propagates the error for server handling.
- A successful committed update is published through `EQUIPMENT_UPDATED`. A failed request does not publish a successful update.

The version condition rejects stale writes, and the availability condition rejects a second reservation even when its expected version has already been refreshed. For the transactional InnoDB table, competing row modifications are serialized by database row locks and the conditional update is evaluated against the current row. These checks protect the database even if requests are handled by different server threads.

### 8.3 Concurrency example

Assume item 101 is `Available` at station 1, version 7. Three requests propose reservations for stations 2, 3 and 4 using expected version 7.

| Request | Expected version | Possible result |
|---|---:|---|
| Client 1 — station 2 | 7 | Conflict |
| Client 2 — station 3 | 7 | Conflict |
| Client 3 — station 4 | 7 | Success |

Only one request can win; execution order determines which client wins. The final row is `Reserved`, station 4 in this example, version 8. Losing requests leave the committed row unchanged.

The automated `DatabaseConnectionTest` uses a `CyclicBarrier(3)` to coordinate three threads with the same initial version. It verifies exactly one successful reservation, two conflicts, the winning station, the final `Reserved` status and a single version increment.

### 8.4 Scope distinction: full resource-package transactions

The full design must implement task and resource row locks (`SELECT ... FOR UPDATE` or equivalent), authoritative revalidation after locks are obtained, atomic package reservation and task activation, rollback on failure, and bounded automatic allocation retries. Task completion must release reserved resources without returning faulty equipment to availability, and promote eligible dependent tasks. The single-row prototype demonstrates core concurrency principles but does not satisfy these complete multi-resource or 50-thread stress-test requirements by itself.

## 9. Monitoring and validation

`ServerMonitor` displays server running state, port, database connection status, connected client identifiers, IP addresses, host names and connection status. `ServerMonitorControl` keeps synchronized connection and audit-log data and exposes database health checking. The monitor records connection/disconnection, read requests, write requests, successful changes, broadcasts and conflicts. Its prototype log is an operational diagnostic log; it is not the production immutable UTC audit store specified by FR-20 and NFR-08/NFR-17.

### 9.1 Verification results

| Verification | Result and evidence |
|---|---|
| Server and client Maven package | `BUILD SUCCESS` after ECB refactoring, 13 December |
| Local client/server communication | Three local clients connected and loaded equipment records |
| Broadcast | Clients received committed equipment changes; server log recorded `BROADCAST` |
| Double reservation | One reservation of equipment 101 to station 2 succeeded; requests for stations 3 and 4 received conflict alerts |
| Database consistency | MySQL query confirmed equipment 101, `Reserved`, station 2, version 6 after the local UI test |
| Same-version concurrency | `DatabaseConnectionTest` passed on 13 December: one successful update, two conflicts, exit code 0 |
| JAR execution | Client and server executable JARs built and launched locally |
| Distributed integration | Team-reported success on five separate physical computers, 14 December 2026; no screenshots or detailed distributed logs supplied |

In the local UI conflict test, the losing clients sent expected version 6 after the successful update. That test demonstrates the availability guard and prevention of double reservation; the separate barrier-based DAO test demonstrates competing same-version requests. No performance percentile, TLS, automatic-reconnection, or production audit compliance claim is made from these tests.

## 10. Runtime security and operational boundaries

- Database credentials are provided to the server through `DB_USER` and `DB_PASSWORD` environment variables and must not be committed or embedded in JARs.
- SQL statements accepting user-controlled values use JDBC parameter binding in the equipment DAO.
- Clients connect only to the server endpoint. The database is hosted on the server workstation; remote MySQL access is unnecessary for the prototype.
- Run the demonstration on a trusted local network; permit TCP port 5555 only as needed. The prototype is not a production-hardened deployment.
- Full-system role-based authorization, TLS, credential protection, durable immutable auditing, clock synchronization and recovery are design requirements (FR-01, FR-20, NFR-06–08, NFR-11–13, NFR-17), not verified prototype capabilities.

## 11. Build artifacts and repository organization

| Location | Content |
|---|---|
| `client/CrisisSync-Client/` | JavaFX client source and Maven configuration |
| `server/CrisisSync-Server/` | Server, monitor, controls, persistence and Maven configuration |
| `braude-ocsf-plus/` | OCSF Plus framework source |
| `database/` | Database initialization and test reset scripts |
| `diagrams/` | UML diagram exports and model-related files |
| `deliverables/` | Executable client and server JARs |
| `README.md` | Project overview and build/run instructions |
| `REQUIREMENTS.md` | Assignment 1 requirements and acceptance criteria |
| `SPRINT_BACKLOG.md` | Scrum work plan and team responsibilities |
| `ARCHITECTURE.md` | This architecture document |

Executable artifacts:

- [G09_Prototype_Client.jar](deliverables/G09_Prototype_Client.jar)
- [G09_Prototype_Server.jar](deliverables/G09_Prototype_Server.jar)

The JARs are intended to run with Liberica Full JDK 25 (JavaFX included). The server also requires initialized MySQL and database credentials. See the README for launch instructions. The OCSF Plus Maven artifact must be installed locally before building dependent modules from source.

Student E's implementation and refactoring are recorded in [Pull Request #2](https://github.com/mayarserhan/CrisisSync9/pull/2), targeting `feature/student-d-server`. The documented source refactoring is commit `4da174f`; the distributed-test documentation is commit `f56d554`; and the executable deliverables were added in commit `ca94c94`. The final team review and merge remain separate from the reported integration success. As of 14 December, the pull request contains four commits and has no merge conflicts with its base branch; one review is pending.

## 12. Requirements coverage and remaining scope

| Requirement area | Design | Prototype evidence / limitation |
|---|---|---|
| FR-02–03, FR-08–10; NFR-09–10 | Atomic resource reservation with in-transaction checks | Individual equipment availability/version guards and JDBC transaction; not full package locking |
| FR-11–13; NFR-18 | Automatic selection, Strategy and bounded fallback | Modeled; automatic allocation is outside prototype scope |
| FR-14–15 | Task completion, release and dependent-task promotion | Modeled; not implemented in equipment prototype |
| FR-16; NFR-04, NFR-15 | Real-time push and explicit failure feedback | Equipment push and conflict alerts tested locally; quantitative latency targets not measured |
| FR-17–19; NFR-12, NFR-19 | Scheduled/on-demand SLA reporting and extensible generation | Modeled; reporting engine not implemented in prototype |
| FR-01, FR-20; NFR-06–08, NFR-17 | Authorization, security and immutable UTC audit | Operational log and parameterized equipment SQL exist; full security/audit requirements not verified |
| NFR-20 | Four-layer architecture and ECB separation | Package diagram, client boundary refactoring and server monitor delegation; full implementation remains subject to final architecture review |

## 13. Sources and final review

- Course 61756, Assignment 2 instructions (2026–2027), Parts A–C.
- Group 9 `REQUIREMENTS.md` and `SPRINT_BACKLOG.md`.
- Group 9 integrated Visual Paradigm model `G09_Assignment2.vpp` (six design diagrams listed in Section 5).
- Prototype implementation excerpts, local integration logs, Maven output, MySQL results and the team's 14 December distributed-test report.

### Repository and submission verification

The six exported PNG files must be present at the paths referenced in Section 5. Use the original Visual Paradigm model exports, not screenshots of the editor or reconstructed substitutes. Verify that each image renders in GitHub after the team merge. The integrated VPP, PNG and PlantUML source artifacts, database initialization SQL, source code, documentation and `.gitignore` belong in the group repository.

The `.gitignore` must exclude at least `.idea/`, `*.iml`, `target/`, `out/`, `*.class`, `*.vpp.bak` and `*.vpp.lck`. The two explicitly named executable deliverables are maintained in `deliverables/`, separately from build output directories. Existing tracked IDE artifacts, if any, should be reviewed by the team.

The Moodle archive `G09_Assignment2.zip` must contain only these five files at its root:

- `G09_Assignment2.vpp`
- `SPRINT_BACKLOG.md`
- `ARCHITECTURE.md`
- `G09_Prototype_Server.jar`
- `G09_Prototype_Client.jar`

The PNG images are referenced from the GitHub repository; do not add extra files to the five-file Moodle archive. Final review of the PNG exports, model consistency and team merge remains necessary before submission.
