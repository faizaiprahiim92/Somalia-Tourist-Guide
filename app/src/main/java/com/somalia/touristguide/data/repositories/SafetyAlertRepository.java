package com.somalia.touristguide.data.repositories;

import com.somalia.touristguide.data.models.SafetyAlert;

import java.util.ArrayList;
import java.util.List;

public class SafetyAlertRepository {

    private static SafetyAlertRepository instance;
    private final List<SafetyAlert> alerts = new ArrayList<>();

    private SafetyAlertRepository() {
    }

    public static synchronized SafetyAlertRepository getInstance() {
        if (instance == null) {
            instance = new SafetyAlertRepository();
        }
        return instance;
    }

    public void replaceAll(List<SafetyAlert> updated) {
        alerts.clear();
        if (updated != null) alerts.addAll(updated);
    }

    public List<SafetyAlert> getActiveAlerts() {
        long now = System.currentTimeMillis();
        List<SafetyAlert> active = new ArrayList<>();
        for (SafetyAlert alert : alerts) {
            if (alert.isActive(now)) active.add(alert);
        }
        return active;
    }

    public List<SafetyAlert> getForCity(String cityId) {
        List<SafetyAlert> results = new ArrayList<>();
        for (SafetyAlert alert : getActiveAlerts()) {
            if (cityId != null && cityId.equals(alert.getCityId())) results.add(alert);
        }
        return results;
    }

    public boolean hasAlerts() {
        return !getActiveAlerts().isEmpty();
    }
}
