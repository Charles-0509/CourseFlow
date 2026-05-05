package com.course.selection.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.course.selection.dto.ApiResponse;
import com.course.selection.dto.CourseOfferingView;
import com.course.selection.dto.OfferingStatView;
import com.course.selection.dto.StudentCreateRequest;
import com.course.selection.dto.TeacherCreateRequest;
import com.course.selection.entity.Course;
import com.course.selection.entity.CourseOffering;
import com.course.selection.entity.Department;
import com.course.selection.entity.Major;
import com.course.selection.entity.Student;
import com.course.selection.entity.Teacher;
import com.course.selection.mapper.CourseMapper;
import com.course.selection.mapper.CourseOfferingMapper;
import com.course.selection.mapper.DepartmentMapper;
import com.course.selection.mapper.MajorMapper;
import com.course.selection.mapper.StudentMapper;
import com.course.selection.mapper.TeacherMapper;
import com.course.selection.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final DepartmentMapper departmentMapper;
    private final MajorMapper majorMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final CourseMapper courseMapper;
    private final CourseOfferingMapper offeringMapper;
    private final AdminService adminService;

    public AdminController(DepartmentMapper departmentMapper, MajorMapper majorMapper, StudentMapper studentMapper,
                           TeacherMapper teacherMapper, CourseMapper courseMapper, CourseOfferingMapper offeringMapper,
                           AdminService adminService) {
        this.departmentMapper = departmentMapper;
        this.majorMapper = majorMapper;
        this.studentMapper = studentMapper;
        this.teacherMapper = teacherMapper;
        this.courseMapper = courseMapper;
        this.offeringMapper = offeringMapper;
        this.adminService = adminService;
    }

    @GetMapping("/departments")
    public ApiResponse<List<Department>> departments() {
        return ApiResponse.ok(departmentMapper.selectList(new LambdaQueryWrapper<Department>().orderByAsc(Department::getId)));
    }

    @PostMapping("/departments")
    public ApiResponse<Department> createDepartment(@Valid @RequestBody Department department) {
        departmentMapper.insert(department);
        return ApiResponse.ok(department);
    }

    @PutMapping("/departments/{id}")
    public ApiResponse<Void> updateDepartment(@PathVariable Long id, @Valid @RequestBody Department department) {
        department.setId(id);
        departmentMapper.updateById(department);
        return ApiResponse.ok();
    }

    @DeleteMapping("/departments/{id}")
    public ApiResponse<Void> deleteDepartment(@PathVariable Long id) {
        departmentMapper.deleteById(id);
        return ApiResponse.ok();
    }

    @GetMapping("/majors")
    public ApiResponse<List<Major>> majors() {
        return ApiResponse.ok(majorMapper.selectList(new LambdaQueryWrapper<Major>().orderByAsc(Major::getId)));
    }

    @PostMapping("/majors")
    public ApiResponse<Major> createMajor(@Valid @RequestBody Major major) {
        majorMapper.insert(major);
        return ApiResponse.ok(major);
    }

    @PutMapping("/majors/{id}")
    public ApiResponse<Void> updateMajor(@PathVariable Long id, @Valid @RequestBody Major major) {
        major.setId(id);
        majorMapper.updateById(major);
        return ApiResponse.ok();
    }

    @DeleteMapping("/majors/{id}")
    public ApiResponse<Void> deleteMajor(@PathVariable Long id) {
        majorMapper.deleteById(id);
        return ApiResponse.ok();
    }

    @GetMapping("/students")
    public ApiResponse<List<Student>> students() {
        return ApiResponse.ok(studentMapper.selectList(new LambdaQueryWrapper<Student>().orderByAsc(Student::getStudentNo)));
    }

    @PostMapping("/students")
    public ApiResponse<Student> createStudent(@Valid @RequestBody StudentCreateRequest request) {
        return ApiResponse.ok(adminService.createStudent(request));
    }

    @PutMapping("/students/{id}")
    public ApiResponse<Void> updateStudent(@PathVariable Long id, @Valid @RequestBody Student student) {
        student.setId(id);
        studentMapper.updateById(student);
        return ApiResponse.ok();
    }

    @DeleteMapping("/students/{id}")
    public ApiResponse<Void> deleteStudent(@PathVariable Long id) {
        studentMapper.deleteById(id);
        return ApiResponse.ok();
    }

    @GetMapping("/teachers")
    public ApiResponse<List<Teacher>> teachers() {
        return ApiResponse.ok(teacherMapper.selectList(new LambdaQueryWrapper<Teacher>().orderByAsc(Teacher::getTeacherNo)));
    }

    @PostMapping("/teachers")
    public ApiResponse<Teacher> createTeacher(@Valid @RequestBody TeacherCreateRequest request) {
        return ApiResponse.ok(adminService.createTeacher(request));
    }

    @PutMapping("/teachers/{id}")
    public ApiResponse<Void> updateTeacher(@PathVariable Long id, @Valid @RequestBody Teacher teacher) {
        teacher.setId(id);
        teacherMapper.updateById(teacher);
        return ApiResponse.ok();
    }

    @DeleteMapping("/teachers/{id}")
    public ApiResponse<Void> deleteTeacher(@PathVariable Long id) {
        teacherMapper.deleteById(id);
        return ApiResponse.ok();
    }

    @GetMapping("/courses")
    public ApiResponse<List<Course>> courses() {
        return ApiResponse.ok(courseMapper.selectList(new LambdaQueryWrapper<Course>().orderByAsc(Course::getCourseCode)));
    }

    @PostMapping("/courses")
    public ApiResponse<Course> createCourse(@Valid @RequestBody Course course) {
        courseMapper.insert(course);
        return ApiResponse.ok(course);
    }

    @PutMapping("/courses/{id}")
    public ApiResponse<Void> updateCourse(@PathVariable Long id, @Valid @RequestBody Course course) {
        course.setId(id);
        courseMapper.updateById(course);
        return ApiResponse.ok();
    }

    @DeleteMapping("/courses/{id}")
    public ApiResponse<Void> deleteCourse(@PathVariable Long id) {
        courseMapper.deleteById(id);
        return ApiResponse.ok();
    }

    @GetMapping("/offerings")
    public ApiResponse<List<CourseOfferingView>> offerings() {
        return ApiResponse.ok(offeringMapper.search(null, null, null, null));
    }

    @PostMapping("/offerings")
    public ApiResponse<CourseOffering> createOffering(@Valid @RequestBody CourseOffering offering) {
        offering.setSelectedCount(0);
        if (offering.getStatus() == null || offering.getStatus().isBlank()) {
            offering.setStatus("OPEN");
        }
        offeringMapper.insert(offering);
        return ApiResponse.ok(offering);
    }

    @PutMapping("/offerings/{id}")
    public ApiResponse<Void> updateOffering(@PathVariable Long id, @Valid @RequestBody CourseOffering offering) {
        offering.setId(id);
        if (offering.getSelectedCount() == null) {
            CourseOffering old = offeringMapper.selectById(id);
            offering.setSelectedCount(old == null ? 0 : old.getSelectedCount());
        }
        offeringMapper.updateById(offering);
        return ApiResponse.ok();
    }

    @DeleteMapping("/offerings/{id}")
    public ApiResponse<Void> deleteOffering(@PathVariable Long id) {
        offeringMapper.deleteById(id);
        return ApiResponse.ok();
    }

    @GetMapping("/stats/offerings")
    public ApiResponse<List<OfferingStatView>> offeringStats() {
        return ApiResponse.ok(offeringMapper.stats());
    }
}
