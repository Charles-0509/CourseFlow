package com.course.selection.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.course.selection.entity.Student;
import org.apache.ibatis.annotations.Select;

public interface StudentMapper extends BaseMapper<Student> {
    @Select("select * from student where user_id = #{userId}")
    Student findByUserId(Long userId);
}
