package org.example.config;

import org.example.entity.*;
import org.example.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private SchoolRepository schoolRepository;

    @Autowired
    private ClassInfoRepository classInfoRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ParentRepository parentRepository;

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private HealthDataRepository healthDataRepository;

    @Autowired
    private SystemUserRepository systemUserRepository;

    @Autowired
    private AnomalyAlertRepository anomalyAlertRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        initializeUsers();
        normalizeUserRoles();
        initializeSchools();
        initializeClasses();
        initializeStudents();
        initializeParents();
        initializeDevices();
        initializeHealthData();
        initializeAlerts();
    }

    private void initializeUsers() {
        if (systemUserRepository.count() == 0) {
            log.info("初始化用户数据...");
            
            SystemUser admin = new SystemUser();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin"));
            admin.setName("系统管理员");
            admin.setPhone("13800138000");
            admin.setEmail("admin@example.com");
            admin.setRole("admin");
            admin.setEnabled(true);
            systemUserRepository.save(admin);

            SystemUser teacher = new SystemUser();
            teacher.setUsername("teacher");
            teacher.setPassword(passwordEncoder.encode("teacher"));
            teacher.setName("王老师");
            teacher.setPhone("13900139000");
            teacher.setEmail("teacher@example.com");
            teacher.setRole("teacher");
            teacher.setEnabled(true);
            systemUserRepository.save(teacher);

            SystemUser schoolAdmin = new SystemUser();
            schoolAdmin.setUsername("school_admin");
            schoolAdmin.setPassword(passwordEncoder.encode("school123"));
            schoolAdmin.setName("李校长");
            schoolAdmin.setPhone("13700137000");
            schoolAdmin.setEmail("principal@school.com");
            schoolAdmin.setRole("school_admin");
            schoolAdmin.setEnabled(true);
            systemUserRepository.save(schoolAdmin);

            log.info("用户数据初始化完成");
        }
    }

    private void normalizeUserRoles() {
        boolean changed = false;
        for (SystemUser user : systemUserRepository.findAll()) {
            String role = user.getRole();
            if (role != null && !role.equals(role.toLowerCase(Locale.ROOT))) {
                user.setRole(role.toLowerCase(Locale.ROOT));
                systemUserRepository.save(user);
                changed = true;
            }
        }
        if (changed) {
            log.info("已统一用户角色名称大小写");
        }
    }

    private void initializeSchools() {
        if (schoolRepository.count() == 0) {
            log.info("初始化学校数据...");
            
            School school1 = new School();
            school1.setName("第一中学");
            school1.setAddress("北京市朝阳区学府路1号");
            school1.setContactPerson("李校长");
            school1.setContactPhone("13800138001");
            school1.setEnabled(true);
            schoolRepository.save(school1);

            School school2 = new School();
            school2.setName("第二中学");
            school2.setAddress("北京市海淀区文化路2号");
            school2.setContactPerson("张校长");
            school2.setContactPhone("13800138002");
            school2.setEnabled(true);
            schoolRepository.save(school2);

            School school3 = new School();
            school3.setName("阳光小学");
            school3.setAddress("北京市西城区光明路3号");
            school3.setContactPerson("王校长");
            school3.setContactPhone("13800138003");
            school3.setEnabled(true);
            schoolRepository.save(school3);

            log.info("学校数据初始化完成");
        }
    }

    private void initializeClasses() {
        if (classInfoRepository.count() == 0) {
            log.info("初始化班级数据...");
            
            School school1 = schoolRepository.findByName("第一中学").orElse(null);
            
            ClassInfo class1 = new ClassInfo();
            class1.setClassName("高一(1)班");
            class1.setGrade("高一");
            class1.setTeacherName("王老师");
            class1.setTeacherPhone("13900139001");
            class1.setSchool(school1);
            class1.setEnabled(true);
            classInfoRepository.save(class1);

            ClassInfo class2 = new ClassInfo();
            class2.setClassName("高一(2)班");
            class2.setGrade("高一");
            class2.setTeacherName("李老师");
            class2.setTeacherPhone("13900139002");
            class2.setSchool(school1);
            class2.setEnabled(true);
            classInfoRepository.save(class2);

            ClassInfo class3 = new ClassInfo();
            class3.setClassName("高二(1)班");
            class3.setGrade("高二");
            class3.setTeacherName("张老师");
            class3.setTeacherPhone("13900139003");
            class3.setSchool(school1);
            class3.setEnabled(true);
            classInfoRepository.save(class3);

            log.info("班级数据初始化完成");
        }
    }

    private void initializeStudents() {
        if (studentRepository.count() == 0) {
            log.info("初始化学生数据...");
            
            ClassInfo class1 = classInfoRepository.findByClassName("高一(1)班").orElse(null);
            ClassInfo class2 = classInfoRepository.findByClassName("高一(2)班").orElse(null);

            String[][] studentData = {
                {"S001", "张三", "男", "张父", "13600136001"},
                {"S002", "李四", "男", "李父", "13600136002"},
                {"S003", "王五", "女", "王父", "13600136003"},
                {"S004", "赵六", "女", "赵父", "13600136004"},
                {"S005", "钱七", "男", "钱父", "13600136005"},
                {"S006", "孙八", "女", "孙父", "13600136006"},
                {"S007", "周九", "男", "周父", "13600136007"},
                {"S008", "吴十", "女", "吴父", "13600136008"}
            };

            for (int i = 0; i < studentData.length; i++) {
                Student student = new Student();
                student.setStudentId(studentData[i][0]);
                student.setName(studentData[i][1]);
                student.setGender(studentData[i][2]);
                student.setParentName(studentData[i][3]);
                student.setParentPhone(studentData[i][4]);
                student.setClassInfo(i < 4 ? class1 : class2);
                student.setEnabled(true);
                studentRepository.save(student);
            }

            log.info("学生数据初始化完成");
        }
    }

    private void initializeParents() {
        if (parentRepository.count() == 0) {
            log.info("初始化家长数据...");
            
            Student s1 = studentRepository.findByStudentId("S001").orElse(null);
            Student s2 = studentRepository.findByStudentId("S002").orElse(null);
            Student s3 = studentRepository.findByStudentId("S003").orElse(null);
            Student s4 = studentRepository.findByStudentId("S004").orElse(null);

            Parent parent1 = new Parent();
            parent1.setName("张父");
            parent1.setPhone("13600136001");
            parent1.setRelation("父亲");
            parent1.setAddress("北京市朝阳区");
            parent1.setEnabled(true);
            parent1.setStudents(new HashSet<>(Arrays.asList(s1, s2)));
            parentRepository.save(parent1);

            Parent parent2 = new Parent();
            parent2.setName("李母");
            parent2.setPhone("13600136002");
            parent2.setRelation("母亲");
            parent2.setAddress("北京市海淀区");
            parent2.setEnabled(true);
            parent2.setStudents(new HashSet<>(Arrays.asList(s2)));
            parentRepository.save(parent2);

            Parent parent3 = new Parent();
            parent3.setName("王父");
            parent3.setPhone("13600136003");
            parent3.setRelation("父亲");
            parent3.setAddress("北京市西城区");
            parent3.setEnabled(true);
            parent3.setStudents(new HashSet<>(Arrays.asList(s3, s4)));
            parentRepository.save(parent3);

            log.info("家长数据初始化完成");
        }
    }

    private void initializeDevices() {
        if (deviceRepository.count() == 0) {
            log.info("初始化设备数据...");
            
            Student s1 = studentRepository.findByStudentId("S001").orElse(null);
            Student s2 = studentRepository.findByStudentId("S002").orElse(null);
            Student s3 = studentRepository.findByStudentId("S003").orElse(null);
            Student s4 = studentRepository.findByStudentId("S004").orElse(null);

            Device device1 = new Device();
            device1.setDeviceId("DEVICE001");
            device1.setStudent(s1);
            device1.setStatus("ONLINE");
            device1.setBattery(85);
            device1.setLastOnlineTime(LocalDateTime.now());
            deviceRepository.save(device1);

            Device device2 = new Device();
            device2.setDeviceId("DEVICE002");
            device2.setStudent(s2);
            device2.setStatus("ONLINE");
            device2.setBattery(72);
            device2.setLastOnlineTime(LocalDateTime.now());
            deviceRepository.save(device2);

            Device device3 = new Device();
            device3.setDeviceId("DEVICE003");
            device3.setStudent(s3);
            device3.setStatus("OFFLINE");
            device3.setBattery(45);
            device3.setLastOnlineTime(LocalDateTime.now().minusHours(2));
            deviceRepository.save(device3);

            Device device4 = new Device();
            device4.setDeviceId("DEVICE004");
            device4.setStudent(s4);
            device4.setStatus("ONLINE");
            device4.setBattery(91);
            device4.setLastOnlineTime(LocalDateTime.now());
            deviceRepository.save(device4);

            Device device5 = new Device();
            device5.setDeviceId("DEVICE005");
            device5.setStatus("OFFLINE");
            device5.setBattery(100);
            deviceRepository.save(device5);

            log.info("设备数据初始化完成");
        }
    }

    private void initializeHealthData() {
        if (healthDataRepository.count() == 0) {
            log.info("初始化健康数据...");
            
            LocalDateTime baseTime = LocalDateTime.now();

            int[][] healthRecords = {
                {75, 365, 5200, 85},
                {82, 368, 6100, 72},
                {125, 372, 4500, 45},
                {68, 364, 7800, 91},
                {78, 366, 5600, 88},
                {155, 382, 3200, 65},
                {72, 363, 8900, 77},
                {88, 367, 4100, 55},
                {65, 365, 6700, 82},
                {70, 364, 5800, 95},
                {130, 375, 3800, 40},
                {76, 366, 7200, 68},
                {80, 365, 5300, 73},
                {95, 369, 4600, 58},
                {145, 385, 2900, 35}
            };

            String[] studentIds = {"S001", "S002", "S003", "S004", "S001", 
                                  "S002", "S003", "S004", "S001", "S002", 
                                  "S003", "S004", "S001", "S002", "S003"};
            String[] deviceIds = {"DEVICE001", "DEVICE002", "DEVICE003", "DEVICE004", "DEVICE001",
                                  "DEVICE002", "DEVICE003", "DEVICE004", "DEVICE001", "DEVICE002",
                                  "DEVICE003", "DEVICE004", "DEVICE001", "DEVICE002", "DEVICE003"};

            Map<String, Student> studentMap = studentRepository.findAll().stream()
                .collect(Collectors.toMap(Student::getStudentId, Function.identity(), (first, second) -> first));

            for (int i = 0; i < healthRecords.length; i++) {
                HealthData data = new HealthData();
                data.setDeviceId(deviceIds[i]);
                data.setStudentId(studentIds[i]);
                Student student = studentMap.get(studentIds[i]);
                data.setStudentName(student != null ? student.getName() : "未知");
                data.setHeartRate(healthRecords[i][0]);
                data.setTemperature(healthRecords[i][1] / 10.0);
                data.setSteps(healthRecords[i][2]);
                data.setBattery(healthRecords[i][3]);
                data.setLocation("学校操场");
                data.setDataTime(baseTime.minusMinutes(i * 30));
                healthDataRepository.save(data);
            }

            log.info("健康数据初始化完成");
        }
    }

    private void initializeAlerts() {
        if (anomalyAlertRepository.count() > 0) {
            return;
        }
        List<HealthData> allHealthData = healthDataRepository.findAll();
        if (allHealthData.isEmpty()) {
            return;
        }

        Map<String, Student> studentMap = studentRepository.findAll().stream()
            .collect(Collectors.toMap(Student::getStudentId, Function.identity(), (first, second) -> first));

        int created = 0;
        for (HealthData data : allHealthData) {
            List<String> messages = new ArrayList<>();
            List<String> types = new ArrayList<>();
            String level = null;

            if (data.getHeartRate() != null) {
                if (data.getHeartRate() > 150 || data.getHeartRate() < 40) {
                    messages.add("心率异常: " + data.getHeartRate() + " bpm");
                    level = "HIGH";
                } else if (data.getHeartRate() > 120 || data.getHeartRate() < 50) {
                    messages.add("心率异常: " + data.getHeartRate() + " bpm");
                    if (!"HIGH".equals(level)) {
                        level = "MEDIUM";
                    }
                }
                if (data.getHeartRate() > 120 || data.getHeartRate() < 50) {
                    types.add("心率异常");
                }
            }

            if (data.getTemperature() != null) {
                if (data.getTemperature() > 38.0 || data.getTemperature() < 35.0) {
                    messages.add("体温异常: " + data.getTemperature() + " °C");
                    level = "HIGH";
                } else if (data.getTemperature() > 37.5 || data.getTemperature() < 35.5) {
                    messages.add("体温异常: " + data.getTemperature() + " °C");
                    if (!"HIGH".equals(level)) {
                        level = "MEDIUM";
                    }
                }
                if (data.getTemperature() > 37.5 || data.getTemperature() < 35.5) {
                    types.add("体温异常");
                }
            }

            if (messages.isEmpty()) {
                continue;
            }

            Student student = studentMap.get(data.getStudentId());
            AnomalyAlert alert = new AnomalyAlert();
            alert.setStudentId(data.getStudentId());
            alert.setStudentName(student != null ? student.getName() : data.getStudentName());
            if (student != null && student.getClassInfo() != null) {
                alert.setClassName(student.getClassInfo().getClassName());
            }
            alert.setAlertType(String.join(",", types));
            alert.setAlertMessage(String.join("；", messages));
            alert.setAlertLevel(level);
            alert.setHeartRate(data.getHeartRate());
            alert.setTemperature(data.getTemperature());
            alert.setSteps(data.getSteps());
            alert.setAlertTime(data.getDataTime());
            alert.setProcessed(false);
            anomalyAlertRepository.save(alert);
            created++;
        }
        log.info("初始化 {} 条异常预警", created);
    }
}