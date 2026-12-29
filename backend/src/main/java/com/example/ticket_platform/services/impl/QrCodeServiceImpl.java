package com.example.ticket_platform.services.impl;

import com.example.ticket_platform.domain.entities.QrCode;
import com.example.ticket_platform.domain.entities.QrCodeStatusEnum;
import com.example.ticket_platform.domain.entities.Ticket;
import com.example.ticket_platform.exceptions.QrCodeGenerationException;
import com.example.ticket_platform.exceptions.QrCodeNotFoundException;
import com.example.ticket_platform.repository.QrCodeRepository;
import com.example.ticket_platform.services.QrCodeService;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.UUID;
import javax.imageio.ImageIO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class QrCodeServiceImpl implements QrCodeService {

  private static final int QR_HEIGHT = 300;
  private static final int QR_WIDTH = 300;

  private final QRCodeWriter qrCodeWriter;
  private final QrCodeRepository qrCodeRepository;

  @Override
  @Transactional
  public QrCode generateQrCode(Ticket ticket) {
    try {
      UUID uniqueId = UUID.randomUUID();
      String qrCodeImage = generateQrCodeImage(uniqueId);

      QrCode qrCode = QrCode.builder()
          .id(uniqueId)
          .status(QrCodeStatusEnum.ACTIVE)
          .value(qrCodeImage)
          .ticket(ticket)
          .build();

      return qrCodeRepository.save(qrCode);
    } catch (WriterException | IOException ex) {
      throw new QrCodeGenerationException("Failed to generate QR code", ex);
    }
  }

  @Override
  @Transactional(readOnly = true)
  public byte[] getQrCodeImageForUserAndTicket(UUID userId, UUID ticketId) {
    QrCode qrCode = qrCodeRepository
        .findByTicketIdAndTicketPurchaserId(ticketId, userId)
        .orElseThrow(QrCodeNotFoundException::new);

    try {
      return Base64.getDecoder().decode(qrCode.getValue());
    } catch (IllegalArgumentException ex) {
      log.error("Invalid base64 QR code for ticket ID: {}", ticketId, ex);
      throw new QrCodeNotFoundException("Invalid QR code image data", ex);
    }
  }

  private String generateQrCodeImage(UUID uniqueId) throws WriterException, IOException {
    BitMatrix bitMatrix = qrCodeWriter.encode(
        uniqueId.toString(),
        BarcodeFormat.QR_CODE,
        QR_WIDTH,
        QR_HEIGHT);

    BufferedImage qrCodeImage = MatrixToImageWriter.toBufferedImage(bitMatrix);

    try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
      ImageIO.write(qrCodeImage, "PNG", baos);
      byte[] imageBytes = baos.toByteArray();
      return Base64.getEncoder().encodeToString(imageBytes);
    }
  }
}
