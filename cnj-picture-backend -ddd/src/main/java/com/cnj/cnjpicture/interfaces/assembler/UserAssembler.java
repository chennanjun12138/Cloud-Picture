package com.cnj.cnjpicture.interfaces.assembler;

import com.cnj.cnjpicture.domain.user.entity.User;
import com.cnj.cnjpicture.interfaces.dto.user.UserAddRequest;
import com.cnj.cnjpicture.interfaces.dto.user.UserUpdateRequest;
import org.springframework.beans.BeanUtils;

/**
 * 用户对象转换
 */
public class UserAssembler {

    public static User toUserEntity(UserAddRequest request) {
        User user = new User();
        BeanUtils.copyProperties(request, user);
        return user;
    }

    public static User toUserEntity(UserUpdateRequest request) {
        User user = new User();
        BeanUtils.copyProperties(request, user);
        return user;
    }
}