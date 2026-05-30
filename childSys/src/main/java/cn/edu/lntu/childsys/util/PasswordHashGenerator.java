package cn.edu.lntu.childsys.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码哈希生成工具（仅用于生成测试数据）
 * 运行方式: java -cp build/classes/java/main;<gradle_cache_path> cn.edu.lntu.childsys.util.PasswordHashGenerator
 */
public class PasswordHashGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // 生成密码哈希
        String admin123Hash = encoder.encode("admin123");
        String password123456Hash = encoder.encode("123456");
        
        System.out.println("=== BCrypt Password Hashes ===");
        System.out.println("admin123: " + admin123Hash);
        System.out.println("123456: " + password123456Hash);
        
        // 验证哈希是否正确
        System.out.println("\n=== Verification ===");
        System.out.println("admin123 matches: " + encoder.matches("admin123", admin123Hash));
        System.out.println("123456 matches: " + encoder.matches("123456", password123456Hash));
    }
}
