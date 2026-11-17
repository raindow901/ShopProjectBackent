package com.test.controller;


import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sun.deploy.net.HttpResponse;
import com.test.entity.ProductCategory;
import com.test.entity.ProductInfo;
import com.test.exception.ShopException;
import com.test.form.ProductInfoForm;
import com.test.handler.CustomCellWriteHandler;
import com.test.result.ResponseEnum;
import com.test.service.ProductCategoryService;
import com.test.service.ProductInfoService;
import com.test.util.ResultVOUtil;
import com.test.vo.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.HttpRequestHandler;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 商品表 前端控制器
 * </p>
 *
 * @author test
 * @since 2026-08-25
 */
@RestController
@RequestMapping("/seller/product")
public class SellerProductController {
    @Autowired
    private ProductCategoryService productCategoryService;
    @Autowired
    private ProductInfoService productInfoService;
//查询商品分类
    @GetMapping("/findAllProductCategory")
    public ResultVO findAllProductCategory(){
        List<ProductCategory> productCategoryList = this.productCategoryService.list();
        List<SellerProductCategoryVO> sellerproductCategoryVOList = new ArrayList<>();
        for (ProductCategory productCategory : productCategoryList) {
            SellerProductCategoryVO sellerproductCategoryVO = new SellerProductCategoryVO();
            BeanUtils.copyProperties(productCategory,sellerproductCategoryVO);
            sellerproductCategoryVOList.add(sellerproductCategoryVO);
        }
        Map<String,List<SellerProductCategoryVO>> map = new HashMap<>();
        map.put("content",sellerproductCategoryVOList);
        ResultVO resultVO = ResultVOUtil.success(map);
        return resultVO;
    }
//商家添加商品
    @PostMapping("/add")
    public ResultVO add(@RequestBody ProductInfo productInfo){
        Integer categoryType = productInfo.getCategoryType();
        QueryWrapper<ProductCategory> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("category_type",categoryType);
        ProductCategory one = this.productCategoryService.getOne(queryWrapper);
        if(one == null) throw new ShopException(ResponseEnum.PRODUCT_CATEGORY_ERROR.getMsg());
        boolean save = this.productInfoService.save(productInfo);
        if(save == false) throw new ShopException(ResponseEnum.PRODUCT_ADD_ERROR.getMsg());
        ResultVO resultVO = ResultVOUtil.success(null);
        return resultVO;
    }
//分页查询展示所有商品
    @GetMapping("/list/{page}/{size}")
    public ResultVO list(@PathVariable("page") Integer page,
                         @PathVariable("size") Integer size){
        Page<ProductInfo> productInfoPage = new Page<>(page,size);
        Page<ProductInfo> pageInfo = productInfoService.page(productInfoPage, null);
        PageVO pageVO = new PageVO();
        pageVO.setSize(pageInfo.getSize());
        pageVO.setTotal(pageInfo.getTotal());
        List<ProductInfo> records = pageInfo.getRecords();
        List<SellerProductVO> sellerProductVOList = new ArrayList<>();
        for (ProductInfo record : records) {
            SellerProductVO sellerProductVO = new SellerProductVO();
            if (record.getProductStatus() == 1){
                sellerProductVO.setProductStatus(true);
            }else {
                sellerProductVO.setProductStatus(false);
            }
            BeanUtils.copyProperties(record,sellerProductVO);
            QueryWrapper<ProductCategory> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("category_type",record.getCategoryType());
            ProductCategory one = this.productCategoryService.getOne(queryWrapper);
            String categoryName = one.getCategoryName();
            sellerProductVO.setCategoryName(categoryName);
            sellerProductVOList.add(sellerProductVO);
        }
        pageVO.setContent(sellerProductVOList);
        ResultVO resultVO = ResultVOUtil.success(pageVO);
        return resultVO;
    }
//模糊查询查询商品
    @GetMapping("/like/{keyword}/{page}/{size}")
    public ResultVO like(@PathVariable("keyword") String keyword,
                         @PathVariable("page") Integer page,
                         @PathVariable("size") Integer size){
        Page<ProductInfo> productInfoPage = new Page<>(page,size);
        QueryWrapper<ProductInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.like("product_name",keyword);
        Page<ProductInfo> productInfo = this.productInfoService.page(productInfoPage, queryWrapper);
        PageVO pageVO = new PageVO();
        pageVO.setSize(productInfo.getSize());
        pageVO.setTotal(productInfo.getTotal());
        List<ProductInfo> records = productInfo.getRecords();
        List<SellerProductVO> sellerProductVOList = new ArrayList<>();
        for (ProductInfo record : records) {
            SellerProductVO sellerProductVO = new SellerProductVO();
            BeanUtils.copyProperties(record,sellerProductVO);
            if(record.getProductStatus() == 1){
                sellerProductVO.setProductStatus(true);
            }else {
                sellerProductVO.setProductStatus(false);
            }
            QueryWrapper<ProductCategory> queryWrapper1 = new QueryWrapper<>();
            queryWrapper1.eq("category_type",record.getCategoryType());
            ProductCategory one = this.productCategoryService.getOne(queryWrapper1);
            String categoryName = one.getCategoryName();
            sellerProductVO.setCategoryName(categoryName);
            sellerProductVOList.add(sellerProductVO);
        }
        pageVO.setContent(sellerProductVOList);
        ResultVO resultVO = ResultVOUtil.success(pageVO);
        return resultVO;
    }
//根据category_type查询商品
    @GetMapping("findByCategory/{categoryType}/{page}/{size}")
    public ResultVO findBycategory(@PathVariable("categoryType") Integer categoryType,
                                   @PathVariable("page") Integer page,
                                   @PathVariable("size") Integer size){
        Page<ProductInfo> page1 = new Page<>(page,size);
        QueryWrapper<ProductInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("category_type",categoryType);
        Page<ProductInfo> productInfoPage = this.productInfoService.page(page1,queryWrapper);
        PageVO pageVO = new PageVO();
        pageVO.setTotal(productInfoPage.getTotal());
        pageVO.setSize(productInfoPage.getSize());
        List<ProductInfo> records = productInfoPage.getRecords();
        List<SellerProductVO> sellerProductVOList = new ArrayList<>();
        for (ProductInfo record : records) {
            SellerProductVO sellerProductVO = new SellerProductVO();
            if (record.getProductStatus() == 1){
                sellerProductVO.setProductStatus(true);
            }else{
                sellerProductVO.setProductStatus(false);
            }
            BeanUtils.copyProperties(record,sellerProductVO);
            QueryWrapper<ProductCategory> queryWrapper1 = new QueryWrapper<>();
            queryWrapper1.eq("category_type",record.getCategoryType());
            ProductCategory one = this.productCategoryService.getOne(queryWrapper1);
            String categoryName = one.getCategoryName();
            sellerProductVO.setCategoryName(categoryName);
            sellerProductVOList.add(sellerProductVO);
        }
        pageVO.setContent(sellerProductVOList);
        ResultVO resultVO = ResultVOUtil.success(pageVO);
        return resultVO;
    }
//根据商品id查询商品详情
    @GetMapping("/findById/{id}")
    public ResultVO findById(@PathVariable("id") Integer id){
        ProductInfo productInfo = this.productInfoService.getById(id);
        if (productInfo == null) throw new ShopException(ResponseEnum.PRODUCT_NULL.getMsg());
        SellerProductInfoVO sellerProductInfoVO = new SellerProductInfoVO();
        if(productInfo.getProductStatus() == 1){
            sellerProductInfoVO.setStatus(true);
        }else{
            sellerProductInfoVO.setStatus(false);
        }
        BeanUtils.copyProperties(productInfo,sellerProductInfoVO);
        Map<String,Integer> map = new HashMap<>();
        map.put("categoryType",productInfo.getCategoryType());
        sellerProductInfoVO.setCategory(map);
        ResultVO resultVO = ResultVOUtil.success(sellerProductInfoVO);
        return resultVO;
    }
//根据商品id删除商品
    @DeleteMapping("/delete/{id}")
    public ResultVO delete(@PathVariable("id") Integer id){
        ProductInfo productInfo = this.productInfoService.getById(id);
        if (productInfo == null) throw new ShopException(ResponseEnum.PRODUCT_NULL.getMsg());
        boolean removeById = this.productInfoService.removeById(id);
        if (removeById == false) throw new ShopException(ResponseEnum.REMOVE_PRODUCT_ERROR.getMsg());
        ResultVO resultVO = ResultVOUtil.success(null);
        return resultVO;
    }
//根据商品id更新商品状态
    @PutMapping("/updateStatus/{id}/{status}")
    public ResultVO updateStatus(@PathVariable("id") Integer id,
                                 @PathVariable("status") Boolean status){
        ProductInfo productInfo = this.
                productInfoService.getById(id);
        if(productInfo == null) throw new ShopException(ResponseEnum.PRODUCT_NULL.getMsg());
        if(status == true && productInfo.getProductStatus() == 1)throw new ShopException(ResponseEnum.PRODUCT_STATUS_TRUE_ERROR.getMsg());
        if(status == false && productInfo.getProductStatus() == 0)throw new ShopException(ResponseEnum.PRODUCT_STATUS_FALSE_ERROR.getMsg());
        if (status == true){productInfo.setProductStatus(1);
        }else if(status == false){productInfo.setProductStatus(0);}
        boolean updateById = productInfoService.updateById(productInfo);
        if (updateById == false) throw new ShopException(ResponseEnum.PRODUCT_STATUS_UPDATE_ERROR.getMsg());
        ResultVO resultVO = ResultVOUtil.success(updateById);
        return resultVO;
    }
//根据商品Id修改商品信息
    @PutMapping("/update")
    public ResultVO update(@RequestBody ProductInfoForm productInfoForm){
        ProductInfo productInfo = this.productInfoService.getById(productInfoForm.getId());
        if (productInfo == null) throw new ShopException(ResponseEnum.PRODUCT_NULL.getMsg());
        if (productInfoForm.getStatus() == true){
            productInfo.setProductStatus(1);
        }else {
            productInfo.setProductStatus(0);
        }
        productInfo.setProductName(productInfoForm.getName());
        productInfo.setProductPrice(productInfoForm.getPrice());
        productInfo.setProductStock(productInfoForm.getStock());
        productInfo.setProductDescription(productInfoForm.getDescription());
        productInfo.setProductIcon(productInfoForm.getIcon());
        productInfo.setCategoryType(productInfoForm.getCategory().getCategoryType());
        boolean updateProduct = this.productInfoService.updateById(productInfo);
        if (updateProduct == false)throw new ShopException(ResponseEnum.PRODUCT_UPDATE_ERROR.getMsg());
        ResultVO resultVO = ResultVOUtil.success(null);
        return resultVO;
    }
    //导出excel
    @GetMapping("/export")
    public void export(HttpServletResponse response) {
        try {
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("UTF-8");
            //excel表格名称
            String fileName = URLEncoder.encode("商品信息", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            //转换成excel格式
            List<ProductInfo> productInfoList = this.productInfoService.list(null);
            List<ExcelProductVO> excelProductVOS = new ArrayList<>();
            for (ProductInfo productInfo : productInfoList) {
                ExcelProductVO excelProductVO = new ExcelProductVO();
                BeanUtils.copyProperties(productInfo,excelProductVO);
                Integer status =  productInfo.getProductStatus();
                if (status == 1){excelProductVO.setProductStatus("已上架");}
                else if (status == 0){excelProductVO.setProductStatus("已下架");}
                QueryWrapper<ProductCategory> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("category_type",productInfo.getCategoryType());
                ProductCategory one = this.productCategoryService.getOne(queryWrapper);
                excelProductVO.setCategoryName(one.getCategoryName());
                excelProductVOS.add(excelProductVO);
            }
            //用ExcelProductVO为模板进行excel表格的创建
            EasyExcel.write(response.getOutputStream(),ExcelProductVO.class)
                    .registerWriteHandler(new CustomCellWriteHandler())
                    .sheet("商品信息")
                    .doWrite(excelProductVOS);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @PostMapping("/import")
    public ResultVO importData(@RequestParam("file") MultipartFile file){
        List<ProductInfo> productInfoList = null;
        try {
            productInfoList = this.productInfoService.excleToProductInfoList(file.getInputStream());
        } catch (IOException e) {
            e.printStackTrace();
        }
        //把Excel中的数据转换为数据库中的格式
        if(productInfoList==null){
            return ResultVOUtil.fail("导入Excel失败！");
        }
        boolean result = this.productInfoService.saveBatch(productInfoList);
        if(result)return ResultVOUtil.success(null);
        return ResultVOUtil.fail("导入Excel失败！");
    }
}
