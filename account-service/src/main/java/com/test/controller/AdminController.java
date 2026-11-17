package com.test.controller;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.test.entity.Admin;
import com.test.exception.ShopException;
import com.test.form.AdminLoginForm;
import com.test.result.ResponseEnum;
import com.test.service.AdminService;
import com.test.util.JwtUtil;
import com.test.util.ResultVOUtil;
import com.test.vo.AdminLoginVO;
import com.test.vo.ResultVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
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
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;
//管理员登录
    @GetMapping("/login")
    public ResultVO login(AdminLoginForm adminLoginForm){
        QueryWrapper<Admin> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq( "username",adminLoginForm.getUsername());
        Admin admin = adminService.getOne(queryWrapper);
        if (admin == null) throw new ShopException(ResponseEnum.ADMIN_LOGIN_ERROR.getMsg());
        if (!adminLoginForm.getPassword().equals(admin.getPassword())) throw new ShopException(ResponseEnum.ADMIN_PASSWORD_ERROR.getMsg());
        String token = JwtUtil.createToken(admin.getAdminId(), adminLoginForm.getUsername());
        AdminLoginVO adminLoginVO = new AdminLoginVO();
        BeanUtils.copyProperties(admin,adminLoginVO);
        adminLoginVO.setToken(token);
        ResultVO resultVO = ResultVOUtil.success(adminLoginVO);
        return resultVO;
    }
    @GetMapping("/checkToken")
    public ResultVO checkToken(@RequestHeader("token") String token){
        boolean checkToken = JwtUtil.checkToken(token);
        if (checkToken == false) throw new ShopException(ResponseEnum.LOGIN_TOKEN_ERROR.getMsg());
        ResultVO resultVO = ResultVOUtil.success(null);
        return resultVO;
    }
}

