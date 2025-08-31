// src/main/java/com/tr/qm/quota/service/DualQuotaService.java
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

  @Value("${quota.internet.serviceinfo:NSRV_INT_27GB}")
  private String defaultInternetSvc;

  @Value("${quota.social.serviceinfo:NSRV_SOCIAL_5GB}")
  private String defaultSocialSvc;

  public DualQuotaService(UserPackageRepo packages, UsageRepo usage) {
    this.packages = packages; this.usage = usage;
  }

  public record Pair(long used, long quota, long remaining) {}
  public record Result(Pair internet, Pair social, long quotaRemaining, String exceededWhich) {}

  public Result compute(String username) {
    return compute(username, defaultInternetSvc, defaultSocialSvc);
  }

  public Result compute(String username, String internetSvc, String socialSvc) {
    PsUserPackage inet = packages.findActive(username, internetSvc);
    PsUserPackage soc  = packages.findActive(username, socialSvc);
    if (inet == null || soc == null) throw new IllegalStateException("Active packages missing for " + username);

    long inUsed = usage.usedBytesStopWindow(username, internetSvc, inet.getStartDate(), inet.getEndDate());
    long soUsed = usage.usedBytesStopWindow(username, socialSvc,  soc.getStartDate(),  soc.getEndDate());

    long inRem = Math.max(0L, inet.getByteQuota() - inUsed);
    long soRem = Math.max(0L, soc.getByteQuota()  - soUsed);

    long totalRem = Math.addExact(inRem, soRem);
    String exceeded = (inRem==0 && soRem==0) ? "both"
                    : (inRem==0 ? "internet" : (soRem==0 ? "social" : ""));

    return new Result(new Pair(inUsed, inet.getByteQuota(), inRem),
                      new Pair(soUsed, soc.getByteQuota(), soRem),
                      totalRem, exceeded);
  }
}
