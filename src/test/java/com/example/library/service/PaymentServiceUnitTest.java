package com.example.library.service;

import com.example.library.api.dto.PaymentResponse;
import com.example.library.domain.Order;
import com.example.library.domain.OrderStatus;
import com.example.library.domain.Payment;
import com.example.library.domain.PaymentChannel;
import com.example.library.domain.PaymentStatus;
import com.example.library.repo.OrderRepository;
import com.example.library.repo.PaymentRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PaymentServiceUnitTest {

    @Test
    void confirmMock_whenSuccess_updatesPaymentAndOrder() {
        PaymentRepository paymentRepository = mock(PaymentRepository.class);
        OrderRepository orderRepository = mock(OrderRepository.class);

        Order order = new Order();
        order.setStatus(OrderStatus.PENDING_PAYMENT);

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setChannel(PaymentChannel.WECHAT);
        payment.setStatus(PaymentStatus.QR_ISSUED);
        payment.setQrPayload(null);

        when(paymentRepository.findById(10L)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        PaymentService service = new PaymentService(paymentRepository, orderRepository);
        PaymentResponse resp = service.confirmMock(10L, true);

        assertThat(resp.status()).isEqualTo(PaymentStatus.SUCCESS.name());
        assertThat(resp.paidAt()).isNotNull();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);

        verify(orderRepository).save(order);
        verify(paymentRepository, atLeastOnce()).save(any(Payment.class));
    }

    @Test
    void confirmMock_whenFailed_marksPaymentFailed_butDoesNotChangeOrder() {
        PaymentRepository paymentRepository = mock(PaymentRepository.class);
        OrderRepository orderRepository = mock(OrderRepository.class);

        Order order = new Order();
        order.setStatus(OrderStatus.PENDING_PAYMENT);

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setChannel(PaymentChannel.WECHAT);
        payment.setStatus(PaymentStatus.QR_ISSUED);
        payment.setQrPayload(null);

        when(paymentRepository.findById(10L)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        PaymentService service = new PaymentService(paymentRepository, orderRepository);
        PaymentResponse resp = service.confirmMock(10L, false);

        assertThat(resp.status()).isEqualTo(PaymentStatus.FAILED.name());
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING_PAYMENT);

        verify(orderRepository, never()).save(any(Order.class));
        verify(paymentRepository).save(payment);
    }
}

