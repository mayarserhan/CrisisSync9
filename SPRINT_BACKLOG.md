# Group 9 — CrisisSync Sprint Backlog

**Course:** 61756 — Software Engineering Methods  |  **Academic year:** 2026–2027

**Draft updated:** 10 December 2026. Team review required before submission.

## 1. Team members and responsibilities

| Student | Full name | ID number | College email | Responsibility |
|---|---|---|---|---|
| A | Osama Asdi | 324238559 | Osama.Asdi@e.braude.ac.il | Activity and Package diagrams; backlog coordination |
| B | Mayar Serhan | 325475440 | Mayar.Serhan@e.braude.ac.il | ECB Class Diagram; design patterns; PNG export |
| C | Ahmad Tkatka | 212790125 | Ahmad.Tkatka@e.braude.ac.il | Sequence diagrams; message and method consistency |
| D | Nadeer Faris | 327636817 | Nadeer.faris@e.braude.ac.il | Server, MySQL, DAO/JDBC, concurrency, server JAR |
| E | Firas Ghaziani | 325486645 | Firas.ghaziani@e.braude.ac.il | JavaFX client, OCSF, broadcast, monitoring coordination, client JAR |

## 2. Scrum roles

- **Product Owner:** Mayar Serhan (Student B).
- **Scrum Master:** Osama Asdi (Student A).
- **Development team:** All five members; Student A maintains the backlog and collects estimates.

## 3. Product Backlog

The backlog covers the Assignment 2 design/prototype and proposed remaining construction work through Assignment 3. References use Group 9’s `REQUIREMENTS.md` and the official Assignment 2 instructions. Assignment 3-specific instructions and dates have not been provided; final scope and scheduling require confirmation. Estimates are team-approved planned person-hours, not recorded actual effort (confirmation received 10 December 2026). Owners outside the agreed Assignment 2 responsibility split are proposed.

| ID | Task | Requirement / source | Acceptance or completion criterion | Target |
|---|---|---|---|---|
| PB-01 | Construct resource reservation and completion Activity Diagram | FR-01–16, FR-20; UC06, UC09, UC25 | Manual/automatic reservation, rollback, completion and release modeled | Sprint 1 |
| PB-02 | Construct SLA Activity Diagram | FR-17–20; NFR-12, NFR-17; UC19, UC20, UC30 | Both triggers, aggregation and exception paths modeled | Sprint 1 |
| PB-03 | Construct layered Package Diagram | NFR-20; AT-23 | Ten preliminary packages and twelve imports; no cycles | Sprint 1 |
| PB-04 | Define ECB architecture and class responsibilities | NFR-18–20 | Identify boundary, control, entity and persistence responsibilities | Sprint 1 |
| PB-05 | Set up backlog, agree roles and collect estimates | Assignment 2, Part C | Team responsibility table and initial planning recorded | Sprint 1 |
| PB-06 | Complete ECB Class Diagram, including infrastructure and relationships | FR-01–20; NFR-20 | Classes, operations, attributes and relationships cover use cases | Sprint 2 |
| PB-07 | Model AllocationStrategy and ReportGenerator extensibility | NFR-18–19; AT-22 | Design pattern and extension points documented | Sprint 2 |
| PB-08 | Model reservation, contention, cancellation and task completion sequences | FR-02–16, FR-20; UC06, UC09, UC25 | Success, conflict, cancellation and completion flows shown | Sprint 2 |
| PB-09 | Model SLA generation and viewing for different months | FR-17–20; UC19, UC20, UC30 | Scheduled and on-demand flows; methods match class diagram | Sprint 2 |
| PB-10 | Align sequence messages and class method signatures with B | NFR-20; Assignment 2, Part A | Every lifeline and message matches class model | Sprint 2 |
| PB-11 | Finish carried-over Activity 1 construction | PB-01 | Native activity diagram saved | Sprint 3 |
| PB-12 | Finish carried-over SLA activity construction | PB-02 | Native activity diagram saved | Sprint 3 |
| PB-13 | Finish carried-over Package Diagram construction | PB-03 | Ten packages and twelve imports drawn | Sprint 3 |
| PB-14 | Prepare backlog draft and collect remaining team estimates | PB-05 | Draft prepared; Scrum roles assigned; estimates remain to be confirmed | Sprint 3 |
| PB-15 | Create MySQL prototype Equipment schema and test data | FR-02–03, FR-08; Assignment 2, Part B | SQL script creates and populates equipment records | Sprint 3 |
| PB-16 | Implement JDBC DAO, read/filter and status update | FR-08–10; NFR-08, NFR-20 | Parameterized server-only queries and verified updates | Sprint 3 |
| PB-17 | Implement atomic equipment contention handling | FR-02, FR-08–10; NFR-09–10 | One winning update; losing requests rejected; no partial changes | Sprint 3 |
| PB-18 | Implement OCSF server request handling and event log | FR-16, FR-20; Assignment 2, Part B | Server handles requests and logs SQL operations and outcomes | Sprint 3 |
| PB-19 | Implement JavaFX connection screen and equipment table/filter | NFR-14–16, NFR-20; Assignment 2, Part B | IP and port configurable; read and update controls work | Sprint 4 |
| PB-20 | Implement client OCSF messages, broadcast refresh and conflict alerts | FR-16; NFR-04, NFR-15 | All clients refresh automatically and losers see conflict | Sprint 4 |
| PB-21 | Implement server broadcast and coordinate monitoring with E | FR-16; Assignment 2, Part B | Connection/disconnection visible; committed updates broadcast | Sprint 4 |
| PB-22 | Integrate server monitoring UI or coordinate its implementation with D | Assignment 2, Part B | Connected and disconnected states visible in real time | Sprint 4 |
| PB-23 | Correct and verify activity models against Group 9 requirements | FR-01, FR-15, FR-17–20; NFR-12, NFR-17 | SLA final-state attribution, audit and missed-month recovery; reservation authorization and faulty-equipment release reviewed | Sprint 4 |
| PB-24 | Align package/class names with prototype code and export model images | NFR-20; AT-23 | No forbidden dependencies; consistent class and package names | Sprint 4 |
| PB-25 | Integrate UML diagrams and review cross-model consistency | Assignment 2, Part A | One VPP model contains all required diagrams | Sprint 4 |
| PB-26 | Build and verify executable server JAR | Assignment 2, Part B | Server launches and connects to MySQL | Sprint 4 |
| PB-27 | Build and verify executable client JAR | Assignment 2, Part B | Client launches and connects to remote server | Sprint 4 |
| PB-28 | Run distributed prototype tests with all members | FR-02, FR-16; NFR-09–10; Assignment 2, Part B | Connection, read, write, broadcast and simultaneous item-101 conflict verified | Sprint 4 |
| PB-29 | Prepare ARCHITECTURE.md with diagrams, design pattern and concurrency explanation (D contributes technical details) | Assignment 2, Part C | Architecture document contains required sections and PNGs | Sprint 4 |
| PB-30 | Finalize backlog and actual sprint outcomes | Assignment 2, Part C | All estimates/owners and historical outcomes confirmed | Sprint 4 |
| PB-31 | Review GitHub artifacts, commits, ZIP contents and defense readiness | Assignment 2, Parts A–C | Required five files, repository evidence and defense scenario ready before deadline | Sprint 4 |
| PB-32 | Implement authentication, roles and server-side authorization | FR-01, FR-04, FR-14, FR-17; NFR-06–07; UC01 | AT-10, AT-12, AT-14, AT-18, AT-19 | Assignment 3 (provisional) |
| PB-33 | Implement incident and task management, dependencies, cancellation and live status screens | FR-06, FR-15–16; NFR-05, NFR-16; UC10, UC24 | Dependency and state validation; AT-13, AT-20 | Assignment 3 (provisional) |
| PB-34 | Implement personnel and equipment repository and availability management | FR-02–05; UC06, UC07 | AT-08–10 | Assignment 3 (provisional) |
| PB-35 | Implement full manual resource-package reservation with task and resource row locks, validation and rollback | FR-05–10; NFR-01–02, NFR-09–10, NFR-14–15 | AT-01–04, AT-08–09 | Assignment 3 (provisional) |
| PB-36 | Implement automatic allocation strategies and bounded fallback attempts, distinguish exhaustion from retry limit and timeout | FR-11–13; NFR-02, NFR-18 | AT-05–07, AT-22; retry limit and deadline cases | Assignment 3 (provisional) |
| PB-37 | Implement appointed commander completion, immutable final state, release and dependent-task promotion | FR-14–16; NFR-03, NFR-14 | AT-13–14; preserve faulty equipment status | Assignment 3 (provisional) |
| PB-38 | Implement request IDs, duplicate handling, delta push and live client refresh | FR-16; NFR-04, NFR-11 | AT-11, AT-13 | Assignment 3 (provisional) |
| PB-39 | Implement extensible SLA generator, UTC eligibility and N/A aggregation | FR-17–19; NFR-05, NFR-17, NFR-19 | AT-15–16, AT-22; latest Completed or Cancelled task timestamp; exclude cancelled incidents and zero Completed tasks | Assignment 3 (provisional) |
| PB-40 | Implement scheduled SLA persistence, missed-month recovery, on-demand generation and stored report viewing | FR-17, FR-20; NFR-12, NFR-14, NFR-17 | AT-17–18; recovery within five minutes of restart | Assignment 3 (provisional) |
| PB-41 | Implement append-only audit, secure credentials, TLS and parameterized queries | FR-20; NFR-07–08, NFR-17 | AT-19; SYSTEM/user identifiers and UTC timestamps | Assignment 3 (provisional) |
| PB-42 | Implement automatic reconnect, synchronized snapshot, graceful shutdown and recovery | NFR-13 | AT-21 | Assignment 3 (provisional) |
| PB-43 | Complete accessible responsive GUI, explicit status badges, human-readable errors and UTC offsets | NFR-14–17 | AT-20 and relevant operation acceptance tests | Assignment 3 (provisional) |
| PB-44 | Execute requirements acceptance suite and concurrency/performance/security checks with D and E | FR-01–20; NFR-01–20 | AT-01–23, plus retry-limit and timeout cases; record actual results | Assignment 3 (provisional) |
| PB-45 | Review extensibility, package dependencies and model/code consistency | NFR-18–20 | AT-22–23; no forbidden cross-layer dependencies | Assignment 3 (provisional) |
| PB-46 | Integrate final system, resolve defects, update documentation and prepare Assignment 3 submission | FR-01–20; NFR-01–20 | Acceptance results, executable builds and documentation reviewed | Assignment 3 (provisional) |

## 4. Sprint Backlog

The lecturer confirmed that Assignment 2 requires exactly four weekly sprints. The four dated sprints below follow the detailed assignment instructions. Remaining Assignment 3 development is retained in the Product Backlog (PB-32–PB-46), outside the four-sprint plan.

Status rules: **Done** = confirmed construction completed; **Carried over** = not completed in the originally planned sprint (later continuation identified); **Pending confirmation** = historical outcome not supplied by owner; **In progress** / **Planned** = current or future work. At each sprint close, replace provisional statuses with Done or Carried over after team verification. The 10 December progress update below does not establish the dates of earlier completions. Do not backdate completion or claim unverified work. Construction Done does not imply final integration or acceptance.

### Current progress — 10 December 2026

| Student | Current reported status | Remaining work / dependency |
|---|---|---|
| A — Osama | Done: assigned diagram construction and backlog preparation | Participate in final consistency checks and update sprint outcomes |
| B — Mayar | Done: assigned class diagram and design work (PB-04, PB-06, PB-07) | Confirm historical completion dates and final integration |
| C — Ahmad | Partially complete: first sequence diagram done; second not started | Complete SLA sequence diagram (PB-09) and cross-model verification (PB-10) |
| D — Nadeer | Done: assigned server-side work (PB-15–18) | Joint integration and verification of server broadcast and executable build (PB-21, PB-26) |
| E — Firas | In progress: client implementation nearly complete | Await final diagrams, align implementation and verify client build |

Reported by the Scrum Master. The first sequence diagram is interpreted as PB-08 (reservation); confirm if the completed diagram is instead the SLA sequence. Mayar’s and Ahmad’s exact historical completion dates have not been supplied, so earlier sprint rows retain Pending confirmation where appropriate. Sprint 4 integration, documentation and defense tests are not assumed complete. The original estimates and owners are retained.

### Sprint 1

**Period:** 20–26 November 2026

**Sprint Goal:** Construct activity and package models and define ECB architecture.

| Backlog ID | Task | Owner (student) | Est. person-hours | Status |
|---|---|---|---:|---|
| PB-01 | Construct resource reservation and completion Activity Diagram | A | 10 | Carried over |
| PB-02 | Construct SLA Activity Diagram | A | 6 | Carried over |
| PB-03 | Construct layered Package Diagram | A | 3 | Carried over |
| PB-04 | Define ECB architecture and class responsibilities | B | 3 | Pending confirmation |
| PB-05 | Set up backlog, agree roles and collect estimates | A | 2 | Carried over |

**Estimated total:** 24 person-hours (approved estimates).

**Sprint review:** Other members’ historical outcomes require confirmation; incomplete items must be carried into the next applicable sprint.

### Sprint 2

**Period:** 27 November–3 December 2026

**Sprint Goal:** Complete ECB class design, design patterns and sequence models.

| Backlog ID | Task | Owner (student) | Est. person-hours | Status |
|---|---|---|---:|---|
| PB-06 | Complete ECB Class Diagram, including infrastructure and relationships | B | 12 | Pending confirmation |
| PB-07 | Model AllocationStrategy and ReportGenerator extensibility | B | 4 | Pending confirmation |
| PB-08 | Model reservation, contention, cancellation and task completion sequences | C | 8 | Pending confirmation |
| PB-09 | Model SLA generation and viewing for different months | C | 5 | Carried over |
| PB-10 | Align sequence messages and class method signatures with B | C | 3 | Carried over |

**Estimated total:** 32 person-hours (approved estimates).

**Sprint review:** Other members’ historical outcomes require confirmation; incomplete items must be carried into the next applicable sprint.

### Sprint 3

**Period:** 4–10 December 2026

**Sprint Goal:** Prepare MySQL and OCSF server prototype with concurrency protection; finish carried-over diagrams.

| Backlog ID | Task | Owner (student) | Est. person-hours | Status |
|---|---|---|---:|---|
| PB-11 | Finish carried-over Activity 1 construction | A | 2 | Done |
| PB-12 | Finish carried-over SLA activity construction | A | 2 | Done |
| PB-13 | Finish carried-over Package Diagram construction | A | 1 | Done |
| PB-14 | Prepare backlog draft and collect remaining team estimates | A | 3 | Done |
| PB-15 | Create MySQL prototype Equipment schema and test data | D | 4 | Done |
| PB-16 | Implement JDBC DAO, read/filter and status update | D | 6 | Done |
| PB-17 | Implement atomic equipment contention handling | D | 6 | Done |
| PB-18 | Implement OCSF server request handling and event log | D | 5 | Done |

**Estimated total:** 29 person-hours (approved estimates).

**Sprint review (10 December):** Osama reports his assigned work finished and confirms the team estimates. Nadeer reports his server-side work finished. Mayar reports her assigned class/design work finished. Ahmad has completed one sequence diagram but has not started the second. Firas reports his client work nearly finished, awaiting final diagrams for coordination. Final integration and acceptance checks remain open.

### Sprint 4

**Period:** 11–17 December 2026

**Sprint Goal:** Integrate JavaFX, live broadcast and four-station testing; finalize Assignment 2 before 17 December at 08:30.

| Backlog ID | Task | Owner (student) | Est. person-hours | Status |
|---|---|---|---:|---|
| PB-19 | Implement JavaFX connection screen and equipment table/filter | E | 7 | In progress |
| PB-20 | Implement client OCSF messages, broadcast refresh and conflict alerts | E | 5 | In progress |
| PB-21 | Implement server broadcast and coordinate monitoring with E | D | 3 | Planned |
| PB-22 | Integrate server monitoring UI or coordinate its implementation with D | E | 3 | In progress |
| PB-23 | Correct and verify activity models against Group 9 requirements | A | 3 | Planned |
| PB-24 | Align package/class names with prototype code and export model images | B | 3 | Planned |
| PB-25 | Integrate UML diagrams and review cross-model consistency | C | 3 | Planned |
| PB-26 | Build and verify executable server JAR | D | 2 | Planned |
| PB-27 | Build and verify executable client JAR | E | 2 | In progress |
| PB-28 | Run distributed prototype tests with all members | D + E | 4 | Planned |
| PB-29 | Prepare ARCHITECTURE.md with diagrams, design pattern and concurrency explanation (D contributes technical details) | B + C | 3 | Planned |
| PB-30 | Finalize backlog and actual sprint outcomes | A | 2 | Planned |
| PB-31 | Review GitHub artifacts, commits, ZIP contents and defense readiness | A + all | 3 | Planned |

**Estimated total:** 43 person-hours (approved estimates for original Sprint 4 tasks).

**Carry-over work:** PB-09 (Ahmad, SLA sequence diagram) and PB-10 (Ahmad, cross-model message/method consistency) must be completed before integration. Original estimates of 5 and 3 person-hours are retained; remaining effort and any earlier partial effort need confirmation. PB-25 depends on completion of both sequence diagrams. Firas's final coordination depends on the completed diagrams.

## 5. Review before submission

- Scrum roles assigned: Mayar Serhan (Product Owner) and Osama Asdi (Scrum Master).
- Task estimates approved by the team on 10 December. Current member progress recorded; confirm exact earlier sprint outcomes, remaining carry-over effort and final integration results.
- Four weekly sprints confirmed by the lecturer, as reported by the Scrum Master. Refine Assignment 3 scope after instructions are available.
- Verify the final UML model and code against the Group 9 requirements, including SLA eligibility, audit logging and scheduler recovery.
- Confirm that the five-member team’s defense arrangement follows lecturer instructions.
- Commit the reviewed file at the repository root and include it in the Assignment 2 ZIP.

## 6. Sources

- Group 9 `REQUIREMENTS.md` (FR-01–20, NFR-01–20, traceability matrix, AT-01–23).
- `61756_Assignment_2_תשפז.pdf`, especially Parts A–C and submission instructions.
- Group 9 five-student responsibility table supplied by the team; Scrum Master’s team progress and estimate approval update on 10 December 2026.
