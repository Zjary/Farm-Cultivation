package org.zajry.farm_cultivation_input.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.zajry.farm_cultivation_input.domain.InputCategory;
import java.util.List;

/**
 * 投入品分类Mapper接口
 */
@Mapper
public interface InputCategoryMapper {
    InputCategory selectCategoryById(Long categoryId);
    List<InputCategory> selectCategoryList(InputCategory category);
    int insertCategory(InputCategory category);
    int updateCategory(InputCategory category);
    int deleteCategoryById(Long categoryId);
}
