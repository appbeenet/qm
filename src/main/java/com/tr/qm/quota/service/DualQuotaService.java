package com.tr.qm.quota.service;

import com.tr.qm.quota.domain.PsUserPackage;
import com.tr.qm.quota.repo.UserPackageRepo;
import com.tr.qm.radius.UsageRepo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class DualQuotaService {
  private final UserPackageRepo packages;
  private final UsageRepo usage;

  // Default serviceinfo values (override in application.yml if needed)
  @Value("${quota.internet.serviceinfo:NINTERNET_SRV5}")
  private String defaultInternetSvc;

  @Value("${quota.social.serviceinfo:NSOCIAL_SRV2}")
  private String defaultSocialSvc;

  public DualQuotaService(UserPackageRepo packages, UsageRepo usage) {
    this.packages = packages; this.usage = usage;
  }

  // Typed result model
  public record Pair(long used, long quota, long remaining) {}
  public record Result(Pair internet, Pair social, long quotaRemaining, String exceededWhich) {}

  // ✅ overload: controller can call compute(username) with no change
  public Result compute(String username) {
    return compute(username, defaultInternetSvc, defaultSocialSvc);
  }

  // main implementation (3 args)
  public Result compute(String username, String internetSvc, String socialSvc) {
    PsUserPackage inet = packages.findActive(username, internetSvc);
    PsUserPackage soc  = packages.findActive(username, socialSvc);
    if (inet == null || soc == null) {
      throw new IllegalStateException("Active packages missing for " + username);
    }

    long inUsed = usage.usedBytesStopWindow(username, internetSvc, inet.getStartDate(), inet.getEndDate());
    long soUsed = usage.usedBytesStopWindow(username, socialSvc,  soc.getStartDate(),  soc.getEndDate());

    long inRem = Math.max(0L, inet.getByteQuota() - inUsed);
    long soRem = Math.max(0L, soc.getByteQuota()  - soUsed);

    long minRem = Math.min(inRem, soRem);
    String exceeded = (inRem==0 && soRem==0) ? "both"
                    : (inRem==0 ? "internet" : (soRem==0 ? "social" : ""));

    return new Result(new Pair(inUsed, inet.getByteQuota(), inRem),
                      new Pair(soUsed, soc.getByteQuota(), soRem),
                      minRem, exceeded);
  }
}
