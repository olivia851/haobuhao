package com.haobuhao.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.haobuhao.common.Result;
import com.haobuhao.entity.Category;
import com.haobuhao.entity.IndicatorDefinition;
import com.haobuhao.entity.SubCategory;
import com.haobuhao.mapper.CategoryMapper;
import com.haobuhao.mapper.IndicatorDefinitionMapper;
import com.haobuhao.mapper.SubCategoryMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryMapper categoryMapper;
    private final SubCategoryMapper subCategoryMapper;
    private final IndicatorDefinitionMapper indicatorDefinitionMapper;

    // ========== 类别 ==========

    @GetMapping
    public Result<List<CategoryWithSubs>> list() {
        List<Category> categories = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>().orderByAsc(Category::getSortOrder));
        List<SubCategory> allSubs = subCategoryMapper.selectList(
                new LambdaQueryWrapper<SubCategory>().orderByAsc(SubCategory::getSortOrder));
        Map<Long, List<SubCategory>> subsByCat = allSubs.stream()
                .collect(Collectors.groupingBy(SubCategory::getCategoryId));

        List<CategoryWithSubs> result = categories.stream().map(cat -> {
            CategoryWithSubs cws = new CategoryWithSubs();
            cws.setId(cat.getId());
            cws.setName(cat.getName());
            cws.setSortOrder(cat.getSortOrder());
            cws.setCreatedAt(cat.getCreatedAt());
            cws.setUpdatedAt(cat.getUpdatedAt());
            cws.setSubCategories(subsByCat.getOrDefault(cat.getId(), List.of()));
            return cws;
        }).collect(Collectors.toList());
        return Result.ok(result);
    }

    @PostMapping
    public Result<Category> create(@RequestBody Category category) {
        if (category.getName() == null || category.getName().isBlank()) {
            return Result.error(400, "类别名称不能为空");
        }
        Long existing = categoryMapper.selectCount(
                new LambdaQueryWrapper<Category>().eq(Category::getName, category.getName()));
        if (existing > 0) {
            return Result.error(400, "类别名称已存在");
        }
        category.setCreatedAt(LocalDateTime.now());
        category.setUpdatedAt(LocalDateTime.now());
        if (category.getSortOrder() == null) category.setSortOrder(0);
        categoryMapper.insert(category);
        return Result.ok(category);
    }

    @PutMapping("/{id}")
    public Result<Category> update(@PathVariable Long id, @RequestBody Category category) {
        Category existing = categoryMapper.selectById(id);
        if (existing == null) return Result.error(400, "类别不存在");
        if (category.getName() != null && !category.getName().isBlank()) {
            Long dup = categoryMapper.selectCount(
                    new LambdaQueryWrapper<Category>()
                            .eq(Category::getName, category.getName())
                            .ne(Category::getId, id));
            if (dup > 0) return Result.error(400, "类别名称已存在");
            existing.setName(category.getName());
        }
        if (category.getSortOrder() != null) existing.setSortOrder(category.getSortOrder());
        existing.setUpdatedAt(LocalDateTime.now());
        categoryMapper.updateById(existing);
        return Result.ok(existing);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        Long subCount = subCategoryMapper.selectCount(
                new LambdaQueryWrapper<SubCategory>().eq(SubCategory::getCategoryId, id));
        if (subCount > 0) {
            return Result.error(400, "该类别下还有 " + subCount + " 个小类，无法删除");
        }
        categoryMapper.deleteById(id);
        return Result.ok();
    }

    // ========== 小类 ==========

    @PostMapping("/{categoryId}/sub-categories")
    public Result<SubCategory> createSub(@PathVariable Long categoryId, @RequestBody SubCategory sub) {
        if (categoryMapper.selectById(categoryId) == null) {
            return Result.error(400, "类别不存在");
        }
        if (sub.getName() == null || sub.getName().isBlank()) {
            return Result.error(400, "小类名称不能为空");
        }
        Long dup = subCategoryMapper.selectCount(
                new LambdaQueryWrapper<SubCategory>()
                        .eq(SubCategory::getName, sub.getName())
                        .eq(SubCategory::getCategoryId, categoryId));
        if (dup > 0) return Result.error(400, "同一类别下小类名称已存在");

        sub.setCategoryId(categoryId);
        sub.setCreatedAt(LocalDateTime.now());
        sub.setUpdatedAt(LocalDateTime.now());
        if (sub.getSortOrder() == null) sub.setSortOrder(0);
        subCategoryMapper.insert(sub);
        return Result.ok(sub);
    }

    @PutMapping("/sub-categories/{id}")
    public Result<SubCategory> updateSub(@PathVariable Long id, @RequestBody SubCategory sub) {
        SubCategory existing = subCategoryMapper.selectById(id);
        if (existing == null) return Result.error(400, "小类不存在");
        if (sub.getName() != null && !sub.getName().isBlank()) {
            Long dup = subCategoryMapper.selectCount(
                    new LambdaQueryWrapper<SubCategory>()
                            .eq(SubCategory::getName, sub.getName())
                            .eq(SubCategory::getCategoryId, existing.getCategoryId())
                            .ne(SubCategory::getId, id));
            if (dup > 0) return Result.error(400, "同一类别下小类名称已存在");
            existing.setName(sub.getName());
        }
        if (sub.getSortOrder() != null) existing.setSortOrder(sub.getSortOrder());
        existing.setUpdatedAt(LocalDateTime.now());
        subCategoryMapper.updateById(existing);
        return Result.ok(existing);
    }

    @DeleteMapping("/sub-categories/{id}")
    public Result<?> deleteSub(@PathVariable Long id) {
        Long indicatorCount = indicatorDefinitionMapper.selectCount(
                new LambdaQueryWrapper<IndicatorDefinition>().eq(IndicatorDefinition::getSubCategoryId, id));
        if (indicatorCount > 0) {
            return Result.error(400, "该小类下还有 " + indicatorCount + " 个指标，无法删除");
        }
        subCategoryMapper.deleteById(id);
        return Result.ok();
    }

    @Data
    public static class CategoryWithSubs {
        private Long id;
        private String name;
        private Integer sortOrder;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private List<SubCategory> subCategories;
    }
}
