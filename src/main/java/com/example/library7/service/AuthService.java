package com.example.library7.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.library7.common.BizException;
import com.example.library7.common.LibraryConstants;
import com.example.library7.common.LoginUser;
import com.example.library7.common.UserContext;
import com.example.library7.dto.RegisterRequest;
import com.example.library7.entity.Admin;
import com.example.library7.entity.Reader;
import com.example.library7.mapper.AdminMapper;
import com.example.library7.mapper.ReaderMapper;
import com.example.library7.util.JwtUtil;
import com.example.library7.vo.LoginResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

/**
 * 认证服务：负责登录签发 JWT、读者注册与角色校验。
 *
 * @author 169Java
 * @date 2026-12-02
 */
@Service
public class AuthService {

    public static final String SESSION_KEY = "loginUser";

    private final AdminMapper adminMapper;
    private final ReaderMapper readerMapper;
    private final JwtUtil jwtUtil;

    public AuthService(AdminMapper adminMapper, ReaderMapper readerMapper, JwtUtil jwtUtil) {
        this.adminMapper = adminMapper;
        this.readerMapper = readerMapper;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 登录并签发 JWT：先查管理员，再查读者，角色写入令牌用于后续接口鉴权。
     *
     * @param username 账号
     * @param password 密码（课程演示使用明文比对）
     * @return 登录响应，包含 token 与用户信息
     * @throws BizException 账号密码错误或读者被禁用时抛出
     */
    public LoginResponse login(String username, String password) {
        Admin admin = adminMapper.selectOne(
                new LambdaQueryWrapper<Admin>().eq(Admin::getUsername, username));
        if (admin != null) {
            if (!admin.getPassword().equals(password)) {
                throw new BizException(401, "账号或密码错误");
            }
            LoginUser user = new LoginUser(admin.getId(), admin.getUsername(),
                    admin.getName(), LibraryConstants.ROLE_ADMIN);
            return buildLoginResponse(user);
        }

        Reader reader = readerMapper.selectOne(
                new LambdaQueryWrapper<Reader>().eq(Reader::getUsername, username));
        if (reader == null || !reader.getPassword().equals(password)) {
            throw new BizException(401, "账号或密码错误");
        }
        if (reader.getStatus() == null || reader.getStatus() != 1) {
            throw new BizException(403, "该读者账号已被禁用，请联系管理员");
        }
        LoginUser user = new LoginUser(reader.getId(), reader.getUsername(),
                reader.getName(), LibraryConstants.ROLE_READER);
        return buildLoginResponse(user);
    }

    private LoginResponse buildLoginResponse(LoginUser user) {
        String token = jwtUtil.generateToken(user);
        return new LoginResponse(token, jwtUtil.getExpireSeconds(), user);
    }

    /**
     * 读者注册。
     *
     * @param request 注册参数
     * @throws BizException 账号已存在时抛出 409
     */
    public void register(RegisterRequest request) {
        boolean exists = readerMapper.selectCount(
                new LambdaQueryWrapper<Reader>().eq(Reader::getUsername, request.getUsername().trim())) > 0
                || adminMapper.selectCount(
                new LambdaQueryWrapper<Admin>().eq(Admin::getUsername, request.getUsername().trim())) > 0;
        if (exists) {
            throw new BizException(409, "该账号已被使用，请更换账号");
        }

        Reader reader = new Reader();
        reader.setUsername(request.getUsername().trim());
        reader.setPassword(request.getPassword());
        reader.setName(request.getName().trim());
        reader.setPhone(request.getPhone());
        reader.setEmail(request.getEmail());
        reader.setStatus(1);
        readerMapper.insert(reader);
    }

    /**
     * 获取当前登录用户：优先读取 JWT 上下文，兼容页面会话。
     *
     * @param request 当前请求
     * @return 登录用户，未登录返回 null
     */
    public LoginUser current(HttpServletRequest request) {
        LoginUser user = UserContext.get();
        if (user != null) {
            return user;
        }
        HttpSession session = request.getSession(false);
        return session == null ? null : (LoginUser) session.getAttribute(SESSION_KEY);
    }

    /**
     * 要求已登录。
     *
     * @param request 当前请求
     * @return 登录用户
     * @throws BizException 未登录时抛出 401
     */
    public LoginUser requireLogin(HttpServletRequest request) {
        LoginUser user = current(request);
        if (user == null) {
            throw new BizException(401, "请先登录");
        }
        return user;
    }

    /**
     * 要求读者角色。
     *
     * @param request 当前请求
     * @return 登录用户
     * @throws BizException 未登录 401 或角色不符 403
     */
    public LoginUser requireReader(HttpServletRequest request) {
        LoginUser user = requireLogin(request);
        if (!LibraryConstants.ROLE_READER.equals(user.getRole())) {
            throw new BizException(403, "仅读者可以执行该操作");
        }
        return user;
    }

    /**
     * 要求管理员角色。
     *
     * @param request 当前请求
     * @return 登录用户
     * @throws BizException 未登录 401 或角色不符 403
     */
    public LoginUser requireAdmin(HttpServletRequest request) {
        LoginUser user = requireLogin(request);
        if (!LibraryConstants.ROLE_ADMIN.equals(user.getRole())) {
            throw new BizException(403, "仅管理员可以执行该操作");
        }
        return user;
    }

    /**
     * 退出登录：清理会话与线程上下文，JWT 由前端删除。
     *
     * @param request 当前请求
     */
    public void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        UserContext.clear();
    }
}
