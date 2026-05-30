package cn.edu.lntu.childsys.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.FileCopyUtils;

import java.nio.charset.StandardCharsets;

/**
 * 数据库初始化器
 * 项目启动时自动创建数据库表结构和初始数据
 */
@Component
@Slf4j
public class DatabaseInitializer implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        log.info("开始初始化数据库...");
        
        try {
            // 检查数据库是否已初始化（通过检查sys_user表是否存在）
            boolean initialized = checkDatabaseInitialized();
            
            if (!initialized) {
                log.info("数据库未初始化，开始执行初始化脚本...");
                executeSchemaScript();
                executeDataScript();
                log.info("数据库初始化完成！");
            } else {
                log.info("数据库已初始化，跳过初始化步骤");
            }
            
            // 始终执行数据库迁移（新增列等）
            executeMigration();
        } catch (Exception e) {
            log.error("数据库初始化失败", e);
            throw e;
        }
    }

    /**
     * 检查数据库是否已初始化（检查sys_user表是否有数据）
     */
    private boolean checkDatabaseInitialized() {
        try {
            // 先检查表是否存在
            Integer tableCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sqlite_master WHERE type='table' AND name='sys_user'", 
                Integer.class
            );
            if (tableCount == null || tableCount == 0) {
                log.info("sys_user表不存在，需要初始化");
                return false;
            }
            
            // 表存在，检查是否有数据
            Integer dataCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sys_user", 
                Integer.class
            );
            if (dataCount == null || dataCount == 0) {
                log.info("sys_user表无数据，需要导入测试数据");
                return false;
            }
            
            return true;
        } catch (Exception e) {
            log.info("数据库检查异常，需要初始化: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 执行数据库结构脚本
     */
    private void executeSchemaScript() throws Exception {
        log.info("执行数据库结构脚本...");
        Resource resource = new ClassPathResource("db/schema.sql");
        String sql = new String(FileCopyUtils.copyToByteArray(resource.getInputStream()), StandardCharsets.UTF_8);
        
        // 按分号分割SQL语句并执行
        String[] statements = sql.split(";");
        for (String statement : statements) {
            String trimmed = statement.trim();
            if (!trimmed.isEmpty()) {
                try {
                    jdbcTemplate.execute(trimmed);
                } catch (Exception e) {
                    // 忽略已存在的错误（如表已存在）
                    if (!e.getMessage().contains("already exists")) {
                        log.warn("执行SQL语句失败: {}", e.getMessage());
                    }
                }
            }
        }
        log.info("数据库结构创建完成");
    }

    /**
     * 执行测试数据脚本
     */
    private void executeDataScript() throws Exception {
        log.info("执行测试数据脚本...");
        Resource resource = new ClassPathResource("db/data.sql");
        if (!resource.exists()) {
            log.warn("测试数据脚本不存在，跳过");
            return;
        }
        
        String sql = new String(FileCopyUtils.copyToByteArray(resource.getInputStream()), StandardCharsets.UTF_8);
        
        // 按行处理，过滤注释后合并成完整SQL语句
        String[] lines = sql.split("\n");
        StringBuilder currentStatement = new StringBuilder();
        int successCount = 0;
        int failCount = 0;
        
        for (String line : lines) {
            String trimmedLine = line.trim();
            // 跳过空行和注释
            if (trimmedLine.isEmpty() || trimmedLine.startsWith("--")) {
                continue;
            }
            
            currentStatement.append(" ").append(trimmedLine);
            
            // 检查是否语句结束
            if (trimmedLine.endsWith(";")) {
                String statement = currentStatement.toString().trim();
                // 移除末尾分号
                if (statement.endsWith(";")) {
                    statement = statement.substring(0, statement.length() - 1).trim();
                }
                
                if (!statement.isEmpty()) {
                    try {
                        jdbcTemplate.execute(statement);
                        successCount++;
                    } catch (Exception e) {
                        log.warn("执行数据SQL失败: {}", e.getMessage());
                        failCount++;
                    }
                }
                currentStatement = new StringBuilder();
            }
        }
        
        // 处理最后一条没有分号的语句
        String lastStatement = currentStatement.toString().trim();
        if (!lastStatement.isEmpty()) {
            try {
                jdbcTemplate.execute(lastStatement);
                successCount++;
            } catch (Exception e) {
                log.warn("执行数据SQL失败: {}", e.getMessage());
                failCount++;
            }
        }
        
        log.info("测试数据导入完成，成功: {} 条，失败: {} 条", successCount, failCount);
    }

    /**
     * 执行数据库迁移（新增列等），兼容已有数据库
     */
    private void executeMigration() {
        log.info("执行数据库迁移...");
        
        // course 表增加 duration 列
        try {
            jdbcTemplate.execute("ALTER TABLE course ADD COLUMN duration INTEGER DEFAULT 60");
            log.info("course.duration 列添加成功");
        } catch (Exception e) {
            // 列已存在或其他错误，忽略
            log.info("course.duration 列已存在，跳过");
        }
    }
}
