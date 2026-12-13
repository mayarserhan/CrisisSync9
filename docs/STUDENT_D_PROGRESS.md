# CrisisSync — Student D Development and Test Record

- **Course:** 61756 — Software Engineering Methods
- **Assignment:** 2 — Distributed Prototype (OCSF + JDBC)
- **Role:** Student D — Server, Database and Concurrency Control
- **Record date:** 2026-12-02
**Status:** Server core, audit/monitoring backend, explicit JDBC transactions and standalone console JAR verified locally. Team integration and final graphical delivery remain pending.
**Revision:** 2 — includes audit, transaction, edge-case and standalone JAR evidence.

## 1. Scope and objectives

Student D is responsible for the MySQL prototype database, JDBC/DAO layer, server-side equipment operations, concurrency control, server-side communication and event logging, and the executable server JAR. The client UI and graphical server monitor are coordinated with Student E. Package, class and sequence definitions must be aligned with Students A, B and C respectively.

This record documents work actually completed and screenshots captured during development. It is supporting documentation for the team's repository, not the final `ARCHITECTURE.md` or the assignment submission ZIP. The assignment requires English model, source code, SQL and documentation (Assignment 2, pp. 1, 3–6).

## 2. Development environment and workspace

| Component | Configuration |
|---|---|
| IDE | IntelliJ IDEA 2026.2.4 |
| Java runtime | BellSoft Liberica JDK 25 Full |
| Build system | Maven (bundled with IntelliJ) |
| Database | MySQL, administered through MySQL Workbench |
| JDBC dependency | `com.mysql:mysql-connector-j:9.5.0` |
| Communication framework | `il.ac.braude:braude-ocsf-plus:2.0.0` |
| Server default port | `5555` (proposed, configurable using a program argument) |
| Local test host | `127.0.0.1` |
| Database URL | `jdbc:mysql://localhost:3306/crisissync_proto` |

The database is accessed only by server-side code. Credentials are read from `DB_USER` and `DB_PASSWORD` environment variables; no credentials are recorded here. The local account used for development was `root`; use a suitably restricted database account for deployment. Do not commit secrets or local run configurations containing them.

The reusable OCSF+ framework was copied from the course Exercise 5 workspace into the new CrisisSync workspace, built with `mvn clean install`, and imported as a Maven dependency. The Exercise 5 business logic was not reused. The framework is currently installed in the developer's local Maven repository; a reproducible team build still needs to be agreed. Maven was invoked using the IntelliJ bundled executable at `C:/Program Files/JetBrains/IntelliJ IDEA 2026.2.4/plugins/maven-plugin/lib/maven3/bin/mvn.cmd`.

```text
C:/workspace/CrisisSync/
  database/
    equipment_setup.sql
    race_condition_reset.sql
  braude-ocsf-plus/
  server/
    CrisisSync-Server/
      pom.xml
      src/main/java/com/crisissync/
        common/entity/
        common/protocol/
        server/control/
        server/dao/
        server/ServerMain.java
      src/test/java/com/crisissync/server/integration/
  docs/
  tests/evidence/
```

The path layout is local and provisional; it has not yet been confirmed against the team's repository structure.

[Evidence: Maven JDBC dependency](../tests/evidence/02_maven_mysql_dependency.png) · [OCSF Maven installation](../tests/evidence/08_ocsf_maven_install.png) · [Project structure](../tests/evidence/09_server_project_structure.png)

## 3. Database implementation

The `crisissync_proto` schema and `Equipment` table were created in MySQL Workbench using the lecturer's supplied SQL script (Assignment 2, pp. 3–4). The Java prototype does not create the schema.

| Column | Type / constraints |
|---|---|
| `equipment_id` | `INT PRIMARY KEY` |
| `equipment_type` | `VARCHAR(50) NOT NULL` |
| `status` | `VARCHAR(30) NOT NULL` |
| `current_station_id` | `INT NOT NULL` |
| `engine_hours` | `INT NOT NULL` |
| `last_status_update` | `DATETIME NOT NULL` |
| `version` | `INT NOT NULL DEFAULT 1` |

Initial dataset (all versions = 1):

| ID | Type | Status | Station | Engine hours |
|---:|---|---|---:|---:|
| 101 | Ambulance | Available | 1 | 420 |
| 102 | FireTruck | Available | 1 | 890 |
| 103 | Bulldozer | OutOfService | 2 | 1540 |
| 104 | DecontaminationTent | Available | 3 | 110 |
| 105 | Generator | Reserved | 2 | 630 |

![Initial equipment table in MySQL Workbench](../tests/evidence/01_database_setup.png)

## 4. Server architecture and implemented classes

Current request flow:

```text
OCSF client
    -> CrisisSyncServer (extends EnhancedServer, which extends AbstractServer)
        -> EquipmentControl
            -> EquipmentDAO
                -> DatabaseConnection
                    -> MySQL
```

Responses use the course framework's `MessageEnvelope`; successful writes produce an `EQUIPMENT_UPDATED` push via `sendToAllClients`. This is an implementation overview, not a replacement for the official UML diagrams.

| Package / class | Implemented responsibility |
|---|---|
| `common.entity.Equipment` | Serializable immutable record for the seven database fields. |
| `common.entity.EquipmentStatus` | `Available`, `Reserved`, `OutOfService`. |
| `common.entity.EquipmentType` | Five equipment types from the supplied database schema. |
| `common.protocol.EquipmentAction` | `GET_EQUIPMENT`, `UPDATE_EQUIPMENT`, `EQUIPMENT_UPDATED`. |
| `common.protocol.EquipmentUpdateRequest` | Serializable record containing equipment ID, new status, new station ID and expected version. |
| `server.dao.DatabaseConnection` | Creates independent JDBC connections using environment-based credentials. |
| `server.dao.EquipmentDAO` | `findAll()`, `findById(int)`, `tryUpdate(int, EquipmentStatus, int, int)`, `tryUpdateAndGet(int, EquipmentStatus, int, int)`, and private `mapEquipment(ResultSet)`. |
| `server.control.EquipmentControl` | `getAllEquipment()` and `updateEquipment(EquipmentUpdateRequest)`; delegates writes to the transactional DAO operation `tryUpdateAndGet`. |
| `server.control.CrisisSyncServer` | Registers read and update handlers, validates basic update payloads, returns responses, broadcasts committed updates, delegates lifecycle events and operation logging to the monitoring controller, and exposes `getMonitorControl()`. |
| `server.control.ServerMonitorControl` | Maintains synchronized client snapshots, connection state and timestamped in-memory audit events; exposes `getClients()`, `getAuditLog()` and `getConnectedCount()`. |
| `server.ServerMain` | Starts the server on the selected port, keeps the process alive, and closes it during shutdown. |

The OCSF+ `EnhancedServer` already provides command dispatch using `registerHandler`, session registration and lifecycle hooks. The reusable `MessageEnvelope` supports correlation IDs, typed serializable payloads and response statuses. The shared class names and protocol are proposed implementation decisions and need agreement with the client and UML owners. The dispatcher is a framework feature; it does not by itself establish that the team's required domain design pattern is complete.

[Evidence: entity record](../tests/evidence/04_entity_model.png) · [server startup](../tests/evidence/10_server_startup.png)

## 5. Communication contract (current implementation)

| Action | Direction | Payload / result |
|---|---|---|
| `GET_EQUIPMENT` | Client to server | Request payload `null`; response `OK` with serializable `ArrayList<Equipment>`. |
| `UPDATE_EQUIPMENT` | Client to server | `EquipmentUpdateRequest`; response `OK` with updated `Equipment`, `CONFLICT` if the conditional update affects zero rows, or `BAD_REQUEST` for an invalid payload/null status. |
| `EQUIPMENT_UPDATED` | Server to all connected clients | Unsolicited `MessageEnvelope.push` with updated `Equipment`; correlation ID is null. |

Requests and their direct responses share a correlation ID. A broadcast is a separate message and may arrive before the direct response. A client should use the equipment ID and version to apply updates and must not overwrite newer state with older data. The client-side ordering rule is not yet verified with Student E's final implementation.

## 6. Optimistic locking and update logic

The implemented design uses an atomic conditional `UPDATE` with a version check for all writes. A reservation request additionally requires the current status to be `Available`.

```sql
UPDATE Equipment
SET status = ?,
    current_station_id = ?,
    last_status_update = NOW(),
    version = version + 1
WHERE equipment_id = ?
  AND version = ?
  AND status = 'Available';
```

The final condition is appended only for requests setting the status to `Reserved`; other status updates use the ID and version conditions. This policy is provisional and must be reviewed against the system story and team's requirements (e.g., editing an already reserved item).

All values are bound with `PreparedStatement`. Each DAO operation uses its own connection. The original auto-commit implementation was replaced by an explicit JDBC transaction. A conditional SQL statement either modifies one row or changes no rows:

- `executeUpdate() == 1`: write succeeded; the version increases by one.
- `executeUpdate() == 0`: the row did not match the conditions; the server returns a conflict.
- A SQL exception is handled as an error, not a concurrency success.

The updated DAO uses `connection.setAutoCommit(false)`. It performs the conditional UPDATE and reads back the updated row on the same connection before committing. If zero rows match, it rolls back and returns an empty result; SQL or runtime exceptions trigger an attempted rollback. The control returns the committed snapshot, and the server broadcasts it before returning the successful correlated response. Rejected updates do not generate a new broadcast.

The transaction closes the earlier update/read-back race window. It does not guarantee that broadcasts from two separately committed concurrent writes arrive in commit order. The client must compare versions for both snapshots and push messages and preserve the version associated with the user's edit. This client behavior still needs integration testing. A full-system multi-resource bundle reservation is outside the scope of the single-equipment prototype and must be modeled separately.

## 7. Verified test results

The following results were observed in actual console / Workbench screenshots on 2026-12-02. The Java test programs were executed locally by the developer. They are not claimed to be exhaustive automated regression tests.

| Test | Observed result | Status |
|---|---|---|
| Initial MySQL setup | Five rows, versions initialized to 1 | PASS |
| JDBC connectivity | All five records read; exit code 0 | PASS |
| DAO read and mapping | Five `Equipment` objects; exit code 0 | PASS |
| DAO reservation race (3 threads) | 1 success, 2 conflicts; Client 2 / station 3 won | PASS |
| Database reset | Equipment 101 Available, station 1, version 3 | PASS |
| OCSF framework build | Maven `BUILD SUCCESS` | PASS |
| Server startup | Listening on port 5555 | PASS |
| OCSF read integration | Client connected, received 5 records, disconnected; exit code 0 | PASS |
| OCSF reservation race (3 local connections) | 1 success, 2 conflicts, 3 broadcasts; all synchronized; exit code 0 | PASS |
| Independent MySQL verification | Equipment 101 Reserved, station 4, version 4 | PASS |
| Audit log regression | 3 unique sessions; 1 success, 2 conflicts, 3 broadcasts; version 6 to 7 | PASS |
| Transaction regression | 1 success, 2 conflicts, 3 broadcasts; version 8 to 9 | PASS |
| Edge cases | All six scenarios passed; final state Available, station 1, version 13 | PASS |
| Maven Shade packaging | BUILD SUCCESS; shaded JAR generated | PASS |
| Standalone JAR startup | Port 5555, outside IntelliJ | PASS |
| Standalone JAR OCSF race | 1 success, 2 conflicts, 3 broadcasts; version 13 to 14 | PASS |

### 7.1 JDBC and DAO read

The first console test verified the connection and printed all five rows. The same `DatabaseConnectionTest` class was then used to verify DAO object mapping, and later repurposed for the DAO concurrency test. The original JDBC/read outputs are retained as evidence; separate permanent regression tests are still desirable.

![Successful JDBC connection](../tests/evidence/03_jdbc_connection_test.png)

![DAO read and mapping](../tests/evidence/05_dao_read_test.png)

### 7.2 DAO concurrency test

Three worker threads shared the same expected version of equipment 101 and were released using a `CyclicBarrier`. One worker succeeded (station 3); the other two encountered conflicts. The test asserted one winner, the winning station, the Reserved status and a version increment of exactly one.

![DAO race condition test](../tests/evidence/06_dao_race_condition_test.png)

The database was subsequently reset to Available at station 1, increasing the version to 3 rather than resetting it to 1.

[Evidence: database reset](../tests/evidence/07_database_reset.png)

### 7.3 OCSF read integration

`ServerReadTest` (under `src/test/java/com/crisissync/server/integration`) uses a local `AbstractClient`, sends `GET_EQUIPMENT`, checks the correlation ID and payload, receives five equipment records, and closes the connection.

![OCSF read test - client console](../tests/evidence/11_ocsf_read_client.png)

![OCSF read test - server console](../tests/evidence/12_ocsf_read_server.png)

### 7.4 End-to-end local reservation race and broadcast

`ServerRaceConditionTest` connects three OCSF clients to the server. All read equipment 101 in state Available, station 1, version 3. Each submits a reservation to a different station using the same expected version. The test verifies direct response statuses, one broadcast per client among the expected messages, equal updated equipment records, and matching final state read back from the server.

| Test client | Requested station | Observed direct response |
|---|---:|---|
| Client 1 | 2 | CONFLICT |
| Client 2 | 3 | CONFLICT |
| Client 3 | 4 | OK |

Observed totals: **1 success, 2 conflicts, 3 broadcasts received, all clients synchronized.** The winning station may differ in a future run.

![OCSF race condition and broadcast - client console](../tests/evidence/13_ocsf_race_condition_client.png)

![OCSF race condition and broadcast - server console](../tests/evidence/14_ocsf_race_condition_server.png)

### 7.5 Independent database verification

After the OCSF race, the developer ran a read-only SELECT in Workbench. The database confirmed equipment 101, Ambulance, Reserved, station 4, engine hours 420, version 4. The displayed timestamp was `2026-12-02 14:39:43`.

![Final state verified directly in MySQL](../tests/evidence/15_mysql_final_state.png)

These screenshots establish local end-to-end operation through OCSF and MySQL. They do not establish operation across four separate computers or final graphical client synchronization.

### 7.6 Monitoring backend and audit regression

`ServerMonitorControl` was added without modifying the course framework. The server obtains session IDs using `getSessionManager().getClientId(client)` and supplies IP and host name from the connected socket. It retains disconnected clients with status `DISCONNECTED` and serializes access to the in-memory log and client snapshots using synchronized methods. The connection/disconnection hooks in `EnhancedServer` are overridden by the domain server. A reconnect receives a new session ID under the current framework. The local host name resolved to the loopback address in these tests.

Student E can obtain the monitoring backend through the same running server instance:

```java
server.getMonitorControl().getClients();
server.getMonitorControl().getAuditLog();
server.getMonitorControl().getConnectedCount();
```

The monitor getters are implemented, but no JavaFX rendering or snapshot-specific assertions have yet been verified. Audit storage is in-memory and currently unbounded; no persistent audit store is claimed. The GUI must update controls on the JavaFX application thread.

The audit regression recorded three incoming write requests at `14:52:40.899`, all with expected version 6. CLIENT-2 won at station 3 (version 7); CLIENT-1 and CLIENT-3 received conflicts. All three test connections received the updated state. Connection and disconnection events were logged with the unique IDs and timestamps.

[Evidence: monitor class](../tests/evidence/16_monitor_control.png)

![Audit regression client](../tests/evidence/17_audit_log_regression_test.png)

![Audit regression server](../tests/evidence/18_audit_log_server_verification.png)

### 7.7 Transaction regression

After switching to an explicit JDBC transaction with UPDATE, read-back and COMMIT (ROLLBACK on a rejected conditional update or exception), the existing three-client test passed again. Requests arrived at `15:01:15.507` with expected version 8. CLIENT-3 won, station 4, version 9; two requests conflicted and three broadcasts were received. This verifies the previously tested reservation scenario after the code change, not every possible transaction interleaving or database exception.

![Transaction regression client](../tests/evidence/19_transaction_regression_test.png)

![Transaction regression server](../tests/evidence/20_transaction_server_log.png)

### 7.8 Edge-case integration tests

`ServerEdgeCasesTest.main()` was run against the server after the transaction regression, starting with equipment 101 Reserved at version 9. It compared rejected operations against the prior state, and successful operations against the server response, broadcast and subsequent read.

| Scenario | Expected | Observed | Version after operation |
|---|---|---|---:|
| Stale version (8 rather than 9) | CONFLICT | PASS | 9 |
| Already reserved, current version | CONFLICT | PASS | 9 |
| Release equipment | OK | PASS | 10 |
| Reserve available equipment | OK | PASS | 11 |
| Mark equipment out of service | OK | PASS | 12 |
| Restore equipment availability | OK | PASS | 13 |

Final state: equipment 101, Available, station 1, version 13. The permitted status transitions are the current prototype policy, not an independently validated complete domain policy. The test checks normal status changes and the specific conflict cases; it does not cover all invalid inputs, failure modes or competing updates.

![All six edge cases passed](../tests/evidence/21_edge_cases_test.png)

![Edge-case server audit log](../tests/evidence/22_edge_cases_server_log.png)

### 7.9 Standalone server JAR

Maven Shade Plugin 3.6.1 was configured with `com.crisissync.server.ServerMain` as the manifest entry point, a service resource transformer, and signature resource exclusions. The build command `clean package -DskipTests` completed successfully. The main-method integration tests are run manually; the build success is not a claim that Maven automatically executed them.

The generated `target/CrisisSync-Server.jar` was displayed as 4,439 KB in Windows Explorer. The unshaded `original-CrisisSync-Server.jar` was displayed as 24 KB. Maven reported overlapping `META-INF/MANIFEST.MF` resources, but successfully produced the shaded artifact. The shaded artifact was run in PowerShell with Liberica JDK 25 Full and environment-based MySQL credentials. It listened on port 5555, and the subsequent race test confirmed working database reads, writes, conflicts and broadcast delivery. A separate initial read event appears in the PowerShell log; the separate standalone `ServerReadTest` client result was not captured in the supplied screenshots.

| Standalone race result | Observation |
|---|---|
| Requests | Three, expected version 13, logged at 15:13:42.890 |
| Winner | CLIENT-4 (third connection of this race; station 4) |
| Direct responses | 1 OK, 2 CONFLICT |
| Broadcasts received | 3 |
| Final state read through OCSF | Reserved, station 4, version 14 |
| Test exit | 0 |

The final state in this run was confirmed via the test's read-back through the server, not a new independent Workbench screenshot. The earlier Workbench verification is retained in Section 7.5. The current JAR has a console entry point; it is not yet the final graphical server submission artifact or evidence of four-computer testing.

![Maven Shade build and generated JAR](../tests/evidence/23_jar_build.png)

![Standalone server startup](../tests/evidence/24_jar_startup.png)

![Standalone JAR race test](../tests/evidence/25_jar_race_condition_test.png)

![Standalone PowerShell server log](../tests/evidence/26_jar_server_log.png)

## 8. Reproducing the current local tests

1. Start MySQL and ensure `crisissync_proto.Equipment` exists with the supplied five rows. Do not re-run the non-idempotent table creation script on an already initialized database.
2. Ensure the course OCSF+ dependency is available to Maven and the project uses Liberica JDK 25 Full.
3. Set `DB_USER` and `DB_PASSWORD` in the local server run configuration. Run `com.crisissync.server.ServerMain` (default port 5555).
4. Run `ServerReadTest.main()` with the server running.
5. Before each reservation race, make equipment 101 Available using the test reset below. Run `ServerRaceConditionTest.main()` and verify the resulting state in MySQL.
6. Immediately after a successful reservation race (equipment 101 Reserved), run `ServerEdgeCasesTest.main()` to verify the six scenarios. It leaves equipment 101 Available at station 1 with an incremented version.
7. Preserve screenshots of client, server and independent database output. These main-method tests are intended for an isolated local test database; do not run them against shared production data.
8. To build the current console JAR, use the PowerShell commands below from the server project directory after installing the OCSF+ dependency. Stop the IDE server before starting the standalone JAR. Keep PowerShell open while running the client test programs.

```powershell
cd C:\workspace\CrisisSync\server\CrisisSync-Server
$env:JAVA_HOME = "C:\Program Files\BellSoft\LibericaJDK-25-Full"
$mvn = "C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.4\plugins\maven-plugin\lib\maven3\bin\mvn.cmd"
& $mvn clean package -DskipTests
$env:DB_USER = "root"
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "MySQL Password" -AsSecureString)).Password
& "$env:JAVA_HOME\bin\java.exe" -jar ".\target\CrisisSync-Server.jar" 5555
```

Use your local database credentials only. After testing, stop the process with Ctrl+C and clear the password variable with `Remove-Item Env:DB_PASSWORD` (or close the shell).

Test reset (development database only; run with no competing clients):

```sql
UPDATE crisissync_proto.Equipment
SET status = 'Available',
    current_station_id = 1,
    last_status_update = NOW(),
    version = version + 1
WHERE equipment_id = 101;

SELECT * FROM crisissync_proto.Equipment
WHERE equipment_id = 101;
```

The latest Workbench tab showed unsaved edits containing the SELECT only; ensure the saved `race_condition_reset.sql` retains the reset statement. The latest standalone test left equipment 101 Reserved at station 4, version 14, as reported by the server and its read-back test. Run the reset before another race; do not reset the version counter to 1.

## 9. Remaining work and integration dependencies

- [x] Improve server audit events with unique session IDs, timestamps and operation outcomes; local console regression passed.
- [x] Implement connection-state and audit snapshot backend for the server monitor; actual JavaFX rendering remains pending.
- [x] Use a single JDBC transaction for conditional update and read-back; local reservation regression passed.
- [x] Verify six specified status/version edge cases using the current prototype policy.
- [x] Package and test a standalone console server JAR using Maven Shade, including OCSF+ and MySQL dependencies.
- [ ] Coordinate shared entity/protocol sources, method signatures and package names with Students A, B, C and E. Align against the final `REQUIREMENTS.md` and system story, not yet inspected in this session.
- [ ] Review missing equipment, invalid IDs/station values, malformed requests, database failures, monitor getters/reconnect behavior, and overlapping legitimate writes. Ensure version-aware client merging and that an ongoing edit retains its original expected version. The six verified tests do not exhaust these scenarios.
- [ ] Preserve permanent, repeatable test cases and consider automating them through Maven/JUnit. Existing integration tests are manually launched main methods, not a complete Maven regression suite. Move the temporary DAO test out of production sources before final packaging.
- [ ] Agree on a reproducible team build for OCSF+ and common code; inspect actual project files and exclude credentials, local IDE configurations and build artifacts from version control.
- [ ] Integrate Student E's JavaFX server monitor and final client, verify monitor snapshots and UI responsiveness, and package the final `G<GroupNum>_Prototype_Server.jar`. The final group number and graphical entry point have not been confirmed.
- [ ] Perform the required live test on one server computer and three separate client computers; verify disconnect/reconnect, read, write, live broadcast and reservation conflicts. All tests to date used localhost.
- [ ] Commit source, SQL, documentation and evidence to the team repository as agreed; update `ARCHITECTURE.md` and `SPRINT_BACKLOG.md`. No team repository push has been verified in this session.

## 10. Team delivery milestones

| Target | Milestone |
|---|---|
| 2026-12-10 | Proposed team cutoff for individual core deliverables, consistent with the lecturer's suggested end of Sprint 3 for server/database work. |
| 2026-12-11 to 2026-12-16 | Proposed integration, four-machine testing, defect fixes, final documentation and defense preparation. |
| 2026-12-17, 08:30 | Official assignment submission deadline; practical defense scheduled on the same date. |

The assignment document describes four-person teams, while our internal role allocation includes five members. Confirm how the team should be represented in the official submission. The grading table also mentions five sprints while the detailed instructions describe four; the team should confirm the expected count rather than assume a resolution.

## 11. Suggested technical paragraph for ARCHITECTURE.md

> The CrisisSync prototype centralizes all database access in the OCSF server. Equipment operations are separated into a control layer and a JDBC DAO layer, using prepared statements and independent database connections. Optimistic concurrency control uses a version field and an atomic conditional UPDATE; reservations additionally require the current status to be Available. The update and read-back run in a single JDBC transaction with explicit commit or rollback. A committed update increments the version and triggers an OCSF broadcast, while a failed conditional update returns a conflict to the requester. A synchronized monitoring controller tracks client session IDs, connection status and timestamped audit events. Local integration tests with three OCSF connections confirmed one successful reservation, two conflicts, consistent broadcast data at all clients and matching MySQL state. Six additional version and status cases passed, and the standalone shaded console server JAR was verified against the same three-client race. Four-computer testing, client-side version-aware merging and graphical monitoring integration remain pending as of 2026-12-02.

## 12. Reference and evidence notes

- Course handout: `61756_Assignment_2_תשפז.pdf`, especially pp. 3–5 (prototype/database/concurrency), p. 6 (documentation/submission) and p. 7 (defense).
- Course OCSF+ framework: `EnhancedServer.java`, `MessageEnvelope.java`, `RequestHandler.java`, `ClientSessionManager.java`, `ConnectionToClient.java`, version 2.0.0.
- Screenshots: original development screenshots captured on 2026-12-02 and converted to PNG for this record; no credentials are intentionally included.
- The actual local Java files, SQL scripts and executable JAR are not included in this evidence package. The record is based on the code exchanged during development and the observed execution outputs, not a fresh independent build or repository audit.
