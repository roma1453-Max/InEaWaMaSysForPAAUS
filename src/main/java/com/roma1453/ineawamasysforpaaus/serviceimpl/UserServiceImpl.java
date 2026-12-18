package com.roma1453.ineawamasysforpaaus.serviceimpl;

import com.roma1453.ineawamasysforpaaus.common.exception.CustomException;
import com.roma1453.ineawamasysforpaaus.common.result.ResultCode;
import com.roma1453.ineawamasysforpaaus.dto.req.ChangePasswordReq;
import com.roma1453.ineawamasysforpaaus.entity.SysUser;
import com.roma1453.ineawamasysforpaaus.repository.SysUserRepository;
import com.roma1453.ineawamasysforpaaus.serviceface.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final SysUserRepository sysUserRepository;

    @Override
    public SysUser login(String username, String password) {
        SysUser user = sysUserRepository.findByUsername(username)
                .orElseThrow(() -> new CustomException(ResultCode.USER_PASSWORD_ERROR));

        // 实际生产环境需使用 BCrypt 加密比对
        if (!user.getPassword().equals(password)) {
            throw new CustomException(ResultCode.USER_PASSWORD_ERROR);
        }

        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new CustomException(ResultCode.USER_DISABLED);
        }

        return user;
    }

    @Override
    public SysUser getById(Long id) {
        return sysUserRepository.findById(id)
                .orElseThrow(() -> new CustomException(ResultCode.USER_NOT_FOUND));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(ChangePasswordReq req) {
        SysUser user = getById(req.getUserId());

        if (!user.getPassword().equals(req.getOldPassword())) {
            throw new CustomException(ResultCode.OPERATION_FAILED, "原密码错误");
        }

        if (req.getOldPassword().equals(req.getNewPassword())) {
            throw new CustomException(ResultCode.OPERATION_FAILED, "新密码不能与原密码相同");
        }

        user.setPassword(req.getNewPassword());
        sysUserRepository.save(user);
    }

    @Override
    public Page<SysUser> page(String keyword, Integer pageNum, Integer pageSize) {
        // 分页查询，实际应使用 Specification 模糊匹配 username 或 realName
        return sysUserRepository.findAll(PageRequest.of(pageNum - 1, pageSize));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(SysUser user) {
        if (sysUserRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new CustomException(ResultCode.DATA_ALREADY_EXISTS, "用户名已存在");
        }
        sysUserRepository.save(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, SysUser user) {
        SysUser exist = getById(id);
        exist.setRealName(user.getRealName());
        exist.setRole(user.getRole());
        exist.setStatus(user.getStatus());
        sysUserRepository.save(exist);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        sysUserRepository.deleteById(id);
    }
}
