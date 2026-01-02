package com.zdy.zhaocaibao.dto;

import lombok.Data;

@Data
public class JobQueryDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private String keyword;
    private String city;
    private String category;
    private Integer salaryMin;
    private Integer salaryMax;
}
