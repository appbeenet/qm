package com.tr.qm.quota.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "radacct_service_map",
       uniqueConstraints = @UniqueConstraint(name="uq_sess_nas",
                                             columnNames={"acctsessionid","nasipaddress"}))
public class RadacctServiceMap {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id;

  @Column(length=64, nullable=false)  String acctsessionid;
  @Column(length=45, nullable=false)  String nasipaddress;
  @Column(length=64, nullable=false)  String username;

  @Enumerated(EnumType.STRING) @Column(nullable=false)
  UserQuotaRight.ServiceCode serviceCode;

  @Column(nullable=false) LocalDateTime startedAt;

  // getters/setters …
}
