# ShardingSphere 数据加密示例项目

## 项目介绍

本项目演示了如何使用 Spring Boot + MyBatis-Plus 集成 ShardingSphere 实现对 MySQL 数据库中身份证字段的加密存储。

## 技术栈

- Spring Boot 2.7.18
- MyBatis-Plus 3.5.3.1
- ShardingSphere-JDBC 5.3.2
- MySQL 8.0
- Druid 1.2.18
- Lombok

## 项目结构

```
src/main/java/com/example/shardingsphere/
├── controller/       # 控制层
├── service/          # 服务层
├── mapper/           # 数据访问层
├── entity/           # 实体类
└── ShardingSphereEncryptApplication.java  # 启动类

src/main/resources/
├── sql/             # SQL脚本
│   └── init.sql     # 数据库初始化脚本
└── application.yml  # 配置文件
```

## 快速开始

### 1. 初始化数据库

执行 `src/main/resources/sql/init.sql` 脚本创建数据库和表：

```bash
mysql -u root -p < src/main/resources/sql/init.sql
```

或手动在 MySQL 中执行该脚本。

### 2. 修改配置

根据实际情况修改 `application.yml` 中的数据库连接信息：

```yaml
spring:
  shardingsphere:
    datasource:
      ds0:
        url: jdbc:mysql://localhost:3306/shardingsphere_encrypt?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false
        username: root
        password: root
```

### 3. 启动项目

```bash
mvn spring-boot:run
```

或直接运行 `ShardingSphereEncryptApplication` 的 `main` 方法。

## 核心功能

### 数据加密配置

ShardingSphere 通过配置文件实现了对 `id_card` 字段的自动加密：

- **加密列（cipher-column）**: `id_card_cipher` - 存储加密后的数据
- **明文列（plain-column）**: `id_card_plain` - 存储明文数据（可选，用于查询）
- **加密算法**: AES
- **密钥**: 123456abc

### 工作原理

1. **写入数据时**: ShardingSphere 自动将 `id_card` 字段的值加密后存储到 `id_card_cipher` 列
2. **读取数据时**: ShardingSphere 自动解密 `id_card_cipher` 列的数据，返回给业务层
3. **查询时**: 可以使用明文列进行查询，ShardingSphere 会自动处理

### API 接口

#### 添加用户

```bash
POST http://localhost:8080/user/add
Content-Type: application/json

{
  "username": "赵六",
  "idCard": "110101199004041234",
  "email": "zhaoliu@example.com",
  "phone": "13800138004"
}
```

#### 查询所有用户

```bash
GET http://localhost:8080/user/list
```

#### 根据ID查询用户

```bash
GET http://localhost:8080/user/get/1
```

#### 根据身份证号查询用户

```bash
GET http://localhost:8080/user/search?idCard=110101199001011234
```

## 加密验证

### 查看数据库中的加密数据

直接查询数据库，可以看到 `id_card_cipher` 列存储的是加密数据：

```sql
SELECT id, username, id_card_cipher, id_card_plain FROM t_user;
```

### 查看解密后的数据

使用 MySQL 的 AES_DECRYPT 函数解密：

```sql
SELECT
    id,
    username,
    AES_DECRYPT(id_card_cipher, '123456abc') as id_card_decrypted,
    id_card_plain
FROM t_user;
```

## 注意事项

1. **密钥安全**: 生产环境请使用更安全的密钥，不要将密钥硬编码在配置文件中
2. **密钥长度**: AES 加密密钥建议使用 16、24 或 32 位
3. **加密算法**: 根据实际需求选择合适的加密算法（AES、MD5 等）
4. **性能影响**: 加密/解密操作会带来一定的性能损耗
5. **数据迁移**: 如果是对现有表进行加密改造，需要进行数据迁移

## 测试示例

使用 curl 测试接口：

```bash
# 添加用户
curl -X POST http://localhost:8080/user/add \
  -H "Content-Type: application/json" \
  -d '{"username":"测试用户","idCard":"123456789012345678","email":"test@example.com","phone":"13900139000"}'

# 查询所有用户
curl http://localhost:8080/user/list

# 根据ID查询
curl http://localhost:8080/user/get/1

# 根据身份证查询
curl "http://localhost:8080/user/search?idCard=110101199001011234"
```

## 扩展功能

1. 可以添加更多的加密字段
2. 实现自定义加密算法
3. 集成分库分表功能
4. 添加数据脱敏功能

## 参考资料

- [ShardingSphere 官方文档](https://shardingsphere.apache.org/document/current/cn/overview/)
- [MyBatis-Plus 官方文档](https://baomidou.com/)
- [Spring Boot 官方文档](https://spring.io/projects/spring-boot)