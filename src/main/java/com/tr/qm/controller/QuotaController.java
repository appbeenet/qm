package com.tr.qm.controller;

import com.tr.qm.service.QuotaService;
import com.tr.qm.api.QuotaRequest;
import com.tr.qm.api.QuotaResponse;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping(path="/v1/quota", produces = MediaType.APPLICATION_JSON_VALUE)
public class QuotaController {
  private final QuotaService svc;
  public QuotaController(QuotaService svc) { this.svc = svc; }

  // GET wrapper for rlm_rest (query params)
  @GetMapping
  public QuotaResponse get(
    @RequestParam String username,
    @RequestParam(required=false) String service,
    @RequestParam(required=false, defaultValue="month") String period,
    @RequestParam(required=false) String from,
    @RequestParam(required=false) String to,
    @RequestParam(required=false) Long byteQuota
  ) {
    var req = new QuotaRequest(username, service, period, from, to, byteQuota);
    return svc.compute(req);
  }

  // POST (JSON) for future integrations
  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  public QuotaResponse post(@RequestBody QuotaRequest req) {
    return svc.compute(req);
  }
}
