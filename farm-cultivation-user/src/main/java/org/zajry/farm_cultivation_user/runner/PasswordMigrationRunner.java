package org.zajry.farm_cultivation_user.runner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.zajry.farm_cultivation_user.domain.SysUser;
import org.zajry.farm_cultivation_user.mapper.SysUserMapper;

import java.util.List;

/**
 * 首次启动时自动将数据库中明文密码加密为 BCrypt
 */
@Component
public class PasswordMigrationRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(PasswordMigrationRunner.class);
    private static final String BCRYPT_PREFIX = "$2";

    @Autowired
    private SysUserMapper userMapper;

    @Override
    public void run(String... args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        SysUser query = new SysUser();
        List<SysUser> users = userMapper.selectUserList(query);

        int migrated = 0;
        for (SysUser user : users) {
            String pwd = user.getPassword();
            if (pwd != null && !pwd.startsWith(BCRYPT_PREFIX)) {
                user.setPassword(encoder.encode(pwd));
                userMapper.updateUser(user);
                migrated++;
            }
        }
        if (migrated > 0) {
            log.info("密码迁移完成，已加密 {} 个用户的密码", migrated);
        }
    }
}
