# 🎨 Architecture Diagrams

## 📊 System Overview

```
┌────────────────────────────────────────────────────────────────────┐
│                    Security Event Log Analyzer                     │
│                         (Mini SIEM System)                         │
└────────────────────────────────────────────────────────────────────┘

                              ┌──────────┐
                              │   User   │
                              └────┬─────┘
                                   │
                                   ▼
                    ┌──────────────────────────┐
                    │    REST API Layer        │
                    │  (Spring Boot Web)       │
                    └──────────┬───────────────┘
                               │
        ┌──────────────────────┼──────────────────────┐
        │                      │                      │
        ▼                      ▼                      ▼
┌───────────────┐    ┌─────────────────┐    ┌───────────────┐
│   Alerts      │    │    Events       │    │  User Risk    │
│  Controller   │    │   Controller    │    │  Controller   │
└───────┬───────┘    └────────┬────────┘    └───────┬───────┘
        │                     │                      │
        └─────────────────────┼──────────────────────┘
                              │
                              ▼
                ┌─────────────────────────────┐
                │     Service Layer           │
                │  (Business Logic + DSA)     │
                └──────────┬──────────────────┘
                           │
        ┌──────────────────┼──────────────────┐
        │                  │                  │
        ▼                  ▼                  ▼
┌──────────────┐  ┌────────────────┐  ┌──────────────┐
│     Log      │  │     Event      │  │    Threat    │
│  Ingestion   │  │   Processor    │  │  Detection   │
│   Service    │  │    Service     │  │   Service    │
└──────┬───────┘  └────────┬───────┘  └──────┬───────┘
       │                   │                  │
       └───────────────────┼──────────────────┘
                           │
                           ▼
                ┌──────────────────────┐
                │  Repository Layer    │
                │     (Spring Data)    │
                └──────────┬───────────┘
                           │
                           ▼
                ┌──────────────────────┐
                │    H2 / MySQL        │
                │     Database         │
                └──────────────────────┘
```

---

## 🔄 Data Flow Diagram

### Flow 1: Log Ingestion & Processing

```
┌─────────────┐
│  CSV/JSON   │
│  Log File   │
└──────┬──────┘
       │
       │ 1. Read line-by-line
       │    (BufferedReader)
       ▼
┌──────────────────────┐
│  LogIngestionService │
│  - Parse CSV/JSON    │
│  - Create Event obj  │
└──────┬───────────────┘
       │
       │ 2. Save to DB
       ▼
┌──────────────────────┐
│  SecurityEvent       │
│  Repository          │
└──────┬───────────────┘
       │
       │ 3. Process event
       ▼
┌──────────────────────┐
│  EventProcessor      │
│  - Add to HashMap    │
│  - Add to Queue      │
│  - Add to PrioQueue  │
└──────┬───────────────┘
       │
       │ 4. Detect threats
       ▼
┌──────────────────────┐
│  ThreatDetection     │
│  - Apply rules       │
│  - Generate alerts   │
│  - Update risk       │
└──────┬───────────────┘
       │
       │ 5. Store results
       ▼
┌──────────────────────┐
│  Alert & RiskScore   │
│  Repositories        │
└──────────────────────┘
```

---

## 🧵 Multithreading Architecture

```
┌─────────────────────────────────────────────────────────────┐
│              ExecutorService (Thread Pool)                  │
│                    Size: 3 Threads                          │
└─────────────────────────────────────────────────────────────┘

┌───────────────────┐  ┌───────────────────┐  ┌──────────────────┐
│   Thread 1        │  │   Thread 2        │  │   Thread 3       │
│   Log Reader      │  │   Event Processor │  │   Alert Monitor  │
└────────┬──────────┘  └────────┬──────────┘  └────────┬─────────┘
         │                      │                       │
         │ Read file            │ Process events        │ Check alerts
         │                      │                       │ every 5s
         ▼                      ▼                       ▼
┌─────────────────┐   ┌──────────────────┐   ┌─────────────────┐
│  Read line      │   │  Take from queue │   │ Query DB        │
│  Parse event    │   │  Run threat rules│   │ Log summary     │
│  Put in queue   │───┼─▶BlockingQueue   │   │ Display alerts  │
└─────────────────┘   └──────────────────┘   └─────────────────┘
         │                      │
         │                      │ Save to DB
         │                      ▼
         │            ┌──────────────────┐
         │            │   Database       │
         │            │ - Events         │
         │            │ - Alerts         │
         │            │ - Risk Scores    │
         │            └──────────────────┘
         │
         └─── Continues until EOF
```

---

## 📊 Data Structure Usage

### HashMap<String, List<SecurityEvent>>

```
┌───────────────────────────────────────┐
│     User Event Map (HashMap)          │
├───────────────────────────────────────┤
│  Key: "bob_user"                      │
│  Value: [Event1, Event2, Event3, ...] │
│                                       │
│  Key: "alice_admin"                   │
│  Value: [Event5, Event6, ...]         │
│                                       │
│  Key: "charlie"                       │
│  Value: [Event10, Event11, ...]       │
└───────────────────────────────────────┘
         │
         │ O(1) lookup by username
         ▼
┌─────────────────────────┐
│  getUserEvents("bob")   │
│  Returns: List<Event>   │
└─────────────────────────┘
```

### BlockingQueue<SecurityEvent>

```
Producer Thread              BlockingQueue              Consumer Thread
(Log Reader)                (FIFO Queue)              (Event Processor)
     │                                                      │
     │ put(event1)                                         │
     ├──────────────────▶ [event1]                         │
     │ put(event2)                                         │
     ├──────────────────▶ [event1, event2]                 │
     │                                                      │ take()
     │                   [event2] ◀────────────────────────┤
     │ put(event3)                                         │
     ├──────────────────▶ [event2, event3]                 │
     │                                                      │ take()
     │                   [event3] ◀────────────────────────┤
```

### PriorityQueue<RiskEvent>

```
┌────────────────────────────────────────────┐
│   High-Risk Events (PriorityQueue)         │
│   Sorted by Risk Score (Descending)        │
├────────────────────────────────────────────┤
│  Risk: 80 - Privilege Escalation - eve     │  ◀─ Highest Priority
│  Risk: 70 - Geographic Anomaly - charlie   │
│  Risk: 50 - Multiple Failed Logins - bob   │
│  Risk: 40 - Suspicious IP - dave           │  ◀─ Lowest Priority
└────────────────────────────────────────────┘
         │
         │ poll() - Returns highest risk
         ▼
┌─────────────────────────────┐
│  Risk: 80 - eve             │
│  Security analyst sees this │
│  first for investigation    │
└─────────────────────────────┘
```

---

## 🎯 Threat Detection Rule Engine

```
┌────────────────────────────────────────────────────────────┐
│              Incoming SecurityEvent                        │
│  {username: "bob", action: "LOGIN", status: "FAILED"}      │
└──────────────────────┬─────────────────────────────────────┘
                       │
                       ▼
        ┌──────────────────────────────┐
        │   Rule Engine (Sequential)   │
        └──────────────────────────────┘
                       │
        ┌──────────────┼──────────────┐
        │              │              │
        ▼              ▼              ▼
┌─────────────┐ ┌─────────────┐ ┌─────────────┐
│   Rule 1    │ │   Rule 2    │ │   Rule 3    │
│  Failed     │ │   Geo       │ │  Privilege  │
│  Logins     │ │  Anomaly    │ │ Escalation  │
└──────┬──────┘ └──────┬──────┘ └──────┬──────┘
       │               │               │
       │ Count=5       │ Countries=1   │ isAdmin=false
       ▼               ▼               ▼
   ✅ ALERT!       ❌ No Alert     ❌ No Alert
       │
       │ Create Alert
       ▼
┌─────────────────────────────────┐
│  Alert                          │
│  Type: MULTIPLE_FAILED_LOGINS   │
│  Severity: HIGH                 │
│  Risk Score: +50                │
└─────────────────────────────────┘
       │
       │ Update User Risk
       ▼
┌─────────────────────────────────┐
│  UserRiskScore                  │
│  Username: bob                  │
│  Total Score: 50                │
│  Level: MEDIUM                  │
└─────────────────────────────────┘
```

---

## 🔐 Risk Scoring Algorithm

```
                     ┌─────────────────┐
                     │  SecurityEvent  │
                     └────────┬────────┘
                              │
                              ▼
                    ┌─────────────────┐
                    │  Calculate Risk │
                    └────────┬────────┘
                             │
        ┌────────────────────┼────────────────────┐
        │                    │                    │
        ▼                    ▼                    ▼
┌───────────────┐    ┌───────────────┐    ┌───────────────┐
│ Failed Login? │    │ Unauthorized? │    │ Admin Access? │
│    +10        │    │     +20       │    │     +30       │
└───────┬───────┘    └───────┬───────┘    └───────┬───────┘
        │                    │                    │
        └────────────────────┼────────────────────┘
                             │
                             ▼
                   ┌──────────────────┐
                   │  Total Risk Score│
                   └────────┬─────────┘
                            │
                            ▼
              ┌─────────────────────────┐
              │  Categorize Risk Level  │
              └─────────────────────────┘
                            │
        ┌───────────────────┼───────────────────┐
        │                   │                   │
        ▼                   ▼                   ▼
   0-30: LOW          31-70: MEDIUM        71-100: HIGH
                                           >100: CRITICAL
```

---

## 📡 REST API Structure

```
                    ┌──────────────────┐
                    │  Client Request  │
                    └────────┬─────────┘
                             │
                             ▼
              ┌──────────────────────────┐
              │   DispatcherServlet      │
              │   (Spring Boot)          │
              └──────────┬───────────────┘
                         │
         ┌───────────────┼───────────────┐
         │               │               │
         ▼               ▼               ▼
┌─────────────┐  ┌──────────────┐  ┌──────────────┐
│   /alerts   │  │   /events    │  │    /users    │
│ Controller  │  │  Controller  │  │  Controller  │
└──────┬──────┘  └──────┬───────┘  └──────┬───────┘
       │                │                  │
       │ GET /alerts    │ GET /events      │ GET /users/{id}
       │ POST           │ POST /process    │     /risk-score
       │ PUT /{id}/ack  │ GET /stats       │ PUT /reset
       │                │                  │
       └────────────────┼──────────────────┘
                        │
                        ▼
              ┌──────────────────┐
              │  Service Layer   │
              └────────┬─────────┘
                       │
                       ▼
              ┌──────────────────┐
              │  Repository      │
              └────────┬─────────┘
                       │
                       ▼
              ┌──────────────────┐
              │  Database        │
              └──────────────────┘
```

---

## 📈 Performance Flow

```
Input: 10,000 events

         ┌─────────────┐
         │  File I/O   │  ◀─ Bottleneck: Disk read
         │  ~2-3 sec   │
         └──────┬──────┘
                │
                │ Buffered reading
                ▼
         ┌─────────────┐
         │  Parsing    │  ◀─ Fast: In-memory
         │  ~100ms     │
         └──────┬──────┘
                │
                │ HashMap insert: O(1)
                ▼
         ┌─────────────┐
         │  Processing │  ◀─ Medium: CPU bound
         │  ~1 sec     │
         └──────┬──────┘
                │
                │ Rule evaluation
                ▼
         ┌─────────────┐
         │  Detection  │  ◀─ Fast: Simple logic
         │  ~200ms     │
         └──────┬──────┘
                │
                │ Database write
                ▼
         ┌─────────────┐
         │  Storage    │  ◀─ Medium: I/O bound
         │  ~500ms     │
         └──────┬──────┘
                │
                ▼
Total Time: ~4-5 seconds for 10,000 events
Throughput: ~2,000-2,500 events/second
```

---

## 🎯 Deployment Architecture (Future)

```
┌───────────────────────────────────────────────────────┐
│                   Load Balancer                       │
└──────────────────┬────────────────────────────────────┘
                   │
        ┌──────────┼──────────┐
        │          │          │
        ▼          ▼          ▼
   ┌────────┐ ┌────────┐ ┌────────┐
   │ SIEM   │ │ SIEM   │ │ SIEM   │
   │ Pod 1  │ │ Pod 2  │ │ Pod 3  │
   └────┬───┘ └────┬───┘ └────┬───┘
        │          │          │
        └──────────┼──────────┘
                   │
        ┌──────────┴──────────┐
        │                     │
        ▼                     ▼
   ┌─────────┐          ┌──────────┐
   │  MySQL  │          │  Redis   │
   │ Cluster │          │  Cache   │
   └─────────┘          └──────────┘
```

---

**These diagrams illustrate the complete architecture of your SIEM system! 🎨**
