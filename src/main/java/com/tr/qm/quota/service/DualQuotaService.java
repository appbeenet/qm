package com.tr.qm.quota.service;

import com.tr.qm.quota.repo.UserPackageRepo;
import com.tr.qm.radius.UsageRepo;
import org.springframework.stereotype.Service;

import java.time.*;

@Service
public class DualQuotaService {
  private final UserPackageRepo packages;
  private final UsageRepo usage;
  private final ZoneId zone = ZoneId.of("Europe/Istanbul");

  public DualQuotaService(UserPackageRepo packages, UsageRepo usage) {
    this.packages = packages; this.usage = usage;
  }

  public record Pair(long used, long quota, long remaining) {}
  public record Result(Pair internet, Pair social, long quotaRemaining, String exceededWhich) {}

  public Result compute(String username) {
    var now = LocalDateTime.now(zone);

    var inet = packages.findActive(username, "internet", now);
    var soc  = packages.findActive(username, "social",   now);
    if (inet == null || soc == null)
      throw new IllegalStateException("Active packages missing for " + username);

    long inUsed = usage.usedBytesStopWindow(username, "internet", inet.getStartDate(), inet.getEndDate());
    long soUsed = usage.usedBytesStopWindow(username, "social",   soc.getStartDate(),  soc.getEndDate());

    long inRem = Math.max(0L, inet.getByteQuota() - inUsed);
    long soRem = Math.max(0L, soc.getByteQuota()  - soUsed);

    long minRem = Math.min(inRem, soRem);
    String exceeded = (inRem==0 && soRem==0) ? "both" : (inRem==0 ? "internet" : (soRem==0 ? "social" : ""));

    return new Result(new Pair(inUsed, inet.getByteQuota(), inRem),
                      new Pair(soUsed, soc.getByteQuota(), soRem),
                      minRem, exceeded);
  }
}
