package com.cnj.cnjpicture.domain.space.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cnj.cnjpicture.domain.space.entity.SpaceUser;
import com.cnj.cnjpicture.interfaces.dto.spaceuser.SpaceUserQueryRequest;

/**
* @author Administrator
* @description 针对表【space_user(空间用户关联)】的数据库操作Service
* @createDate 2025-06-04 19:29:14
*/
public interface SpaceUserDomainService   {



    /**
     * 获取查询对象
     *
     * @param spaceUserQueryRequest
     * @return
     */
    QueryWrapper<SpaceUser> getQueryWrapper(SpaceUserQueryRequest spaceUserQueryRequest);
}
