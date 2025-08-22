package com.tr.qm.radius;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.tr.qm.accounting.Radacct;

import java.time.LocalDateTime;

public interface UsageRepo extends Repository<Radacct, Long> {
    @Query(value = """
        SELECT COALESCE(SUM(
            (COALESCE(CAST(r.acctinputoctets     AS UNSIGNED),0)
            + COALESCE(CAST(r.acctinputgigawords  AS UNSIGNED),0) * CAST(4294967296 AS UNSIGNED)
            + COALESCE(CAST(r.acctoutputoctets    AS UNSIGNED),0)
            + COALESCE(CAST(r.acctoutputgigawords AS UNSIGNED),0) * CAST(4294967296 AS UNSIGNED))
        ),0)
        FROM radacct r
        JOIN radacct_service_map m
            ON m.acctsessionid  COLLATE utf8mb4_unicode_ci = r.acctsessionid  COLLATE utf8mb4_unicode_ci
            AND m.nasipaddress   COLLATE utf8mb4_unicode_ci = r.nasipaddress   COLLATE utf8mb4_unicode_ci
        WHERE r.username      COLLATE utf8mb4_unicode_ci = :u
            AND m.service_code  COLLATE utf8mb4_unicode_ci = :svc
            AND r.acctstarttime >= :fromTs
            AND r.acctstarttime <  :toTs
        """, nativeQuery = true)
  long usedBytes(@Param("u") String username,
                 @Param("svc") String serviceCode,
                 @Param("fromTs") LocalDateTime from,
                 @Param("toTs") LocalDateTime to);
}
