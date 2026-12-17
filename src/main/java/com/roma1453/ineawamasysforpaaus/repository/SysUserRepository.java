package com.roma1453.ineawamasysforpaaus.repository;

import com.roma1453.ineawamasysforpaaus.entity.SysUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SysUserRepository extends JpaRepository<SysUser, Long> {

    /** 根据用户名查询用户（登录时使用） */
    Optional<SysUser> findByUsername(String username);
}
