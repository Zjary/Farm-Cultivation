package org.zajry.farm_cultivation_input.service;

import org.zajry.farm_cultivation_input.domain.InputCategory;
import java.util.List;

/**
 * 投入品分类Service接口
 */
public interface IInputCategoryService {
    InputCategory selectCategoryById(Long categoryId);
    List<InputCategory> selectCategoryList(InputCategory category);
    int insertCategory(InputCategory category);
    int updateCategory(InputCategory category);
    int deleteCategoryById(Long categoryId);
}
