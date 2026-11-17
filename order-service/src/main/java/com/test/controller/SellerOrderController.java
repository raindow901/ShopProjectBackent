package com.test.controller;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.test.dto.BarDto;
import com.test.dto.LineDto;
import com.test.dto.StackedDto;
import com.test.entity.OrderDetail;
import com.test.entity.OrderMaster;
import com.test.exception.ShopException;
import com.test.feign.ProductFeign;
import com.test.mapper.OrderDetailMapper;
import com.test.result.ResponseEnum;
import com.test.service.OrderDetailService;
import com.test.service.OrderMasterService;
import com.test.util.EChartsColorUtil;
import com.test.util.ResultVOUtil;
import com.test.vo.*;
import io.swagger.models.auth.In;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import org.springframework.stereotype.Controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 订单表 前端控制器
 * </p>
 *
 * @author test
 * @since 2026-09-06
 */
@RestController
@RequestMapping("/seller/order")
public class SellerOrderController {

    @Autowired
    private OrderMasterService orderMasterService;
    @Autowired
    private OrderDetailService orderDetailService;
    @Autowired
    private ProductFeign productFeign;
    @Autowired
    private OrderDetailMapper orderDetailMapper;

//订单列表
    @GetMapping("/list/{page}/{size}")
    public ResultVO list(@PathVariable("page") Integer page,
                         @PathVariable("size") Integer size){
        Page<OrderMaster> page1 = new Page<>(page,size);
        Page<OrderMaster> orderMaster = this.orderMasterService.page(page1, null);
        List<OrderMaster> records = orderMaster.getRecords();
        PageVO pageVO = new PageVO();
        pageVO.setSize(orderMaster.getSize());
        pageVO.setTotal(orderMaster.getTotal());
        pageVO.setContent(records);
        ResultVO resultVO = ResultVOUtil.success(pageVO);
        return resultVO;
    }
//取消订单
    @PutMapping("cancel/{orderId}")
    public ResultVO cancel(@PathVariable("orderId") String orderId){
        OrderMaster orderMaster = this.orderMasterService.getById(orderId);
        if (orderMaster == null)throw new ShopException(ResponseEnum.ORDER_NULL.getMsg());
        if (orderMaster.getOrderStatus() == 1)throw new ShopException(ResponseEnum.ORDER_FINISH.getMsg());
        if (orderMaster.getOrderStatus() == 2)throw new ShopException(ResponseEnum.ORDER_CANCEL.getMsg());
        orderMaster.setOrderStatus(2);
        boolean updateById = this.orderMasterService.updateById(orderMaster);
        //恢复库存
        String orderMasterId = orderMaster.getOrderId();
        QueryWrapper<OrderDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id",orderMasterId);
        List<OrderDetail> orderDetails = this.orderDetailService.list(queryWrapper);
        for (OrderDetail orderDetail : orderDetails) {
            Integer orderProductId = orderDetail.getProductId();
            Integer productQuantity = orderDetail.getProductQuantity();
            Boolean subStockById = this.productFeign.subStockById(orderProductId, -productQuantity);
        }
        ResultVO resultVO = ResultVOUtil.success(null);
        return resultVO;
    }
//完成订单
    @PutMapping("/finish/{orderId}")
    public ResultVO finish(@PathVariable("orderId") String orderId){
        OrderMaster orderMaster = this.orderMasterService.getById(orderId);
        if (orderMaster == null)throw new ShopException(ResponseEnum.ORDER_NULL.getMsg());
        if (orderMaster.getOrderStatus() == 1)throw new ShopException(ResponseEnum.ORDER_FINISH_ERROR.getMsg());
        if (orderMaster.getOrderStatus() == 2)throw new ShopException(ResponseEnum.ORDER_CANCEL_ERROR.getMsg());
        if (orderMaster.getPayStatus() == 0)throw new ShopException(ResponseEnum.ORDER_NOT_PAY.getMsg());
        orderMaster.setOrderStatus(1);
        boolean updateMaster = this.orderMasterService.updateById(orderMaster);
        if (updateMaster == false)throw new ShopException(ResponseEnum.ORDER_FINISH_FAIL.getMsg());
        ResultVO resultVO = ResultVOUtil.success(null);
        return resultVO;
    }
//柱状图根据名字来计算销量
    @GetMapping("/barSale")
    public ResultVO barSale(){
        List<BarDto> barDtos = this.orderDetailMapper.barList();
        List<BarInnerVO> values = new ArrayList<>();
        List<String> names = new ArrayList<>();
        for (BarDto barDto : barDtos) {
            String name = barDto.getName();
            Integer value =  barDto.getValue();
            names.add(name);
            BarInnerVO value1 = new BarInnerVO();
            value1.setValue(value);
            Map<String, String> itemStyle = EChartsColorUtil.createItemStyle(value);
            value1.setItemStyle(itemStyle);
            values.add(value1);
        }
        BarVO barVO = new BarVO();
        barVO.setNames(names);
        barVO.setValues(values);
        ResultVO resultVO = ResultVOUtil.success(barVO);
        return resultVO;
    }
//折线图根据时间来计算销量
    @GetMapping("/basicLineSale")
    public ResultVO basicLineSale(){
        List<LineDto> lineDtos = this.orderDetailMapper.LineList();
        List<String> names = new ArrayList<>();
        List<Integer> values = new ArrayList<>();
        for (LineDto lineDtoDto : lineDtos) {
            String name = lineDtoDto.getDate();
            Integer value = lineDtoDto.getValue();
            names.add(name);
            values.add(value);
        }
        LineVO lineVO = new LineVO();
        lineVO.setNames(names);
        lineVO.setValues(values);
        ResultVO resultVO = ResultVOUtil.success(lineVO);
        return resultVO;
    }
//返回所有商品每天销量数据的堆叠折线图所需数据
    @GetMapping("/stackedLineSale")
    public ResultVO stackedLineSale(){
        StackedLineVO stackedLineVO = new StackedLineVO();
        List<String> productNames = orderDetailMapper.getProductNames();
        stackedLineVO.setNames(productNames);
        List<String> stackDates = orderDetailMapper.getStackDates();
        stackedLineVO.setDates(stackDates);
        List<StackedLineInnerVO> datas = new ArrayList<>();
        for (String productName : productNames) {
            StackedLineInnerVO stackedLineInnerVO = new StackedLineInnerVO();
            stackedLineInnerVO.setName(productName);
            List<StackedDto> datas1 = orderDetailMapper.getData(productName);
            List<Integer> counts = new ArrayList<>();
            for (StackedDto data : datas1) {
                counts.add(data.getCount());
            }
            stackedLineInnerVO.setData(counts);
            datas.add(stackedLineInnerVO);
        }
        stackedLineVO.setDatas(datas);
        ResultVO resultVO = ResultVOUtil.success(stackedLineVO);
        return resultVO;
    }

}

