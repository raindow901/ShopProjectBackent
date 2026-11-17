package com.test.controller;


import ch.qos.logback.core.joran.util.beans.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.test.entity.User;
import com.test.exception.ShopException;
import com.test.form.UserLoginForm;
import com.test.form.UserRegisterForm;
import com.test.result.ResponseEnum;
import com.test.service.UserService;
import com.test.util.JwtUtil;
import com.test.util.MD5Util;
import com.test.util.RegexValidateUtil;
import com.test.util.ResultVOUtil;
import com.test.vo.ResultVO;
import com.test.vo.UserLoginVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import org.springframework.stereotype.Controller;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author test
 * @since 2026-09-22
 */
@RestController
@RequestMapping("/user")
public class UserController {
    
    @Autowired
    private UserService userService;
    @Autowired
    private RedisTemplate redisTemplate;
//用户注册
    @PostMapping("/register")
    public ResultVO register(@RequestBody UserRegisterForm userRegisterForm) {
        //非空验证
        String mobile = userRegisterForm.getMobile();
        String password = userRegisterForm.getPassword();
        String code = userRegisterForm.getCode();
        if(mobile == null) throw new ShopException(ResponseEnum.MOBILE_NULL.getMsg());
        if (password == null) throw new ShopException(ResponseEnum.PASSWORD_NULL.getMsg());
        if (code == null) throw new ShopException(ResponseEnum.CODE_NULL.getMsg());
        //手机号验证
        boolean checkMobile = RegexValidateUtil.checkMobile(mobile);
        if(checkMobile == false) throw new ShopException(ResponseEnum.USER_MOBILE_ERROR.getMsg());
        //手机号是否存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("mobile",mobile);
        User userMobile = this.userService.getOne(queryWrapper);
        if (userMobile != null) throw new ShopException(ResponseEnum.USER_MOBILE_EXIST.getMsg());
        //验证码验证
        String redisCode = (String) this.redisTemplate.opsForValue().get("uushop-sms-code-"+mobile);
        if (!redisCode.equals(code)) throw new ShopException(ResponseEnum.CODE_ERROR.getMsg());
        //添加密码和手机号
        String saltMD5 = MD5Util.getSaltMD5(password);
        User user = new User();
        user.setMobile(mobile);
        user.setPassword(saltMD5);
        boolean save = this.userService.save(user);
        if (save == false) throw new ShopException(ResponseEnum.USER_REGISTER_ERROR.getMsg());
        return ResultVOUtil.success(null);
    }
//用户登录
    @GetMapping("/login")
    public ResultVO login(UserLoginForm userLoginForm){
        String mobile = userLoginForm.getMobile();
        String password = userLoginForm.getPassword();
        if(mobile == null) throw new ShopException(ResponseEnum.MOBILE_NULL.getMsg());
        if (password == null) throw new ShopException(ResponseEnum.PASSWORD_NULL.getMsg());
        //手机号验证
        boolean checkMobile = RegexValidateUtil.checkMobile(mobile);
        if (checkMobile == false) throw new ShopException(ResponseEnum.USER_MOBILE_ERROR.getMsg());
        //手机号是否存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("mobile",mobile);
        User user = this.userService.getOne(queryWrapper);
        if (user == null) throw new ShopException(ResponseEnum.MOBILE_NOT_EXIST.getMsg());
        //密码验证
        boolean saltverifyMD5 = MD5Util.getSaltverifyMD5(userLoginForm.getPassword(), user.getPassword());
        if (saltverifyMD5 == false) throw new ShopException(ResponseEnum.PASSWORD_ERROR.getMsg());
        String token = JwtUtil.createToken(user.getUserId(),user.getMobile());
        UserLoginVO userLoginVO = new UserLoginVO();
        BeanUtils.copyProperties(user,userLoginVO);
        userLoginVO.setToken(token);
        return ResultVOUtil.success(userLoginVO);
    }
//token验证
    @GetMapping("/checkToken")
    public ResultVO checkToken(@RequestHeader("token") String token){
        boolean checkToken = JwtUtil.checkToken(token);
        if(checkToken == false) throw new ShopException(ResponseEnum.LOGIN_TOKEN_ERROR.getMsg());
        return ResultVOUtil.success(null);
    }
}

