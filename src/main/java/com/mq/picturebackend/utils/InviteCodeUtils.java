package com.mq.picturebackend.utils;

import cn.hutool.core.util.RandomUtil;

/**
 * ClassName：InviteCodeUtils
 * Package:com.mq.picturebackend.utils
 * Description: 邀请码工具类
 * Author：MQQQ
 *
 * @Create:2025/3/30 - 10:00
 * @Version:v1.0
 */
public class InviteCodeUtils {

    /**
     * 邀请码字符集（去除容易混淆的字符：0、O、I、1、l）
     */
    private static final String BASE_CHAR = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";

    /**
     * 邀请码长度
     */
    private static final int CODE_LENGTH = 6;

    /**
     * 生成6位随机邀请码
     *
     * @return 6位邀请码
     */
    public static String generateInviteCode() {
        return RandomUtil.randomString(BASE_CHAR, CODE_LENGTH);
    }

    /**
     * 根据用户ID生成邀请码（确保分布均匀）
     *
     * @param userId 用户ID
     * @return 6位邀请码
     */
    public static String generateInviteCodeByUserId(Long userId) {
        if (userId == null) {
            return generateInviteCode();
        }
        // 使用用户ID作为种子，确保同一用户生成的邀请码一致
        StringBuilder code = new StringBuilder();
        long tempId = userId;
        int baseLength = BASE_CHAR.length();

        // 转换为自定义进制
        for (int i = 0; i < CODE_LENGTH; i++) {
            int index = (int) (tempId % baseLength);
            code.append(BASE_CHAR.charAt(index));
            tempId = tempId / baseLength + (i * 17); // 加入变化因子
        }

        return code.toString().toUpperCase();
    }

    /**
     * 校验邀请码格式是否合法
     *
     * @param inviteCode 邀请码
     * @return 是否合法
     */
    public static boolean isValidInviteCode(String inviteCode) {
        if (inviteCode == null || inviteCode.length() != CODE_LENGTH) {
            return false;
        }
        // 检查是否只包含合法字符
        for (char c : inviteCode.toCharArray()) {
            if (BASE_CHAR.indexOf(c) == -1) {
                return false;
            }
        }
        return true;
    }
}
