package com.course.selection.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.course.selection.dto.SelectionView;
import com.course.selection.entity.CourseSelection;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CourseSelectionMapper extends BaseMapper<CourseSelection> {
    @Select("""
            select cs.id selection_id, co.id offering_id, s.id student_id, s.student_no, s.name student_name,
                   c.course_code, c.name course_name, c.credit, t.name teacher_name, co.semester,
                   co.class_time, co.location, cs.status, cs.score, cs.selected_at
            from course_selection cs
            join student s on cs.student_id = s.id
            join course_offering co on cs.offering_id = co.id
            join course c on co.course_id = c.id
            join teacher t on co.teacher_id = t.id
            where cs.student_id = #{studentId}
            order by cs.selected_at desc
            """)
    List<SelectionView> findByStudent(Long studentId);

    @Select("""
            select cs.id selection_id, co.id offering_id, s.id student_id, s.student_no, s.name student_name,
                   c.course_code, c.name course_name, c.credit, t.name teacher_name, co.semester,
                   co.class_time, co.location, cs.status, cs.score, cs.selected_at
            from course_selection cs
            join student s on cs.student_id = s.id
            join course_offering co on cs.offering_id = co.id
            join course c on co.course_id = c.id
            join teacher t on co.teacher_id = t.id
            where co.id = #{offeringId} and co.teacher_id = #{teacherId} and cs.status = 'SELECTED'
            order by s.student_no asc
            """)
    List<SelectionView> roster(@Param("offeringId") Long offeringId, @Param("teacherId") Long teacherId);
}
