package org.example.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.example.entity.LeaderAddress;

import java.util.List;

@Mapper
public interface LeaderAddressMapper {
    
    /**
     * 查询所有团长地址
     */
    @Select("SELECT * FROM leader_address")
    List<LeaderAddress> findAll();
    
    /**
     * 根据ID查询团长地址
     */
    @Select("SELECT * FROM leader_address WHERE id = #{id}")
    LeaderAddress findById(Integer id);
}
