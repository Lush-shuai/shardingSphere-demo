package com.example.shardingsphere.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.shardingsphere.entity.UserInfo;
import com.example.shardingsphere.mapper.UserInfoMapper;
import org.springframework.stereotype.Service;

@Service
public class UserInfoService extends ServiceImpl<UserInfoMapper, UserInfo> {

}