package com.tr.qm.quota.web;

import com.tr.qm.quota.service.DualQuotaService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/v1/dual-quota")
public class DualQuotaController {
  private final DualQuotaService svc;
  public DualQuotaController(DualQuotaService svc){ this.svc = svc; }

  @GetMapping
  public Map<String,Object> get(@RequestParam String username){
    
    var r = svc.compute(username);
    return Map.of(
      "control", Map.of("Quota-Remaining", r.quotaRemaining()),
      "reply",   Map.of("Reply-Message",
                        r.exceededWhich().isEmpty() ? "OK" : "Quota exhausted: " + r.exceededWhich()),
      "config",  Map.of(
        "internetUsed", r.internet().used(), "internetQuota", r.internet().quota(),
        "socialUsed",   r.social().used(),   "socialQuota",   r.social().quota()
      )
    );
  }
}
