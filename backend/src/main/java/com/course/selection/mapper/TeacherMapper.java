package com.course.selection.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.course.selection.entity.Teacher;
import org.apache.ibatis.annotations.Select;

public interface TeacherMapper extends BaseMapper<Teacher> {
    @Select("select * from teacher where user_id = #{userId}")
    Teacher findByUserId(Long userId);
}
