package com.test.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.test.entity.ProductCategory;
import com.test.entity.ProductInfo;
import com.test.mapper.ProductCategoryMapper;
import com.test.mapper.ProductInfoMapper;
import com.test.service.ProductCategoryService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.test.util.ResultVOUtil;
import com.test.vo.CategoryVO;
import com.test.vo.InfoVO;
import com.test.vo.ResultVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 类目表 服务实现类
 * </p>
 *
 * @author test
 * @since 2026-08-25
 */
@Service
public class ProductCategoryServiceImpl extends ServiceImpl<ProductCategoryMapper, ProductCategory> implements ProductCategoryService {
    @Autowired
    private ProductCategoryMapper productCategoryMapper;
    @Autowired
    private ProductInfoMapper productInfoMapper;

    @Override
    public ResultVO categoryList() {
        //查询categroy表中的所有信息
        List<ProductCategory> productCategoryList = this.productCategoryMapper.selectList(null);
        List<CategoryVO> categoryVOList = new ArrayList<>();
        for (ProductCategory productCategory : productCategoryList) {
            CategoryVO categoryVO = new CategoryVO();
            BeanUtils.copyProperties(productCategory,categoryVO);
            List<InfoVO> infoVOList = new ArrayList<>();
            QueryWrapper<ProductInfo> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("category_type",productCategory.getCategoryType());
            List<ProductInfo> productInfoList = this.productInfoMapper.selectList(queryWrapper);
            for (ProductInfo productInfo : productInfoList) {
                InfoVO infoVO = new InfoVO();
                infoVO.setQuantity(0);
                //将productInfo中同名的属性赋给infoVO
                BeanUtils.copyProperties(productInfo,infoVO);
                infoVOList.add(infoVO);
            }
            categoryVO.setGoods(infoVOList);
            //将productCategory中同名的属性赋给categoryVO
            categoryVOList.add(categoryVO);
        }
        ResultVO resultVO = ResultVOUtil.success(categoryVOList);
        return resultVO;
    }
}
