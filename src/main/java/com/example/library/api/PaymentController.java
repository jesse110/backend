package com.example.library.api;

import com.example.library.api.dto.CreatePaymentRequest;
import com.example.library.api.dto.PaymentResponse;
import com.example.library.domain.PaymentChannel;
import com.example.library.service.PaymentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/api/orders/{orderId}/payments")
    public PaymentResponse create(@PathVariable Long orderId, @Valid @RequestBody CreatePaymentRequest req, HttpServletRequest request) {
        String baseUrl = ServletUriComponentsBuilder.fromRequestUri(request)
                .replacePath(null)
                .build()
                .toUriString();
        return paymentService.create(orderId, req.channel(), baseUrl);
    }

    @GetMapping("/api/payments/{id}")
    public PaymentResponse get(@PathVariable Long id) {
        return paymentService.get(id);
    }

    @PostMapping("/api/payments/{id}/mock/confirm")
    public PaymentResponse confirm(@PathVariable Long id, @RequestParam("result") String result) {
        boolean success = "SUCCESS".equalsIgnoreCase(result);
        return paymentService.confirmMock(id, success);
    }

    @GetMapping(value = "/pay/mock/{paymentId}", produces = "text/html")
    public String mockCashier(@PathVariable Long paymentId) {
        return """
                <!doctype html>
                <html lang="zh-CN">
                <head>
                  <meta charset="utf-8" />
                  <meta name="viewport" content="width=device-width, initial-scale=1" />
                  <title>模拟收银台</title>
                  <style>
                    body{font-family:ui-sans-serif,system-ui;margin:40px auto;max-width:720px;line-height:1.5;padding:0 16px}
                    .card{border:1px solid #e5e7eb;border-radius:12px;padding:16px}
                    button{padding:10px 14px;border-radius:10px;border:1px solid #111827;background:#111827;color:#fff;cursor:pointer}
                    button.secondary{background:#fff;color:#111827}
                    .row{display:flex;gap:12px;flex-wrap:wrap}
                    code{background:#f3f4f6;padding:2px 6px;border-radius:6px}
                  </style>
                </head>
                <body>
                  <h1>模拟收银台</h1>
                  <div class="card">
                    <p>paymentId: <code>%d</code></p>
                    <p>点击下面按钮模拟支付结果（用于本地演示/测试）。</p>
                    <div class="row">
                      <button onclick="confirmPay('SUCCESS')">支付成功</button>
                      <button class="secondary" onclick="confirmPay('FAILED')">支付失败</button>
                    </div>
                    <p id="msg" style="margin-top:12px;"></p>
                  </div>
                  <script>
                    async function confirmPay(result){
                      const res = await fetch(`/api/payments/%d/mock/confirm?result=${result}`, { method: 'POST' });
                      const msg = document.getElementById('msg');
                      if(!res.ok){ msg.textContent = `请求失败：HTTP ${res.status}`; return; }
                      const data = await res.json();
                      msg.textContent = `已提交：${data.status}`;
                    }
                  </script>
                </body>
                </html>
                """.formatted(paymentId, paymentId);
    }
}

