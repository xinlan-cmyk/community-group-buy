package org.example.service;

import org.example.entity.User;

import java.util.List;

public interface UserService {
    /**
     * 查询所有用户
     */
    List<User> findAll();

    /**
     * 根据ID查询用户
     */
    User findById(Integer id);

    /**
     * 根据用户名查询用户
     */
    User findByUsername(String username);

    /**
     * 根据手机号查询用户
     */
    User findByPhone(String phone);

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
    int delete(Integer id);

    /**
     * 用户登录验证
     */
    User login(String username, String password);
}
