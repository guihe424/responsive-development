package com.insight.employment.service;

import com.insight.employment.dto.Dtos;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 就业数据分析服务：内存模拟数据 + 统计口径计算
 * 说明：全部数据均为教学演示用途的模拟数据，非真实统计结果
 */
@Service
public class AnalyticsService {

    private static final String SCHOOL_NAME = "启明大学";
    private static final int CURRENT_YEAR = 2025;
    private static final int TOTAL_GRADUATES = 7100;

    private static final List<Integer> YEARS = List.of(2021, 2022, 2023, 2024, 2025);
    private static final Map<Integer, Double> YEAR_FACTOR =
            Map.of(2021, 0.92, 2022, 0.95, 2023, 0.97, 2024, 0.99, 2025, 1.0);

    private static final List<String> COLLEGES = List.of(
            "计算机学院", "经济管理学院", "机械工程学院", "电气工程学院",
            "材料科学与工程学院", "外国语学院", "文学与传媒学院", "理学院");

    private static final Map<String, Integer> COLLEGE_GRADUATES = Map.of(
            "计算机学院", 1350, "经济管理学院", 1250, "机械工程学院", 980,
            "电气工程学院", 860, "材料科学与工程学院", 640, "外国语学院", 720,
            "文学与传媒学院", 760, "理学院", 540);

    private static final List<String> DEST_LABELS = List.of(
            "协议与合同就业", "灵活就业", "国内升学", "出国（境）深造", "暂未落实");

    /** 去向构成基线（%），键顺序：协议 / 灵活 / 升学 / 出国 / 暂未落实 */
    private static final Map<String, List<Double>> DESTINATION_MIX = Map.ofEntries(
            Map.entry("全校", List.of(52.5, 6.9, 24.8, 3.6, 12.2)),
            Map.entry("计算机学院", List.of(48.2, 5.6, 33.5, 5.2, 7.5)),
            Map.entry("经济管理学院", List.of(55.4, 8.2, 25.1, 4.3, 7.0)),
            Map.entry("机械工程学院", List.of(58.7, 6.1, 24.6, 1.8, 8.8)),
            Map.entry("电气工程学院", List.of(60.2, 5.3, 26.8, 1.6, 6.1)),
            Map.entry("材料科学与工程学院", List.of(46.5, 4.8, 36.7, 3.9, 8.1)),
            Map.entry("外国语学院", List.of(49.8, 9.6, 22.4, 10.3, 7.9)),
            Map.entry("文学与传媒学院", List.of(47.6, 11.2, 26.5, 6.8, 7.9)),
            Map.entry("理学院", List.of(38.9, 4.2, 44.6, 5.4, 6.9)));

    /** 年份对“暂未落实”的修正（百分点） */
    private static final Map<Integer, Double> PENDING_DELTA =
            Map.of(2021, 2.6, 2022, 1.8, 2023, 0.9, 2024, 0.4, 2025, 0.0);

    private static final Map<Integer, Integer> AVG_SALARY =
            Map.of(2021, 7900, 2022, 8300, 2023, 8600, 2024, 9000, 2025, 9300);

    private static final Map<String, Double> COLLEGE_SALARY_FACTOR = Map.of(
            "计算机学院", 1.32, "经济管理学院", 1.02, "机械工程学院", 0.94,
            "电气工程学院", 1.00, "材料科学与工程学院", 0.92, "外国语学院", 0.88,
            "文学与传媒学院", 0.84, "理学院", 0.90);

    /** 行业基线（全校口径） */
    private static final List<Dtos.Industry> INDUSTRIES = List.of(
            new Dtos.Industry("信息技术/互联网", 24.6, 12800),
            new Dtos.Industry("制造业", 15.8, 8400),
            new Dtos.Industry("金融业", 9.7, 10500),
            new Dtos.Industry("教育/培训", 8.9, 7200),
            new Dtos.Industry("建筑与房地产", 7.4, 7900),
            new Dtos.Industry("能源与化工", 6.2, 9100),
            new Dtos.Industry("交通运输/物流", 5.6, 7400),
            new Dtos.Industry("文体传媒", 4.8, 7600),
            new Dtos.Industry("医疗卫生", 4.3, 8200),
            new Dtos.Industry("公共管理/社会组织", 3.9, 6800),
            new Dtos.Industry("其他行业", 8.8, 6900));

    /** 学院对行业的偏好乘数（未列出的行业为 1） */
    private static final Map<String, Map<String, Double>> COLLEGE_INDUSTRY_BIAS = Map.of(
            "计算机学院", Map.of("信息技术/互联网", 2.9, "制造业", 0.4, "教育/培训", 0.5,
                    "建筑与房地产", 0.3, "医疗卫生", 0.2, "文体传媒", 0.6),
            "经济管理学院", Map.of("金融业", 2.6, "信息技术/互联网", 1.4, "制造业", 0.7,
                    "教育/培训", 0.7, "能源与化工", 0.5),
            "机械工程学院", Map.of("制造业", 2.8, "能源与化工", 1.5, "建筑与房地产", 1.3,
                    "信息技术/互联网", 0.5, "金融业", 0.2),
            "电气工程学院", Map.of("能源与化工", 2.4, "制造业", 1.8, "交通运输/物流", 1.2,
                    "金融业", 0.4, "文体传媒", 0.3),
            "材料科学与工程学院", Map.of("制造业", 2.2, "能源与化工", 1.9, "教育/培训", 1.1,
                    "金融业", 0.3, "文体传媒", 0.2),
            "外国语学院", Map.of("教育/培训", 2.2, "文体传媒", 1.9, "交通运输/物流", 1.4,
                    "制造业", 0.6, "能源与化工", 0.4),
            "文学与传媒学院", Map.of("文体传媒", 3.1, "教育/培训", 1.8, "公共管理/社会组织", 1.6,
                    "信息技术/互联网", 0.8, "制造业", 0.5),
            "理学院", Map.of("教育/培训", 2.4, "信息技术/互联网", 1.2, "制造业", 0.9,
                    "金融业", 0.9, "建筑与房地产", 0.4));

    private static final List<String> SALARY_BUCKETS = List.of(
            "4千以下", "4-6千", "6-8千", "8-10千", "10-13千", "13-16千", "16-20千", "2万以上");

    /** 三档薪资分布预设：高 / 中 / 低 */
    private static final Map<String, List<Double>> SALARY_PRESETS = Map.of(
            "high", List.of(2.1, 8.4, 17.2, 22.6, 20.4, 13.6, 8.9, 6.8),
            "mid", List.of(4.6, 16.8, 24.5, 21.8, 14.6, 8.9, 5.2, 3.6),
            "low", List.of(8.9, 24.6, 26.2, 18.4, 10.8, 5.4, 3.1, 2.6));

    private static final Map<String, String> COLLEGE_SALARY_TIER = Map.of(
            "计算机学院", "high", "电气工程学院", "mid", "经济管理学院", "mid",
            "机械工程学院", "mid", "材料科学与工程学院", "mid", "理学院", "mid",
            "外国语学院", "low", "文学与传媒学院", "low");

    private static final List<String> DEGREE_LABELS = List.of("专科生", "本科生", "硕士生", "博士生");
    private static final Map<Integer, List<Integer>> DEGREE_SALARY = Map.of(
            2021, List.of(5400, 7900, 11200, 14200),
            2022, List.of(5700, 8300, 11700, 14700),
            2023, List.of(5900, 8600, 12100, 15100),
            2024, List.of(6100, 9000, 12500, 15400),
            2025, List.of(6200, 9300, 12800, 15600));

    private static final List<Dtos.Region.Province> PROVINCES = List.of(
            new Dtos.Region.Province("广东省", 18.6), new Dtos.Region.Province("北京市", 9.8),
            new Dtos.Region.Province("上海市", 9.2), new Dtos.Region.Province("浙江省", 8.7),
            new Dtos.Region.Province("江苏省", 7.9), new Dtos.Region.Province("四川省", 6.4),
            new Dtos.Region.Province("湖北省", 5.2), new Dtos.Region.Province("山东省", 4.6),
            new Dtos.Region.Province("河南省", 3.8), new Dtos.Region.Province("福建省", 3.4),
            new Dtos.Region.Province("其他地区", 22.4));

    private static final List<Dtos.Region.CityTier> CITY_TIERS = List.of(
            new Dtos.Region.CityTier("一线城市", 28.6),
            new Dtos.Region.CityTier("新一线城市", 31.4),
            new Dtos.Region.CityTier("二线城市", 21.8),
            new Dtos.Region.CityTier("三线及以下", 18.2));

    private static final Map<Integer, Double> LOCAL_RETENTION =
            Map.of(2021, 20.2, 2022, 19.7, 2023, 19.3, 2024, 18.9, 2025, 18.6);

    private static final List<Dtos.Enterprise.NameValue> ENTERPRISE_TYPES = List.of(
            new Dtos.Enterprise.NameValue("民营企业", 42.4), new Dtos.Enterprise.NameValue("国有企业", 21.6),
            new Dtos.Enterprise.NameValue("三资企业", 9.8), new Dtos.Enterprise.NameValue("事业单位", 8.4),
            new Dtos.Enterprise.NameValue("党政机关", 3.2), new Dtos.Enterprise.NameValue("部队与国防单位", 1.4),
            new Dtos.Enterprise.NameValue("自主创业", 1.2), new Dtos.Enterprise.NameValue("其他单位", 12.0));

    private static final List<Dtos.Enterprise.NameValue> TOP500_BY_COLLEGE = List.of(
            new Dtos.Enterprise.NameValue("计算机学院", 28.5), new Dtos.Enterprise.NameValue("电气工程学院", 24.1),
            new Dtos.Enterprise.NameValue("机械工程学院", 22.8), new Dtos.Enterprise.NameValue("材料科学与工程学院", 20.4),
            new Dtos.Enterprise.NameValue("经济管理学院", 18.6), new Dtos.Enterprise.NameValue("理学院", 16.9),
            new Dtos.Enterprise.NameValue("外国语学院", 12.2), new Dtos.Enterprise.NameValue("文学与传媒学院", 10.8));

    private static final List<Dtos.Enterprise.NameValue> COMPANY_SCALE = List.of(
            new Dtos.Enterprise.NameValue("大型企业（1000人以上）", 34.2),
            new Dtos.Enterprise.NameValue("中型企业（300-999人）", 27.6),
            new Dtos.Enterprise.NameValue("小型企业（300人以下）", 38.2));

    private static final List<String> TOP_EMPLOYERS = List.of(
            "华为", "腾讯", "比亚迪", "国家电网", "中兴通讯",
            "美的集团", "招商银行", "字节跳动", "中国建筑", "格力电器");

    private static final List<Dtos.Study.NameValue> DOMESTIC_STUDY = List.of(
            new Dtos.Study.NameValue("本校深造", 24.6), new Dtos.Study.NameValue("中山大学", 8.2),
            new Dtos.Study.NameValue("华南理工大学", 7.4), new Dtos.Study.NameValue("武汉大学", 4.1),
            new Dtos.Study.NameValue("南方科技大学", 3.6), new Dtos.Study.NameValue("浙江大学", 3.1),
            new Dtos.Study.NameValue("其他高校", 49.0));

    private static final List<Dtos.Study.NameValue> ABROAD_STUDY = List.of(
            new Dtos.Study.NameValue("英国", 27.0), new Dtos.Study.NameValue("美国", 22.0),
            new Dtos.Study.NameValue("中国香港", 16.0), new Dtos.Study.NameValue("澳大利亚", 11.0),
            new Dtos.Study.NameValue("新加坡", 9.0), new Dtos.Study.NameValue("其他地区", 15.0));

    /** 全部模拟招聘岗位 */
    private static final List<Dtos.Job> JOBS = List.of(
            new Dtos.Job(1L, "前端开发工程师", "腾讯科技（深圳）有限公司", "深圳", 12000, 18000, "全职", "信息技术/互联网", "本科", "2025-10-18"),
            new Dtos.Job(2L, "数据分析师", "美的集团股份有限公司", "佛山", 9000, 14000, "全职", "制造业", "本科", "2025-10-16"),
            new Dtos.Job(3L, "算法实习生", "字节跳动有限公司", "北京", 8000, 12000, "实习", "信息技术/互联网", "硕士", "2025-10-15"),
            new Dtos.Job(4L, "客户经理（校招）", "招商银行股份有限公司", "广州", 8500, 12500, "全职", "金融业", "本科", "2025-10-14"),
            new Dtos.Job(5L, "结构设计工程师", "比亚迪股份有限公司", "深圳", 9500, 15000, "全职", "制造业", "硕士", "2025-10-12"),
            new Dtos.Job(6L, "英语课程顾问", "新东方教育科技集团", "杭州", 6500, 10000, "全职", "教育/培训", "本科", "2025-10-11"),
            new Dtos.Job(7L, "新媒体运营", "南方传媒股份有限公司", "广州", 6000, 9000, "全职", "文体传媒", "本科", "2025-10-10"),
            new Dtos.Job(8L, "电气工程师", "国家电网有限公司", "武汉", 8000, 12000, "全职", "能源与化工", "本科", "2025-10-09"),
            new Dtos.Job(9L, "行政助理（实习）", "中国建筑第八工程局", "上海", 4000, 5000, "实习", "建筑与房地产", "本科", "2025-10-08"),
            new Dtos.Job(10L, "量化研究助理", "广发证券股份有限公司", "深圳", 13000, 20000, "全职", "金融业", "硕士", "2025-10-07"),
            new Dtos.Job(11L, "物流规划专员", "顺丰速运有限公司", "成都", 7000, 10500, "全职", "交通运输/物流", "本科", "2025-10-06"),
            new Dtos.Job(12L, "材料研发工程师", "宁德时代新能源科技", "宁德", 10000, 16000, "全职", "能源与化工", "硕士", "2025-10-05"));

    /* ==================== 元数据 ==================== */

    public Dtos.Meta getMeta() {
        return new Dtos.Meta(SCHOOL_NAME, YEARS, CURRENT_YEAR, COLLEGES);
    }

    /* ==================== 毕业生规模 ==================== */

    private int graduatesOf(String college, int year) {
        double factor = YEAR_FACTOR.getOrDefault(year, 1.0);
        int base = "全校".equals(college)
                ? TOTAL_GRADUATES
                : COLLEGE_GRADUATES.getOrDefault(college, 0);
        return (int) Math.round(base * factor);
    }

    /* ==================== 去向构成 ==================== */

    /** 按学院 + 年份计算去向构成：暂未落实随年份下降，其余项按占比归一化 */
    private List<Double> destinationMixOf(String college, int year) {
        List<Double> base = DESTINATION_MIX.getOrDefault(college, DESTINATION_MIX.get("全校"));
        double delta = PENDING_DELTA.getOrDefault(year, 0.0);
        double pendingBase = base.get(4);

        List<Double> others = base.subList(0, 4).stream()
                .map(v -> v * (100 - pendingBase - delta) / (100 - pendingBase))
                .collect(Collectors.toList());
        double pending = pendingBase + delta;
        double sum = others.stream().mapToDouble(Double::doubleValue).sum() + pending;

        List<Double> result = new ArrayList<>(others.stream()
                .map(v -> round1(v * 100 / sum)).toList());
        result.add(round1(pending * 100 / sum));
        return result;
    }

    private double rateOf(String college, int year) {
        List<Double> mix = destinationMixOf(college, year);
        return round1(mix.subList(0, 4).stream().mapToDouble(Double::doubleValue).sum());
    }

    private int salaryOf(String college, int year) {
        int base = AVG_SALARY.getOrDefault(year, AVG_SALARY.get(CURRENT_YEAR));
        double factor = "全校".equals(college) ? 1.0 : COLLEGE_SALARY_FACTOR.getOrDefault(college, 1.0);
        return (int) Math.round(base * factor / 100.0) * 100;
    }

    /* ==================== 对外查询方法 ==================== */

    public Dtos.Summary getSummary(String college, int year) {
        return new Dtos.Summary(
                graduatesOf(college, year), graduatesOf(college, year - 1),
                rateOf(college, year), rateOf(college, year - 1),
                salaryOf(college, year), salaryOf(college, year - 1),
                round1(destinationMixOf(college, year).subList(2, 4)
                        .stream().mapToDouble(Double::doubleValue).sum()),
                round1(destinationMixOf(college, year - 1).subList(2, 4)
                        .stream().mapToDouble(Double::doubleValue).sum()));
    }

    public Dtos.Trend getTrend(String college) {
        return new Dtos.Trend(
                YEARS,
                YEARS.stream().map(y -> rateOf(college, y)).toList(),
                YEARS.stream().map(y -> salaryOf(college, y)).toList());
    }

    public Dtos.Destination getDestination(String college, int year) {
        return new Dtos.Destination(DEST_LABELS, destinationMixOf(college, year));
    }

    public Dtos.DestinationByCollege getDestinationByCollege(int year) {
        List<List<Double>> series = DEST_LABELS.stream()
                .map(l -> COLLEGES.stream()
                        .map(c -> destinationMixOf(c, year).get(DEST_LABELS.indexOf(l)))
                        .collect(Collectors.toList()))
                .toList();
        return new Dtos.DestinationByCollege(COLLEGES, DEST_LABELS, series);
    }

    /** 行业分布：按学院偏好调整并归一化，薪资按学院系数与年份折算 */
    public List<Dtos.Industry> getIndustries(String college, int year) {
        double yearScale = AVG_SALARY.getOrDefault(year, AVG_SALARY.get(CURRENT_YEAR)) / 9300.0;
        Map<String, Double> bias = "全校".equals(college)
                ? Map.of()
                : COLLEGE_INDUSTRY_BIAS.getOrDefault(college, Map.of());
        double salaryFactor = "全校".equals(college)
                ? 1.0 : COLLEGE_SALARY_FACTOR.getOrDefault(college, 1.0);

        List<Dtos.Industry> list = INDUSTRIES.stream()
                .map(it -> new Dtos.Industry(
                        it.name(),
                        it.share() * bias.getOrDefault(it.name(), 1.0),
                        (int) Math.round(it.salary() * yearScale * salaryFactor / 100.0) * 100))
                .collect(Collectors.toList());

        double sum = list.stream().mapToDouble(Dtos.Industry::share).sum();
        return list.stream()
                .map(it -> new Dtos.Industry(it.name(), round1(it.share() * 100 / sum), it.salary()))
                .sorted(Comparator.comparingDouble(Dtos.Industry::share).reversed())
                .toList();
    }

    public Dtos.IndustryTrend getIndustryTrend() {
        Map<String, List<Double>> series = new LinkedHashMap<>();
        for (Dtos.Industry it : INDUSTRIES) {
            List<Double> shares = switch (it.name()) {
                case "信息技术/互联网" -> List.of(21.0, 21.9, 22.8, 23.7, 24.6);
                case "制造业" -> List.of(16.8, 16.5, 16.3, 16.0, 15.8);
                case "金融业" -> List.of(8.9, 9.1, 9.3, 9.5, 9.7);
                case "教育/培训" -> List.of(9.6, 9.4, 9.2, 9.0, 8.9);
                case "建筑与房地产" -> List.of(8.6, 8.3, 8.0, 7.7, 7.4);
                default -> null;
            };
            if (shares != null) {
                series.put(it.name(), shares);
            }
        }
        return new Dtos.IndustryTrend(YEARS, series);
    }

    public Dtos.SalaryDistribution getSalaryDistribution(String college) {
        String tier = "全校".equals(college) ? "mid" : COLLEGE_SALARY_TIER.getOrDefault(college, "mid");
        return new Dtos.SalaryDistribution(SALARY_BUCKETS, SALARY_PRESETS.get(tier));
    }

    public Dtos.SalaryByCollege getSalaryByCollege(int year) {
        List<String> colleges = new ArrayList<>();
        colleges.add("全校");
        colleges.addAll(COLLEGES);
        return new Dtos.SalaryByCollege(colleges,
                colleges.stream().map(c -> salaryOf(c, year)).toList());
    }

    public Dtos.SalaryByDegree getSalaryByDegree(int year) {
        return new Dtos.SalaryByDegree(DEGREE_LABELS, DEGREE_SALARY.getOrDefault(year,
                DEGREE_SALARY.get(CURRENT_YEAR)));
    }

    public Dtos.Region getRegion() {
        return new Dtos.Region(PROVINCES, CITY_TIERS, YEARS,
                YEARS.stream().map(LOCAL_RETENTION::get).toList());
    }

    public Dtos.Enterprise getEnterprise() {
        return new Dtos.Enterprise(ENTERPRISE_TYPES, TOP500_BY_COLLEGE, COMPANY_SCALE, TOP_EMPLOYERS);
    }

    public Dtos.Study getStudy() {
        return new Dtos.Study(DOMESTIC_STUDY, ABROAD_STUDY);
    }

    /* ==================== 招聘信息 ==================== */

    public Dtos.JobFilters getJobFilters() {
        return new Dtos.JobFilters(
                JOBS.stream().map(Dtos.Job::industry).distinct().toList(),
                JOBS.stream().map(Dtos.Job::city).distinct().toList(),
                JOBS.stream().map(Dtos.Job::type).distinct().toList());
    }

    public List<Dtos.Job> searchJobs(String keyword, String industry, String city, String type) {
        return JOBS.stream()
                .filter(j -> keyword == null || keyword.isBlank()
                        || (j.title() + j.company()).toLowerCase().contains(keyword.toLowerCase()))
                .filter(j -> industry == null || industry.isBlank() || j.industry().equals(industry))
                .filter(j -> city == null || city.isBlank() || j.city().equals(city))
                .filter(j -> type == null || type.isBlank() || j.type().equals(type))
                .toList();
    }

    private static double round1(double v) {
        return Math.round(v * 10) / 10.0;
    }
}
