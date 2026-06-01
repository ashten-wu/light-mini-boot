package com.ash.system.util;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.asymmetric.KeyType;
import cn.hutool.crypto.asymmetric.RSA;
import com.ash.common.core.constants.CommonConstants;
import com.ash.common.core.exception.SecretKeyException;
import com.ash.common.redis.RedisCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 加密解密工具
 * @author wuzw
 * @since 2025/2/25
 */
@Component
public class CryptionUtil {
    
    @Autowired
    private RedisCache redisCache;
    
    /**
     * 构建公钥密钥串(RSA)
     * @param uuid 唯一ID
     * @return
     */
    public Map<String, String> buildRsaPublicKey(String uuid) {
        RSA rsa = SecureUtil.rsa();
        
        String publicKeyBase64 = rsa.getPublicKeyBase64(); // 公钥串
        String privateKeyBase64 = rsa.getPrivateKeyBase64(); // 私钥串
        
        Map<String, Object> keyMap = new HashMap<>();
        keyMap.put("publicKey", publicKeyBase64);
        keyMap.put("privateKey", privateKeyBase64);
        
        // 公钥存储到 redis 中
        String cryptKey = StrUtil.format(CommonConstants.LOGIN_PS_ENCRYPT_KEY, uuid);
        redisCache.setMap(cryptKey, keyMap, 3, TimeUnit.MINUTES);
        
        Map<String, String> map = new HashMap<>();
        map.put("publicKey", publicKeyBase64);
        map.put("uuid", uuid);
        
        return map;
    }
    
    /**
     * 解密(RSA)
     * @param enPassword 加密串
     * @param uuid 获取公钥时的唯一ID
     * @return
     */
    public String decryptRsaPassword(String enPassword, String uuid) {
        if (StrUtil.isBlank(uuid)) {
            throw new SecretKeyException("缺少获取密钥的唯一ID");
        }
        
        String password = enPassword;
        
        String key = StrUtil.format(CommonConstants.LOGIN_PS_ENCRYPT_KEY, uuid);
        Map<String, Object> keyMap = redisCache.getMap(key);
        if(CollectionUtil.isEmpty(keyMap)) {
            throw new SecretKeyException("密钥过期，请重新获取");
        }
        
        // 删除缓存
        redisCache.delete(key);
        
        // 获取到公钥密钥对
        String privateKey = (String) keyMap.get(CommonConstants.PRIVATE_KEY);
        String publicKey = (String) keyMap.get(CommonConstants.PUBLIC_KEY);
        
        if(StrUtil.isNotBlank(privateKey) && StrUtil.isNotBlank(publicKey)) {
            RSA rsa = SecureUtil.rsa(privateKey, publicKey); // 使用公钥密钥对声明 ras 对象
            byte[] decrypt = rsa.decrypt(enPassword, KeyType.PrivateKey); // 进行解密
            password = new String(decrypt);
        } else {
            throw new SecretKeyException("密钥错误，解密失败");
        }
        
        return password;
    }
}
