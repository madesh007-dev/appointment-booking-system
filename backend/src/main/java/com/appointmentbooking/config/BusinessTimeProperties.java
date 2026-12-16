package com.appointmentbooking.config;

import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Set;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.business")
public class BusinessTimeProperties {

    private ZoneId zone = ZoneId.of("Asia/Kolkata");
    private LocalTime openTime = LocalTime.of(10, 0);
    private LocalTime closeTime = LocalTime.of(19, 0);
    private Set<Integer> openDays = Set.of(1, 2, 3, 4, 5);

    public ZoneId getZone() {
        return zone;
    }

    public void setZone(ZoneId zone) {
        this.zone = zone;
    }

    public LocalTime getOpenTime() {
        return openTime;
    }

    public void setOpenTime(LocalTime openTime) {
        this.openTime = openTime;
    }

    public LocalTime getCloseTime() {
        return closeTime;
    }

    public void setCloseTime(LocalTime closeTime) {
        this.closeTime = closeTime;
    }

    public Set<Integer> getOpenDays() {
        return openDays;
    }

    public void setOpenDays(Set<Integer> openDays) {
        this.openDays = openDays;
    }
}
