package com.chen.service;

import com.chen.pojo.Person;
import com.baomidou.mybatisplus.extension.service.IService;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author chen
 * @since 2026-02-25
 */

@Mapper
public interface IPersonService extends IService<Person> {

}
