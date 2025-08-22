package com.tr.qm.quota.service;

import com.tr.qm.quota.domain.UserQuotaRight;
import com.tr.qm.quota.repo.UserQuotaRightRepo;
import com.tr.qm.radius.UsageRepo;

import org.springframework.stereotype.Service;

import java.time.*;

@Service
public class DualQuotaService {
  private final UserQuotaRightRepo rights;
  private final UsageRepo usage;
  private final ZoneId zone = ZoneId.of("Europe/Istanbul");

  public record Pair(long used, long quota, long remaining) {}
  public record Result(Pair internet, Pair social, long quotaRemaining, String exceededWhich) {}

  public DualQuotaService(UserQuotaRightRepo rights, UsageRepo usage) {
    this.rights = rights;
    this.usage  = usage;
  }

  public Result compute(String username) {
    var win = monthWindow();

    var inRight = rights.findByUsernameAndServiceCode(username, UserQuotaRight.ServiceCode.internet)
        .orElseThrow(() -> new IllegalStateException("No internet quota right for " + username));
    var soRight = rights.findByUsernameAndServiceCode(username, UserQuotaRight.ServiceCode.social)
        .orElseThrow(() -> new IllegalStateException("No social quota right for " + username));

    long inUsed = usage.usedBytes(username, "internet", win.from, win.to);
    long soUsed = usage.usedBytes(username, "social",   win.from, win.to);

    long inRem = Math.max(0L, inRight.getByteQuota() - inUsed);
    long soRem = Math.max(0L, soRight.getByteQuota() - soUsed);

    long minRem = Math.min(inRem, soRem);
    String exceeded = (inRem==0 && soRem==0) ? "both" : (inRem==0 ? "internet" : (soRem==0 ? "social" : ""));

    return new Result(new Pair(inUsed, inRight.getByteQuota(), inRem),
                      new Pair(soUsed, soRight.getByteQuota(), soRem),
                      minRem, exceeded);
  }

  private Window monthWindow() {
    var now = ZonedDateTime.now(zone);
    var from = now.withDayOfMonth(1).toLocalDate().atStartOfDay(zone).toLocalDateTime();
    var to   = from.plusMonths(1);
    return new Window(from, to);
  }
  private record Window(LocalDateTime from, LocalDateTime to) {}
}
