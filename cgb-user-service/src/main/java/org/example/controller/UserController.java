package org.example.controller;

import org.example.entity.LeaderAddress;
import org.example.entity.User;
import org.example.mapper.LeaderAddressMapper;
import org.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 查询所有用户
     */
    @GetMapping
    public ResponseEntity<List<User>> findAll() {
        return ResponseEntity.ok(userService.findAll());
    }

    /**
     * 根据ID查询用户
     */
    @GetMapping("/{id}")
    public ResponseEntity<User> findById(@PathVariable Integer id) {
        User user = userService.findById(id);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(user);
    }

    /**
     * 根据用户名查询用户
     */
    @GetMapping("/username/{username}")
    public ResponseEntity<User> findByUsername(@PathVariable String username) {
        User user = userService.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(user);
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody User user) {
        Map<String, Object> result = new HashMap<>();
        // 检查用户名是否已存在
        if (userService.findByUsername(user.getUsername()) != null) {
            result.put("success", false);
            result.put("message", "用户名已存在");
            return ResponseEntity.badRequest().body(result);
        }
        // 检查手机号是否已存在
        if (userService.findByPhone(user.getPhone()) != null) {
            result.put("success", false);
            result.put("message", "手机号已被注册");
            return ResponseEntity.badRequest().body(result);
        }
        int count = userService.insert(user);
        result.put("success", count > 0);
        result.put("message", count > 0 ? "注册成功" : "注册失败");
        return ResponseEntity.ok(result);
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> loginInfo) {
        Map<String, Object> result = new HashMap<>();
        String username = loginInfo.get("username");
        String password = loginInfo.get("password");

        User user = userService.login(username, password);
        if (user != null) {
            result.put("success", true);
            result.put("message", "登录成功");
            result.put("user", user);
            return ResponseEntity.ok(result);
        } else {
            result.put("success", false);
            result.put("message", "用户名或密码错误");
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(@PathVariable Integer id, @RequestBody User user) {
        user.setId(id);
        int resultCount = userService.update(user);
        Map<String, Object> result = new HashMap<>();
        if (resultCount > 0) {
            result.put("success", true);
            result.put("message", "修改成功");
            return ResponseEntity.ok(result);
        } else {
            result.put("success", false);
            result.put("message", "修改失败，用户不存在或数据无变化");
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Integer id) {
        int resultCount = userService.delete(id);
        Map<String, Object> result = new HashMap<>();
        if (resultCount > 0) {
            result.put("success", true);
            result.put("message", "删除成功");
            return ResponseEntity.ok(result);
        } else {
            result.put("success", false);
            result.put("message", "删除失败，用户不存在");
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * 查询所有团长地址
     */
    @GetMapping("/leaders/address")
    public ResponseEntity<List<LeaderAddress>> getAllLeaderAddresses() {
        return ResponseEntity.ok(leaderAddressMapper.findAll());
    }

    /**
     * 根据ID查询团长地址
     */
    @GetMapping("/leaders/address/{id}")
    public ResponseEntity<LeaderAddress> getLeaderAddressById(@PathVariable Integer id) {
        LeaderAddress address = leaderAddressMapper.findById(id);
        if (address == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(address);
    }

    @Autowired
    private LeaderAddressMapper leaderAddressMapper;
}