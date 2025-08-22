package com.tr.qm.service;

import com.tr.qm.api.QuotaRequest;
import com.tr.qm.api.QuotaResponse;
import com.tr.qm.repository.RadacctRepository;
import org.springframework.stereotype.Service;

import java.time.*;
import java.time.format.DateTimeParseException;

@Service
public class QuotaService {
  private final RadacctRepository repo;
  private final ZoneId zone = ZoneId.of("Europe/Istanbul"); // match billing TZ

  public QuotaService(RadacctRepository repo) { this.repo = repo; }

  public QuotaResponse compute(QuotaRequest req) {
    // Resolve window
    var win = resolveWindow(req);

    long used = repo.sumBytesByUserAndStartBetween(req.username(), win.from, win.to);

    Long remaining = null;
    String msg = "OK";
    if (req.byteQuota() != null) {
      long rem = Math.max(0L, req.byteQuota() - used);
      remaining = rem;
      if (rem == 0L) msg = "Quota exhausted";
    }

    var control = new QuotaResponse.Control(remaining, used);
    var reply   = new QuotaResponse.Reply(msg);
    return new QuotaResponse(control, reply, null);
  }

  private Window resolveWindow(QuotaRequest req) {
    try {
      if (req.from() != null && req.to() != null) {
        var from = LocalDate.parse(req.from()).atStartOfDay(zone).toOffsetDateTime();
        var to   = LocalDate.parse(req.to()).plusDays(1).atStartOfDay(zone).toOffsetDateTime();
        return new Window(from, to);
      }
    } catch (DateTimeParseException ignored) { }

    String p = req.period() == null ? "month" : req.period().toLowerCase();
    var now = ZonedDateTime.now(zone);

    return switch (p) {
      case "day" -> {
        var from = now.toLocalDate().atStartOfDay(zone).toOffsetDateTime();
        var to   = from.plusDays(1);
        yield new Window(from, to);
      }
      case "month" -> {
        var first = now.withDayOfMonth(1).toLocalDate().atStartOfDay(zone).toOffsetDateTime();
        var next  = first.plusMonths(1);
        yield new Window(first, next);
      }
      default -> { // fallback: last 30 days
        var to = now.toOffsetDateTime();
        var from = to.minusDays(30);
        yield new Window(from, to);
      }
    };
  }

  private record Window(OffsetDateTime from, OffsetDateTime to) {}
}
