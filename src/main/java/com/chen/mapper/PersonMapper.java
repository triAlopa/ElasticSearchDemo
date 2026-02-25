package com.chen.mapper;

import com.chen.pojo.Person;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author chen
 * @since 2026-02-25
 */
@Mapper
public interface PersonMapper extends BaseMapper<Person> {

}
