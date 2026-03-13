package org.zajry.farm_cultivation_input.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zajry.farm_cultivation_input.domain.InputCategory;
import org.zajry.farm_cultivation_input.mapper.InputCategoryMapper;
import org.zajry.farm_cultivation_input.service.IInputCategoryService;
import java.util.List;

/**
 * 投入品分类Service业务层处理
 */
@Service
public class InputCategoryServiceImpl implements IInputCategoryService {
    @Autowired
    private InputCategoryMapper inputCategoryMapper;

    @Override
    public InputCategory selectCategoryById(Long categoryId) {
        return inputCategoryMapper.selectCategoryById(categoryId);
    }

    @Override
    public List<InputCategory> selectCategoryList(InputCategory category) {
        return inputCategoryMapper.selectCategoryList(category);
    }

    @Override
    public int insertCategory(InputCategory category) {
        return inputCategoryMapper.insertCategory(category);
    }

    @Override
    public int updateCategory(InputCategory category) {
        return inputCategoryMapper.updateCategory(category);
    }

    @Override
    public int deleteCategoryById(Long categoryId) {
        return inputCategoryMapper.deleteCategoryById(categoryId);
    }
}
