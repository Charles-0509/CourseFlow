package com.course.selection.controller;

import com.course.selection.dto.ApiResponse;
import com.course.selection.dto.CourseOfferingView;
import com.course.selection.dto.GradeRequest;
import com.course.selection.dto.SelectionView;
import com.course.selection.mapper.CourseOfferingMapper;
import com.course.selection.mapper.CourseSelectionMapper;
import com.course.selection.security.AuthUser;
import com.course.selection.service.SelectionService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/teacher")
@PreAuthorize("hasRole('TEACHER')")
public class TeacherController {
    private final CourseOfferingMapper offeringMapper;
    private final CourseSelectionMapper selectionMapper;
    private final SelectionService selectionService;

    public TeacherController(CourseOfferingMapper offeringMapper, CourseSelectionMapper selectionMapper, SelectionService selectionService) {
        this.offeringMapper = offeringMapper;
        this.selectionMapper = selectionMapper;
        this.selectionService = selectionService;
    }

    @GetMapping("/offerings")
    public ApiResponse<List<CourseOfferingView>> offerings(Authentication authentication) {
        return ApiResponse.ok(offeringMapper.findByTeacher(current(authentication).profileId()));
    }

    @GetMapping("/offerings/{offeringId}/roster")
    public ApiResponse<List<SelectionView>> roster(@PathVariable Long offeringId, Authentication authentication) {
        return ApiResponse.ok(selectionMapper.roster(offeringId, current(authentication).profileId()));
    }

    @PutMapping("/selections/{selectionId}/grade")
    public ApiResponse<Void> grade(@PathVariable Long selectionId, @Valid @RequestBody GradeRequest request, Authentication authentication) {
        selectionService.grade(current(authentication).profileId(), selectionId, request);
        return ApiResponse.ok();
    }

    private AuthUser current(Authentication authentication) {
        return (AuthUser) authentication.getPrincipal();
    }
}
