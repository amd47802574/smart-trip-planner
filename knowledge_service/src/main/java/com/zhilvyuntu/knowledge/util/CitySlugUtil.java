package com.zhilvyuntu.knowledge.util;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 城市中文名与攻略文件名（拼音 slug）映射。
 */
public final class CitySlugUtil {

    private static final Pattern GUIDE_FILENAME = Pattern.compile("^[a-z0-9_]+_guide\\.md$");
    private static final Map<String, String> CITY_TO_SLUG = new LinkedHashMap<>();

    static {
        CITY_TO_SLUG.put("北京", "beijing");
        CITY_TO_SLUG.put("上海", "shanghai");
        CITY_TO_SLUG.put("杭州", "hangzhou");
        CITY_TO_SLUG.put("南京", "nanjing");
        CITY_TO_SLUG.put("重庆", "chongqing");
        CITY_TO_SLUG.put("桂林", "guilin");
        CITY_TO_SLUG.put("丽江", "lijiang");
        CITY_TO_SLUG.put("张家界", "zhangjiajie");
        CITY_TO_SLUG.put("大理", "dali");
        CITY_TO_SLUG.put("厦门", "xiamen");
        CITY_TO_SLUG.put("成都", "chengdu");
        CITY_TO_SLUG.put("西安", "xian");
        CITY_TO_SLUG.put("三亚", "sanya");
    }

    private CitySlugUtil() {
    }

    public static String normalizeCity(String city) {
        if (city == null) {
            return "";
        }
        String trimmed = city.trim();
        if (trimmed.endsWith("市")) {
            return trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }

    public static String resolveSlug(String city, String originalFilename) {
        String normalizedCity = normalizeCity(city);
        if (originalFilename != null && !originalFilename.isBlank()) {
            String lower = originalFilename.trim().toLowerCase(Locale.ROOT);
            if (GUIDE_FILENAME.matcher(lower).matches()) {
                return lower.replace("_guide.md", "");
            }
        }
        String slug = CITY_TO_SLUG.get(normalizedCity);
        if (slug != null) {
            return slug;
        }
        throw new IllegalArgumentException(
                "无法识别城市「" + normalizedCity + "」，请使用常见城市名，或上传符合 xxx_guide.md 命名的文件。"
        );
    }

    public static String toGuideFilename(String slug) {
        return slug.toLowerCase(Locale.ROOT) + "_guide.md";
    }

    public static String slugFromFilename(String filename) {
        if (filename == null || !filename.endsWith("_guide.md")) {
            return null;
        }
        return filename.substring(0, filename.length() - "_guide.md".length());
    }
}
