package com.restaurant.reservation.strategy;

import com.restaurant.reservation.entity.Waitlist;

import java.util.List;

public interface PreferenceMatcher {
    Waitlist findBestMatch(String tableId, List<Waitlist> waitlistEntries);
    int calculateMatchScore(List<String> preferences, List<String> tableAttributes);
}


