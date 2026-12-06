package com.woodmistri.shiprocketmock.util;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class SandboxUtils {

    public static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");
    public static final DateTimeFormatter SQL_DATETIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static final DateTimeFormatter DISPLAY_DATETIME = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
    public static final DateTimeFormatter DISPLAY_DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final SecureRandom RANDOM = new SecureRandom();

    private SandboxUtils() {
    }

    public static LocalDateTime nowIst() {
        return LocalDateTime.now(IST_ZONE);
    }

    public static String formatSqlNow() {
        return nowIst().format(SQL_DATETIME);
    }

    public static String formatDisplay(LocalDateTime dt) {
        return dt == null ? null : dt.format(DISPLAY_DATETIME);
    }

    public static String formatSql(LocalDateTime dt) {
        return dt == null ? null : dt.format(SQL_DATETIME);
    }

    public static String generateAwb(long shipmentId) {
        long suffix = 100000L + RANDOM.nextInt(900000);
        return "SR" + shipmentId + suffix;
    }

    public static String generateNumericAwb() {
        StringBuilder sb = new StringBuilder("1904");
        for (int i = 0; i < 10; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }

    public static String generatePickupToken(Long companyId, Long shipmentId) {
        return "Reference No: " + companyId + "_SR_" + shipmentId + "_" + nowIst().format(DateTimeFormatter.ofPattern("ddMMyyyy"));
    }

    public static String generateJwtLikeToken() {
        return "sr_live_" + UUID.randomUUID().toString().replace("-", "")
                + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    public static String safeString(Object value) {
        if (value == null) {
            return null;
        }
        String s = String.valueOf(value).trim();
        return s.isEmpty() ? null : s;
    }

    public static String nonNullOrEmpty(String value) {
        return value == null ? "" : value;
    }

    public static boolean parseFlexibleBoolean(Object value, boolean defaultVal) {
        if (value == null) {
            return defaultVal;
        }
        if (value instanceof Boolean b) {
            return b;
        }
        if (value instanceof Number n) {
            return n.intValue() != 0;
        }
        String s = String.valueOf(value).trim().toLowerCase();
        if (s.isEmpty()) {
            return defaultVal;
        }
        return "1".equals(s) || "true".equals(s) || "yes".equals(s);
    }

    public static Integer parseFlexibleInt(Object value, Integer defaultVal) {
        if (value == null) {
            return defaultVal;
        }
        if (value instanceof Number n) {
            return n.intValue();
        }
        String s = String.valueOf(value).trim();
        if (s.isEmpty()) {
            return defaultVal;
        }
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException ex) {
            try {
                return (int) Double.parseDouble(s);
            } catch (NumberFormatException ignored) {
                return defaultVal;
            }
        }
    }

    public static Long parseFlexibleLong(Object value, Long defaultVal) {
        if (value == null) {
            return defaultVal;
        }
        if (value instanceof Number n) {
            return n.longValue();
        }
        String s = String.valueOf(value).trim();
        if (s.isEmpty()) {
            return defaultVal;
        }
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException ignored) {
            return defaultVal;
        }
    }

    public static Double parseFlexibleDouble(Object value, Double defaultVal) {
        if (value == null) {
            return defaultVal;
        }
        if (value instanceof Number n) {
            return n.doubleValue();
        }
        String s = String.valueOf(value).trim();
        if (s.isEmpty()) {
            return defaultVal;
        }
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException ignored) {
            return defaultVal;
        }
    }

    public static BigDecimal parseFlexibleDecimal(Object value, BigDecimal defaultVal) {
        if (value == null) {
            return defaultVal;
        }
        if (value instanceof BigDecimal bd) {
            return bd;
        }
        if (value instanceof Number n) {
            return BigDecimal.valueOf(n.doubleValue());
        }
        String s = String.valueOf(value).trim();
        if (s.isEmpty()) {
            return defaultVal;
        }
        try {
            return new BigDecimal(s);
        } catch (NumberFormatException ignored) {
            return defaultVal;
        }
    }

    public static List<Long> parseFlexibleLongList(Object raw) {
        List<Long> result = new ArrayList<>();
        if (raw == null) {
            return result;
        }
        if (raw instanceof Number n) {
            result.add(n.longValue());
            return result;
        }
        if (raw instanceof Iterable<?> iterable) {
            for (Object item : iterable) {
                if (item instanceof String s && s.contains(",")) {
                    for (String part : s.split(",")) {
                        Long parsed = parseFlexibleLong(part, null);
                        if (parsed != null) {
                            result.add(parsed);
                        }
                    }
                } else {
                    Long parsed = parseFlexibleLong(item, null);
                    if (parsed != null) {
                        result.add(parsed);
                    }
                }
            }
            return result;
        }
        String str = String.valueOf(raw).trim();
        if (!str.isEmpty()) {
            for (String part : str.split(",")) {
                Long parsed = parseFlexibleLong(part, null);
                if (parsed != null) {
                    result.add(parsed);
                }
            }
        }
        return result;
    }

    public static List<String> parseFlexibleStringList(Object raw) {
        List<String> result = new ArrayList<>();
        if (raw == null) {
            return result;
        }
        if (raw instanceof Iterable<?> iterable) {
            for (Object item : iterable) {
                String s = safeString(item);
                if (s != null) {
                    result.add(s);
                }
            }
            return result;
        }
        String str = safeString(raw);
        if (str != null) {
            for (String part : str.split(",")) {
                String trimmed = safeString(part);
                if (trimmed != null) {
                    result.add(trimmed);
                }
            }
        }
        return result;
    }
}
