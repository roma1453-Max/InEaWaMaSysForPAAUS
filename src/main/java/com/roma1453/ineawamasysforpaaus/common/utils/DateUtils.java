package com.roma1453.ineawamasysforpaaus.common.utils;

import com.roma1453.ineawamasysforpaaus.common.exception.CustomException;
import com.roma1453.ineawamasysforpaaus.common.result.ResultCode;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Date;

/**
 * 日期时间工具类
 * 统一使用 java.time 包，避免 SimpleDateFormat 线程安全问题
 */
public final class DateUtils {

    private DateUtils() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }

    /* ========== 常用格式化常量 ========== */

    public static final String PATTERN_DATE = "yyyy-MM-dd";
    public static final String PATTERN_DATETIME = "yyyy-MM-dd HH:mm:ss";
    public static final String PATTERN_TIME = "HH:mm:ss";
    public static final String PATTERN_DATETIME_MS = "yyyy-MM-dd HH:mm:ss.SSS";
    private static final DateTimeFormatter DATETIME_MS_FORMATTER =
            DateTimeFormatter.ofPattern(PATTERN_DATETIME_MS);

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(PATTERN_DATE);
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern(PATTERN_DATETIME);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern(PATTERN_TIME);

    /* ========== 当前时间 ========== */

    /**
     * 获取当前时间字符串：yyyy-MM-dd HH:mm:ss
     */
    public static String nowStr() {
        return LocalDateTime.now().format(DATETIME_FORMATTER);
    }

    /**
     * 获取当前日期字符串：yyyy-MM-dd
     */
    public static String todayStr() {
        return LocalDate.now().format(DATE_FORMATTER);
    }

    /**
     * 获取当前 LocalDateTime
     */
    public static LocalDateTime now() {
        return LocalDateTime.now();
    }

    /**
     * 获取当前 Date（兼容旧代码）
     */
    public static Date nowDate() {
        return new Date();
    }

    /* ========== 格式化（LocalDateTime / LocalDate / Date -> String） ========== */

    public static String format(LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.format(DATETIME_FORMATTER);
    }

    public static String format(LocalDateTime dateTime, String pattern) {
        return dateTime == null ? null : dateTime.format(DateTimeFormatter.ofPattern(pattern));
    }

    public static String format(LocalDate date) {
        return date == null ? null : date.format(DATE_FORMATTER);
    }

    public static String format(Date date) {
        if (date == null) {
            return null;
        }
        return date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
                .format(DATETIME_FORMATTER);
    }

    public static String formatMillis(LocalDateTime dateTime) {
        return dateTime == null
                ? null
                : dateTime.format(DATETIME_MS_FORMATTER);
    }

    public static String format(Date date, String pattern) {
        if (date == null) {
            return null;
        }
        return date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
                .format(DateTimeFormatter.ofPattern(pattern));
    }

    /* ========== 解析（String -> LocalDateTime / LocalDate / Date） ========== */

    public static LocalDateTime parseDateTime(String str) {
        return LocalDateTime.parse(str, DATETIME_FORMATTER);
    }

    public static LocalDateTime parseDateTime(String str, String pattern) {
        return LocalDateTime.parse(str, DateTimeFormatter.ofPattern(pattern));
    }

    public static LocalDate parseDate(String str) {
        return LocalDate.parse(str, DATE_FORMATTER);
    }

    public static LocalDate parseDate(String str, String pattern) {
        return LocalDate.parse(str, DateTimeFormatter.ofPattern(pattern));
    }

    /**
     * 将符合指定日期时间格式的字符串转换为 Date。
     * pattern 必须能够解析为 LocalDateTime。
     */
    public static Date parseDateTimeToDate(
            String str, String pattern) {
        LocalDateTime dateTime = LocalDateTime.parse(
                str,
                DateTimeFormatter.ofPattern(pattern)
        );

        return Date.from(
                dateTime.atZone(ZoneId.systemDefault()).toInstant()
        );
    }

    /* ========== 时间计算 ========== */

    /**
     * 两个时间相差的天数（end - start），支持负数
     */
    public static long betweenDays(LocalDate start, LocalDate end) {
        return ChronoUnit.DAYS.between(start, end);
    }

    /**
     * 计算从指定日期至今已经过去了多少天（用于“连续未锻炼天数”计算）
     */
    public static long daysFromNow(LocalDate date) {
        return ChronoUnit.DAYS.between(date, LocalDate.now());
    }

    /**
     * 两个 LocalDateTime 相差的天数（按 24 小时计算）
     */
    public static long betweenDays(LocalDateTime start, LocalDateTime end) {
        return ChronoUnit.DAYS.between(start, end);
    }

    /**
     * 计算两个时间之间跨越的自然日数量。
     */
    public static long betweenCalendarDays(
            LocalDateTime start,
            LocalDateTime end) {

        return ChronoUnit.DAYS.between(
                start.toLocalDate(),
                end.toLocalDate()
        );
    }

    /**
     * 两个 LocalDateTime 相差的分钟数
     */
    public static long betweenMinutes(LocalDateTime start, LocalDateTime end) {
        return ChronoUnit.MINUTES.between(start, end);
    }

    /**
     * 获取指定天数的开始时间（当天 00:00:00），用于统计本周/本月
     */
    public static LocalDateTime startOfDay(LocalDate date) {
        return date.atStartOfDay();
    }

    /**
     * 获取指定天数的结束时间（当天 23:59:59）
     */
    public static LocalDateTime endOfDay(LocalDate date) {
        return date.plusDays(1).atStartOfDay();
    }

    /**
     * 获取本周一
     */
    public static LocalDate startOfWeek() {
        return LocalDate.now().with(DayOfWeek.MONDAY);
    }

    /**
     * 获取本月第一天
     */
    public static LocalDate startOfMonth() {
        return LocalDate.now().withDayOfMonth(1);
    }

    /**
     * 获取 N 天之前的日期
     */
    public static LocalDate daysAgo(long days) {
        return LocalDate.now().minusDays(days);
    }

    /**
     * 获取 N 天之前的 LocalDateTime
     */
    public static LocalDateTime dateTimeDaysAgo(long days) {
        return LocalDateTime.now().minusDays(days);
    }

    /**
     * 获取 N 天之后的日期
     */
    public static LocalDate daysLater(long days) {
        return LocalDate.now().plusDays(days);
    }

    /**
     * Date 转 LocalDateTime
     */
    public static LocalDateTime toLocalDateTime(Date date) {
        return date == null ? null
                : LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }

    /**
     * LocalDateTime 转 Date
     */
    public static Date toDate(LocalDateTime dateTime) {
        return dateTime == null ? null
                : Date.from(dateTime.atZone(ZoneId.systemDefault()).toInstant());
    }
}
