package com.test.controller;


import com.test.entity.ProductInfo;
import com.test.exception.ShopException;
import com.test.result.ResponseEnum;
import com.test.service.ProductCategoryService;
import com.test.service.ProductInfoService;
import com.test.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

/**
 * <p>
 * 类目表 前端控制器
 * </p>
 *
 * @author test
 * @since 2026-08-25
 */
@RestController
@RequestMapping("/buyer/product")
public class  BuyerController {
    @Autowired
    private ProductCategoryService productCategoryService;
    @Autowired
    private ProductInfoService productInfoService;

    @GetMapping("/list")
    public ResultVO list(){
        //显示所有商品
        ResultVO categoryVOList = this.productCategoryService.categoryList();
        return categoryVOList;
    }
//根据商品id查询商品价格
    @GetMapping("/findPriceById/{id}")
    public BigDecimal findPriceById(@PathVariable Integer id){
        ProductInfo productInfo = this.productInfoService.getById(id);
        if(productInfo == null) throw new ShopException(ResponseEnum.PRODUCT_NULL.getMsg());
        return productInfo.getProductPrice();
    }
//根据商品id查询商品详情
    @GetMapping("/findById/{id}")
    public ProductInfo findById(@PathVariable Integer id){
        ProductInfo productInfo = this.productInfoService.getById(id);
        if(productInfo == null) throw new ShopException(ResponseEnum.PRODUCT_NULL.getMsg());
        return productInfo;
    }
//减库存
    @PutMapping("/subStockById/{id}/{quantity}")
    public Boolean subStockById(@PathVariable Integer id,@PathVariable Integer quantity){
        ProductInfo productInfo = this.productInfoService.getById(id);
        if (productInfo == null) throw new ShopException(ResponseEnum.PRODUCT_NULL.getMsg());
        Integer productStock = productInfo.getProductStock();
        Integer result = productStock-quantity;
        if (result<0) throw  new ShopException(ResponseEnum.PRODUCT_STOCK_EMPTY.getMsg());
        productInfo.setProductStock(result);
        boolean updataById = this.productInfoService.updateById(productInfo);
        if (updataById == false)throw new ShopException(ResponseEnum.PRODUCT_STOCK_ERROR.getMsg());
        return updataById;
    }

}

