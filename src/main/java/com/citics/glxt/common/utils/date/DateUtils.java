package com.citics.glxt.common.utils.date;

import java.text.SimpleDateFormat;
import java.util.Date;

public class DateUtils {
    public static String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";
    public static final String parseDateToStr(final String format,final Date date) {
        return new SimpleDateFormat(format).format(date);
    }
}
