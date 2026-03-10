package com.example.shardingsphere.encrypt;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.shardingsphere.encrypt.spi.EncryptAlgorithm;
import org.apache.shardingsphere.encrypt.spi.EncryptAlgorithmMetaData;
import org.apache.shardingsphere.infra.algorithm.core.config.AlgorithmConfiguration;
import org.apache.shardingsphere.infra.algorithm.core.context.AlgorithmSQLContext;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.Properties;

public class JsonFieldEncryptAlgorithm implements EncryptAlgorithm {

    private static final String AES_ALGORITHM = "AES/ECB/PKCS5Padding";
    private byte[] aesKey;
    private String encryptField;
    private Properties props;

    private final EncryptAlgorithmMetaData metaData = new EncryptAlgorithmMetaData(true, true, false);


    /**
     * 初始化配置属性。
     * @param props 配置属性对象
     */
    @Override
    public void init(Properties props) {
        this.props = props;
        String property = props.getProperty("aes-key-value");
        this.aesKey = Arrays.copyOf(property.getBytes(StandardCharsets.UTF_8), 16);
        this.encryptField = props.getProperty("encrypt-field");
    }


    @Override
    public Object encrypt(Object plainValue, AlgorithmSQLContext algorithmSQLContext) {
        if (plainValue == null) {
            return null;
        }

        try {
            Object parsed = JSON.parse(String.valueOf(plainValue));
            Object result = encryptRecursive(parsed);
            return JSON.toJSONString(result);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("JSON字段加密失败", e);
        }
    }

    private Object encryptRecursive(Object obj) throws Exception {
        if (obj instanceof JSONObject) {
            JSONObject jsonObject = (JSONObject) obj;
            JSONObject result = new JSONObject();
            
            for (String key : jsonObject.keySet()) {
                Object value = jsonObject.get(key);

                // 仅加密指定字段，其他字段保持不变
                if (key.equals(encryptField)) {
                    String encryptedValue = aesEncrypt(String.valueOf(value));
                    result.put(key, encryptedValue);
                } else {
                    result.put(key, encryptRecursive(value));
                }
            }
            return result;
        } else if (obj instanceof com.alibaba.fastjson.JSONArray) {
            com.alibaba.fastjson.JSONArray array = (com.alibaba.fastjson.JSONArray) obj;
            com.alibaba.fastjson.JSONArray result = new com.alibaba.fastjson.JSONArray();
            
            for (Object item : array) {
                result.add(encryptRecursive(item));
            }
            
            return result;
        } else {
            return obj;
        }
    }

    @Override
    public Object decrypt(Object cipherValue, AlgorithmSQLContext algorithmSQLContext) {
        if (cipherValue == null) {
            return null;
        }

        try {
            Object parsed = JSON.parse(String.valueOf(cipherValue));
            Object result = decryptRecursive(parsed);
            return JSON.toJSONString(result);
        } catch (Exception e) {
            throw new RuntimeException("JSON字段解密失败", e);
        }
    }

    private Object decryptRecursive(Object obj) throws Exception {
        if (obj instanceof JSONObject) {
            JSONObject jsonObject = (JSONObject) obj;
            JSONObject result = new JSONObject();
            
            for (String key : jsonObject.keySet()) {
                Object value = jsonObject.get(key);
                
                if (key.equals(encryptField)) {
                    String decryptedValue = aesDecrypt(String.valueOf(value));
                    result.put(key, decryptedValue);
                } else {
                    result.put(key, decryptRecursive(value));
                }
            }
            
            return result;
        } else if (obj instanceof com.alibaba.fastjson.JSONArray) {
            com.alibaba.fastjson.JSONArray array = (com.alibaba.fastjson.JSONArray) obj;
            com.alibaba.fastjson.JSONArray result = new com.alibaba.fastjson.JSONArray();
            
            for (Object item : array) {
                result.add(decryptRecursive(item));
            }
            
            return result;
        } else {
            return obj;
        }
    }

    @Override
    public EncryptAlgorithmMetaData getMetaData() {
        return this.metaData;
    }

    @Override
    public AlgorithmConfiguration toConfiguration() {
        return new AlgorithmConfiguration(getType(), this.props);
    }

    private String aesEncrypt(String plainText) throws Exception {
        SecretKeySpec secretKey = new SecretKeySpec(aesKey, "AES");
        Cipher cipher = Cipher.getInstance(AES_ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(encrypted);
    }

    private String aesDecrypt(String cipherText) throws Exception {
        SecretKeySpec secretKey = new SecretKeySpec(aesKey, "AES");
        Cipher cipher = Cipher.getInstance(AES_ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        byte[] decoded = Base64.getDecoder().decode(cipherText);
        byte[] decrypted = cipher.doFinal(decoded);
        return new String(decrypted, StandardCharsets.UTF_8);
    }

    @Override
    public String getType() {
        return "JSON_FIELD";
    }
}