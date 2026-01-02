package org.example.tools;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.example.domain.Course;
import org.example.domain.CourseReservation;
import org.example.domain.School;
import org.example.domain.query.CourseQuery;
import org.example.service.ICourseReservationService;
import org.example.service.ICourseService;
import org.example.service.ISchoolService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CourseTools {
    //@Autowired
    private final ICourseService courseService;
    private final ISchoolService schoolService;
    private final ICourseReservationService courseReservationService;

    @Tool(description = "根据条件查询课程")
    public List<Course> queryCourse(@ToolParam(required = false, description = "课程查询条件") CourseQuery query){
        QueryWrapper<Course> queryWrapper = new QueryWrapper<>();
        queryWrapper.le(query.getEdu()!=null,"edu",query.getEdu());
        queryWrapper.eq(StrUtil.isNotBlank(query.getType()),"type",query.getType());
        if(CollUtil.isNotEmpty(query.getSorts())){
            for(CourseQuery.Sort sort:query.getSorts()){
                queryWrapper.orderBy(true,sort.getIsAsc(),sort.getField());
            }
        }
        return courseService.list(queryWrapper);
    }

    @Tool(description = "查询所有校区")
    public List<School> querySchool(){
        return schoolService.list();
    }

    @Tool(description = "生成课程预约单,并返回生成的预约单号")
    public String generateCourseReservation(
            @ToolParam(required = true, description = "学生预约的课程名称") String course,
            @ToolParam(required = true, description = "学生预留的姓名") String studentName,
            @ToolParam(required = true, description = "学生预留的联系方式") String contactInfo,
            @ToolParam(required = true, description = "学生预留的学校") String school,
            @ToolParam(required = false, description = "学生预留的备注") String remark
    ){
        CourseReservation courseReservation = new CourseReservation();
        courseReservation.setCourse(course);
        courseReservation.setStudentName(studentName);
        courseReservation.setContactInfo(contactInfo);
        courseReservation.setSchool(school);
        courseReservation.setRemark(remark);
        courseReservationService.save(courseReservation);
        return courseReservation.getId().toString();
    }
}
