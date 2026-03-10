# 一、产品需求文档 (PRD)：数据存储加密与界面脱敏

## 1. 文档背景与目标
随着系统安全合规要求的提升，为了保障用户的个人隐私及敏感信息（如身份证号等）的安全，系统需要对存储在数据库中的敏感数据进行加密保护，避免因数据库泄露导致数据明文暴露。同时，对于在门户界面（Portal）显示的数据，也需要进行加密回显（数据脱敏），防止截屏或接口抓包导致敏感信息大规模泄露。

## 2. 需求详情

### 2.1 MySQL 中单个列加密 (GEM中)
*   **需求描述**：对于 MySQL 表中独立的敏感字段（如 `` 表的 `` 包内容字段），在数据落盘入库前自动加密，存储为密文；在查询时自动解密，返回明文给后端业务系统。
*   **业务要求**：对业务应用层代码（Controller/Service/Mapper）透明，即业务代码中该字段仍然按明文进行读写操作。
*   **加密算法**：采用对称加密算法（如 AES）。

### 2.2 MySQL 中 JSON 类型字段中的指定 Key 加密 (dp-eim, dp-portal中)
*   **需求描述**：部分业务数据以 JSON 格式存储在单一字段中（如 `package_info` 表的 `package_content` 字段）(`tbl_eim_business_log`中的 `request_content`字段)。要求能够对 JSON 对象内指定的 Key（例如 `activationCode`）对应的 Value 进行加密，而 JSON 内的其他层级与字段保留明文。
*   **业务要求**：同样的，加解密过程对业务逻辑透明。查询时，数据库返回密文 JSON，中间件需拦截并解析 JSON，将其中的加密 Key 还原为明文 JSON。

### 2.3 接口返回 Portal 界面字段加密回显（数据脱敏）
*   **需求描述**：后端接口返回给前端门户（Portal）界面的敏感字段，不能直接展示明文，需要进行规则脱敏（如隐藏中间几位字符）。
*   **脱敏规则（示例）**：
    *   激活码（`activationCode`）：保留前4位和后4位，中间替换为星号（例：`1301***********1234`）。
*   **业务要求**：只在接口 JSON 序列化返回前端时进行脱敏，不在数据库存储或内部业务流转时丢失原始数据。

---

# 二、技术架构与实现文档

## 1. 整体技术选型
本项目核心依赖为 **Spring Boot 3.x** + **MyBatis-Plus**，并引入 **Apache ShardingSphere-JDBC 5.x** 作为数据安全中间件。
*   **列级加密与JSON内加密**：由 ShardingSphere 的 **Data Encryption（数据加密）** 模块实现。
*   **Portal 界面脱敏回显**：推荐在 Spring Boot Web 层通过全局 **Jackson / FastJSON 序列化器**进行脱敏。


## 2. 核心加密规则方案设计

基于项目中的 `sharding.yaml` 与代码实现，具体实现策略如下：

### 2.1 单列加密实现 (Standard Column Encryption)
使用 ShardingSphere 内置的 **AES** 加密算法。
*   **配置方式**：在 `sharding.yaml` 中配置 `tables.t_user.columns.id_card` 绑定 `id_card_encryptor`。
*   **参数项**：提供 `aes-key-value` 做为主密钥，内部进行 AES 对称加解密。

### 2.2 JSON 指定 Key 加密算法设计 (Custom SPI Algorithm)
由于 ShardingSphere 官方未提供“仅加密 JSON 内部某一个 Key”的算法，项目中通过实现 ShardingSphere SPI 扩展接口 `EncryptAlgorithm`，自定义了 `JSON_FIELD` 算法（即代码中的 `JsonFieldEncryptAlgorithm`）。

**JSON 算法处理流程图**：
```mermaid
flowchart TD
    Start([接收到 SQL 参数 / ResultSet]) --> IsNull{值为 Null?}
    IsNull -- Yes --> ReturnNull[返回 Null]
    IsNull -- No --> Parse[FastJSON 解析为 JSONObject/JSONArray]
    Parse --> Recursion[递归遍历 JSON 节点]
    Recursion --> CheckNode{节点 Key \n== encryptField?}
    CheckNode -- Yes --> AESEncrypt[对 Value 进行 AES 加密 / 解密]
    CheckNode -- No --> RecursionNext[继续递归子节点]
    AESEncrypt --> UpdateTree[更新 JSON 树]
    RecursionNext --> UpdateTree
    UpdateTree --> ToString[转为 JSON 字符串并返回]
    ToString --> End([完成加解密])
```

### 2.3 界面脱敏回显技术方案

针对第三点需求，建议结合 Spring Boot 及目前生态有两种常见方案，由于数据库解密出来的数据在业务层依然可能用于判定，脱敏应该处于**最后一道关卡（序列化层）**。

**方案推荐：使用 Jackson 自定义序列化器脱敏（对业务入侵最小）**

1.  **定义脱敏注解**：
    ```java
    @Retention(RetentionType.FIELD)
    @Target(ElementType.FIELD)
    @JacksonAnnotationsInside
    @JsonSerialize(using = MaskSerializer.class)
    public @interface DataMasking {
        MaskType type(); // 枚举如：ID_CARD, PHONE
    }
    ```
2.  **序列化逻辑 `MaskSerializer`**：
    实现 `JsonSerializer<String>`，在 `serialize` 方法中识别脱敏类型并利用正则替换中间的字符。
3.  **应用在 Entity 或 DTO 层面**：
    ```java
    @Data
    public class UserDTO {
        private String username;
        
        @DataMasking(type = MaskType.ID_CARD)
        private String idCard; // 在接口层返回Portal时自动转为 1301********1234
    }
    ```
    
## 4. 总结与注意事项
1.  **秘钥安全**：`sharding.yaml` 中的 `aes-key-value` 属于高敏数据，生产环境切勿明文写在代码库中，建议通过环境变量获取或接入 KMS (密钥管理系统)。
2.  **JSON字段查询限制**：对于 `info_json` 内部被加密的 `idCard`，原生的 MySQL `JSON_EXTRACT()` 或者 `->` 操作符将无法进行模糊查询及等值查询。若业务要求必须按 JSON 里的该字段进行检索，需要在应用层先加密该条件，或者考虑将此字段提取出独立列。
3.  **SPI 注册**：`JsonFieldEncryptAlgorithm` 属于扩展，请务必保证在项目的 `src/main/resources/META-INF/services/org.apache.shardingsphere.encrypt.spi.EncryptAlgorithm` 文件中完成全限定类名注册，否则中间件无法加载该算法。