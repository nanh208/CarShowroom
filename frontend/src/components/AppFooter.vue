<template>
  <footer class="ftr">
    <div class="in">
      <div class="news">
        <div><b>Nhận tin hàng mới &amp; ưu đãi</b><span>Mẫu xe vừa về, flash sale, phiên đấu giá hàng hiếm và voucher riêng.</span></div>
        <form @submit.prevent="subscribe"><input v-model="email" type="email" required placeholder="Email của bạn" /><button class="btn btn-sm" :disabled="busy">Đăng ký</button></form>
      </div>
      <div class="main">
        <router-link to="/" class="logo"><img loading="lazy" decoding="async" src="/images/logo-mark.png" alt="" /><span><b>Ares</b> Toys</span></router-link>
        <nav>
          <router-link to="/about">Về chúng tôi</router-link>
          <router-link to="/products">Sản phẩm</router-link>
          <router-link to="/promotions">Khuyến mãi</router-link>
          <router-link to="/auctions">Đấu giá</router-link>
          <router-link to="/track">Tra cứu đơn hàng</router-link>
          <router-link to="/faq">FAQ</router-link>
          <router-link to="/support">Hỗ trợ</router-link>
        </nav>
      </div>
      <div class="bottom">
        <span>ARES Toys — xe mô hình, xe RC &amp; phụ kiện chính hãng · Hoàng Huy Commerce, Hải Phòng · Hotline {{ HOTLINE }}</span>
        <span class="tsw-f">© {{ new Date().getFullYear() }} ARES Toys</span>
      </div>
    </div>
  </footer>
</template>
<script setup>
import { ref } from 'vue'
import api from '../api'
import { HOTLINE } from '../format'
import { toast } from '../stores/prefs'
const email = ref(''), busy = ref(false)
async function subscribe() {
  busy.value = true
  try { const r = await api.post('/newsletter', { email: email.value }); toast(r.data.message); email.value = '' }
  catch (e) { toast(e.response?.data?.message || 'Không đăng ký được', 'error') } finally { busy.value = false }
}
</script>
<style scoped>
.ftr { margin-top: 64px; background: var(--surface); border-top: 1px solid var(--border); padding: 32px 0 24px; }
.in { max-width: 1200px; margin: 0 auto; padding: 0 24px; display: flex; flex-direction: column; gap: 22px; }
.news { display: flex; justify-content: space-between; align-items: center; gap: 16px; flex-wrap: wrap; padding: 18px 20px; border: 1px solid var(--border); border-radius: 10px; }
.news form { display: flex; gap: 8px; }
.news input { padding: 8px 12px; border: 1px solid var(--border); border-radius: 6px; min-width: 220px; background: var(--surface); color: var(--text); }
.main { display: flex; justify-content: space-between; align-items: center; gap: 18px; flex-wrap: wrap; }
.logo { display: flex; align-items: center; gap: 8px; font-weight: 800; color: var(--text); }
.logo img { height: 28px; }
.main nav { display: flex; gap: 16px; flex-wrap: wrap; }
.main nav a { color: var(--muted); font-size: .9rem; }
.bottom { display: flex; justify-content: space-between; gap: 12px; flex-wrap: wrap; border-top: 1px solid var(--border); padding-top: 16px; font-size: .82rem; color: var(--muted); }
</style>
