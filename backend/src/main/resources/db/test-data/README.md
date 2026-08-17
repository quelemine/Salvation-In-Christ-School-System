# How to Execute Test Data Scripts

## Database Connection Details

From `application.yml`:
- **Host**: localhost:3306
- **Database**: sicmss_db
- **Username**: sicmss_app
- **Password**: Sicmss@2026!Secure
- **Type**: MySQL

## Option 1: Using MySQL Command Line (if installed)

If you have MySQL installed and added to your PATH:

```bash
mysql -h localhost -P 3306 -u sicmss_app -pSicmss@2026!Secure sicmss_db < 01_academic_years.sql
mysql -h localhost -P 3306 -u sicmss_app -pSicmss@2026!Secure sicmss_db < 02_departments.sql
mysql -h localhost -P 3306 -u sicmss_app -pSicmss@2026!Secure sicmss_db < 03_classes.sql
```

## Option 2: Using MySQL Workbench

1. Open MySQL Workbench
2. Create a new connection with these details:
   - Hostname: localhost
   - Port: 3306
   - Username: sicmss_app
   - Password: Sicmss@2026!Secure
   - Default Schema: sicmss_db
3. Connect to the database
4. Open each SQL file and execute:
   - File → Open SQL Script → Select `01_academic_years.sql`
   - Click the lightning bolt (Execute) button
   - Repeat for `02_departments.sql` and `03_classes.sql`

## Option 3: Using DBeaver

1. Open DBeaver
2. Create a new database connection:
   - Driver: MySQL
   - Host: localhost
   - Port: 3306
   - Database: sicmss_db
   - Username: sicmss_app
   - Password: Sicmss@2026!Secure
3. Connect to the database
4. Right-click on the connection → SQL Editor → Open SQL Script
5. Select and execute each file in order

## Option 4: Using phpMyAdmin (if available)

1. Open phpMyAdmin in your browser
2. Login with credentials
3. Select the `sicmss_db` database
4. Click on the "SQL" tab
5. Copy and paste the contents of each SQL file
6. Execute in order: 01 → 02 → 03

## Option 5: Using Spring Boot Application

If you prefer to use the Spring Boot application to create data via API:

1. Start the backend application
2. Use the API endpoints to create data:
   - POST `/api/v1/academic-years`
   - POST `/api/v1/departments`
   - POST `/api/v1/classes`

See `SAMPLE_DATA_GUIDE.md` for API examples with cURL commands.

## Verification

After executing the scripts, verify the data was inserted:

```sql
-- Check Academic Years
SELECT * FROM academic_years;

-- Check Departments
SELECT * FROM departments;

-- Check Classes with Department Names
SELECT sc.id, sc.name, sc.code, d.name as department_name, sc.capacity, sc.status 
FROM school_classes sc 
JOIN departments d ON sc.department_id = d.id;
```

## Troubleshooting

**MySQL command not found**: Install MySQL or use a GUI tool like MySQL Workbench or DBeaver.

**Connection refused**: Ensure MySQL server is running on localhost:3306.

**Access denied**: Verify username and password are correct.

**Database doesn't exist**: The database should be created automatically by Spring Boot with `ddl-auto: update`.

## Next Steps

After populating the base data (academic years, departments, classes), you can:

1. Register students via the frontend UI
2. Use the API endpoint `POST /api/v1/students/register`
3. See `SAMPLE_DATA_GUIDE.md` for sample student data
