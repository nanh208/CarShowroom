<template>
  <div class="container page" style="max-width:820px">
    <Breadcrumb :items="[{ label: 'Về chúng tôi' }]" />
    <div class="card" style="padding:28px">
      <h1>ARES Toys — Xe mô hình &amp; RC chính hãng</h1>
      <p class="muted">Chuyên cung cấp mô hình tĩnh diecast (1:64, 1:43, 1:24, 1:18), xe điều khiển RC hiệu năng cao và phụ kiện pin/sạc chính hãng.</p>
      <div class="grid grid-3" style="margin:20px 0">
        <div class="card"><b>100% Chính hãng</b><p class="small muted">Hot Wheels, Tomica, Bburago, AutoArt, Traxxas, Tamiya.</p></div>
        <div class="card"><b>Giao hàng toàn quốc</b><p class="small muted">Đóng gói chống sốc chuyên dụng từ showroom Hải Phòng.</p></div>
        <div class="card"><b>Hỗ trợ 24/7</b><p class="small muted">Thanh toán ZaloPay, OnePAY, VNPay, MoMo, COD linh hoạt.</p></div>
      </div>
      <div id="terms" class="small muted">Hotline: 1900 6868 · Email: support@ares.vn · Hoàng Huy Commerce, Hải Phòng.</div>
    </div>
  </div>
</template>
<script setup>
import Breadcrumb from '../components/Breadcrumb.vue'
</script>
