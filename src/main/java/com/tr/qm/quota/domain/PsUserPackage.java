package com.tr.qm.quota.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="ps_user_packages",
       uniqueConstraints=@UniqueConstraint(name="uq_user_pkg", columnNames={"username","service_code","start_date"}))
public class PsUserPackage {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @Column(length=64, nullable=false) private String username;

  @Enumerated(EnumType.STRING) @Column(name="service_code", nullable=false, length=16)
  private UserQuotaRight.ServiceCode serviceCode;

  @Column(name="start_date", nullable=false) private LocalDateTime startDate;
  @Column(name="end_date",   nullable=false) private LocalDateTime endDate;

  @Column(name="byte_quota", nullable=false) private Long byteQuota;

  @Column(nullable=false, length=16) private String status = "active";

  public String getUsername() { return username; }
  public UserQuotaRight.ServiceCode getServiceCode(){ return serviceCode; }
  public LocalDateTime getStartDate(){ return startDate; }
  public LocalDateTime getEndDate(){ return endDate; }
  public Long getByteQuota(){ return byteQuota; }
  public String getStatus(){ return status; }
}
