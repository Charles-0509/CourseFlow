package com.course.selection.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.course.selection.dto.GradeRequest;
import com.course.selection.entity.CourseOffering;
import com.course.selection.entity.CourseSelection;
import com.course.selection.exception.BusinessException;
import com.course.selection.mapper.CourseOfferingMapper;
import com.course.selection.mapper.CourseSelectionMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class SelectionService {
    private final CourseOfferingMapper offeringMapper;
    private final CourseSelectionMapper selectionMapper;

    public SelectionService(CourseOfferingMapper offeringMapper, CourseSelectionMapper selectionMapper) {
        this.offeringMapper = offeringMapper;
        this.selectionMapper = selectionMapper;
    }

    @Transactional
    public void selectCourse(Long studentId, Long offeringId) {
        CourseOffering offering = offeringMapper.findByIdForUpdate(offeringId);
        if (offering == null || !"OPEN".equals(offering.getStatus())) {
            throw new BusinessException("课程不可选");
        }
        if (offering.getSelectedCount() >= offering.getCapacity()) {
            throw new BusinessException("课程人数已满");
        }
        CourseSelection oldSelection = selectionMapper.selectOne(new LambdaQueryWrapper<CourseSelection>()
                .eq(CourseSelection::getStudentId, studentId)
                .eq(CourseSelection::getOfferingId, offeringId));
        if (oldSelection != null && "SELECTED".equals(oldSelection.getStatus())) {
            throw new BusinessException("不能重复选择同一门课");
        }
        if (oldSelection != null && "DROPPED".equals(oldSelection.getStatus())) {
            oldSelection.setStatus("SELECTED");
            oldSelection.setScore(null);
            oldSelection.setSelectedAt(LocalDateTime.now());
            selectionMapper.updateById(oldSelection);
        } else {
            CourseSelection selection = new CourseSelection();
            selection.setStudentId(studentId);
            selection.setOfferingId(offeringId);
            selection.setStatus("SELECTED");
            selection.setSelectedAt(LocalDateTime.now());
            selectionMapper.insert(selection);
        }
        offeringMapper.update(null, new LambdaUpdateWrapper<CourseOffering>()
                .eq(CourseOffering::getId, offeringId)
                .set(CourseOffering::getSelectedCount, offering.getSelectedCount() + 1));
    }

    @Transactional
    public void dropCourse(Long studentId, Long selectionId) {
        CourseSelection selection = selectionMapper.selectById(selectionId);
        if (selection == null || !studentId.equals(selection.getStudentId())) {
            throw new BusinessException("选课记录不存在");
        }
        if (!"SELECTED".equals(selection.getStatus())) {
            throw new BusinessException("该课程已退选");
        }
        if (selection.getScore() != null) {
            throw new BusinessException("课程已有成绩，不能退选");
        }
        CourseOffering offering = offeringMapper.findByIdForUpdate(selection.getOfferingId());
        selection.setStatus("DROPPED");
        selectionMapper.updateById(selection);
        offeringMapper.update(null, new LambdaUpdateWrapper<CourseOffering>()
                .eq(CourseOffering::getId, selection.getOfferingId())
                .set(CourseOffering::getSelectedCount, Math.max(0, offering.getSelectedCount() - 1)));
    }

    @Transactional
    public void grade(Long teacherId, Long selectionId, GradeRequest request) {
        CourseSelection selection = selectionMapper.selectById(selectionId);
        if (selection == null || !"SELECTED".equals(selection.getStatus())) {
            throw new BusinessException("选课记录不存在");
        }
        CourseOffering offering = offeringMapper.selectById(selection.getOfferingId());
        if (offering == null || !teacherId.equals(offering.getTeacherId())) {
            throw new BusinessException("只能给自己授课的学生录入成绩");
        }
        selection.setScore(request.score());
        selectionMapper.updateById(selection);
    }
}
