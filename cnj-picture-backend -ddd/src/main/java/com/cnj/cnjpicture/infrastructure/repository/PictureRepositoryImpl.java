package com.cnj.cnjpicture.infrastructure.repository;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cnj.cnjpicture.domain.picture.entity.Picture;
import com.cnj.cnjpicture.domain.picture.repository.PictureRepository;
import com.cnj.cnjpicture.infrastructure.mapper.PictureMapper;
import org.springframework.stereotype.Service;

/**
 * 图片仓储实现
 */
@Service
public class PictureRepositoryImpl extends ServiceImpl<PictureMapper, Picture> implements PictureRepository {
}