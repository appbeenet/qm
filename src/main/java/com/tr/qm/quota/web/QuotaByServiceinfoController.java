package com.tr.qm.quota.web;

import com.tr.qm.quota.service.DualQuotaService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/v1/quota-svc")
public class QuotaByServiceinfoController {
  private final DualQuotaService svc;
  public QuotaByServiceinfoController(DualQuotaService svc){ this.svc = svc; }

  // Single bucket: user + serviceinfo (STOP-only usage)
  @GetMapping
  public Map<String,Object> byService(@RequestParam String username,
                                      @RequestParam String serviceinfo) {
    //var r = svc.compute(username, serviceinfo, serviceinfo); // reuse to compute one? or create a single service method
    // better: call a dedicated single-bucket method if you have it
    var single = svc.compute(username, serviceinfo, serviceinfo).internet(); // hacky; see note below
    return Map.of(
      "control", Map.of("Quota-Remaining", single.remaining()),
      "reply",   Map.of("Reply-Message", single.remaining()==0 ? "Quota exhausted" : "OK"),
      "config",  Map.of("serviceinfo", serviceinfo, "used", single.used(), "quota", single.quota())
    );
  }

  // Dual bucket: internet + social serviceinfo codes
  @GetMapping("/dual")
  public Map<String,Object> dual(@RequestParam String username,
                                 @RequestParam("internet") String internetSvc,
                                 @RequestParam("social")   String socialSvc) {
    var r = svc.compute(username, internetSvc, socialSvc);
    return Map.of(
      "control", Map.of("Quota-Remaining", r.quotaRemaining()),
      "reply",   Map.of("Reply-Message",
                        r.exceededWhich().isEmpty() ? "OK" : "Quota exhausted: " + r.exceededWhich()),
      "config",  Map.of(
        "internet", Map.of("serviceinfo", internetSvc, "used", r.internet().used(), "quota", r.internet().quota(), "remaining", r.internet().remaining()),
        "social",   Map.of("serviceinfo", socialSvc,   "used", r.social().used(),   "quota", r.social().quota(),   "remaining", r.social().remaining())
      )
    );
  }
}
