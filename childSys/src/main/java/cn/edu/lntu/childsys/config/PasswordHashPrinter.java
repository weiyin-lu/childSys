package cn.edu.lntu.childsys.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 密码哈希生成器
 * 启动时打印测试密码的BCrypt哈希值
 */
@Component
public class PasswordHashPrinter implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        System.out.println("\n========================================");
        System.out.println("BCrypt Password Hashes (for data.sql):");
        System.out.println("========================================");
        System.out.println("admin123: " + encoder.encode("admin123"));
        System.out.println("123456: " + encoder.encode("123456"));
        System.out.println("========================================\n");
    }
}
