package com.example.library.service;

import com.example.library.api.dto.PaymentResponse;
import com.example.library.domain.OrderStatus;
import com.example.library.domain.Payment;
import com.example.library.domain.PaymentChannel;
import com.example.library.domain.PaymentStatus;
import com.example.library.repo.OrderRepository;
import com.example.library.repo.PaymentRepository;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.util.Base64;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public PaymentResponse create(Long orderId, PaymentChannel channel, String baseUrl) {
        var order = orderRepository.findById(orderId).orElseThrow(() -> new NotFoundException("order not found: " + orderId));
        if (order.getStatus() == OrderStatus.PAID) {
            throw new BadRequestException("order already paid");
        }

        Payment p = new Payment();
        p.setOrder(order);
        p.setChannel(channel);
        p.setStatus(PaymentStatus.QR_ISSUED);
        p = paymentRepository.save(p);

        String payload = baseUrl + "/pay/mock/" + p.getId();
        p.setQrPayload(payload);
        p = paymentRepository.save(p);

        String qr = qrCodeDataUrl(payload);
        return toResponse(p, qr);
    }

    @Transactional(readOnly = true)
    public PaymentResponse get(Long id) {
        Payment p = paymentRepository.findById(id).orElseThrow(() -> new NotFoundException("payment not found: " + id));
        String qr = p.getQrPayload() == null ? null : qrCodeDataUrl(p.getQrPayload());
        return toResponse(p, qr);
    }

    @Transactional
    public PaymentResponse confirmMock(Long id, boolean success) {
        Payment p = paymentRepository.findById(id).orElseThrow(() -> new NotFoundException("payment not found: " + id));
        if (p.getStatus() == PaymentStatus.SUCCESS) {
            return toResponse(p, null);
        }
        if (p.getStatus() == PaymentStatus.FAILED && !success) {
            return toResponse(p, null);
        }

        if (success) {
            p.setStatus(PaymentStatus.SUCCESS);
            p.setPaidAt(Instant.now());
            var order = p.getOrder();
            order.setStatus(OrderStatus.PAID);
            orderRepository.save(order);
        } else {
            p.setStatus(PaymentStatus.FAILED);
        }
        p = paymentRepository.save(p);
        return toResponse(p, null);
    }

    static PaymentResponse toResponse(Payment p, String qrCodeDataUrl) {
        return new PaymentResponse(
                p.getId(),
                p.getOrder().getId(),
                p.getChannel().name(),
                p.getStatus().name(),
                p.getQrPayload(),
                qrCodeDataUrl,
                p.getCreatedAt(),
                p.getPaidAt()
        );
    }

    static String qrCodeDataUrl(String payload) {
        try {
            var writer = new QRCodeWriter();
            var matrix = writer.encode(payload, BarcodeFormat.QR_CODE, 280, 280);
            var baos = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", baos);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException("failed to generate qr code", e);
        }
    }
}

