package com.course.selection.controller;

import com.course.selection.dto.ApiResponse;
import com.course.selection.dto.CourseOfferingView;
import com.course.selection.dto.SelectionView;
import com.course.selection.mapper.CourseOfferingMapper;
import com.course.selection.mapper.CourseSelectionMapper;
import com.course.selection.security.AuthUser;
import com.course.selection.service.SelectionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/student")
@PreAuthorize("hasRole('STUDENT')")
public class StudentController {
    private final CourseOfferingMapper offeringMapper;
    private final CourseSelectionMapper selectionMapper;
    private final SelectionService selectionService;

    public StudentController(CourseOfferingMapper offeringMapper, CourseSelectionMapper selectionMapper, SelectionService selectionService) {
        this.offeringMapper = offeringMapper;
        this.selectionMapper = selectionMapper;
        this.selectionService = selectionService;
    }

    @GetMapping("/offerings")
    public ApiResponse<List<CourseOfferingView>> offerings(@RequestParam(required = false) String courseName,
                                                           @RequestParam(required = false) String teacherName,
                                                           @RequestParam(required = false) String courseType,
                                                           @RequestParam(required = false) String semester) {
        return ApiResponse.ok(offeringMapper.search(courseName, teacherName, courseType, semester));
    }

    @PostMapping("/offerings/{offeringId}/select")
    public ApiResponse<Void> select(@PathVariable Long offeringId, Authentication authentication) {
        selectionService.selectCourse(current(authentication).profileId(), offeringId);
        return ApiResponse.ok();
    }

    @GetMapping("/selections")
    public ApiResponse<List<SelectionView>> selections(Authentication authentication) {
        return ApiResponse.ok(selectionMapper.findByStudent(current(authentication).profileId()));
    }

    @DeleteMapping("/selections/{selectionId}")
    public ApiResponse<Void> drop(@PathVariable Long selectionId, Authentication authentication) {
        selectionService.dropCourse(current(authentication).profileId(), selectionId);
        return ApiResponse.ok();
    }

    private AuthUser current(Authentication authentication) {
        return (AuthUser) authentication.getPrincipal();
    }
}
