package com.roma1453.ineawamasysforpaaus.dto.req;

import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 学生分页查询请求参数
 */
@Data
public class StudentQueryReq {

    /** 关键字（模糊匹配姓名或学号） */
    private String keyword;

    /** 学院筛选 */
    private String dept;

    /** 班级筛选 */
    private String className;

    /** 当前页码，默认 1 */
    @Min(value = 1, message = "页码最小为1")
    private Integer pageNum = 1;

    /** 每页条数，默认 10 */
    @Min(value = 1, message = "每页条数最小为1")
    private Integer pageSize = 10;
}
