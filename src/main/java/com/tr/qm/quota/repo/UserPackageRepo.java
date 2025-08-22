// src/main/java/com/tr/qm/quota/repo/UserPackageRepo.java
package com.tr.qm.quota.repo;

import com.tr.qm.quota.domain.PsUserPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserPackageRepo extends JpaRepository<PsUserPackage, Long> {

  @Query(value = """
    SELECT p.* FROM ps_user_packages p
     WHERE p.username = :u
       AND p.serviceinfo = :svc
       AND p.start_date <= NOW()
       AND p.end_date   >  NOW()
       AND p.status = 'active'
     ORDER BY p.start_date DESC
     LIMIT 1
  """, nativeQuery = true)
  PsUserPackage findActive(@Param("u") String username,
                           @Param("svc") String serviceinfo);
}
