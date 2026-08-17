# SICMSS Deployment Execution Requirements

**Project:** Salvation In Christ Mission School System (SICMSS)
**Document Type:** Deployment Execution Requirements
**Version:** 1.0
**Date:** August 17, 2026

---

## Overview

This document outlines the specific execution requirements for deploying SICMSS to production. The infrastructure team should use this document alongside the PRODUCTION_DEPLOYMENT_GUIDE.md and INFRASTRUCTURE_REQUIREMENTS.md to execute the deployment.

---

## Pre-Deployment Requirements

### Resource Verification

**Before starting deployment, verify:**

- [ ] Application server is provisioned and accessible
- [ ] Database server is provisioned and accessible
- [ ] DNS records are configured and propagated
- [ ] SSL certificates are obtained and valid
- [ ] Firewall rules are configured
- [ ] Backup storage is allocated
- [ ] Monitoring tools are available
- [ ] Team members are available for deployment window

### Access Verification

**Verify access to:**

- [ ] Application server (SSH)
- [ ] Database server (MySQL)
- [ ] DNS management console
- [ ] SSL certificate management
- [ ] Monitoring dashboards
- [ ] Backup storage
- [ ] Log aggregation system

### Build Artifact Verification

**Verify build artifacts:**

- [ ] Backend JAR: `backend/target/sicmss-backend-1.0.0.jar` (58.1 MB)
- [ ] Frontend dist: `frontend/dist/` (~1.4 MB)
- [ ] Backend config: `backend/src/main/resources/application-prod.yml`
- [ ] Frontend config: `frontend/.env.production`
- [ ] Migration file: `backend/src/main/resources/db/migration/V1__add_sync_support.sql`

---

## Deployment Execution Steps

### Step 1: Database Deployment (30 minutes)

**Prerequisites:**
- Database server accessible
- Database user credentials available
- Migration file available

**Execution:**
```bash
# Connect to database server
mysql -h <DB_HOST> -u root -p

# Create database
CREATE DATABASE sicmss_prod CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# Create user
CREATE USER 'sicmss_prod_user'@'%' IDENTIFIED BY '<STRONG_PASSWORD>';
GRANT ALL PRIVILEGES ON sicmss_prod.* TO 'sicmss_prod_user'@'%';
FLUSH PRIVILEGES;

# Exit MySQL
EXIT;

# Execute migration
mysql -h <DB_HOST> -u sicmss_prod_user -p sicmss_prod < V1__add_sync_support.sql
```

**Verification:**
```bash
# Verify tables created
mysql -h <DB_HOST> -u sicmss_prod_user -p sicmss_prod -e "SHOW TABLES;"

# Verify sync_queue table
mysql -h <DB_HOST> -u sicmss_prod_user -p sicmss_prod -e "DESCRIBE sync_queue;"

# Verify sync fields on attendance
mysql -h <DB_HOST> -u sicmss_prod_user -p sicmss_prod -e "DESCRIBE attendance;" | grep sync
```

**Rollback:**
```bash
# If migration fails, drop database and recreate
mysql -h <DB_HOST> -u root -p -e "DROP DATABASE IF EXISTS sicmss_prod;"
mysql -h <DB_HOST> -u root -p -e "CREATE DATABASE sicmss_prod CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
```

**Success Criteria:**
- [ ] Database created successfully
- [ ] User created successfully
- [ ] Migration executed successfully
- [ ] All tables created
- [ ] All indexes applied
- [ ] No errors in migration log

### Step 2: Backend Deployment (45 minutes)

**Prerequisites:**
- Application server accessible
- Database deployed and verified
- Backend JAR available
- Configuration file available

**Execution:**
```bash
# Connect to application server
ssh <APP_SERVER>

# Create deployment directory
sudo mkdir -p /opt/sicmss
sudo chown $USER:$USER /opt/sicmss

# Copy backend JAR
scp backend/target/sicmss-backend-1.0.0.jar <APP_SERVER>:/opt/sicmss/

# Copy configuration
scp backend/src/main/resources/application-prod.yml <APP_SERVER>:/opt/sicmss/

# On application server
cd /opt/sicmss

# Create systemd service file
sudo nano /etc/systemd/system/sicmss.service
```

**Systemd Service Configuration:**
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
Environment="DB_HOST=<DB_HOST>"
Environment="DB_PORT=3306"
Environment="DB_NAME=sicmss_prod"
Environment="DB_USERNAME=sicmss_prod_user"
Environment="DB_PASSWORD=<DB_PASSWORD>"
Environment="JWT_SECRET=<JWT_SECRET>"
Environment="SERVER_PORT=8080"
Environment="LOG_PATH=/var/log/sicmss"
Environment="CORS_ALLOWED_ORIGINS=https://sicmss.school,https://www.sicmss.school"

[Install]
WantedBy=multi-user.target
```

**Continue Execution:**
```bash
# Create sicmss user
sudo useradd -r -s /bin/false sicmss

# Set ownership
sudo chown -R sicmss:sicmss /opt/sicmss

# Create log directory
sudo mkdir -p /var/log/sicmss
sudo chown sicmss:sicmss /var/log/sicmss

# Enable service
sudo systemctl daemon-reload
sudo systemctl enable sicmss

# Start service
sudo systemctl start sicmss

# Check status
sudo systemctl status sicmss

# View logs
sudo journalctl -u sicmss -f
```

**Verification:**
```bash
# Check service status
sudo systemctl status sicmss

# Check health endpoint
curl http://localhost:8080/api/v1/actuator/health

# Expected response: {"status":"UP"}
```

**Rollback:**
```bash
# Stop service
sudo systemctl stop sicmss

# Remove service
sudo systemctl disable sicmss
sudo rm /etc/systemd/system/sicmss.service
sudo systemctl daemon-reload

# Remove deployment
sudo rm -rf /opt/sicmss
```

**Success Criteria:**
- [ ] Service starts successfully
- [ ] Service status is active
- [ ] Health endpoint returns UP
- [ ] No errors in logs
- [ ] Database connection established

### Step 3: Frontend Deployment (30 minutes)

**Prerequisites:**
- Frontend server accessible
- Backend deployed and verified
- Frontend dist available
- Nginx installed

**Execution:**
```bash
# Connect to frontend server
ssh <FRONTEND_SERVER>

# Create deployment directory
sudo mkdir -p /var/www/sicmss
sudo chown $USER:$USER /var/www/sicmss

# Copy frontend dist
scp -r frontend/dist/* <FRONTEND_SERVER>:/var/www/sicmss/

# On frontend server
cd /var/www/sicmss

# Verify files
ls -la

# Set ownership
sudo chown -R www-data:www-data /var/www/sicmss

# Configure Nginx
sudo nano /etc/nginx/sites-available/sicmss-frontend
```

**Nginx Frontend Configuration:**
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

**Continue Execution:**
```bash
# Enable site
sudo ln -s /etc/nginx/sites-available/sicmss-frontend /etc/nginx/sites-enabled/

# Test configuration
sudo nginx -t

# Reload Nginx
sudo systemctl reload nginx
```

**Verification:**
```bash
# Test frontend
curl -I https://sicmss.school

# Expected: HTTP/1.1 200 OK
```

**Rollback:**
```bash
# Restore previous version
sudo rm -rf /var/www/sicmss
sudo cp -r /var/www/sicmss.backup /var/www/sicmss

# Reload Nginx
sudo systemctl reload nginx
```

**Success Criteria:**
- [ ] Frontend loads in browser
- [ ] HTTPS works correctly
- [ ] SPA routing works
- [ ] Static assets cached
- [ ] Security headers present

### Step 4: API Proxy Configuration (20 minutes)

**Prerequisites:**
- Backend deployed and verified
- Nginx installed
- SSL certificates available

**Execution:**
```bash
# On backend server or proxy server
sudo nano /etc/nginx/sites-available/sicmss-api
```

**Nginx API Configuration:**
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

**Continue Execution:**
```bash
# Enable site
sudo ln -s /etc/nginx/sites-available/sicmss-api /etc/nginx/sites-enabled/

# Test configuration
sudo nginx -t

# Reload Nginx
sudo systemctl reload nginx
```

**Verification:**
```bash
# Test API health
curl https://api.sicmss.school/api/v1/actuator/health

# Expected: {"status":"UP"}
```

**Rollback:**
```bash
# Disable site
sudo rm /etc/nginx/sites-enabled/sicmss-api

# Reload Nginx
sudo systemctl reload nginx
```

**Success Criteria:**
- [ ] API proxy works correctly
- [ ] Health endpoint accessible
- [ ] SSL works correctly
- [ ] Proxy headers set correctly

---

## Post-Deployment Verification

### Smoke Tests (30 minutes)

**Authentication Tests:**
- [ ] User registration works
- [ ] Login works
- [ ] Logout works
- [ ] Token refresh works

**Core Module Tests:**
- [ ] Dashboard loads
- [ ] Student management works
- [ ] Finance management works
- [ ] Communication works
- [ ] Attendance marking works
- [ ] Grade entry works

**Offline Feature Tests:**
- [ ] Offline mode activates
- [ ] Local cache loads
- [ ] Synchronization works
- [ ] Permission filtering works

**Infrastructure Tests:**
- [ ] SSL valid
- [ ] Health endpoint accessible
- [ ] Database connectivity
- [ ] Monitoring active

### Monitoring Setup (20 minutes)

**Application Monitoring:**
- [ ] Configure log aggregation
- [ ] Set up error tracking
- [ ] Configure performance monitoring
- [ ] Set up alerts

**Database Monitoring:**
- [ ] Configure query monitoring
- [ ] Set up connection pool monitoring
- [ ] Configure disk space monitoring
- [ ] Set up alerts

**Sync Monitoring:**
- [ ] Configure sync queue monitoring
- [ ] Set up failure tracking
- [ ] Configure conflict monitoring
- [ ] Set up alerts

---

## Deployment Timeline

**Total Estimated Time:** 2.5 - 3 hours

**Breakdown:**
- Database Deployment: 30 minutes
- Backend Deployment: 45 minutes
- Frontend Deployment: 30 minutes
- API Proxy Configuration: 20 minutes
- Smoke Tests: 30 minutes
- Monitoring Setup: 20 minutes
- Buffer: 15 minutes

---

## Rollback Plan

### Immediate Rollback (< 5 minutes)

**If critical issues detected:**
1. Stop backend service
2. Stop frontend service
3. Restore previous versions
4. Verify rollback

### Full Rollback (< 30 minutes)

**If deployment fails completely:**
1. Stop all services
2. Restore database from backup
3. Restore application artifacts
4. Restore configuration
5. Restart services
6. Verify functionality

---

## Success Criteria

**Deployment is considered successful when:**
- [ ] All services are running
- [ ] All smoke tests pass
- [ ] Health endpoints return UP
- [ ] SSL certificates are valid
- [ ] Monitoring is active
- [ ] No critical errors in logs
- [ ] Performance within targets

---

## Contact Information

**Deployment Team:**
- Team Lead: _______________
- Phone: _______________
- Email: _______________

**Support Contacts:**
- Development Team: _______________
- Database Administrator: _______________
- System Administrator: _______________
- Network Administrator: _______________

---

**Document Version:** 1.0
**Created:** August 17, 2026
**Last Updated:** August 17, 2026
**Status:** READY FOR EXECUTION
