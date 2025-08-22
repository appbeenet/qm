package com.tr.qm.quota.repo;

import com.tr.qm.quota.domain.PsUserPackage;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface UserPackageRepo extends Repository<PsUserPackage, Long> {

  @Query(value = """
      SELECT p.* FROM ps_user_packages p
      WHERE p.username = :u AND p.service_code = :svc
        AND p.start_date <= :now AND p.end_date > :now
        AND p.status = 'active'
      ORDER BY p.start_date DESC
      LIMIT 1
      """, nativeQuery = true)
  PsUserPackage findActive(@Param("u") String username,
                           @Param("svc") String serviceCode,
                           @Param("now") LocalDateTime now);
}