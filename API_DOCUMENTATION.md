# 📚 API Documentation - SIEM Analyzer

## Base URL
```
http://localhost:8080
```

---

## 🔔 Alert Endpoints

### 1. Get All Alerts
```http
GET /api/alerts
```

**Response:**
```json
[
  {
    "id": 1,
    "username": "bob_user",
    "alertType": "MULTIPLE_FAILED_LOGINS",
    "severity": "HIGH",
    "description": "5 failed login attempts in 10 minutes from IP: 172.16.0.25",
    "detectedAt": "2026-02-09T10:15:00",
    "riskScore": 50,
    "acknowledged": false
  }
]
```

### 2. Get Unacknowledged Alerts
```http
GET /api/alerts/unacknowledged
```

### 3. Get Alerts by Severity
```http
GET /api/alerts/severity/{severity}
```
**Parameters:** severity = LOW | MEDIUM | HIGH | CRITICAL

### 4. Get Alerts by User
```http
GET /api/alerts/user/{username}
```

**Example:**
```bash
curl http://localhost:8080/api/alerts/user/bob_user
```

### 5. Acknowledge Alert
```http
PUT /api/alerts/{id}/acknowledge
```

### 6. Get Alert Statistics
```http
GET /api/alerts/stats
```

**Response:**
```json
{
  "total": 15,
  "unacknowledged": 8,
  "critical": 3,
  "high": 5
}
```

---

## 📋 Event Endpoints

### 1. Get All Events
```http
GET /api/events?limit=100
```

### 2. Get Events by User
```http
GET /api/events/user/{username}
```

### 3. Get Events by Status
```http
GET /api/events/status/{status}
```
**Parameters:** status = SUCCESS | FAILED | UNAUTHORIZED

### 4. Get Unprocessed Events
```http
GET /api/events/unprocessed
```

### 5. Manually Process Events
```http
POST /api/events/process
```

**Response:**
```json
{
  "message": "Processing completed",
  "eventsProcessed": "25"
}
```

### 6. Get Event Statistics
```http
GET /api/events/stats
```

**Response:**
```json
{
  "total": 150,
  "processed": 145,
  "unprocessed": 5,
  "failed": 23
}
```

---

## 👤 User Risk Score Endpoints

### 1. Get User Risk Score
```http
GET /api/users/{username}/risk-score
```

**Response:**
```json
{
  "id": 1,
  "username": "bob_user",
  "riskScore": 50,
  "riskLevel": "MEDIUM",
  "failedLoginCount": 5,
  "unauthorizedAccessCount": 0,
  "privilegeEscalationCount": 0,
  "lastKnownIp": "172.16.0.25",
  "lastKnownCountry": "USA",
  "lastUpdated": "2026-02-09T10:15:00"
}
```

### 2. Get All Risk Scores
```http
GET /api/users/risk-scores
```

### 3. Get High-Risk Users
```http
GET /api/users/high-risk
```
Returns users with risk score > 70

### 4. Get Users by Risk Level
```http
GET /api/users/risk-level/{level}
```
**Parameters:** level = LOW | MEDIUM | HIGH | CRITICAL

### 5. Get Risk Statistics
```http
GET /api/users/stats
```

**Response:**
```json
{
  "totalUsers": 10,
  "lowRisk": 5,
  "mediumRisk": 3,
  "highRisk": 2,
  "criticalRisk": 0
}
```

### 6. Reset User Risk Score
```http
PUT /api/users/{username}/reset-score
```

---

## 🖥️ SIEM System Endpoints

### 1. Ingest Logs from File
```http
POST /api/siem/ingest?filePath={path}&format={csv|json}
```

**Example:**
```bash
curl -X POST "http://localhost:8080/api/siem/ingest?filePath=logs/sample_security_logs.csv&format=csv"
```

**Response:**
```json
{
  "message": "Logs ingested successfully",
  "eventsIngested": 30,
  "format": "csv"
}
```

### 2. Start Multithreaded Processing
```http
POST /api/siem/start-multithreading?filePath={path}&format={csv|json}
```

**Response:**
```json
{
  "message": "Multithreaded processing started",
  "filePath": "logs/sample_security_logs.csv"
}
```

### 3. Stop Multithreaded Processing
```http
POST /api/siem/stop-multithreading
```

### 4. Get System Status
```http
GET /api/siem/status
```

**Response:**
```json
{
  "status": "running",
  "multithreadingActive": true,
  "queueSize": 15
}
```

### 5. Health Check
```http
GET /api/siem/health
```

**Response:**
```json
{
  "status": "UP",
  "service": "Security Event Log Analyzer"
}
```

---

## 📊 Sample Workflows

### Workflow 1: Basic Log Analysis
```bash
# 1. Ingest logs
curl -X POST "http://localhost:8080/api/siem/ingest?filePath=logs/sample_security_logs.csv&format=csv"

# 2. Check events
curl http://localhost:8080/api/events/stats

# 3. View alerts
curl http://localhost:8080/api/alerts

# 4. Check high-risk users
curl http://localhost:8080/api/users/high-risk
```

### Workflow 2: Real-time Monitoring
```bash
# 1. Start multithreaded processing
curl -X POST "http://localhost:8080/api/siem/start-multithreading?filePath=logs/sample_security_logs.csv&format=csv"

# 2. Monitor status
curl http://localhost:8080/api/siem/status

# 3. Check unacknowledged alerts
curl http://localhost:8080/api/alerts/unacknowledged

# 4. Stop processing
curl -X POST http://localhost:8080/api/siem/stop-multithreading
```

### Workflow 3: User Investigation
```bash
# 1. Get user events
curl http://localhost:8080/api/events/user/bob_user

# 2. Check risk score
curl http://localhost:8080/api/users/bob_user/risk-score

# 3. View user alerts
curl http://localhost:8080/api/alerts/user/bob_user

# 4. Acknowledge alerts
curl -X PUT http://localhost:8080/api/alerts/1/acknowledge
```

---

## 🔍 Error Responses

### 404 Not Found
```json
{
  "timestamp": "2026-02-09T10:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "User not found",
  "path": "/api/users/unknown/risk-score"
}
```

### 400 Bad Request
```json
{
  "error": "Invalid format. Use 'csv' or 'json'"
}
```

---

## 📝 Log File Formats

### CSV Format
```csv
timestamp,username,action,ip,status,country,resource
2026-02-09 10:00:00,john_doe,LOGIN,192.168.1.100,SUCCESS,USA,/home
```

### JSON Format
```json
{"timestamp":"2026-02-09 10:00:00","username":"john_doe","action":"LOGIN","ip":"192.168.1.100","status":"SUCCESS","country":"USA","resource":"/home"}
```

---

## 🎯 Testing with Postman

Import this collection to test all endpoints:

1. Create new Collection: "SIEM Analyzer API"
2. Add requests for each endpoint
3. Set base URL variable: `{{baseUrl}} = http://localhost:8080`
4. Test workflows sequentially

---

## 🔐 Security Notes

- Currently no authentication (add JWT for production)
- H2 console should be disabled in production
- Validate file paths to prevent directory traversal
- Rate limit API endpoints
- Add CORS configuration as needed
