package com.sicmss.common.config;

import com.sicmss.finance.entity.Currency;
import com.sicmss.finance.repository.CurrencyRepository;
import com.sicmss.school.entity.AcademicYear;
import com.sicmss.school.entity.AcademicYearStatus;
import com.sicmss.school.entity.ClassStatus;
import com.sicmss.school.entity.Department;
import com.sicmss.school.entity.DepartmentStatus;
import com.sicmss.school.entity.SchoolClass;
import com.sicmss.school.repository.AcademicYearRepository;
import com.sicmss.school.repository.ClassRepository;
import com.sicmss.school.repository.DepartmentRepository;
import com.sicmss.users.entity.User;
import com.sicmss.users.entity.UserRole;
import com.sicmss.users.entity.UserStatus;
import com.sicmss.users.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/**
 * Data initializer for creating default admin user and test data on application startup.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final CurrencyRepository currencyRepository;
    private final AcademicYearRepository academicYearRepository;
    private final DepartmentRepository departmentRepository;
    private final ClassRepository classRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, CurrencyRepository currencyRepository, 
                          AcademicYearRepository academicYearRepository, DepartmentRepository departmentRepository,
                          ClassRepository classRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.currencyRepository = currencyRepository;
        this.academicYearRepository = academicYearRepository;
        this.departmentRepository = departmentRepository;
        this.classRepository = classRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        initializeCurrencies();
        initializeAdminUser();
        initializeTestAcademicYears();
        initializeTestDepartments();
        initializeTestClasses();
    }

    private void initializeCurrencies() {
        initializeCurrency("USD", "United States Dollar", "$", 2);
        initializeCurrency("LRD", "Liberian Dollar", "L$", 2);
    }

    private void initializeCurrency(String code, String name, String symbol, Integer decimalPlaces) {
        Optional<Currency> existingCurrency = currencyRepository.findByCode(code);
        
        if (existingCurrency.isEmpty()) {
            log.info("Creating currency: {}", code);
            
            Currency currency = new Currency();
            currency.setCode(code);
            currency.setName(name);
            currency.setSymbol(symbol);
            currency.setDecimalPlaces(decimalPlaces);
            currency.setIsActive(true);
            
            currencyRepository.save(currency);
            log.info("Currency {} created successfully", code);
        } else {
            log.info("Currency {} already exists", code);
        }
    }

    private void initializeAdminUser() {
        String adminEmail = "admin@sicmss.com";
        
        Optional<User> existingAdmin = userRepository.findByEmail(adminEmail);
        
        if (existingAdmin.isEmpty()) {
            log.info("Creating default admin user...");
            
            User admin = new User();
            admin.setEmail(adminEmail);
            admin.setFirstName("System");
            admin.setLastName("Administrator");
            admin.setPasswordHash(passwordEncoder.encode("admin123"));
            admin.setRole(UserRole.SUPER_ADMIN);
            admin.setStatus(UserStatus.ACTIVE);
            
            userRepository.save(admin);
            log.info("Default admin user created successfully with email: {}", adminEmail);
        } else {
            User admin = existingAdmin.get();
            log.info("Admin user already exists with email: {}, current role: {}, current status: {}", adminEmail, admin.getRole(), admin.getStatus());
            
            // Force update admin to have SUPER_ADMIN role, ACTIVE status, and correct password
            if (admin.getRole() != UserRole.SUPER_ADMIN || admin.getStatus() != UserStatus.ACTIVE) {
                log.info("Updating admin user role to SUPER_ADMIN and status to ACTIVE");
                admin.setRole(UserRole.SUPER_ADMIN);
                admin.setStatus(UserStatus.ACTIVE);
                userRepository.save(admin);
                log.info("Admin user updated successfully");
            }
            
            // Update password to admin123
            log.info("Updating admin user password to admin123");
            admin.setPasswordHash(passwordEncoder.encode("admin123"));
            userRepository.save(admin);
            log.info("Admin user password updated successfully");
        }
    }

    private void initializeTestAcademicYears() {
        initializeAcademicYear("2024-2025", LocalDate.of(2024, 9, 1), LocalDate.of(2025, 7, 31), AcademicYearStatus.ACTIVE, "Current academic year 2024-2025");
        initializeAcademicYear("2025-2026", LocalDate.of(2025, 9, 1), LocalDate.of(2026, 7, 31), AcademicYearStatus.INACTIVE, "Next academic year 2025-2026");
        initializeAcademicYear("2023-2024", LocalDate.of(2023, 9, 1), LocalDate.of(2024, 7, 31), AcademicYearStatus.INACTIVE, "Previous academic year 2023-2024");
    }

    private void initializeAcademicYear(String name, LocalDate startDate, LocalDate endDate, AcademicYearStatus status, String description) {
        Optional<AcademicYear> existing = academicYearRepository.findByName(name);
        if (existing.isEmpty()) {
            log.info("Creating academic year: {}", name);
            AcademicYear academicYear = new AcademicYear();
            academicYear.setId(UUID.fromString("550e8400-e29b-41d4-a716-446655440" + (name.equals("2024-2025") ? "001" : name.equals("2025-2026") ? "002" : "003")));
            academicYear.setName(name);
            academicYear.setStartDate(startDate);
            academicYear.setEndDate(endDate);
            academicYear.setStatus(status);
            academicYear.setDescription(description);
            academicYearRepository.save(academicYear);
            log.info("Academic year {} created successfully", name);
        } else {
            log.info("Academic year {} already exists", name);
        }
    }

    private void initializeTestDepartments() {
        initializeDepartment("Science", "SCI", "Science and Technology Department", DepartmentStatus.ACTIVE, "550e8400-e29b-41d4-a716-446655440010");
        initializeDepartment("Arts", "ART", "Arts and Humanities Department", DepartmentStatus.ACTIVE, "550e8400-e29b-41d4-a716-446655440011");
        initializeDepartment("Commercial", "COM", "Business and Commerce Department", DepartmentStatus.ACTIVE, "550e8400-e29b-41d4-a716-446655440012");
        initializeDepartment("Technical", "TEC", "Technical and Vocational Department", DepartmentStatus.ACTIVE, "550e8400-e29b-41d4-a716-446655440013");
        initializeDepartment("General Studies", "GEN", "General Studies Department", DepartmentStatus.ACTIVE, "550e8400-e29b-41d4-a716-446655440014");
    }

    private void initializeDepartment(String name, String code, String description, DepartmentStatus status, String uuid) {
        Optional<Department> existing = departmentRepository.findByName(name);
        if (existing.isEmpty()) {
            log.info("Creating department: {}", name);
            Department department = new Department();
            department.setId(UUID.fromString(uuid));
            department.setName(name);
            department.setCode(code);
            department.setDescription(description);
            department.setStatus(status);
            departmentRepository.save(department);
            log.info("Department {} created successfully", name);
        } else {
            log.info("Department {} already exists", name);
        }
    }

    private void initializeTestClasses() {
        // Science Department Classes
        Optional<Department> scienceDept = departmentRepository.findByName("Science");
        if (scienceDept.isPresent()) {
            initializeClass("Grade 10 Science", "G10-SCI", scienceDept.get(), 40, ClassStatus.ACTIVE, "Grade 10 Science Class", "550e8400-e29b-41d4-a716-446655440100");
            initializeClass("Grade 11 Science", "G11-SCI", scienceDept.get(), 40, ClassStatus.ACTIVE, "Grade 11 Science Class", "550e8400-e29b-41d4-a716-446655440101");
            initializeClass("Grade 12 Science", "G12-SCI", scienceDept.get(), 35, ClassStatus.ACTIVE, "Grade 12 Science Class", "550e8400-e29b-41d4-a716-446655440102");
        }

        // Arts Department Classes
        Optional<Department> artsDept = departmentRepository.findByName("Arts");
        if (artsDept.isPresent()) {
            initializeClass("Grade 10 Arts", "G10-ART", artsDept.get(), 40, ClassStatus.ACTIVE, "Grade 10 Arts Class", "550e8400-e29b-41d4-a716-446655440110");
            initializeClass("Grade 11 Arts", "G11-ART", artsDept.get(), 40, ClassStatus.ACTIVE, "Grade 11 Arts Class", "550e8400-e29b-41d4-a716-446655440111");
            initializeClass("Grade 12 Arts", "G12-ART", artsDept.get(), 35, ClassStatus.ACTIVE, "Grade 12 Arts Class", "550e8400-e29b-41d4-a716-446655440112");
        }

        // Commercial Department Classes
        Optional<Department> commercialDept = departmentRepository.findByName("Commercial");
        if (commercialDept.isPresent()) {
            initializeClass("Grade 10 Commercial", "G10-COM", commercialDept.get(), 40, ClassStatus.ACTIVE, "Grade 10 Commercial Class", "550e8400-e29b-41d4-a716-446655440120");
            initializeClass("Grade 11 Commercial", "G11-COM", commercialDept.get(), 40, ClassStatus.ACTIVE, "Grade 11 Commercial Class", "550e8400-e29b-41d4-a716-446655440121");
            initializeClass("Grade 12 Commercial", "G12-COM", commercialDept.get(), 35, ClassStatus.ACTIVE, "Grade 12 Commercial Class", "550e8400-e29b-41d4-a716-446655440122");
        }

        // Technical Department Classes
        Optional<Department> technicalDept = departmentRepository.findByName("Technical");
        if (technicalDept.isPresent()) {
            initializeClass("Grade 10 Technical", "G10-TEC", technicalDept.get(), 30, ClassStatus.ACTIVE, "Grade 10 Technical Class", "550e8400-e29b-41d4-a716-446655440130");
            initializeClass("Grade 11 Technical", "G11-TEC", technicalDept.get(), 30, ClassStatus.ACTIVE, "Grade 11 Technical Class", "550e8400-e29b-41d4-a716-446655440131");
            initializeClass("Grade 12 Technical", "G12-TEC", technicalDept.get(), 25, ClassStatus.ACTIVE, "Grade 12 Technical Class", "550e8400-e29b-41d4-a716-446655440132");
        }

        // General Studies Department Classes
        Optional<Department> generalDept = departmentRepository.findByName("General Studies");
        if (generalDept.isPresent()) {
            initializeClass("Grade 10 General", "G10-GEN", generalDept.get(), 45, ClassStatus.ACTIVE, "Grade 10 General Class", "550e8400-e29b-41d4-a716-446655440140");
            initializeClass("Grade 11 General", "G11-GEN", generalDept.get(), 45, ClassStatus.ACTIVE, "Grade 11 General Class", "550e8400-e29b-41d4-a716-446655440141");
            initializeClass("Grade 12 General", "G12-GEN", generalDept.get(), 40, ClassStatus.ACTIVE, "Grade 12 General Class", "550e8400-e29b-41d4-a716-446655440142");
        }
    }

    private void initializeClass(String name, String code, Department department, Integer capacity, ClassStatus status, String description, String uuid) {
        Optional<SchoolClass> existing = classRepository.findByNameAndDepartmentId(name, department.getId());
        if (existing.isEmpty()) {
            log.info("Creating class: {}", name);
            SchoolClass schoolClass = new SchoolClass();
            schoolClass.setId(UUID.fromString(uuid));
            schoolClass.setName(name);
            schoolClass.setCode(code);
            schoolClass.setDepartment(department);
            schoolClass.setCapacity(capacity);
            schoolClass.setStatus(status);
            schoolClass.setDescription(description);
            classRepository.save(schoolClass);
            log.info("Class {} created successfully", name);
        } else {
            log.info("Class {} already exists", name);
        }
    }
}
