# SICMSS Production Infrastructure Requirements

**Date:** August 17, 2026
**Project:** Salvation In Christ Mission School System (SICMSS)
**Purpose:** Infrastructure Team Deployment Guide

---

## Overview

This document provides the complete infrastructure requirements for deploying SICMSS to production. The infrastructure team should use this document alongside the PRODUCTION_DEPLOYMENT_GUIDE.md to provision and deploy the production environment.

---

## Build Artifacts

### Backend Artifact

**Location:** `backend/target/sicmss-backend-1.0.0.jar`
**Size:** 58.1 MB
**Java Version:** 21
**Build Date:** August 17, 2026

**Deployment Command:**
```bash
java -jar /opt/sicmss/sicmss-backend-1.0.0.jar --spring.profiles.active=prod
```

### Frontend Artifact

**Location:** `frontend/dist/`
**Size:** ~1.4 MB (gzipped: ~390 KB)
**Build Date:** August 17, 2026

**Deployment:** Copy entire `dist/` directory to web server root

---

## Infrastructure Requirements

### 1. Application Server

**Minimum Specifications:**
- CPU: 4 cores (8 cores recommended)
- RAM: 8 GB (16 GB recommended)
- Storage: 50 GB SSD (100 GB recommended)
- Network: 100 Mbps
- OS: Ubuntu 22.04 LTS or equivalent

**Software Requirements:**
- Java 21 (OpenJDK or Oracle JDK)
- Nginx (reverse proxy)
- Systemd (service management)

**Environment Variables Required:**
```bash
# Database Configuration
DB_HOST=production-db-host
DB_PORT=3306
DB_NAME=sicmss_prod
DB_USERNAME=sicmss_prod_user
DB_PASSWORD=<STRONG_PASSWORD>

# JWT Configuration
JWT_SECRET=<256_BIT_RANDOM_SECRET>

# Server Configuration
SERVER_PORT=8080

# Logging Configuration
LOG_PATH=/var/log/sicmss

# CORS Configuration
CORS_ALLOWED_ORIGINS=https://sicmss.school,https://www.sicmss.school
```

**Directory Structure:**
```
/opt/sicmss/
├── sicmss-backend-1.0.0.jar
└── application-prod.yml

/var/log/sicmss/
└── sicmss.log

/var/www/sicmss/
├── index.html
├── assets/
├── manifest.webmanifest
├── registerSW.js
├── sw.js
└── workbox-*.js
```

### 2. Database Server

**Minimum Specifications:**
- CPU: 4 cores (8 cores recommended)
- RAM: 8 GB (16 GB recommended)
- Storage: 100 GB SSD (500 GB recommended with backups)
- Network: 1 Gbps recommended
- OS: Ubuntu 22.04 LTS or equivalent

**Software Requirements:**
- MySQL 8.0+
- MySQL Backup Tools (mysqldump)

**Database Configuration:**
```sql
-- Create production database
CREATE DATABASE sicmss_prod CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Create production user
CREATE USER 'sicmss_prod_user'@'%' IDENTIFIED BY 'STRONG_PASSWORD';
GRANT ALL PRIVILEGES ON sicmss_prod.* TO 'sicmss_prod_user'@'%';
FLUSH PRIVILEGES;
```

**Migration File:** `backend/src/main/resources/db/migration/V1__add_sync_support.sql`

**Backup Strategy:**
```bash
# Daily automated backup
0 2 * * * mysqldump -u sicmss_prod_user -pPASSWORD sicmss_prod | gzip > /backups/sicmss_$(date +\%Y\%m\%d).sql.gz

# Keep last 7 days
0 3 * * * find /backups -name "sicmss_*.sql.gz" -mtime +7 -delete
```

### 3. Frontend Server

**Minimum Specifications:**
- CPU: 2 cores (4 cores recommended)
- RAM: 4 GB (8 GB recommended)
- Storage: 20 GB SSD (50 GB recommended)
- Network: 100 Mbps
- OS: Ubuntu 22.04 LTS or equivalent

**Software Requirements:**
- Nginx (static file serving)
- SSL/TLS support

**Nginx Configuration:**
```nginx
server {
    listen 80;
    server_name sicmss.school www.sicmss.school;

    # Redirect to HTTPS
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name sicmss.school www.sicmss.school;

    # SSL Configuration
    ssl_certificate /etc/ssl/certs/sicmss.school.crt;
    ssl_certificate_key /etc/ssl/private/sicmss.school.key;
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers HIGH:!aNULL:!MD5;

    root /var/www/sicmss;
    index index.html;

    # SPA routing
    location / {
        try_files $uri $uri/ /index.html;
    }

    # Cache static assets
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf|eot)$ {
        expires 1y;
        add_header Cache-Control "public, immutable";
    }

    # Security headers
    add_header X-Frame-Options "SAMEORIGIN" always;
    add_header X-Content-Type-Options "nosniff" always;
    add_header X-XSS-Protection "1; mode=block" always;
    add_header Strict-Transport-Security "max-age=31536000; includeSubDomains" always;
}
```

### 4. API Server (Backend Proxy)

**Nginx Configuration:**
```nginx
server {
    listen 80;
    server_name api.sicmss.school;

    # Redirect to HTTPS
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name api.sicmss.school;

    # SSL Configuration
    ssl_certificate /etc/ssl/certs/api.sicmss.school.crt;
    ssl_certificate_key /etc/ssl/private/api.sicmss.school.key;
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers HIGH:!aNULL:!MD5;

    location / {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # File upload size
        client_max_body_size 10M;
        
        # Timeouts
        proxy_connect_timeout 60s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
    }
}
```

---

## Network Configuration

### DNS Records

**Required DNS Records:**
```
A Record: sicmss.school → FRONTEND_SERVER_IP
A Record: www.sicmss.school → FRONTEND_SERVER_IP
A Record: api.sicmss.school → BACKEND_SERVER_IP
```

### SSL Certificates

**Recommended:** Let's Encrypt (Free)

**Acquisition Command:**
```bash
# Install certbot
sudo apt install certbot python3-certbot-nginx

# Obtain certificates
sudo certbot --nginx -d sicmss.school -d www.sicmss.school
sudo certbot --nginx -d api.sicmss.school

# Auto-renewal is configured automatically
```

### Firewall Rules

**Required Ports:**
```
Port 22 (SSH) - Allow from management IP only
Port 80 (HTTP) - Allow from anywhere
Port 443 (HTTPS) - Allow from anywhere
Port 3306 (MySQL) - Allow from backend server only
Port 8080 (Backend) - Allow from localhost only (via Nginx)
```

**UFW Configuration:**
```bash
sudo ufw allow 22/tcp
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
sudo ufw allow from BACKEND_SERVER_IP to any port 3306
sudo ufw enable
```

---

## Systemd Service Configuration

**Backend Service File:** `/etc/systemd/system/sicmss.service`

```ini
[Unit]
Description=SICMSS Backend Service
After=network.target mysql.service

[Service]
Type=simple
User=sicmss
Group=sicmss
WorkingDirectory=/opt/sicmss
ExecStart=/usr/bin/java -jar /opt/sicmss/sicmss-backend-1.0.0.jar --spring.profiles.active=prod
Restart=always
RestartSec=10
StandardOutput=journal
StandardError=journal
SyslogIdentifier=sicmss
Environment="DB_HOST=production-db-host"
Environment="DB_PORT=3306"
Environment="DB_NAME=sicmss_prod"
Environment="DB_USERNAME=sicmss_prod_user"
Environment="DB_PASSWORD=STRONG_PASSWORD"
Environment="JWT_SECRET=256_BIT_RANDOM_SECRET"
Environment="SERVER_PORT=8080"
Environment="LOG_PATH=/var/log/sicmss"
Environment="CORS_ALLOWED_ORIGINS=https://sicmss.school,https://www.sicmss.school"

[Install]
WantedBy=multi-user.target
```

**Service Management:**
```bash
# Enable service
sudo systemctl enable sicmss

# Start service
sudo systemctl start sicmss

# Check status
sudo systemctl status sicmss

# View logs
sudo journalctl -u sicmss -f
```

---

## Monitoring Setup

### Application Monitoring

**Log Location:** `/var/log/sicmss/sicmss.log`

**Log Rotation:** Configure logrotate
```bash
sudo nano /etc/logrotate.d/sicmss
```

```
/var/log/sicmss/*.log {
    daily
    rotate 30
    compress
    delaycompress
    missingok
    notifempty
    create 0640 sicmss sicmss
}
```

### Health Check Endpoints

**Backend Health:** `https://api.sicmss.school/api/v1/actuator/health`

**Expected Response:**
```json
{
  "status": "UP"
}
```

### Monitoring Metrics

**Key Metrics to Monitor:**
- API response times
- Error rates
- Database connection pool
- Memory usage
- CPU usage
- Sync queue status

**Alert Thresholds:**
- Error rate > 5%
- Response time > 1s
- Memory usage > 80%
- CPU usage > 80%
- Sync failure rate > 10%

---

## Deployment Checklist

### Pre-Deployment

- [ ] Review PRODUCTION_DEPLOYMENT_GUIDE.md
- [ ] Provision application servers
- [ ] Provision database server
- [ ] Configure DNS records
- [ ] Obtain SSL certificates
- [ ] Configure firewall rules
- [ ] Create database and user
- [ ] Set up backup strategy

### Deployment

- [ ] Copy backend JAR to server
- [ ] Copy frontend dist to server
- [ ] Configure environment variables
- [ ] Configure Nginx
- [ ] Configure systemd service
- [ ] Execute database migration
- [ ] Start backend service
- [ ] Verify health endpoints

### Post-Deployment

- [ ] Verify frontend loads
- [ ] Verify API endpoints
- [ ] Test authentication
- [ ] Test core modules
- [ ] Test offline features
- [ ] Configure monitoring
- [ ] Set up alerts
- [ ] Document deployment

---

## Rollback Procedure

### Backend Rollback

```bash
# Stop service
sudo systemctl stop sicmss

# Restore previous version
cp /opt/sicmss/sicmss-backend.jar.backup /opt/sicmss/sicmss-backend.jar

# Start service
sudo systemctl start sicmss
```

### Frontend Rollback

```bash
# Restore previous version
sudo rm -rf /var/www/sicmss
sudo cp -r /var/www/sicmss.backup /var/www/sicmss
```

### Database Rollback

```bash
# Restore from backup
mysql -u root -p sicmss_prod < /backups/sicmss_YYYYMMDD.sql
```

---

## Support Contacts

**Infrastructure Team:** [To be assigned]
**Database Administrator:** [To be assigned]
**Development Team:** [To be assigned]
**On-Call Rotation:** [To be established]

---

## Appendix: File Locations

### Configuration Files
- Backend Config: `backend/src/main/resources/application-prod.yml`
- Frontend Config: `frontend/.env.production`
- Migration: `backend/src/main/resources/db/migration/V1__add_sync_support.sql`

### Build Artifacts
- Backend JAR: `backend/target/sicmss-backend-1.0.0.jar`
- Frontend Dist: `frontend/dist/`

### Documentation
- Deployment Guide: `PRODUCTION_DEPLOYMENT_GUIDE.md`
- Readiness Report: `SICMSS_PRODUCTION_READINESS_REPORT.md`
- Validation Report: `OFFLINE_FOUNDATION_FINAL_VALIDATION_REPORT.md`

---

**Document Version:** 1.0
**Last Updated:** August 17, 2026
**Next Review:** Post-deployment
