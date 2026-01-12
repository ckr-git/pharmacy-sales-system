package com.pharmacy.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pharmacy.system.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {
}
