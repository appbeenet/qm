// src/main/java/com/tr/qm/radius/RadacctRepository.java
package com.tr.qm.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.tr.qm.accounting.Radacct;

import java.time.OffsetDateTime;

public interface RadacctRepository extends Repository<Radacct, Long> {

  @Query(value = """
    SELECT COALESCE(SUM(
             (COALESCE(CAST(acctinputoctets      AS UNSIGNED),0)
            + COALESCE(CAST(acctinputgigawords   AS UNSIGNED),0) * CAST(4294967296 AS UNSIGNED))
           + (COALESCE(CAST(acctoutputoctets     AS UNSIGNED),0)
            + COALESCE(CAST(acctoutputgigawords  AS UNSIGNED),0) * CAST(4294967296 AS UNSIGNED))
           ), 0)
    FROM radacct
    WHERE username = :u
      AND acctstarttime >= :fromTs
      AND acctstarttime <  :toTs
    """, nativeQuery = true)
  long sumBytesByUserAndStartBetween(@Param("u") String username,
                                     @Param("fromTs") OffsetDateTime from,
                                     @Param("toTs") OffsetDateTime to);
}
