package com.insight.employment.controller;

import com.insight.employment.dto.Dtos;
import com.insight.employment.service.AnalyticsService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 统计分析类接口：指标、趋势、去向、行业、薪资、地域、企业类型、深造
 */
@RestController
@RequestMapping("/api")
public class AnalyticsController {

    private final AnalyticsService service;

    public AnalyticsController(AnalyticsService service) {
        this.service = service;
    }

    /** 基础元数据（年份 / 学院），用于渲染筛选器 */
    @GetMapping("/meta")
    public Dtos.Meta meta() {
        return service.getMeta();
    }

    /** 首页指标卡：毕业生总数、落实率、平均起薪、深造率（含同比） */
    @GetMapping("/summary")
    public Dtos.Summary summary(@RequestParam(defaultValue = "全校") String college,
                                @RequestParam(defaultValue = "2025") int year) {
        return service.getSummary(college, year);
    }

    /** 近五年趋势：去向落实率 + 平均起薪 */
    @GetMapping("/trend")
    public Dtos.Trend trend(@RequestParam(defaultValue = "全校") String college) {
        return service.getTrend(college);
    }

    /** 毕业去向构成（饼图） */
    @GetMapping("/destination")
    public Dtos.Destination destination(@RequestParam(defaultValue = "全校") String college,
                                        @RequestParam(defaultValue = "2025") int year) {
        return service.getDestination(college, year);
    }

    /** 各学院去向构成（堆叠柱状图） */
    @GetMapping("/destination/colleges")
    public Dtos.DestinationByCollege destinationByCollege(
            @RequestParam(defaultValue = "2025") int year) {
        return service.getDestinationByCollege(year);
    }

    /** 行业分布（占比 + 平均起薪） */
    @GetMapping("/industries")
    public List<Dtos.Industry> industries(@RequestParam(defaultValue = "全校") String college,
                                          @RequestParam(defaultValue = "2025") int year) {
        return service.getIndustries(college, year);
    }

    /** 重点行业占比年度变化（折线图） */
    @GetMapping("/industries/trend")
    public Dtos.IndustryTrend industryTrend() {
        return service.getIndustryTrend();
    }

    /** 薪资区间分布（柱状图） */
    @GetMapping("/salary/distribution")
    public Dtos.SalaryDistribution salaryDistribution(
            @RequestParam(defaultValue = "全校") String college) {
        return service.getSalaryDistribution(college);
    }

    /** 各学院平均起薪（柱状图） */
    @GetMapping("/salary/college")
    public Dtos.SalaryByCollege salaryByCollege(@RequestParam(defaultValue = "2025") int year) {
        return service.getSalaryByCollege(year);
    }

    /** 各学历平均起薪（柱状图） */
    @GetMapping("/salary/degree")
    public Dtos.SalaryByDegree salaryByDegree(@RequestParam(defaultValue = "2025") int year) {
        return service.getSalaryByDegree(year);
    }

    /** 地域流向：省份、城市层级、本省留存趋势 */
    @GetMapping("/region")
    public Dtos.Region region() {
        return service.getRegion();
    }

    /** 企业类型：单位性质、500 强占比、企业规模、知名雇主 */
    @GetMapping("/enterprise")
    public Dtos.Enterprise enterprise() {
        return service.getEnterprise();
    }

    /** 深造去向：国内升学 + 出国（境） */
    @GetMapping("/study")
    public Dtos.Study study() {
        return service.getStudy();
    }
}
