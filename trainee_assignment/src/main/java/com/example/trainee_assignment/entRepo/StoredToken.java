package com.example.trainee_assignment.entRepo;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StoredToken  implements Serializable {

    private String token;
    private String userId;
    private boolean isAccessToken;
    private Instant expiration;

    public boolean isExpired() {
        return expiration.isBefore(Instant.now());
    }


    public long getRemainingTtSeconds() {
        long remaining = expiration.getEpochSecond() - Instant.now().getEpochSecond();
        return Math.max(0, remaining);
    }

}
