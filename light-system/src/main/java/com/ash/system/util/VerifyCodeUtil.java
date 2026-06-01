package com.ash.system.util;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.ash.common.core.constants.CommonConstants;
import com.ash.common.core.exception.CheckCodeException;
import com.ash.common.core.util.CaptchaUtil;
import com.ash.common.redis.RedisCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 验证码工具
 * @author wuzw
 * @since 2024/12/30
 */
@Component
public class VerifyCodeUtil {

    @Autowired
    private RedisCache redisCache;

    /**
     * 构建验证码
     * @param uuid 唯一ID
     * @return
     */
    public Map<String, String> buildVerifyCode(String uuid) {
        CaptchaUtil captchaUtil = new CaptchaUtil();

        //得到缓冲区
        BufferedImage image = captchaUtil.getImage();
        String imgBase64 = CaptchaUtil.getBase64(image);

        //得到真实验证码
        String code = captchaUtil.getCode();

        // 验证码存储到缓存中
        String key = StrUtil.format(CommonConstants.LOGIN_CODE_CACHE_FORMAT, uuid);
        redisCache.set(key, code, 3, TimeUnit.MINUTES);

        Map<String, String> map = new HashMap<>();
        map.put("code", code);
        map.put("image", imgBase64);
        return map;
    }

    /**
     * 校验验证码
     * @param uuid 唯一ID
     * @param nowCode 当前验证码
     */
    public void checkVerifyCode(String uuid, String nowCode) {
        Assert.notBlank(uuid, "唯一id不能为空");
        Assert.notBlank(nowCode, "验证码不能为空");

        // 通过 uuid 从缓存中拿出验证码进行校验
        String key = StrUtil.format(CommonConstants.LOGIN_CODE_CACHE_FORMAT, uuid);
        String cacheCode = (String) redisCache.get(key); // 取出缓存
        redisCache.delete(key); // 删除缓存

        if(StrUtil.isBlank(cacheCode)) {
            throw new CheckCodeException("验证码已过期");
        }

        if(!StrUtil.equals(cacheCode, nowCode)) {
            throw new CheckCodeException("验证码错误");
        }
    }
}
