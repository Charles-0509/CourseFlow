package com.course.selection.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.course.selection.dto.CourseOfferingView;
import com.course.selection.dto.OfferingStatView;
import com.course.selection.entity.CourseOffering;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CourseOfferingMapper extends BaseMapper<CourseOffering> {
    @Select("select * from course_offering where id = #{id} for update")
    CourseOffering findByIdForUpdate(Long id);

    @Select("""
            <script>
            select co.id offering_id, c.id course_id, c.course_code, c.name course_name, c.credit, c.course_type,
                   t.id teacher_id, t.name teacher_name, co.semester, co.capacity, co.selected_count,
                   (co.capacity - co.selected_count) remaining, co.class_time, co.location, co.status
            from course_offering co
            join course c on co.course_id = c.id
            join teacher t on co.teacher_id = t.id
            where 1 = 1
              <if test='courseName != null and courseName != ""'>and c.name like concat('%', #{courseName}, '%')</if>
              <if test='teacherName != null and teacherName != ""'>and t.name like concat('%', #{teacherName}, '%')</if>
              <if test='courseType != null and courseType != ""'>and c.course_type = #{courseType}</if>
              <if test='semester != null and semester != ""'>and co.semester = #{semester}</if>
            order by co.semester desc, c.course_code asc
            </script>
            """)
    List<CourseOfferingView> search(@Param("courseName") String courseName,
                                    @Param("teacherName") String teacherName,
                                    @Param("courseType") String courseType,
                                    @Param("semester") String semester);

    @Select("""
            select co.id offering_id, c.id course_id, c.course_code, c.name course_name, c.credit, c.course_type,
                   t.id teacher_id, t.name teacher_name, co.semester, co.capacity, co.selected_count,
                   (co.capacity - co.selected_count) remaining, co.class_time, co.location, co.status
            from course_offering co
            join course c on co.course_id = c.id
            join teacher t on co.teacher_id = t.id
            where co.teacher_id = #{teacherId}
            order by co.semester desc, c.course_code asc
            """)
    List<CourseOfferingView> findByTeacher(Long teacherId);

    @Select("""
            select co.id offering_id, c.name course_name, t.name teacher_name, co.semester, co.capacity,
                   co.selected_count, avg(cs.score) average_score
            from course_offering co
            join course c on co.course_id = c.id
            join teacher t on co.teacher_id = t.id
            left join course_selection cs on cs.offering_id = co.id and cs.status = 'SELECTED' and cs.score is not null
            group by co.id, c.name, t.name, co.semester, co.capacity, co.selected_count
            order by co.selected_count desc, co.id asc
            """)
    List<OfferingStatView> stats();
}
