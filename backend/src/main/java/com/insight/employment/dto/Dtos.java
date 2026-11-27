package com.insight.employment.dto;

import java.util.List;
import java.util.Map;

/**
 * 接口返回值 DTO 集合（Java 17 record，不可变数据载体）
 */
public final class Dtos {

    private Dtos() {
    }

    /** 基础元数据：年份 / 学院列表 */
    public record Meta(String schoolName, List<Integer> years, int currentYear,
                       List<String> colleges) {
    }

    /** 首页指标卡（含同比参照值） */
    public record Summary(int graduates, int prevGraduates, double rate, double prevRate,
                          int salary, int prevSalary, double further, double prevFurther) {
    }

    /** 近五年趋势：落实率 + 平均起薪 */
    public record Trend(List<Integer> years, List<Double> rates, List<Integer> salaries) {
    }

    /** 毕业去向构成 */
    public record Destination(List<String> labels, List<Double> values) {
    }

    /** 各学院去向构成（堆叠柱状图） */
    public record DestinationByCollege(List<String> colleges, List<String> labels,
                                       List<List<Double>> series) {
    }

    /** 行业条目：占比 + 平均起薪 */
    public record Industry(String name, double share, int salary) {
    }

    /** 行业占比年度趋势 */
    public record IndustryTrend(List<Integer> years, Map<String, List<Double>> series) {
    }

    /** 薪资区间分布 */
    public record SalaryDistribution(List<String> buckets, List<Double> values) {
    }

    /** 各学院平均起薪 */
    public record SalaryByCollege(List<String> colleges, List<Integer> values) {
    }

    /** 学历起薪 */
    public record SalaryByDegree(List<String> labels, List<Integer> values) {
    }

    /** 地域流向 */
    public record Region(List<Province> provinces, List<CityTier> cityTiers,
                         List<Integer> years, List<Double> retention) {
        public record Province(String name, double share) {
        }

        public record CityTier(String name, double share) {
        }
    }

    /** 企业类型分析 */
    public record Enterprise(List<NameValue> types, List<NameValue> top500ByCollege,
                             List<NameValue> companyScale, List<String> topEmployers) {
        public record NameValue(String name, double value) {
        }
    }

    /** 深造去向 */
    public record Study(List<NameValue> domestic, List<NameValue> abroad) {
        public record NameValue(String name, double share) {
        }
    }

    /** 招聘岗位 */
    public record Job(Long id, String title, String company, String city,
                      int salaryMin, int salaryMax, String type,
                      String industry, String degree, String date) {
    }

    /** 招聘筛选项 */
    public record JobFilters(List<String> industries, List<String> cities, List<String> types) {
    }
}
