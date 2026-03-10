-- 使用指定数据库
USE lsc_test;

-- 创建用户表
DROP TABLE IF EXISTS t_user;

CREATE TABLE t_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    id_card_cipher VARCHAR(255) COMMENT '身份证号-加密列',
    id_card_plain VARCHAR(255) COMMENT '身份证号-明文列（可选，用于查询）',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_id_card_cipher (id_card_cipher),
    INDEX idx_id_card_plain (id_card_plain)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 插入测试数据
INSERT INTO t_user (username, id_card_cipher, id_card_plain, email, phone)
VALUES
    ('张三', AES_ENCRYPT('110101199001011234', '123456abc'), '110101199001011234', 'zhangsan@example.com', '13800138001'),
    ('李四', AES_ENCRYPT('110101199002021234', '123456abc'), '110101199002021234', 'lisi@example.com', '13800138002'),
    ('王五', AES_ENCRYPT('110101199003031234', '123456abc'), '110101199003031234', 'wangwu@example.com', '13800138003');

-- 查看加密后的数据（需要使用解密函数）
SELECT
    id,
    username,
    AES_DECRYPT(id_card_cipher, '123456abc') as id_card_decrypted,
    id_card_plain,
    email,
    phone,
    create_time
FROM t_user;

-- 创建用户信息表（JSON字段加密示例）
DROP TABLE IF EXISTS t_user_info;

CREATE TABLE t_user_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    info_json_cipher TEXT COMMENT 'JSON信息-加密列（包含idCard等敏感信息）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户信息表（JSON加密）';

-- 插入测试数据（明文数据，实际使用时通过ShardingSphere自动加密）
-- 注意：这里的info_json_cipher列存储的是加密后的JSON数据
INSERT INTO t_user_info (username, info_json_cipher)
VALUES
    ('张三', '{"name":"张三","age":25,"phone":"13800138001","encrypted_idCard":"AES_ENCRYPTED_VALUE_HERE"}'),
    ('李四', '{"name":"李四","age":30,"phone":"13800138002","encrypted_idCard":"AES_ENCRYPTED_VALUE_HERE"}'),
    ('王五', '{"name":"王五","age":28,"phone":"13800138003","encrypted_idCard":"AES_ENCRYPTED_VALUE_HERE"}');

-- 查看加密后的JSON数据
SELECT id, username, info_json_cipher FROM t_user_info;