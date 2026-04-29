package com.mine.safety.test;

import com.mine.safety.entity.*;
import com.mine.safety.mapper.*;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@SpringBootTest
class DataInitTest {
//
//    @Autowired
//    private DepartmentMapper departmentMapper;
//
//    @Autowired
//    private AreaMapper areaMapper;
//
//    @Autowired
//    private DeviceMapper deviceMapper;
//
//    @Autowired
//    private CameraMapper cameraMapper;
//
//    @Autowired
//    private EmployeeMapper employeeMapper;
//
//    @Autowired
//    private ViolationEventMapper violationEventMapper;
//
//    @Autowired
//    private ViolationEventHandleMapper violationEventHandleMapper;
//
//    @Test
//    @Order(1)
//    void initDepartments() {
//        Department dept1 = new Department();
//        dept1.setName("安全监察部");
//        dept1.setCode("DEPT_SAFETY");
//        dept1.setParentId(null);
//        dept1.setStatus(1);
//        departmentMapper.insert(dept1);
//
//        Department dept2 = new Department();
//        dept2.setName("生产技术部");
//        dept2.setCode("DEPT_PRODUCTION");
//        dept2.setParentId(null);
//        dept2.setStatus(1);
//        departmentMapper.insert(dept2);
//
//        Department dept3 = new Department();
//        dept3.setName("机电管理部");
//        dept3.setCode("DEPT_MECH_ELEC");
//        dept3.setParentId(null);
//        dept3.setStatus(1);
//        departmentMapper.insert(dept3);
//
//        Department dept4 = new Department();
//        dept4.setName("通风管理部");
//        dept4.setCode("DEPT_VENTILATION");
//        dept4.setParentId(null);
//        dept4.setStatus(1);
//        departmentMapper.insert(dept4);
//
//        Department dept5 = new Department();
//        dept5.setName("调度指挥中心");
//        dept5.setCode("DEPT_DISPATCH");
//        dept5.setParentId(null);
//        dept5.setStatus(1);
//        departmentMapper.insert(dept5);
//
//        Department dept6 = new Department();
//        dept6.setName("安全监察部-一科");
//        dept6.setCode("DEPT_SAFETY_1");
//        dept6.setParentId(1);
//        dept6.setStatus(1);
//        departmentMapper.insert(dept6);
//
//        Department dept7 = new Department();
//        dept7.setName("生产技术部-采煤科");
//        dept7.setCode("DEPT_PRODUCTION_1");
//        dept7.setParentId(2);
//        dept7.setStatus(1);
//        departmentMapper.insert(dept7);
//
//        System.out.println("部门数据初始化完成");
//    }
//
//    @Test
//    @Order(2)
//    void initAreas() {
//        Area area1 = new Area();
//        area1.setName("主井口");
//        area1.setCode("AREA_MAIN_WELL");
//        area1.setParentId(null);
//        area1.setAreaType("生产区");
//        area1.setRiskLevel(2);
//        area1.setStatus(1);
//        areaMapper.insert(area1);
//
//        Area area2 = new Area();
//        area2.setName("副井口");
//        area2.setCode("AREA_AUX_WELL");
//        area2.setParentId(null);
//        area2.setAreaType("生产区");
//        area2.setRiskLevel(2);
//        area2.setStatus(1);
//        areaMapper.insert(area2);
//
//        Area area3 = new Area();
//        area3.setName("采煤工作面");
//        area3.setCode("AREA_COAL_FACE");
//        area3.setParentId(null);
//        area3.setAreaType("作业区");
//        area3.setRiskLevel(3);
//        area3.setStatus(1);
//        areaMapper.insert(area3);
//
//        Area area4 = new Area();
//        area4.setName("掘进工作面");
//        area4.setCode("AREA_TUNNEL");
//        area4.setParentId(null);
//        area4.setAreaType("作业区");
//        area4.setRiskLevel(3);
//        area4.setStatus(1);
//        areaMapper.insert(area4);
//
//        Area area5 = new Area();
//        area5.setName("机电硐室");
//        area5.setCode("AREA_MECH_ROOM");
//        area5.setParentId(null);
//        area5.setAreaType("设备区");
//        area5.setRiskLevel(1);
//        area5.setStatus(1);
//        areaMapper.insert(area5);
//
//        Area area6 = new Area();
//        area6.setName("通风机房");
//        area6.setCode("AREA_VENT_ROOM");
//        area6.setParentId(null);
//        area6.setAreaType("设备区");
//        area6.setRiskLevel(1);
//        area6.setStatus(1);
//        areaMapper.insert(area6);
//
//        Area area7 = new Area();
//        area7.setName("调度室");
//        area7.setCode("AREA_DISPATCH");
//        area7.setParentId(null);
//        area7.setAreaType("办公区");
//        area7.setRiskLevel(0);
//        area7.setStatus(1);
//        areaMapper.insert(area7);
//
//        Area area8 = new Area();
//        area8.setName("主井口-东侧");
//        area8.setCode("AREA_MAIN_WELL_EAST");
//        area8.setParentId(1);
//        area8.setAreaType("生产区");
//        area8.setRiskLevel(2);
//        area8.setStatus(1);
//        areaMapper.insert(area8);
//
//        System.out.println("区域数据初始化完成");
//    }
//
//    @Test
//    @Order(3)
//    void initDevices() {
//        Device device1 = new Device();
//        device1.setSn("SN001");
//        device1.setName("主井口摄像头");
//        device1.setDeviceType("摄像头");
//        device1.setAreaId(1);
//        device1.setInstallLocation("主井口东侧");
//        device1.setOnlineStatus(1);
//        deviceMapper.insert(device1);
//
//        Device device2 = new Device();
//        device2.setSn("SN002");
//        device2.setName("副井口摄像头");
//        device2.setDeviceType("摄像头");
//        device2.setAreaId(2);
//        device2.setInstallLocation("副井口西侧");
//        device2.setOnlineStatus(1);
//        deviceMapper.insert(device2);
//
//        Device device3 = new Device();
//        device3.setSn("SN003");
//        device3.setName("采煤工作面摄像头");
//        device3.setDeviceType("摄像头");
//        device3.setAreaId(3);
//        device3.setInstallLocation("采煤工作面入口");
//        device3.setOnlineStatus(1);
//        deviceMapper.insert(device3);
//
//        Device device4 = new Device();
//        device4.setSn("SN004");
//        device4.setName("掘进工作面摄像头");
//        device4.setDeviceType("摄像头");
//        device4.setAreaId(4);
//        device4.setInstallLocation("掘进工作面入口");
//        device4.setOnlineStatus(1);
//        deviceMapper.insert(device4);
//
//        Device device5 = new Device();
//        device5.setSn("SN005");
//        device5.setName("通风监测传感器");
//        device5.setDeviceType("传感器");
//        device5.setAreaId(6);
//        device5.setInstallLocation("通风机房内");
//        device5.setOnlineStatus(1);
//        deviceMapper.insert(device5);
//
//        Device device6 = new Device();
//        device6.setSn("SN006");
//        device6.setName("瓦斯监测传感器");
//        device6.setDeviceType("传感器");
//        device6.setAreaId(3);
//        device6.setInstallLocation("采煤工作面");
//        device6.setOnlineStatus(1);
//        deviceMapper.insert(device6);
//
//        Device device7 = new Device();
//        device7.setSn("SN007");
//        device7.setName("调度大屏");
//        device7.setDeviceType("显示屏");
//        device7.setAreaId(7);
//        device7.setInstallLocation("调度室");
//        device7.setOnlineStatus(1);
//        deviceMapper.insert(device7);
//
//        System.out.println("设备数据初始化完成");
//    }
//
//    @Test
//    @Order(4)
//    void initCameras() {
//        Camera camera1 = new Camera();
//        camera1.setRtspUrl("rtsp://192.168.1.101:554/stream");
//        camera1.setChannelNo(1);
//        camera1.setCodec("H264");
//        camera1.setRtspUsername("admin");
//        camera1.setRtspPassword("admin123");
//        camera1.setDeviceId(1);
//        cameraMapper.insert(camera1);
//
//        Camera camera2 = new Camera();
//        camera2.setRtspUrl("rtsp://192.168.1.102:554/stream");
//        camera2.setChannelNo(1);
//        camera2.setCodec("H264");
//        camera2.setRtspUsername("admin");
//        camera2.setRtspPassword("admin123");
//        camera2.setDeviceId(2);
//        cameraMapper.insert(camera2);
//
//        Camera camera3 = new Camera();
//        camera3.setRtspUrl("rtsp://192.168.1.103:554/stream");
//        camera3.setChannelNo(1);
//        camera3.setCodec("H264");
//        camera3.setRtspUsername("admin");
//        camera3.setRtspPassword("admin123");
//        camera3.setDeviceId(3);
//        cameraMapper.insert(camera3);
//
//        Camera camera4 = new Camera();
//        camera4.setRtspUrl("rtsp://192.168.1.104:554/stream");
//        camera4.setChannelNo(1);
//        camera4.setCodec("H265");
//        camera4.setRtspUsername("admin");
//        camera4.setRtspPassword("admin123");
//        camera4.setDeviceId(4);
//        cameraMapper.insert(camera4);
//
//        System.out.println("摄像头数据初始化完成");
//    }
//
//    @Test
//    @Order(5)
//    void initEmployees() {
//        Employee emp1 = new Employee();
//        emp1.setEmployeeCode("EMP001");
//        emp1.setName("张三");
//        emp1.setDepartmentId(1);
//        emp1.setPhone("13800000001");
//        emp1.setEmploymentStatus(1);
//        employeeMapper.insert(emp1);
//
//        Employee emp2 = new Employee();
//        emp2.setEmployeeCode("EMP002");
//        emp2.setName("李四");
//        emp2.setDepartmentId(2);
//        emp2.setPhone("13800000002");
//        emp2.setEmploymentStatus(1);
//        employeeMapper.insert(emp2);
//
//        Employee emp3 = new Employee();
//        emp3.setEmployeeCode("EMP003");
//        emp3.setName("王五");
//        emp3.setDepartmentId(3);
//        emp3.setPhone("13800000003");
//        emp3.setEmploymentStatus(1);
//        employeeMapper.insert(emp3);
//
//        Employee emp4 = new Employee();
//        emp4.setEmployeeCode("EMP004");
//        emp4.setName("赵六");
//        emp4.setDepartmentId(4);
//        emp4.setPhone("13800000004");
//        emp4.setEmploymentStatus(1);
//        employeeMapper.insert(emp4);
//
//        Employee emp5 = new Employee();
//        emp5.setEmployeeCode("EMP005");
//        emp5.setName("孙七");
//        emp5.setDepartmentId(5);
//        emp5.setPhone("13800000005");
//        emp5.setEmploymentStatus(1);
//        employeeMapper.insert(emp5);
//
//        Employee emp6 = new Employee();
//        emp6.setEmployeeCode("EMP006");
//        emp6.setName("周八");
//        emp6.setDepartmentId(6);
//        emp6.setPhone("13800000006");
//        emp6.setEmploymentStatus(1);
//        employeeMapper.insert(emp6);
//
//        Employee emp7 = new Employee();
//        emp7.setEmployeeCode("EMP007");
//        emp7.setName("吴九");
//        emp7.setDepartmentId(7);
//        emp7.setPhone("13800000007");
//        emp7.setEmploymentStatus(1);
//        employeeMapper.insert(emp7);
//
//        Employee emp8 = new Employee();
//        emp8.setEmployeeCode("EMP008");
//        emp8.setName("郑十");
//        emp8.setDepartmentId(1);
//        emp8.setPhone("13800000008");
//        emp8.setEmploymentStatus(1);
//        employeeMapper.insert(emp8);
//
//        Employee emp9 = new Employee();
//        emp9.setEmployeeCode("EMP009");
//        emp9.setName("刘十一");
//        emp9.setDepartmentId(2);
//        emp9.setPhone("13800000009");
//        emp9.setEmploymentStatus(1);
//        employeeMapper.insert(emp9);
//
//        Employee emp10 = new Employee();
//        emp10.setEmployeeCode("EMP010");
//        emp10.setName("陈十二");
//        emp10.setDepartmentId(3);
//        emp10.setPhone("13800000010");
//        emp10.setEmploymentStatus(1);
//        employeeMapper.insert(emp10);
//
//        System.out.println("员工数据初始化完成");
//    }
//
//    @Test
//    @Order(6)
//    void initViolationEvents() {
//        ViolationEvent event1 = new ViolationEvent();
//        event1.setAreaId(1);
//        event1.setDeviceId(1);
//        event1.setCameraId(1);
//        event1.setEmployeeId(1);
//        event1.setEventType("未戴安全帽");
//        event1.setEventLevel(2);
//        event1.setConfidence(new BigDecimal("0.95"));
//        event1.setOccurTime(LocalDateTime.now());
//        event1.setSnapshotUrl("http://example.com/snapshot1.jpg");
//        event1.setVideoClipUrl("http://example.com/video1.mp4");
//        event1.setStatus(0);
//        violationEventMapper.insert(event1);
//
//        ViolationEvent event2 = new ViolationEvent();
//        event2.setAreaId(2);
//        event2.setDeviceId(2);
//        event2.setCameraId(2);
//        event2.setEmployeeId(2);
//        event2.setEventType("未穿反光衣");
//        event2.setEventLevel(1);
//        event2.setConfidence(new BigDecimal("0.88"));
//        event2.setOccurTime(LocalDateTime.now());
//        event2.setSnapshotUrl("http://example.com/snapshot2.jpg");
//        event2.setVideoClipUrl("http://example.com/video2.mp4");
//        event2.setStatus(1);
//        violationEventMapper.insert(event2);
//
//        ViolationEvent event3 = new ViolationEvent();
//        event3.setAreaId(3);
//        event3.setDeviceId(3);
//        event3.setCameraId(3);
//        event3.setEmployeeId(3);
//        event3.setEventType("违规进入危险区域");
//        event3.setEventLevel(3);
//        event3.setConfidence(new BigDecimal("0.92"));
//        event3.setOccurTime(LocalDateTime.now());
//        event3.setSnapshotUrl("http://example.com/snapshot3.jpg");
//        event3.setVideoClipUrl("http://example.com/video3.mp4");
//        event3.setStatus(0);
//        violationEventMapper.insert(event3);
//
//        ViolationEvent event4 = new ViolationEvent();
//        event4.setAreaId(4);
//        event4.setDeviceId(4);
//        event4.setCameraId(4);
//        event4.setEmployeeId(4);
//        event4.setEventType("未佩戴防护用品");
//        event4.setEventLevel(2);
//        event4.setConfidence(new BigDecimal("0.85"));
//        event4.setOccurTime(LocalDateTime.now());
//        event4.setSnapshotUrl("http://example.com/snapshot4.jpg");
//        event4.setVideoClipUrl("http://example.com/video4.mp4");
//        event4.setStatus(0);
//        violationEventMapper.insert(event4);
//
//        ViolationEvent event5 = new ViolationEvent();
//        event5.setAreaId(1);
//        event5.setDeviceId(1);
//        event5.setCameraId(1);
//        event5.setEmployeeId(5);
//        event5.setEventType("未戴安全帽");
//        event5.setEventLevel(2);
//        event5.setConfidence(new BigDecimal("0.90"));
//        event5.setOccurTime(LocalDateTime.now());
//        event5.setSnapshotUrl("http://example.com/snapshot5.jpg");
//        event5.setVideoClipUrl("http://example.com/video5.mp4");
//        event5.setStatus(1);
//        violationEventMapper.insert(event5);
//
//        ViolationEvent event6 = new ViolationEvent();
//        event6.setAreaId(3);
//        event6.setDeviceId(3);
//        event6.setCameraId(3);
//        event6.setEmployeeId(6);
//        event6.setEventType("吸烟");
//        event6.setEventLevel(3);
//        event6.setConfidence(new BigDecimal("0.98"));
//        event6.setOccurTime(LocalDateTime.now());
//        event6.setSnapshotUrl("http://example.com/snapshot6.jpg");
//        event6.setVideoClipUrl("http://example.com/video6.mp4");
//        event6.setStatus(0);
//        violationEventMapper.insert(event6);
//
//        ViolationEvent event7 = new ViolationEvent();
//        event7.setAreaId(4);
//        event7.setDeviceId(4);
//        event7.setCameraId(4);
//        event7.setEmployeeId(7);
//        event7.setEventType("未按规定操作");
//        event7.setEventLevel(2);
//        event7.setConfidence(new BigDecimal("0.87"));
//        event7.setOccurTime(LocalDateTime.now());
//        event7.setSnapshotUrl("http://example.com/snapshot7.jpg");
//        event7.setVideoClipUrl("http://example.com/video7.mp4");
//        event7.setStatus(1);
//        violationEventMapper.insert(event7);
//
//        System.out.println("违规事件数据初始化完成");
//    }
//
//    @Test
//    @Order(7)
//    void initViolationEventHandles() {
//        ViolationEventHandle handle1 = new ViolationEventHandle();
//        handle1.setEventId(1);
//        handle1.setHandlerEmployeeId(1);
//        handle1.setAction("已处理");
//        handle1.setRemark("已通知员工整改");
//        handle1.setCreatedAt(LocalDateTime.now());
//        violationEventHandleMapper.insert(handle1);
//
//        ViolationEventHandle handle2 = new ViolationEventHandle();
//        handle2.setEventId(2);
//        handle2.setHandlerEmployeeId(2);
//        handle2.setAction("已整改");
//        handle2.setRemark("已完成整改");
//        handle2.setCreatedAt(LocalDateTime.now());
//        violationEventHandleMapper.insert(handle2);
//
//        ViolationEventHandle handle3 = new ViolationEventHandle();
//        handle3.setEventId(3);
//        handle3.setHandlerEmployeeId(3);
//        handle3.setAction("已警告");
//        handle3.setRemark("已进行安全教育");
//        handle3.setCreatedAt(LocalDateTime.now());
//        violationEventHandleMapper.insert(handle3);
//
//        ViolationEventHandle handle4 = new ViolationEventHandle();
//        handle4.setEventId(4);
//        handle4.setHandlerEmployeeId(4);
//        handle4.setAction("已整改");
//        handle4.setRemark("已佩戴防护用品");
//        handle4.setCreatedAt(LocalDateTime.now());
//        violationEventHandleMapper.insert(handle4);
//
//        ViolationEventHandle handle5 = new ViolationEventHandle();
//        handle5.setEventId(5);
//        handle5.setHandlerEmployeeId(5);
//        handle5.setAction("已处理");
//        handle5.setRemark("已补戴安全帽");
//        handle5.setCreatedAt(LocalDateTime.now());
//        violationEventHandleMapper.insert(handle5);
//
//        ViolationEventHandle handle6 = new ViolationEventHandle();
//        handle6.setEventId(6);
//        handle6.setHandlerEmployeeId(6);
//        handle6.setAction("已处罚");
//        handle6.setRemark("罚款500元");
//        handle6.setCreatedAt(LocalDateTime.now());
//        violationEventHandleMapper.insert(handle6);
//
//        ViolationEventHandle handle7 = new ViolationEventHandle();
//        handle7.setEventId(7);
//        handle7.setHandlerEmployeeId(7);
//        handle7.setAction("已整改");
//        handle7.setRemark("已按规定操作");
//        handle7.setCreatedAt(LocalDateTime.now());
//        violationEventHandleMapper.insert(handle7);
//
//        System.out.println("违规事件处理数据初始化完成");
//    }
//
//    @Test
//    @Order(8)
//    void initAll() {
//        initDepartments();
//        initAreas();
//        initDevices();
//        initCameras();
//        initEmployees();
//        initViolationEvents();
//        initViolationEventHandles();
//        System.out.println("所有测试数据初始化完成");
//    }
//}
