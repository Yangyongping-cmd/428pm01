package com.canteen.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

/**
 * JSON工具类（基于FastJSON）
 */
public class JsonUtil {
    private static final Logger logger = LoggerFactory.getLogger(JsonUtil.class);
    
    /**
     * 默认日期格式
     */
    private static final String DEFAULT_DATE_PATTERN = "yyyy-MM-dd HH:mm:ss";
    
    /**
     * 序列化特性
     */
    private static final SerializerFeature[] DEFAULT_FEATURES = {
            SerializerFeature.WriteMapNullValue,
            SerializerFeature.WriteNullListAsEmpty,
            SerializerFeature.WriteNullStringAsEmpty,
            SerializerFeature.WriteNullNumberAsZero,
            SerializerFeature.WriteNullBooleanAsFalse,
            SerializerFeature.DisableCircularReferenceDetect
    };
    
    /**
     * 将对象转换为JSON字符串
     * @param obj 对象
     * @return JSON字符串
     */
    public static String toJson(Object obj) {
        return toJson(obj, DEFAULT_DATE_PATTERN);
    }
    
    /**
     * 将对象转换为JSON字符串（指定日期格式）
     * @param obj 对象
     * @param datePattern 日期格式
     * @return JSON字符串
     */
    public static String toJson(Object obj, String datePattern) {
        try {
            if (obj == null) {
                return null;
            }
            JSON.DEFFAULT_DATE_FORMAT = datePattern;
            return JSON.toJSONString(obj, DEFAULT_FEATURES);
        } catch (Exception e) {
            logger.error("对象转JSON失败", e);
            throw new RuntimeException("对象转JSON失败", e);
        }
    }
    
    /**
     * 将JSON字符串转换为对象
     * @param json JSON字符串
     * @param clazz 对象类型
     * @param <T> 类型泛型
     * @return 对象
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        try {
            if (json == null || json.trim().isEmpty()) {
                return null;
            }
            return JSON.parseObject(json, clazz);
        } catch (Exception e) {
            logger.error("JSON转对象失败: " + json, e);
            throw new RuntimeException("JSON转对象失败", e);
        }
    }
    
    /**
     * 将JSON字符串转换为List
     * @param json JSON字符串
     * @param clazz 元素类型
     * @param <T> 类型泛型
     * @return List对象
     */
    public static <T> List<T> fromJsonList(String json, Class<T> clazz) {
        try {
            if (json == null || json.trim().isEmpty()) {
                return null;
            }
            return JSON.parseArray(json, clazz);
        } catch (Exception e) {
            logger.error("JSON转List失败: " + json, e);
            throw new RuntimeException("JSON转List失败", e);
        }
    }
    
    /**
     * 将JSON字符串转换为JSONObject
     * @param json JSON字符串
     * @return JSONObject
     */
    public static JSONObject parseObject(String json) {
        try {
            if (json == null || json.trim().isEmpty()) {
                return null;
            }
            return JSON.parseObject(json);
        } catch (Exception e) {
            logger.error("JSON解析失败: " + json, e);
            throw new RuntimeException("JSON解析失败", e);
        }
    }
    
    /**
     * 将JSON字符串转换为JSONArray
     * @param json JSON字符串
     * @return JSONArray
     */
    public static JSONArray parseArray(String json) {
        try {
            if (json == null || json.trim().isEmpty()) {
                return null;
            }
            return JSON.parseArray(json);
        } catch (Exception e) {
            logger.error("JSON解析失败: " + json, e);
            throw new RuntimeException("JSON解析失败", e);
        }
    }
    
    /**
     * 将Map转换为JSONObject
     * @param map Map对象
     * @return JSONObject
     */
    public static JSONObject mapToJsonObject(Map<String, Object> map) {
        try {
            if (map == null) {
                return null;
            }
            return new JSONObject(map);
        } catch (Exception e) {
            logger.error("Map转JSONObject失败", e);
            throw new RuntimeException("Map转JSONObject失败", e);
        }
    }
    
    /**
     * 将对象转换为Map
     * @param obj 对象
     * @return Map
     */
    public static Map<String, Object> objectToMap(Object obj) {
        try {
            if (obj == null) {
                return null;
            }
            String json = toJson(obj);
            return JSON.parseObject(json);
        } catch (Exception e) {
            logger.error("对象转Map失败", e);
            throw new RuntimeException("对象转Map失败", e);
        }
    }
    
    /**
     * 美化输出JSON
     * @param obj 对象
     * @return 格式化的JSON字符串
     */
    public static String toJsonPretty(Object obj) {
        try {
            if (obj == null) {
                return null;
            }
            return JSON.toJSONString(obj, SerializerFeature.PrettyFormat, SerializerFeature.WriteMapNullValue);
        } catch (Exception e) {
            logger.error("对象转JSON失败", e);
            throw new RuntimeException("对象转JSON失败", e);
        }
    }
    
    /**
     * 判断字符串是否为有效的JSON
     * @param json 字符串
     * @return 是否有效
     */
    public static boolean isJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            return false;
        }
        try {
            JSON.parse(json);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
