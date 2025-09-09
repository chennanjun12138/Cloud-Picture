package com.cnj.cnjpicture.infrastructure.repository;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnj.cnjpicture.domain.space.entity.Space;
import com.cnj.cnjpicture.domain.space.repository.SpaceRepository;
import com.cnj.cnjpicture.infrastructure.mapper.SpaceMapper;
import org.springframework.stereotype.Service;

/**
 * 空间仓储实现
 */
@Service
public class SpaceRepositoryImpl extends ServiceImpl<SpaceMapper, Space> implements SpaceRepository {
}