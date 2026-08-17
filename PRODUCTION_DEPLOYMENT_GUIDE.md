# SICMSS Production Deployment Guide

**Date:** August 17, 2026
**Project:** Salvation In Christ Mission School System (SICMSS)
**Version:** 1.0

---

## 1. Required Infrastructure

### Backend Requirements

**Hardware:**
- CPU: 4 cores minimum (8 cores recommended)
- RAM: 8GB minimum (16GB recommended)
- Storage: 50GB SSD minimum (100GB recommended)
- Network: 100 Mbps minimum

**Software:**
- Java 21 (OpenJDK or Oracle JDK)
- MySQL 8.0+
- Maven 3.8+
- Nginx (reverse proxy, optional but recommended)

### Frontend Requirements

**Hardware:**
- CPU: 2 cores minimum (4 cores recommended)
- RAM: 4GB minimum (8GB recommended)
- Storage: 20GB SSD minimum (50GB recommended)
- Network: 100 Mbps minimum

**Software:**
- Node.js 18+ LTS
- npm or yarn
- Nginx (static file serving)

### Database Requirements

**Hardware:**
- CPU: 4 cores minimum (8 cores recommended)
- RAM: 8GB minimum (16GB recommended)
- Storage: 100GB SSD minimum (500GB recommended with backups)
- Network: 1 Gbps recommended

**Software:**
- MySQL 8.0+
- MySQL Backup tools (mysqldump)

---

## 2. Environment Variables

### Backend Environment Variables

Create `application-prod.yml` in `backend/src/main/resources/`:

```yaml
spring:
  application:
    name: sicmss-backend
  
  # Database Configuration
  datasource:
    url: jdbc:mysql://PRODUCTION_DB_HOST:3306/sicmss_prod?useSSL=true&serverTimezone=UTC&allowPublicKeyRetrieval=true
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    driver-class-name: com.mysql.cj.jdbc.Driver
    
  # JPA/Hibernate Configuration
  jpa:
    hibernate:
      ddl-auto: validate  # Use validate in production
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQLDialect
        format_sql: false
        use_sql_comments: false
    open-in-view: false

  # Multipart File Upload Configuration
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 10MB
      enabled: true

  # Server Configuration
server:
  port: 8080
  servlet:
    context-path: /api/v1

# Logging Configuration
logging:
  level:
    root: WARN
    com.sicmss: INFO
    org.springframework.web: WARN
    org.springframework.security: WARN
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} - %msg%n"
    file: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
  file:
    name: /var/log/sicmss/sicmss.log

# JWT Configuration
jwt:
  secret: ${JWT_SECRET}
  expiration: 900000  # 15 minutes
  refresh-expiration: 604800000  # 7 days

# Actuator Configuration
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: never

# API Documentation (DISABLE IN PRODUCTION)
springdoc:
  api-docs:
    enabled: false
  swagger-ui:
    enabled: false
```

**Required Environment Variables:**
```bash
DB_USERNAME=sicmss_prod_user
DB_PASSWORD=<STRONG_PASSWORD>
JWT_SECRET=<STRONG_RANDOM_SECRET_256_BITS>
```

### Frontend Environment Variables

Create `.env.production` in `frontend/`:

```bash
VITE_API_BASE_URL=https://api.sicmss.school/api/v1
VITE_OFFLINE_SYNC_ENABLED=true
VITE_APP_NAME=SICMSS
VITE_APP_VERSION=1.0.0
```

---

## 3. Backend Deployment Steps

### Step 1: Prepare Database

```bash
# Create production database
mysql -u root -p <<EOF
CREATE DATABASE sicmss_prod CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'sicmss_prod_user'@'%' IDENTIFIED BY 'STRONG_PASSWORD';
GRANT ALL PRIVILEGES ON sicmss_prod.* TO 'sicmss_prod_user'@'%';
FLUSH PRIVILEGES;
EOF
```

### Step 2: Configure Application

```bash
cd backend

# Create production config
cp src/main/resources/application.yml src/main/resources/application-prod.yml

# Edit production config with production values
nano src/main/resources/application-prod.yml
```

### Step 3: Build Application

```bash
# Clean and build
mvn clean package -DskipTests

# Build with tests
mvn clean package
```

### Step 4: Deploy Application

```bash
# Create deployment directory
sudo mkdir -p /opt/sicmss
sudo chown $USER:$USER /opt/sicmss

# Copy JAR file
cp target/sicmss-backend-*.jar /opt/sicmss/sicmss-backend.jar

# Create systemd service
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
ExecStart=/usr/bin/java -jar /opt/sicmss/sicmss-backend.jar --spring.profiles.active=prod
Restart=always
RestartSec=10
StandardOutput=journal
StandardError=journal
SyslogIdentifier=sicmss

[Install]
WantedBy=multi-user.target
```

```bash
# Enable and start service
sudo systemctl daemon-reload
sudo systemctl enable sicmss
sudo systemctl start sicmss
sudo systemctl status sicmss
```

### Step 5: Configure Nginx (Optional but Recommended)

```bash
sudo nano /etc/nginx/sites-available/sicmss-api
```

**Nginx Configuration:**
```nginx
server {
    listen 80;
    server_name api.sicmss.school;

    location / {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # File upload size
        client_max_body_size 10M;
    }
}
```

```bash
# Enable site
sudo ln -s /etc/nginx/sites-available/sicmss-api /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl reload nginx
```

---

## 4. Frontend Deployment Steps

### Step 1: Build Application

```bash
cd frontend

# Install dependencies
npm install

# Build for production
npm run build

# Output will be in dist/ directory
```

### Step 2: Deploy to Server

```bash
# Create deployment directory
sudo mkdir -p /var/www/sicmss
sudo chown $USER:$USER /var/www/sicmss

# Copy build files
cp -r dist/* /var/www/sicmss/
```

### Step 3: Configure Nginx

```bash
sudo nano /etc/nginx/sites-available/sicmss-frontend
```

**Nginx Configuration:**
```nginx
server {
    listen 80;
    server_name sicmss.school www.sicmss.school;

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
}
```

```bash
# Enable site
sudo ln -s /etc/nginx/sites-available/sicmss-frontend /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl reload nginx
```

### Step 4: Configure SSL (Recommended)

```bash
# Install certbot
sudo apt install certbot python3-certbot-nginx

# Obtain SSL certificate
sudo certbot --nginx -d sicmss.school -d www.sicmss.school

# Auto-renewal is configured automatically
```

---

## 5. Database Setup

### Step 1: Run Migrations

```bash
# Flyway or manual migration
# The application will auto-run migrations on startup with ddl-auto=validate
# Or run manually:

mysql -u sicmss_prod_user -p sicmss_prod < backend/src/main/resources/db/migration/V1__add_sync_support.sql
```

### Step 2: Verify Schema

```bash
mysql -u sicmss_prod_user -p sicmss_prod -e "SHOW TABLES;"
mysql -u sicmss_prod_user -p sicmss_prod -e "DESCRIBE sync_queue;"
```

### Step 3: Load Initial Data (Optional)

```bash
# Load test data if needed
mysql -u sicmss_prod_user -p sicmss_prod < backend/seed-data.sql
```

---

## 6. Migration Steps

### Pre-Migration Checklist

- [ ] Database backup completed
- [ ] Application backup completed
- [ ] Environment variables configured
- [ ] SSL certificates obtained
- [ ] DNS configured
- [ ] Firewall rules configured

### Migration Process

1. **Backup Current System**
   ```bash
   # Database backup
   mysqldump -u root -p sicmss_prod > backup_$(date +%Y%m%d_%H%M%S).sql
   
   # Application backup
   cp /opt/sicmss/sicmss-backend.jar /opt/sicmss/sicmss-backend.jar.backup
   cp -r /var/www/sicmss /var/www/sicmss.backup
   ```

2. **Deploy Backend**
   ```bash
   # Stop service
   sudo systemctl stop sicmss
   
   # Deploy new version
   cp target/sicmss-backend-*.jar /opt/sicmss/sicmss-backend.jar
   
   # Start service
   sudo systemctl start sicmss
   sudo systemctl status sicmss
   ```

3. **Deploy Frontend**
   ```bash
   # Backup current
   cp -r /var/www/sicmss /var/www/sicmss.backup
   
   # Deploy new version
   cp -r dist/* /var/www/sicmss/
   ```

4. **Verify Deployment**
   - Check backend logs: `sudo journalctl -u sicmss -f`
   - Check frontend: Access https://sicmss.school
   - Run smoke tests

---

## 7. Verification Checklist

### Backend Verification

- [ ] Service starts successfully
- [ ] Database connection established
- [ ] API endpoints respond
- [ ] Authentication works
- [ ] JWT tokens issued correctly
- [ ] Sync endpoints protected (403 without auth)
- [ ] Logs are being written
- [ ] Actuator endpoints accessible

### Frontend Verification

- [ ] Application loads in browser
- [ ] API calls successful
- [ ] Login works
- [ ] Dashboard loads
- [ ] Offline mode indicator shows
- [ ] Service worker registered
- [ ] IndexedDB initialized

### Integration Verification

- [ ] User can login
- [ ] User can access dashboard
- [ ] User can view students
- [ ] User can mark attendance
- [ ] User can enter grades
- [ ] User can create payment drafts
- [ ] Offline mode works
- [ ] Sync works on reconnect

---

## 8. Rollback Procedure

### Backend Rollback

```bash
# Stop service
sudo systemctl stop sicmss

# Restore previous version
cp /opt/sicmss/sicmss-backend.jar.backup /opt/sicmss/sicmss-backend.jar

# Start service
sudo systemctl start sicmss
sudo systemctl status sicmss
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
mysql -u root -p sicmss_prod < backup_YYYYMMDD_HHMMSS.sql
```

---

## 9. Monitoring

### Application Logs

```bash
# Backend logs
sudo journalctl -u sicmss -f

# Nginx logs
sudo tail -f /var/log/nginx/access.log
sudo tail -f /var/log/nginx/error.log
```

### Database Monitoring

```bash
# Check database status
mysql -u sicmss_prod_user -p -e "SHOW PROCESSLIST;"

# Check sync queue
mysql -u sicmss_prod_user -p sicmss_prod -e "SELECT * FROM sync_queue WHERE sync_status = 'FAILED';"
```

### Health Checks

```bash
# Backend health
curl https://api.sicmss.school/api/v1/actuator/health

# Frontend health
curl https://sicmss.school
```

---

## 10. Common Issues and Troubleshooting

### Issue: Service won't start

**Solution:**
```bash
# Check logs
sudo journalctl -u sicmss -n 50

# Check database connection
mysql -u sicmss_prod_user -p -h PRODUCTION_DB_HOST sicmss_prod

# Check port availability
sudo netstat -tulpn | grep 8080
```

### Issue: Database connection failed

**Solution:**
```bash
# Verify database credentials
mysql -u sicmss_prod_user -p -h PRODUCTION_DB_HOST sicmss_prod

# Check firewall
sudo ufw status

# Check MySQL service
sudo systemctl status mysql
```

### Issue: Sync not working

**Solution:**
```bash
# Check sync queue
mysql -u sicmss_prod_user -p sicmss_prod -e "SELECT * FROM sync_queue WHERE sync_status = 'FAILED';"

# Check sync endpoint authentication
curl -X GET https://api.sicmss.school/api/v1/sync/status

# Check frontend console for errors
```

### Issue: Frontend not loading

**Solution:**
```bash
# Check Nginx configuration
sudo nginx -t

# Check Nginx logs
sudo tail -f /var/log/nginx/error.log

# Verify files exist
ls -la /var/www/sicmss
```

---

## 11. Security Recommendations

### Production Security Checklist

- [ ] Change all default passwords
- [ ] Use strong JWT secret (256 bits)
- [ ] Enable SSL/TLS
- [ ] Configure firewall rules
- [ ] Disable Swagger UI in production
- [ ] Set up database backups
- [ ] Configure log rotation
- [ ] Monitor failed login attempts
- [ ] Regular security updates
- [ ] Use environment variables for secrets

### Firewall Configuration

```bash
# Allow SSH
sudo ufw allow 22/tcp

# Allow HTTP
sudo ufw allow 80/tcp

# Allow HTTPS
sudo ufw allow 443/tcp

# Enable firewall
sudo ufw enable
```

---

## 12. Backup Strategy

### Database Backup

```bash
# Automated daily backup
# Add to crontab
0 2 * * * mysqldump -u sicmss_prod_user -pPASSWORD sicmss_prod | gzip > /backups/sicmss_$(date +\%Y\%m\%d).sql.gz

# Keep last 7 days
0 3 * * * find /backups -name "sicmss_*.sql.gz" -mtime +7 -delete
```

### Application Backup

```bash
# Backup application files
tar -czf /backups/sicmss_app_$(date +\%Y\%m\%d).tar.gz /opt/sicmss /var/www/sicmss
```

---

## 13. Support Procedures

### Contact Information

- **Technical Lead:** [Contact]
- **Database Administrator:** [Contact]
- **System Administrator:** [Contact]

### Escalation Procedures

1. **Level 1:** Restart service
2. **Level 2:** Check logs and database
3. **Level 3:** Rollback to previous version
4. **Level 4:** Contact technical lead

---

**Document Version:** 1.0
**Last Updated:** August 17, 2026
**Next Review:** September 17, 2026
