package com.tr.qm.quota.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "user_quota_rights",
       uniqueConstraints = @UniqueConstraint(name="uq_user_service",
                                             columnNames={"username","service_code"}))
public class UserQuotaRight {

  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(length=64, nullable=false)
  private String username;

  @Enumerated(EnumType.STRING)
  @Column(name="service_code", nullable=false, length=16)
  private ServiceCode serviceCode;

  @Column(name="byte_quota", nullable=false)
  private Long byteQuota;

  @Enumerated(EnumType.STRING)
  @Column(name="reset_period", nullable=false, length=16)
  private ResetPeriod resetPeriod = ResetPeriod.monthly;

  @Column(name="reset_anchor_day", nullable=false)
  private Integer resetAnchorDay = 1;

  public enum ServiceCode { internet, social }
  public enum ResetPeriod { monthly, daily, none }

  // ---- getters / setters ----
  public Long getId() { return id; }

  public String getUsername() { return username; }
  public void setUsername(String username) { this.username = username; }

  public ServiceCode getServiceCode() { return serviceCode; }
  public void setServiceCode(ServiceCode serviceCode) { this.serviceCode = serviceCode; }

  public Long getByteQuota() { return byteQuota; }
  public void setByteQuota(Long byteQuota) { this.byteQuota = byteQuota; }

  public ResetPeriod getResetPeriod() { return resetPeriod; }
  public void setResetPeriod(ResetPeriod resetPeriod) { this.resetPeriod = resetPeriod; }

  public Integer getResetAnchorDay() { return resetAnchorDay; }
  public void setResetAnchorDay(Integer resetAnchorDay) { this.resetAnchorDay = resetAnchorDay; }
}
