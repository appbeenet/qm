package com.tr.qm.quota.repo;

import com.tr.qm.quota.domain.UserQuotaRight;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserQuotaRightRepo extends JpaRepository<UserQuotaRight, Long> {
    Optional<UserQuotaRight> findByUsernameAndServiceCode(
            String username,
            UserQuotaRight.ServiceCode serviceCode
    );
}