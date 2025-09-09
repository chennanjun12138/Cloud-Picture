package com.cnj.cnjpicture.infrastructure.repository;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.cnj.cnjpicture.domain.user.entity.User;
import com.cnj.cnjpicture.domain.user.repository.UserRepository;
import com.cnj.cnjpicture.infrastructure.mapper.UserMapper;
import org.springframework.stereotype.Service;

/**
 * 用户仓储实现
 */
@Service
public class UserRepositoryImpl extends ServiceImpl<UserMapper, User> implements UserRepository {
}