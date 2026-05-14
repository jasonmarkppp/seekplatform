package com.employment.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.employment.entity.EmploymentRecord;
import com.employment.entity.UnemployedPerson;
import com.employment.mapper.EmploymentRecordMapper;
import com.employment.mapper.UnemployedPersonMapper;
import com.employment.vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据统计控制器
 */
@Tag(name = "数据统计")
@RestController
@RequestMapping("/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final UnemployedPersonMapper personMapper;
    private final EmploymentRecordMapper employmentRecordMapper;

    /**
     * 获取概况统计
     */
    @Operation(summary = "概况统计")
    @GetMapping("/overview")
    public Result<?> overview() {
        // 总人数
        Long total = personMapper.selectCount(new LambdaQueryWrapper<UnemployedPerson>());
        // 待就业人数
        Long unemployed = personMapper.selectCount(new LambdaQueryWrapper<UnemployedPerson>()
                .eq(UnemployedPerson::getEmploymentStatus, 0));
        // 已就业人数
        Long employed = personMapper.selectCount(new LambdaQueryWrapper<UnemployedPerson>()
                .eq(UnemployedPerson::getEmploymentStatus, 1));
        // 就业率
        double rate = total > 0 ? (double) employed / total * 100 : 0;

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("unemployed", unemployed);
        result.put("employed", employed);
        result.put("employmentRate", String.format("%.1f", rate));
        // 升学人数
        result.put("furtherStudy", personMapper.selectCount(new LambdaQueryWrapper<UnemployedPerson>()
                .eq(UnemployedPerson::getEmploymentStatus, 2)));
        // 创业人数
        result.put("entrepreneurship", personMapper.selectCount(new LambdaQueryWrapper<UnemployedPerson>()
                .eq(UnemployedPerson::getEmploymentStatus, 4)));

        return Result.success(result);
    }

    /**
     * 学历分布统计
     */
    @Operation(summary = "学历分布统计")
    @GetMapping("/education")
    public Result<?> educationDistribution() {
        List<UnemployedPerson> persons = personMapper.selectList(
                new LambdaQueryWrapper<UnemployedPerson>().select(UnemployedPerson::getHighestEducation));

        Map<String, Long> distribution = persons.stream()
                .filter(p -> p.getHighestEducation() != null)
                .collect(Collectors.groupingBy(UnemployedPerson::getHighestEducation, Collectors.counting()));

        List<Map<String, Object>> result = new ArrayList<>();
        distribution.forEach((education, count) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("name", education);
            item.put("value", count);
            result.add(item);
        });

        return Result.success(result);
    }

    /**
     * 专业分布统计
     */
    @Operation(summary = "专业分布统计")
    @GetMapping("/major")
    public Result<?> majorDistribution() {
        List<UnemployedPerson> persons = personMapper.selectList(
                new LambdaQueryWrapper<UnemployedPerson>().select(UnemployedPerson::getMajor));

        Map<String, Long> distribution = persons.stream()
                .filter(p -> p.getMajor() != null)
                .collect(Collectors.groupingBy(UnemployedPerson::getMajor, Collectors.counting()));

        // 取前10个热门专业
        List<Map<String, Object>> result = distribution.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .map(entry -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("name", entry.getKey());
                    item.put("value", entry.getValue());
                    return item;
                })
                .collect(Collectors.toList());

        return Result.success(result);
    }

    /**
     * 就业状态分布
     */
    @Operation(summary = "就业状态分布")
    @GetMapping("/status")
    public Result<?> statusDistribution() {
        String[] statusNames = {"待就业", "已就业", "升学", "参军", "创业", "其他"};
        List<Map<String, Object>> result = new ArrayList<>();

        for (int i = 0; i < statusNames.length; i++) {
            Long count = personMapper.selectCount(new LambdaQueryWrapper<UnemployedPerson>()
                    .eq(UnemployedPerson::getEmploymentStatus, i));
            Map<String, Object> item = new HashMap<>();
            item.put("name", statusNames[i]);
            item.put("value", count);
            result.add(item);
        }

        return Result.success(result);
    }

    /**
     * 月度就业趋势（按就业记录创建时间统计）
     */
    @Operation(summary = "月度就业趋势")
    @GetMapping("/trend")
    public Result<?> employmentTrend() {
        List<EmploymentRecord> records = employmentRecordMapper.selectList(
                new LambdaQueryWrapper<EmploymentRecord>().orderByAsc(EmploymentRecord::getCreateTime));

        // 按月统计
        Map<String, Long> monthlyCount = records.stream()
                .filter(r -> r.getCreateTime() != null)
                .collect(Collectors.groupingBy(
                        r -> r.getCreateTime().getYear() + "-" +
                                String.format("%02d", r.getCreateTime().getMonthValue()),
                        LinkedHashMap::new,
                        Collectors.counting()));

        List<String> months = new ArrayList<>(monthlyCount.keySet());
        List<Long> counts = new ArrayList<>(monthlyCount.values());

        Map<String, Object> result = new HashMap<>();
        result.put("months", months);
        result.put("counts", counts);

        return Result.success(result);
    }
}
