package com.wuyu.common.utils;

import cn.hutool.core.util.StrUtil;

/**
 * 字符串工具类 —— 扩展Hutool的StrUtil，添加项目特定方法
 */
public class StringUtils extends StrUtil {

    /**
     * 判断字符串是否为空或空白
     */
    public static boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * 判断字符串是否非空且非空白
     */
    public static boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }

    /**
     * 逗号分隔的字符串转Long数组
     *
     * @param str "1,2,3"
     * @return [1L, 2L, 3L]
     */
    public static Long[] strToLongArray(String str) {
        if (isEmpty(str)) return new Long[0];
        String[] parts = str.split(",");
        Long[] result = new Long[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = Long.parseLong(parts[i].trim());
        }
        return result;
    }

    /**
     * 脱敏显示手机号（中间4位替换为*）
     */
    public static String maskPhone(String phone) {
        if (isEmpty(phone) || phone.length() < 7) return phone;
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    /**
     * 脱敏显示邮箱
     */
    public static String maskEmail(String email) {
        if (isEmpty(email) || !email.contains("@")) return email;
        String[] parts = email.split("@");
        String name = parts[0];
        if (name.length() <= 2) return name + "***@" + parts[1];
        return name.charAt(0) + "***" + name.charAt(name.length() - 1) + "@" + parts[1];
    }
}
