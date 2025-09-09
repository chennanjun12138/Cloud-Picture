package com.cnj.cnjpicture.interfaces.assembler;

import com.cnj.cnjpicture.domain.space.entity.Space;
import com.cnj.cnjpicture.interfaces.dto.space.SpaceAddRequest;
import com.cnj.cnjpicture.interfaces.dto.space.SpaceEditRequest;
import com.cnj.cnjpicture.interfaces.dto.space.SpaceUpdateRequest;
import org.springframework.beans.BeanUtils;

/**
 * 空间对象转换
 */
public class SpaceAssembler {

    public static Space toSpaceEntity(SpaceAddRequest request) {
        Space space = new Space();
        BeanUtils.copyProperties(request, space);
        return space;
    }

    public static Space toSpaceEntity(SpaceUpdateRequest request) {
        Space space = new Space();
        BeanUtils.copyProperties(request, space);
        return space;
    }

    public static Space toSpaceEntity(SpaceEditRequest request) {
        Space space = new Space();
        BeanUtils.copyProperties(request, space);
        return space;
    }
}