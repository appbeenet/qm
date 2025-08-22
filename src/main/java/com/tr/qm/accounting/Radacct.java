package com.tr.qm.accounting;

import jakarta.persistence.*;


@Entity
@Table(name = "radacct")
public class Radacct {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "radacctid")
  private Long id;

  @Column(name = "acctsessionid", length = 64, nullable = false)
  private String acctSessionId;

  @Column(name = "username", length = 64, nullable = false)
  private String username;

  // IPv4 fits in 15, but use 45 to be IPv6-safe and still tiny for indexes
  @Column(name = "nasipaddress", length = 45)      // matches inet text
  private String nasIpAddress;

  @Column(name = "framedipaddress", length = 45)
  private String framedIpAddress;

  // …the rest of your fields…
}