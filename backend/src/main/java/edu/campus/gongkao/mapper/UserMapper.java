package edu.campus.gongkao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import edu.campus.gongkao.entity.UserEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<UserEntity> { }
