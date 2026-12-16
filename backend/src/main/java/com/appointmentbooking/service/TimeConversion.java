package com.appointmentbooking.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import com.appointmentbooking.config.BusinessTimeProperties;

public class TimeConversion {

    private TimeConversion() {
    }

    public static LocalDateTime toUtc(LocalDateTime localDateTime, BusinessTimeProperties businessTime) {
        return localDateTime.atZone(businessTime.getZone())
            .withZoneSameInstant(ZoneOffset.UTC)
            .toLocalDateTime();
    }

    public static LocalDateTime toLocal(LocalDateTime utcDateTime, BusinessTimeProperties businessTime) {
        return utcDateTime.atZone(ZoneOffset.UTC)
            .withZoneSameInstant(businessTime.getZone())
            .toLocalDateTime();
    }

    public static LocalDateTime startOfDayUtc(LocalDate date, BusinessTimeProperties businessTime) {
        return toUtc(date.atStartOfDay(), businessTime);
    }
}
