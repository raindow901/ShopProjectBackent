package com.test.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ResponseEnum {

    PRODUCT_NULL(300,"商品不存在喵"),
    PRODUCT_STOCK_EMPTY(301,"商品库存不足喵"),
    PRODUCT_STOCK_ERROR(302,"商品库存修改失败喵"),
    ORDER_FINISH(304,"订单已完成无法取消喵"),
    ORDER_NULL(303,"订单不存在喵"),
    ORDER_CANCEL(305,"无法重复取消订单喵"),
    ORDER_FINISH_ERROR(306,"订单已完成无法重复完成喵"),
    ORDER_CANCEL_ERROR(307,"订单已取消无法完成喵"),
    ORDER_FINISH_FAIL(308,"订单完成失败喵"),
    ORDER_PAY_FAIL(309,"订单支付失败喵"),
    ORDER_PAY_FINISH(310,"订单已完成无法支付喵"),
    ORDER_PAY_CANCEL(311,"订单已取消无法支付喵"),
    ORDER_PAY_ERROR(312,"订单已支付请勿重复支付喵"),
    USER_MOBILE_ERROR(313,"手机号格式错误喵"),
    USER_MOBILE_EXIST(314,"手机号已存在喵"),
    USER_REGISTER_ERROR(315,"用户注册失败喵"),
     MOBILE_NULL(316,"手机号不能为空喵"),
    PASSWORD_NULL(317,"密码不能为空喵"),
    CODE_NULL(318,"验证码不能为空喵"),
    MOBILE_NOT_EXIST(319,"手机号未注册喵"),
    PASSWORD_ERROR(320,"密码错误喵"),
    LOGIN_TOKEN_ERROR(321,"登录已过期请重新登录喵"),
    SMS_SEND_ERROR(322,"短信发送失败喵"),
    PRODUCT_ADD_ERROR(323,"商品添加失败喵"),
    PRODUCT_CATEGORY_ERROR(324,"商品分类不存在喵"),
    REMOVE_PRODUCT_ERROR(325,"商品删除失败喵"),
    PRODUCT_STATUS_TRUE_ERROR(326,"不要重复上架商品喵"),
    PRODUCT_STATUS_FALSE_ERROR(327,"商品已下架不能重复下架喵"),
    PRODUCT_STATUS_UPDATE_ERROR(328,"商品状态更新失败喵"),
    PRODUCT_UPDATE_ERROR(329,"商品信息修改失败喵"),
    ADMIN_LOGIN_ERROR(330,"管理员用户名不存在喵"),
    ADMIN_PASSWORD_ERROR(331,"管理员密码错误喵"),
    ORDER_NOT_PAY(332,"订单未支付无法完成喵"),
    CODE_ERROR(333,"验证码不正确喵");

    private Integer code;
    private String msg;
}
