package com.kindergarten.common.utils;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.util.IdUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

@Component
public class CaptchaUtils {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private static final int CAPTCHA_WIDTH = 130;
    private static final int CAPTCHA_HEIGHT = 42;
    private static final int CODE_LENGTH = 4;
    private static final long EXPIRE_TIME = 5;
    private static final String CAPTCHA_PREFIX = "captcha:";

    public CaptchaResult generateCaptcha() {
        LineCaptcha captcha = CaptchaUtil.createLineCaptcha(CAPTCHA_WIDTH, CAPTCHA_HEIGHT, CODE_LENGTH, 50);

        String captchaKey = IdUtil.fastSimpleUUID();
        String captchaCode = captcha.getCode().toLowerCase();

        System.out.println("[Captcha] 1. 生成验证码 - Key: " + captchaKey + ", Code: " + captchaCode);

        String imageBase64 = captcha.getImageBase64Data();
        String codeAfterImage = captcha.getCode().toLowerCase();

        System.out.println("[Captcha] 2. 获取图片后 - Code: " + codeAfterImage);
        System.out.println("[Captcha] 3. Code是否变化: " + (!captchaCode.equals(codeAfterImage) ? "!!! 变化了 !!!" : "一致"));

        redisTemplate.opsForValue().set(CAPTCHA_PREFIX + captchaKey, captchaCode, EXPIRE_TIME, TimeUnit.MINUTES);

        return new CaptchaResult(captchaKey, imageBase64, captchaCode);
    }

    public boolean verifyCaptcha(String captchaKey, String inputCode) {
        if (captchaKey == null || inputCode == null) {
            System.err.println("[Captcha] 验证失败: 参数为空");
            return false;
        }

        String fullKey = CAPTCHA_PREFIX + captchaKey;
        System.out.println("[Captcha] 验证验证码 - Key: " + fullKey + ", Input: " + inputCode);

        String storedCode = redisTemplate.opsForValue().get(fullKey);
        System.out.println("[Captcha] Redis中存储的值: " + storedCode);

        if (storedCode == null) {
            System.err.println("[Captcha] 验证失败: Redis中未找到验证码");
            return false;
        }

        boolean result = storedCode.equalsIgnoreCase(inputCode);
        System.out.println("[Captcha] 验证结果: " + result);

        redisTemplate.delete(fullKey);

        return result;
    }

    public static class CaptchaResult {
        private String captchaKey;
        private String captchaImageBase64;
        private String captchaCode;

        public CaptchaResult(String captchaKey, String captchaImageBase64, String captchaCode) {
            this.captchaKey = captchaKey;
            this.captchaImageBase64 = captchaImageBase64;
            this.captchaCode = captchaCode;
        }

        public String getCaptchaKey() {
            return captchaKey;
        }

        public void setCaptchaKey(String captchaKey) {
            this.captchaKey = captchaKey;
        }

        public String getCaptchaImageBase64() {
            return captchaImageBase64;
        }

        public void setCaptchaImageBase64(String captchaImageBase64) {
            this.captchaImageBase64 = captchaImageBase64;
        }

        public String getCaptchaCode() {
            return captchaCode;
        }

        public void setCaptchaCode(String captchaCode) {
            this.captchaCode = captchaCode;
        }
    }
}
