package com.example.shardingsphere.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.shardingsphere.entity.UserInfo;
import com.example.shardingsphere.service.UserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/userinfo")
public class UserInfoController {

    @Autowired
    private UserInfoService userInfoService;

    @PostMapping("/add")
    public String addUserInfo(@RequestBody UserInfo userInfo) {
        userInfoService.save(userInfo);
        return "添加成功，ID: " + userInfo.getId();
    }

    @GetMapping("/list")
    public List<UserInfo> listUserInfo() {
        return userInfoService.list();
    }

    @GetMapping("/get/{id}")
    public UserInfo getUserInfo(@PathVariable Long id) {
        return userInfoService.getById(id);
    }

    @GetMapping("/search")
    public List<UserInfo> searchByIdCard(@RequestParam String idCard) {
        QueryWrapper<UserInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.like("info_json", idCard);
        return userInfoService.list(queryWrapper);
    }

    @PostMapping("/update/{id}")
    public String updateUserInfo(@PathVariable Long id, @RequestBody JSONObject updates) {
        UserInfo userInfo = userInfoService.getById(id);
        if (userInfo != null) {
            JSONObject currentInfo = JSON.parseObject(userInfo.getInfoJson());
            currentInfo.putAll(updates);
            userInfo.setInfoJson(JSON.toJSONString(currentInfo));
            userInfoService.updateById(userInfo);
            return "更新成功";
        }
        return "用户不存在";
    }

}