package org.example.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.entity.User;

import java.util.List;

/**
 * 用户Mapper
 */
@Mapper
public interface UserMapper {
    
    /**
     * 查询所有用户
     */
    List<User> findAll();
    
    /**
     * 根据ID查询用户
     */
    User findById(@Param("id") Integer id);
    
    /**
     * 根据用户名查询用户
     */
    User findByUsername(@Param("username") String username);
    
    /**
     * 根据手机号查询用户
     */
    User findByPhone(@Param("phone") String phone);
    
    /**
     * 新增用户
     */
    int insert(User user);
    
    /**
     * 更新用户
     */
    int update(User user);
    
    /**
     * 删除用户
     */
    int delete(@Param("id") Integer id);
    
    /**
     * 用户登录验证
     */
    User login(@Param("username") String username, @Param("password") String password);
}
