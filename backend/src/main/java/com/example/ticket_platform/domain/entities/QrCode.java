package com.example.ticket_platform.domain.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.domain.Persistable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Table(name = "qr_codes")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QrCode implements Persistable<UUID> {

  @Id
  @Column(name = "id", updatable = false, nullable = false)
  private UUID id;

  @Transient
  @Builder.Default
  private boolean isNew = true;

  @Column(name = "status", nullable = false)
  @Enumerated(EnumType.STRING)
  private QrCodeStatusEnum status;

  @Column(name = "value",columnDefinition = "TEXT", nullable = false)
  private String value;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "ticket_id")
  private Ticket ticket;

  @CreatedDate
  @Column(name = "created_at", updatable = false, nullable = false)
  private LocalDateTime createdAt;

  @LastModifiedDate
  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;

  @Override
  public boolean isNew() {
    return this.isNew;
  }

  @PostLoad
  @PostPersist
  void markNotNew() {
    this.isNew = false;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    QrCode qrCode = (QrCode) o;
    return Objects.equals(id, qrCode.id)
        && status == qrCode.status
        && Objects.equals(value, qrCode.value)
        && Objects.equals(createdAt, qrCode.createdAt)
        && Objects.equals(updatedAt, qrCode.updatedAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, status, value, createdAt, updatedAt);
  }
}
