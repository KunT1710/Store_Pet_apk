package com.example.android.core.utils;

import android.text.format.DateUtils;

import com.example.android.core.constants.AppConstants;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * Utility class for date and time operations
 */
public class DateTimeUtils {

    private static final Locale VIETNAMESE_LOCALE = new Locale("vi", "VN");

    /**
     * Format date to display string
     */
    public static String formatDate(Date date) {
        if (date == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat(AppConstants.DATE_FORMAT_SHORT, VIETNAMESE_LOCALE);
        return sdf.format(date);
    }

    /**
     * Format date with time
     */
    public static String formatDateTime(Date date) {
        if (date == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat(AppConstants.DATE_FORMAT_FULL, VIETNAMESE_LOCALE);
        return sdf.format(date);
    }

    /**
     * Format time only
     */
    public static String formatTime(Date date) {
        if (date == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat(AppConstants.DATE_FORMAT_TIME, VIETNAMESE_LOCALE);
        return sdf.format(date);
    }

    /**
     * Format date for display
     */
    public static String formatDisplayDate(Date date) {
        if (date == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat(AppConstants.DATE_FORMAT_DISPLAY, VIETNAMESE_LOCALE);
        return sdf.format(date);
    }

    /**
     * Format month and year
     */
    public static String formatMonthYear(Date date) {
        if (date == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat(AppConstants.DATE_FORMAT_MONTH_YEAR, VIETNAMESE_LOCALE);
        return sdf.format(date);
    }

    /**
     * Parse string to Date
     */
    public static Date parse(String dateString) {
        return parse(dateString, AppConstants.DATE_FORMAT_ISO);
    }

    /**
     * Parse string to Date with custom format
     */
    public static Date parse(String dateString, String format) {
        if (dateString == null || dateString.isEmpty()) return null;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(format, Locale.getDefault());
            return sdf.parse(dateString);
        } catch (ParseException e) {
            return null;
        }
    }

    /**
     * Get relative time string (e.g., "2 hours ago")
     */
    public static String getRelativeTime(Date date) {
        if (date == null) return "";
        return DateUtils.getRelativeTimeSpanString(
                date.getTime(),
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS,
                DateUtils.FORMAT_ABBREV_RELATIVE
        ).toString();
    }

    /**
     * Get relative time string for past dates
     */
    public static String getTimeAgo(Date date) {
        if (date == null) return "";

        long diff = System.currentTimeMillis() - date.getTime();
        long seconds = TimeUnit.MILLISECONDS.toSeconds(diff);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(diff);
        long hours = TimeUnit.MILLISECONDS.toHours(diff);
        long days = TimeUnit.MILLISECONDS.toDays(diff);

        if (seconds < 60) {
            return "Vừa xong";
        } else if (minutes < 60) {
            return minutes + " phút trước";
        } else if (hours < 24) {
            return hours + " giờ trước";
        } else if (days < 7) {
            return days + " ngày trước";
        } else if (days < 30) {
            return (days / 7) + " tuần trước";
        } else if (days < 365) {
            return (days / 30) + " tháng trước";
        } else {
            return (days / 365) + " năm trước";
        }
    }

    /**
     * Get time until future date
     */
    public static String getTimeUntil(Date futureDate) {
        if (futureDate == null) return "";

        long diff = futureDate.getTime() - System.currentTimeMillis();
        if (diff <= 0) return "Đã hết hạn";

        long seconds = TimeUnit.MILLISECONDS.toSeconds(diff);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(diff);
        long hours = TimeUnit.MILLISECONDS.toHours(diff);
        long days = TimeUnit.MILLISECONDS.toDays(diff);

        if (seconds < 60) {
            return "Trong vài giây";
        } else if (minutes < 60) {
            return "Trong " + minutes + " phút";
        } else if (hours < 24) {
            return "Trong " + hours + " giờ";
        } else if (days < 30) {
            return "Trong " + days + " ngày";
        } else {
            return formatDisplayDate(futureDate);
        }
    }

    /**
     * Check if date is today
     */
    public static boolean isToday(Date date) {
        if (date == null) return false;
        return DateUtils.isToday(date.getTime());
    }

    /**
     * Check if date is yesterday
     */
    public static boolean isYesterday(Date date) {
        if (date == null) return false;
        return DateUtils.isToday(date.getTime() + DateUtils.DAY_IN_MILLIS);
    }

    /**
     * Check if date is in the future
     */
    public static boolean isFuture(Date date) {
        if (date == null) return false;
        return date.after(new Date());
    }

    /**
     * Check if date is in the past
     */
    public static boolean isPast(Date date) {
        if (date == null) return false;
        return date.before(new Date());
    }

    /**
     * Get start of day
     */
    public static Date getStartOfDay(Date date) {
        if (date == null) return null;
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    /**
     * Get end of day
     */
    public static Date getEndOfDay(Date date) {
        if (date == null) return null;
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTime();
    }

    /**
     * Add days to date
     */
    public static Date addDays(Date date, int days) {
        if (date == null) return null;
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, days);
        return calendar.getTime();
    }

    /**
     * Add hours to date
     */
    public static Date addHours(Date date, int hours) {
        if (date == null) return null;
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.HOUR_OF_DAY, hours);
        return calendar.getTime();
    }

    /**
     * Add minutes to date
     */
    public static Date addMinutes(Date date, int minutes) {
        if (date == null) return null;
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.MINUTE, minutes);
        return calendar.getTime();
    }

    /**
     * Get days between two dates
     */
    public static long getDaysBetween(Date start, Date end) {
        if (start == null || end == null) return 0;
        long diff = end.getTime() - start.getTime();
        return TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
    }

    /**
     * Get hours between two dates
     */
    public static long getHoursBetween(Date start, Date end) {
        if (start == null || end == null) return 0;
        long diff = end.getTime() - start.getTime();
        return TimeUnit.HOURS.convert(diff, TimeUnit.MILLISECONDS);
    }

    /**
     * Get minutes between two dates
     */
    public static long getMinutesBetween(Date start, Date end) {
        if (start == null || end == null) return 0;
        long diff = end.getTime() - start.getTime();
        return TimeUnit.MINUTES.convert(diff, TimeUnit.MILLISECONDS);
    }

    /**
     * Convert Date to Calendar
     */
    public static Calendar dateToCalendar(Date date) {
        Calendar calendar = Calendar.getInstance();
        if (date != null) {
            calendar.setTime(date);
        }
        return calendar;
    }

    /**
     * Convert Calendar to Date
     */
    public static Date calendarToDate(Calendar calendar) {
        return calendar != null ? calendar.getTime() : null;
    }

    /**
     * Get current date
     */
    public static Date now() {
        return new Date();
    }

    /**
     * Format for API
     */
    public static String toIsoString(Date date) {
        if (date == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat(AppConstants.DATE_FORMAT_ISO, Locale.US);
        return sdf.format(date);
    }

    /**
     * Get week day name
     */
    public static String getWeekdayName(Date date) {
        if (date == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE", VIETNAMESE_LOCALE);
        return sdf.format(date);
    }

    /**
     * Get short week day name
     */
    public static String getShortWeekdayName(Date date) {
        if (date == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("EEE", VIETNAMESE_LOCALE);
        return sdf.format(date);
    }
}
