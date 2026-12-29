package com.example.ticket_platform.repository;

import com.example.ticket_platform.domain.entities.QrCode;
import com.example.ticket_platform.domain.entities.QrCodeStatusEnum;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QrCodeRepository extends JpaRepository<QrCode, UUID> {

  Optional<QrCode> findByTicketIdAndTicketPurchaserId(UUID ticketId, UUID ticketPurchaserId);

  Optional<QrCode> findByIdAndStatus(UUID id, QrCodeStatusEnum status);
}
