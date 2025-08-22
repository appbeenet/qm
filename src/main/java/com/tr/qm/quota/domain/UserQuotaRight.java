package com.tr.qm.quota.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "user_quota_rights",
       uniqueConstraints = @UniqueConstraint(name="uq_user_service",
                                             columnNames={"username","serviceinfo"}))
public class UserQuotaRight {

  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(length=64, nullable=false)
  private String username;

  @Enumerated(EnumType.STRING)
  @Column(name="serviceinfo", nullable=false, length=16)
  private serviceInfo serviceInfo;

  @Column(name="byte_quota", nullable=false)
  private Long byteQuota;

  @Enumerated(EnumType.STRING)
  @Column(name="reset_period", nullable=false, length=16)
  private ResetPeriod resetPeriod = ResetPeriod.monthly;

  @Column(name="reset_anchor_day", nullable=false)
  private Integer resetAnchorDay = 1;

  public enum serviceInfo { internet, social }
  public enum ResetPeriod { monthly, daily, none }

  // ---- getters / setters ----
  public Long getId() { return id; }

  public String getUsername() { return username; }
  public void setUsername(String username) { this.username = username; }

  public serviceInfo getServiceInfo() { return serviceInfo; }
  public void setServiceInfo(serviceInfo serviceInfo) { this.serviceInfo = serviceInfo; }

  public Long getByteQuota() { return byteQuota; }
  public void setByteQuota(Long byteQuota) { this.byteQuota = byteQuota; }

  public ResetPeriod getResetPeriod() { return resetPeriod; }
  public void setResetPeriod(ResetPeriod resetPeriod) { this.resetPeriod = resetPeriod; }

  public Integer getResetAnchorDay() { return resetAnchorDay; }
  public void setResetAnchorDay(Integer resetAnchorDay) { this.resetAnchorDay = resetAnchorDay; }
}
