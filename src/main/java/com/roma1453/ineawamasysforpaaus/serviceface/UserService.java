package com.roma1453.ineawamasysforpaaus.serviceface;

import com.roma1453.ineawamasysforpaaus.controller.UserController;
import com.roma1453.ineawamasysforpaaus.entity.SysUser;
import org.springframework.data.domain.Page;

public interface UserService {
    SysUser login(String username, String password);
    SysUser getById(Long id);
    void changePassword(UserController.ChangePasswordReq req);
    Page<SysUser> page(String keyword, Integer pageNum, Integer pageSize);
    void create(SysUser user);
    void update(Long id, SysUser user);
    void delete(Long id);
}
