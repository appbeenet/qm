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
     + COALESCE(CAST(r.acctinputgigawords  AS UNSIGNED),0) * CAST(4294967296 AS UNSIGNED))
    + (COALESCE(CAST(r.acctoutputoctets    AS UNSIGNED),0)
     + COALESCE(CAST(r.acctoutputgigawords AS UNSIGNED),0) * CAST(4294967296 AS UNSIGNED))
    ),0)
    FROM radacct r
    LEFT JOIN radacct_service_map m
      ON m.acctsessionid = r.acctsessionid
     AND m.nasipaddress  = r.nasipaddress
     AND m.username      = r.username
    WHERE r.username = :u
      AND COALESCE(m.serviceinfo, r.serviceinfo) = :svc
      AND r.acctstoptime IS NOT NULL
      AND r.acctstoptime >= :fromTs
      AND r.acctstoptime <  :toTs
  """, nativeQuery = true)
  long usedBytesStopWindow(@Param("u") String username,
                           @Param("svc") String serviceinfo,
                           @Param("fromTs") LocalDateTime from,
                           @Param("toTs") LocalDateTime to);
}
