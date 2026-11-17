package com.test.controller;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.test.entity.OrderDetail;
import com.test.entity.OrderMaster;
import com.test.entity.ProductInfo;
import com.test.exception.ShopException;
import com.test.feign.ProductFeign;
import com.test.form.BuyerOrderForm;
import com.test.form.BuyerOrderInnerForm;
import com.test.result.ResponseEnum;
import com.test.service.OrderDetailService;
import com.test.service.OrderMasterService;
import com.test.util.ResultVOUtil;
import com.test.vo.BuyerOrderDetailVO;
import com.test.vo.BuyerOrderMasterVO;
import com.test.vo.ResultVO;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 订单详情表 前端控制器
 * </p>
 *
 * @author test
 * @since 2026-09-06
 */
@RestController
@RequestMapping("/buyer/order")
public class BuyerOrderController {
    @Autowired
    private ProductFeign productFeign;
    @Autowired
    private OrderMasterService orderMasterService;
    @Autowired
    private OrderDetailService orderDetailService;
    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    @PostMapping("/create")
        public ResultVO create(@RequestBody BuyerOrderForm form){
        //获取订单总价
        List<BuyerOrderInnerForm> items = form.getItems();
        BigDecimal orderAmount = new BigDecimal(0);
        for (BuyerOrderInnerForm item : items) {
            Integer productId = item.getProductId();
            Integer productQuantity = item.getProductQuantity();
            BigDecimal price = productFeign.findPriceById(productId);
            BigDecimal multiply = price.multiply(new BigDecimal(productQuantity));
            orderAmount = orderAmount.add(multiply);
        }
        //创建订单主表
        OrderMaster orderMaster = new OrderMaster();
        orderMaster.setOrderAmount(orderAmount);
        orderMaster.setOrderStatus(0);
        orderMaster.setPayStatus(0);
        orderMaster.setBuyerName(form.getName());
        orderMaster.setBuyerPhone(form.getPhone());
        orderMaster.setBuyerAddress(form.getAddress());
        orderMaster.setBuyerOpenid(form.getId());
        boolean save = this.orderMasterService.save(orderMaster);
        //创建订单从表
        Boolean orderDetailSave = null;
        for (BuyerOrderInnerForm item : items) {
            Integer productId = item.getProductId();
            Integer productQuantity = item.getProductQuantity();
            OrderDetail orderDetail = new OrderDetail();
            ProductInfo productInfo = this.productFeign.findById(productId);
            BeanUtils.copyProperties(productInfo,orderDetail);
            orderDetail.setOrderId(orderMaster.getOrderId());
            orderDetail.setProductId(productId);
            orderDetail.setProductQuantity(productQuantity);
            boolean save1 = this.orderDetailService.save(orderDetail);
            //减库存
            Boolean subStockById = this.productFeign.subStockById(productId, productQuantity);
        }
        Map<String,Object> map = new HashMap();
        map.put("orderId",orderMaster.getOrderId());
        this.rocketMQTemplate.convertAndSend("myTopic","老大，来新订单了喵");
        ResultVO resultVO = ResultVOUtil.success(map);
        return resultVO;
    }
    //查看用户所有订单
    @GetMapping("/list/{buyerId}/{page}/{size}")
    public ResultVO list(
            @PathVariable("buyerId") Integer buyerId,
            @PathVariable("size") Integer size,
            @PathVariable("page") Integer page

    ){
        QueryWrapper<OrderMaster> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("buyer_openid",buyerId);
        Page<OrderMaster> orderMasterPage = new Page<>(page,size);
        Page<OrderMaster> orderMaster= this.orderMasterService.page(orderMasterPage,queryWrapper);
        ResultVO resultVO = ResultVOUtil.success(orderMaster.getRecords());
        return resultVO;
    }
    //查看订单详情
    @GetMapping("/detail/{buyerId}/{orderId}")
    public ResultVO detail(
            @PathVariable("buyerId") Integer buyerId,
            @PathVariable("orderId") String orderId
    ){
        QueryWrapper<OrderMaster> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("buyer_openid",buyerId)
                    .eq("order_id",orderId);
        OrderMaster orderMaster = this.orderMasterService.getOne(queryWrapper);
        if(orderMaster == null) throw new ShopException(ResponseEnum.ORDER_NULL.getMsg());
        BuyerOrderMasterVO orderMasterVO = new BuyerOrderMasterVO();
        BeanUtils.copyProperties(orderMaster,orderMasterVO);
        QueryWrapper<OrderDetail> queryWrapper1 = new QueryWrapper<>();
        queryWrapper1.eq("order_id",orderId);
        List<OrderDetail> orderDetail = this.orderDetailService.list(queryWrapper1);
        List<BuyerOrderDetailVO> orderDetailList = new ArrayList<>();
        for (OrderDetail detail : orderDetail) {
            BuyerOrderDetailVO orderDetailVO = new BuyerOrderDetailVO();
            BeanUtils.copyProperties(detail,orderDetailVO);
            orderDetailList.add(orderDetailVO);
        }
        orderMasterVO.setOrderDetailList(orderDetailList);
        ResultVO resultVO = ResultVOUtil.success(orderMasterVO);
        return resultVO;
    }
    //取消订单
    @PutMapping("/cancel/{buyerId}/{orderId}")
    public ResultVO cancel(
            @PathVariable("buyerId") Integer buyerId,
            @PathVariable("orderId") String orderId
    ){
        QueryWrapper<OrderMaster> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("buyer_openid",buyerId)
                    .eq("order_id",orderId);
        OrderMaster orderMaster = this.orderMasterService.getOne(queryWrapper);
        if (orderMaster == null) throw new ShopException(ResponseEnum.ORDER_NULL.getMsg());
        Integer orderStatus = orderMaster.getOrderStatus();
        if (orderStatus == 1) throw new ShopException(ResponseEnum.ORDER_FINISH.getMsg());
        if (orderStatus == 2) throw new ShopException(ResponseEnum.ORDER_CANCEL.getMsg());
        orderMaster.setOrderStatus(2);
        boolean updateById = this.orderMasterService.updateById(orderMaster);
        //恢复库存
        QueryWrapper<OrderDetail> queryWrapper1 = new QueryWrapper<>();
        queryWrapper1.eq("order_id",orderId);
        List<OrderDetail> orderDetail = this.orderDetailService.list(queryWrapper1);
        for (OrderDetail detail : orderDetail) {
            Integer productId = detail.getProductId();
            Integer productQuantity = detail.getProductQuantity();
            Boolean subStockById = this.productFeign.subStockById(productId, -productQuantity);
        }
        ResultVO resultVO = ResultVOUtil.success(null);
        return resultVO;
    }
    //完成订单
    @PutMapping("/finish/{orderId}")
    public ResultVO finish(@PathVariable("orderId") String orderId){
        OrderMaster orderMaster = this.orderMasterService.getById(orderId);
        if(orderMaster == null) throw new ShopException(ResponseEnum.ORDER_NULL.getMsg());
        if (orderMaster.getOrderStatus() == 1) throw new ShopException(ResponseEnum.ORDER_FINISH_ERROR.getMsg());
        if (orderMaster.getOrderStatus() == 2) throw new ShopException(ResponseEnum.ORDER_CANCEL_ERROR.getMsg());
        orderMaster.setOrderStatus(1);
        boolean updateById = this.orderMasterService.updateById(orderMaster);
        if(updateById == false) return ResultVOUtil.fail(ResponseEnum.ORDER_FINISH_FAIL.getMsg());
        return ResultVOUtil.success(null);
    }
    //支付订单
    @PutMapping("/pay/{buyerId}/{orderId}")
    public ResultVO pay(@PathVariable("buyerId") Integer buyerId,@PathVariable("orderId") String orderId){
        QueryWrapper<OrderMaster> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("buyer_openid",buyerId)
                    .eq("order_id",orderId);
        OrderMaster orderMaster = this.orderMasterService.getOne(queryWrapper);
        if(orderMaster == null) throw new ShopException(ResponseEnum.ORDER_NULL.getMsg());
        if(orderMaster.getOrderStatus() == 1) throw new ShopException(ResponseEnum.ORDER_PAY_FINISH.getMsg());
        if(orderMaster.getOrderStatus() == 2) throw new ShopException(ResponseEnum.ORDER_PAY_CANCEL.getMsg());
        if(orderMaster.getPayStatus() == 1) throw new ShopException(ResponseEnum.ORDER_PAY_ERROR.getMsg());
        orderMaster.setPayStatus(1);
        boolean updateById = this.orderMasterService.updateById(orderMaster);
        if (updateById == false) return ResultVOUtil.fail(ResponseEnum.ORDER_PAY_FAIL.getMsg());
        return ResultVOUtil.success(null);
    }
}