package com.insight.employment.controller;

import com.insight.employment.dto.Dtos;
import com.insight.employment.service.AnalyticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 招聘信息接口：筛选项元数据 + 条件查询
 */
@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final AnalyticsService service;

    public JobController(AnalyticsService service) {
        this.service = service;
    }

    /** 获取筛选项：行业 / 城市 / 类型 */
    @GetMapping("/filters")
    public Dtos.JobFilters filters() {
        return service.getJobFilters();
    }

    /** 按关键词、行业、城市、类型检索招聘岗位 */
    @GetMapping
    public List<Dtos.Job> search(@RequestParam(required = false) String keyword,
                                 @RequestParam(required = false) String industry,
                                 @RequestParam(required = false) String city,
                                 @RequestParam(required = false) String type) {
        return service.searchJobs(keyword, industry, city, type);
    }
}
