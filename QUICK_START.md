# 🚀 Quick Start Guide

## Prerequisites Check

Before starting, ensure you have:
- ✅ Java 17 or higher: `java -version`
- ✅ Maven 3.6+: `mvn -version`

---

## Step-by-Step Setup

### 1️⃣ Build the Project
```bash
cd Finance_Tracker
mvn clean install
```

**Expected Output:**
```
[INFO] BUILD SUCCESS
[INFO] Total time: XX.XXX s
```

### 2️⃣ Run the Application
```bash
mvn spring-boot:run
```

**Expected Output:**
```
╔══════════════════════════════════════════════════════╗
║   Security Event Log Analyzer (Mini SIEM) Started   ║
║   Server running on: http://localhost:8080          ║
║   H2 Console: http://localhost:8080/h2-console      ║
╚══════════════════════════════════════════════════════╝
```

### 3️⃣ Verify Installation
Open browser: http://localhost:8080/api/siem/health

**Expected Response:**
```json
{
  "status": "UP",
  "service": "Security Event Log Analyzer"
}
```

---

## 🧪 Testing the System

### Test 1: Ingest Sample Logs

**Windows Command Prompt (cmd):**
```cmd
curl -X POST "http://localhost:8080/api/siem/ingest?filePath=logs/sample_security_logs.csv&format=csv"
```

**Windows PowerShell:**
```powershell
$logPath = "logs/sample_security_logs.csv"
curl.exe -X POST "http://localhost:8080/api/siem/ingest?filePath=$logPath&format=csv"
```

**Linux/Mac:**
```bash
curl -X POST "http://localhost:8080/api/siem/ingest?filePath=logs/sample_security_logs.csv&format=csv"
```

**Expected Output:**
```json
{
  "message": "Logs ingested successfully",
  "eventsIngested": 30,
  "format": "csv"
}
```

### Test 2: View Detected Alerts
```bash
curl http://localhost:8080/api/alerts
```

You should see alerts for:
- ⚠️ Multiple failed logins (bob_user, hacker_user)
- ⚠️ Geographic anomaly (charlie)
- ⚠️ Privilege escalation (eve, malicious)
- ⚠️ Suspicious IPs

### Test 3: Check High-Risk Users
```bash
curl http://localhost:8080/api/users/high-risk
```

### Test 4: Get Event Statistics
```bash
curl http://localhost:8080/api/events/stats
```

**Expected Output:**
```json
{
  "total": 30,
  "processed": 30,
  "unprocessed": 0,
  "failed": 12
}
```

---

## 🔥 Advanced Testing: Multithreading

### Start Multithreaded Processing
```bash
curl -X POST "http://localhost:8080/api/siem/start-multithreading?filePath=logs/sample_security_logs.csv&format=csv"
```

**What happens:**
- Thread 1: Reads logs from file
- Thread 2: Processes events
- Thread 3: Generates alerts every 5 seconds

**Check console output for real-time alerts!**

### Monitor System Status
```bash
curl http://localhost:8080/api/siem/status
```

### Stop Processing
```bash
curl -X POST http://localhost:8080/api/siem/stop-multithreading
```

---

## 🎯 Interview Demo Script

### Scenario 1: Brute Force Attack Detection
```bash
# 1. Show the events
curl http://localhost:8080/api/events/user/hacker_user

# 2. Show generated alert
curl http://localhost:8080/api/alerts/user/hacker_user

# 3. Show risk score
curl http://localhost:8080/api/users/hacker_user/risk-score
```

**Talking Points:**
- "The system detected 6 failed login attempts within 10 minutes"
- "Risk score increased to 60 (MEDIUM risk)"
- "Alert severity: HIGH with automatic notification"

### Scenario 2: Geographic Anomaly
```bash
# Show charlie's events from UK and Germany
curl http://localhost:8080/api/events/user/charlie
```

**Talking Points:**
- "User logged in from UK, then Germany within 30 minutes"
- "Geographic anomaly rule triggered (impossible travel)"
- "Alert severity: CRITICAL with risk score 70"

### Scenario 3: Privilege Escalation
```bash
# Show eve's unauthorized admin access
curl http://localhost:8080/api/alerts/user/eve
```

**Talking Points:**
- "Non-admin user attempted to access /admin/users"
- "Privilege escalation detection triggered"
- "Risk score increased by 80 points"

---

## 📊 H2 Database Console

1. Open: http://localhost:8080/h2-console
2. Enter credentials:
   - JDBC URL: `jdbc:h2:mem:siemdb`
   - Username: `sa`
   - Password: *(empty)*
3. Click "Connect"

### Useful SQL Queries

```sql
-- View all alerts
SELECT * FROM ALERTS;

-- View high-risk users
SELECT * FROM USER_RISK_SCORES WHERE RISK_SCORE > 70;

-- Count failed logins
SELECT username, COUNT(*) as failed_count 
FROM SECURITY_EVENTS 
WHERE status = 'FAILED' 
GROUP BY username;

-- View unacknowledged alerts
SELECT * FROM ALERTS WHERE ACKNOWLEDGED = FALSE;
```

---

## 🐛 Troubleshooting

### Issue: Port 8080 Already in Use
**Solution:**
```bash
# Change port in application.properties
server.port=8081
```

### Issue: Maven Build Fails
**Solution:**
```bash
# Clean and rebuild
mvn clean
mvn install -U
```

### Issue: Logs Not Found
**Solution:**
```bash
# Use absolute path
curl -X POST "http://localhost:8080/api/siem/ingest?filePath=C:/Users/srira/Desktop/Finance_Tracker/logs/sample_security_logs.csv&format=csv"
```

### Issue: No Alerts Generated
**Solution:**
```bash
# Manually trigger processing
curl -X POST http://localhost:8080/api/events/process
```

---

## 📈 Performance Testing

### Test with Larger Dataset
Create a file with 10,000+ events and test:

```bash
# Measure ingestion speed
time curl -X POST "http://localhost:8080/api/siem/ingest?filePath=logs/large_logs.csv&format=csv"

# Check processing metrics
curl http://localhost:8080/api/events/stats
```

---

## 🎓 Interview Talking Points

### Data Structures Discussion
1. **HashMap Usage**
   - "I use HashMap<User, List<Event>> for O(1) user lookup"
   - "Enables fast retrieval of user's event history"

2. **Queue for Real-time Processing**
   - "BlockingQueue ensures thread-safe event passing"
   - "Producer-consumer pattern between reader and processor"

3. **PriorityQueue for High-Risk Events**
   - "Automatically sorts events by risk score"
   - "Security analysts see highest priority items first"

### Algorithm Discussion
1. **Time-Window Analysis**
   - "Detect 5 failed logins in 10-minute sliding window"
   - "More sophisticated than simple counting"

2. **Risk Scoring Algorithm**
   - "Dynamic scoring based on multiple factors"
   - "Failed login (+10), Admin access (+30), Unknown IP (+20)"
   - "Categories: LOW, MEDIUM, HIGH, CRITICAL"

### Multithreading Discussion
1. **ExecutorService**
   - "3-thread pool for parallel processing"
   - "Thread 1: I/O (log reading)"
   - "Thread 2: CPU (event processing)"
   - "Thread 3: Monitoring (alert generation)"

2. **Thread Safety**
   - "ConcurrentHashMap for thread-safe operations"
   - "BlockingQueue for synchronization"

---

## 🔄 CI/CD Ready

### Docker Support (Future)
```dockerfile
FROM openjdk:17-jdk-alpine
COPY target/siem-analyzer-1.0.0.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

### Kubernetes Deployment (Future)
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: siem-analyzer
spec:
  replicas: 3
  selector:
    matchLabels:
      app: siem
```

---

## 📞 Need Help?

- 📧 Email: your.email@example.com
- 💼 LinkedIn: [Your Profile]
- 🐙 GitHub Issues: [Create Issue]

---

**🎯 Ready for your Securonix interview? You've got this!** 🚀
