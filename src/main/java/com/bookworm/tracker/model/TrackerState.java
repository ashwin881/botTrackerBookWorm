package com.bookworm.tracker.model;

import lombok.Data;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Component
public class TrackerState{

  /**
 * Last known Science Fiction product count.
 * -1 means "not yet fetched".
 */
  private int lastKnownCount=-1;

  private LocalDateTime lastCheckedAt;

  private LocalDateTime lastAlertSentAt;
}
