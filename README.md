# 🔒 Security Event Log Analyzer (Mini SIEM System)

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Maven](https://img.shields.io/badge/Maven-Project-blue.svg)](https://maven.apache.org/)

A powerful Java-based Security Information and Event Management (SIEM) system that ingests, processes, and analyzes security logs in real-time to detect threats and generate actionable alerts.

## 🎯 Project Highlights

This project demonstrates **production-grade skills** directly aligned with **Securonix** and SIEM technologies:

- ✅ **Log Ingestion & Processing** - Real-time event analysis
- ✅ **Data Structures & Algorithms** - HashMap, Queue, PriorityQueue
- ✅ **Multithreading** - ExecutorService with 3 parallel threads
- ✅ **Threat Detection** - Multiple detection rules (5+ algorithms)
- ✅ **Risk Scoring** - Dynamic user risk assessment
- ✅ **REST API** - Spring Boot endpoints for monitoring
- ✅ **Database Integration** - JPA/Hibernate with H2/MySQL

---

## 🏗️ Architecture

```
┌──────────────────┐
│   Log Files      │
│  (CSV/JSON)      │
└────────┬─────────┘
         │
         ▼
┌──────────────────────────────┐
│  Log Ingestion Service       │
│  (BufferedReader)            │
└────────┬─────────────────────┘
         │
         ▼
┌──────────────────────────────┐
│  Event Processor             │
│  HashMap<User, List<Event>>  │
│  Queue<Event>                │
│  PriorityQueue<RiskEvent>    │
└────────┬─────────────────────┘
         │
         ▼
┌──────────────────────────────┐
│  Threat Detection Engine     │
│  - Failed Login Detection    │
│  - Geographic Anomalies      │
│  - Privilege Escalation      │
│  - Unusual IP Detection      │
└────────┬─────────────────────┘
         │
         ▼
┌──────────────────────────────┐
│  Alert Generation            │
│  & Risk Scoring              │
└────────┬─────────────────────┘
         │
         ▼
┌──────────────────────────────┐
│  REST API                    │
│  /alerts, /events, /users    │
└──────────────────────────────┘
```

---

## 🚀 Key Features

### 1️⃣ **Log Ingestion Service**
- Reads large log files using `BufferedReader` (efficient memory usage)
- Supports **CSV** and **JSON** formats
- Line-by-line processing for scalability
- Queue-based ingestion for multithreading

### 2️⃣ **Event Processing with DSA**
- **HashMap<User, List<Event>>** - Fast user event lookup
- **Queue<Event>** - Real-time event processing pipeline
- **PriorityQueue<RiskEvent>** - Sorted high-risk events
- Time-window based analysis (last N minutes)

### 3️⃣ **Threat Detection Rules**

| Rule | Description | Risk Score |
|------|-------------|-----------|
| **Multiple Failed Logins** | 5+ failed attempts in 10 min | +50 |
| **Geographic Anomaly** | Login from 2+ countries | +70 |
| **Privilege Escalation** | Non-admin accessing admin resources | +80 |
| **Unusual IP** | Login from suspicious/unknown IP | +40 |

### 4️⃣ **Multithreading Architecture**

Uses `ExecutorService` with 3 threads:

1. **Log Reader Thread** - Reads logs from file
2. **Event Processor Thread** - Processes events from queue
3. **Alert Generator Thread** - Monitors and reports alerts

### 5️⃣ **Risk Scoring Algorithm**

```java
Failed Login      = +10 points
Unauthorized      = +20 points
Admin Access      = +30 points
Unknown IP        = +20 points

Risk Levels:
- LOW:      0-30
- MEDIUM:   31-70
- HIGH:     71-100
- CRITICAL: >100
```

### 6️⃣ **REST API Endpoints**

#### Alerts
- `GET /api/alerts` - Get all alerts
- `GET /api/alerts/unacknowledged` - Get unacknowledged alerts
- `GET /api/alerts/severity/{severity}` - Filter by severity
- `GET /api/alerts/user/{username}` - Alerts for specific user
- `PUT /api/alerts/{id}/acknowledge` - Acknowledge alert

#### Events
- `GET /api/events` - Get all events
- `GET /api/events/user/{username}` - Events for user
- `GET /api/events/unprocessed` - Unprocessed events
- `POST /api/events/process` - Trigger manual processing

#### User Risk Scores
- `GET /api/users/{username}/risk-score` - Get user risk score
- `GET /api/users/high-risk` - Get high-risk users
- `GET /api/users/risk-level/{level}` - Filter by risk level
- `PUT /api/users/{username}/reset-score` - Reset risk score

#### SIEM System
- `POST /api/siem/ingest` - Ingest logs from file
- `POST /api/siem/start-multithreading` - Start parallel processing
- `POST /api/siem/stop-multithreading` - Stop processing
- `GET /api/siem/status` - System status

---

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6+
- (Optional) MySQL 8.0+ for production database

---

## ⚙️ Installation & Setup

### 1. Clone the Repository
```bash
git clone <your-repo-url>
cd Finance_Tracker
```

### 2. Build the Project
```bash
mvn clean install
```

### 3. Run the Application
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 4. Access H2 Console (Development)
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:siemdb`
- Username: `sa`
- Password: *(leave empty)*

---

## 📊 Usage Examples

### Example 1: Ingest CSV Logs
```bash
curl -X POST "http://localhost:8080/api/siem/ingest?filePath=logs/sample_security_logs.csv&format=csv"
```

### Example 2: Get All Alerts
```bash
curl http://localhost:8080/api/alerts
```

### Example 3: Get User Risk Score
```bash
curl http://localhost:8080/api/users/bob_user/risk-score
```

### Example 4: Start Multithreaded Processing
```bash
curl -X POST "http://localhost:8080/api/siem/start-multithreading?filePath=logs/sample_security_logs.csv&format=csv"
```

### Example 5: Get High-Risk Users
```bash
curl http://localhost:8080/api/users/high-risk
```

---

## 📂 Project Structure

```
src/main/java/com/securonix/siem/
├── SiemAnalyzerApplication.java        # Main application
├── model/
│   ├── SecurityEvent.java              # Event entity
│   ├── Alert.java                      # Alert entity
│   └── UserRiskScore.java              # Risk score entity
├── repository/
│   ├── SecurityEventRepository.java
│   ├── AlertRepository.java
│   └── UserRiskScoreRepository.java
├── service/
│   ├── LogIngestionService.java        # Log reading & parsing
│   ├── EventProcessorService.java      # DSA-based processing
│   ├── ThreatDetectionService.java     # Threat rules
│   └── SiemThreadingService.java       # Multithreading
└── controller/
    ├── AlertController.java
    ├── EventController.java
    ├── UserRiskController.java
    └── SiemController.java
```

---

## 🧪 Testing

### Sample Data Provided
- `logs/sample_security_logs.csv` - 30+ events
- `logs/sample_security_logs.json` - JSON format

### Test Scenarios Included:
✅ Multiple failed login attempts (bob_user, hacker_user)  
✅ Geographic anomaly (charlie - UK → Germany)  
✅ Privilege escalation (eve, malicious)  
✅ Suspicious IP addresses (0.0.0.0, unknown.suspicious)

---

## 🔥 Why This Project Stands Out for Securonix

### ✨ Direct Domain Alignment
- **SIEM Core Functionality** - Log ingestion, parsing, analysis
- **UEBA Concepts** - User behavior analytics, risk scoring
- **Threat Detection** - Rule-based detection algorithms
- **Real-time Processing** - Queue-based event handling

### 💻 Technical Depth
- **Data Structures** - HashMap, Queue, PriorityQueue (real-world usage)
- **Algorithms** - Time-window analysis, scoring algorithms
- **Concurrency** - ExecutorService, BlockingQueue, thread-safe operations
- **OOP Design** - Clean architecture, service layer pattern

### 🎓 Interview-Ready
Every component demonstrates skills Securonix looks for:
- Large-scale log processing
- Efficient data structures
- Multithreading for performance
- RESTful API design
- Database operations

---

## 🚀 Future Enhancements

- [ ] JWT Authentication
- [ ] MySQL integration
- [ ] Elasticsearch integration
- [ ] Machine Learning-based anomaly detection
- [ ] Dashboard UI (React/Angular)
- [ ] Kafka integration for stream processing
- [ ] Docker containerization
- [ ] Kubernetes deployment

---

## 📖 Technologies Used

| Category | Technologies |
|----------|-------------|
| **Language** | Java 17 |
| **Framework** | Spring Boot 3.2.2 |
| **Build Tool** | Maven |
| **Database** | H2 (dev), MySQL (prod) |
| **ORM** | JPA/Hibernate |
| **Threading** | ExecutorService, BlockingQueue |
| **Data Format** | CSV, JSON |
| **API** | REST (Spring Web) |

---

## 👨‍💻 Author

**Your Name**  
📧 your.email@example.com  
🔗 [LinkedIn](https://linkedin.com/in/yourprofile)  
🐙 [GitHub](https://github.com/yourusername)

---

## 📄 License

This project is open source and available under the MIT License.

---

## 🙏 Acknowledgments

Inspired by real-world SIEM systems like:
- Securonix SIEM
- Splunk Enterprise Security
- IBM QRadar
- ArcSight

---

**⭐ If you find this project useful for your learning or interviews, please star it!**

---

## 📞 Support

For questions or issues, please open a GitHub issue or contact me directly.
