package com.restaurant.reservation.strategy;

import com.restaurant.reservation.entity.Waitlist;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@Slf4j
public class PreferenceMatcherImpl implements PreferenceMatcher {
    @Override
    public Waitlist findBestMatch(String tableId, List<Waitlist> waitlistEntries) {
        if (waitlistEntries == null || waitlistEntries.isEmpty()) {
            return null;
        }

        // If no preferences, return first in line
        if (waitlistEntries.stream().noneMatch(w -> w.getPreferences() != null && !w.getPreferences().isEmpty())) {
            return waitlistEntries.get(0);
        }

        // Find entry with highest preference match score
        Waitlist bestMatch = null;
        int highestScore = -1;

        for (Waitlist entry : waitlistEntries) {
            int score = calculateMatchScore(entry.getPreferences(), List.of());
            // Also consider position (earlier = better)
            score = score + (1000 - entry.getPosition()); // Higher position number = lower priority
            
            if (score > highestScore) {
                highestScore = score;
                bestMatch = entry;
            }
        }

        log.debug("Best match for table {}: customer {} with score {}", tableId, 
                bestMatch != null ? bestMatch.getCustomerId() : "none", highestScore);
        return bestMatch;
    }

    @Override
    public int calculateMatchScore(List<String> preferences, List<String> tableAttributes) {
        if (preferences == null || preferences.isEmpty()) {
            return 0;
        }

        // Simple matching: count common preferences
        // In a real system, this could be more sophisticated
        long matchCount = preferences.stream()
                .map(String::toLowerCase)
                .filter(pref -> tableAttributes.stream()
                        .map(String::toLowerCase)
                        .anyMatch(attr -> attr.contains(pref) || pref.contains(attr)))
                .count();

        return (int) (matchCount * 100); // Score based on number of matches
    }
}


