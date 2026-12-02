<template>
  <div class="home">
    <HeroV2 :products="all" />
    <div class="container">
      <div v-if="catalogError" class="home-load-error" role="status">
        <span>Chưa tải được danh mục sản phẩm.</span>
        <button class="btn btn-outline" @click="loadProducts">Thử lại</button>
      </div>
      <Skeleton v-else-if="loading" :count="6" :cols="3" />
      <div v-else class="hsections">
        <section v-if="flash.length" class="block">
          <div class="bh"><h2>⚡ Flash sale <span class="cd">kết thúc sau <Countdown :to="flashEnd" /></span></h2><router-link to="/promotions">Xem tất cả →</router-link></div>
          <div class="grid grid-4"><ProductCard v-for="x in flash" :key="x.flash.id" :p="x.product" :flash="x.flash" /></div>
        </section>
        <section v-if="all.length" class="block">
          <div class="bh"><h2>Sản phẩm nổi bật</h2><router-link to="/products">Xem tất cả →</router-link></div>
          <div class="grid grid-4"><ProductCard v-for="p in all.slice(0, 12)" :key="p.id" :p="p" /></div>
        </section>
        <section v-if="auctions.length" class="block">
          <div class="bh"><h2>Đấu giá hàng hiếm</h2><router-link to="/auctions">Tất cả phiên →</router-link></div>
          <div class="grid grid-3">
            <router-link v-for="a in auctions" :key="a.id" :to="`/auctions/${a.id}`" class="tile">
              <img :src="a.images?.[0]" :alt="a.title" loading="lazy" />
              <span :class="['live', a.status]">{{ a.status === 'LIVE' ? '● Đang đấu giá' : a.status === 'SCHEDULED' ? 'Sắp mở' : 'Đã kết thúc' }}</span>
              <div class="cap"><span>{{ a.title }}</span><small>{{ vnd(a.currentPrice) }} · <Countdown :to="a.status === 'LIVE' ? a.endTime : a.startTime" /></small></div>
            </router-link>
          </div>
        </section>
      </div>
    </div>
  </div>
</template>
<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import api from '../api'
import Countdown from '../components/Countdown.vue'
import Skeleton from '../components/Skeleton.vue'
import ProductCard from '../components/ProductCard.vue'
import HeroV2 from '../components/HeroV2.vue'
import { vnd, loadCatalog } from '../format'
const all = ref([]), loading = ref(true), auctions = ref([]), flash = ref([]), catalogError = ref(false)
const flashEnd = computed(() => flash.value.filter(x => x.live).map(x => x.flash.endTime).sort()[0])
let flashTimer
async function loadProducts() {
  loading.value = true; catalogError.value = false
  try {
    const { data } = await api.get('/products', { params: { size: 24, sort: 'bestseller' } })
    all.value = data.content || []
  } catch { catalogError.value = true } finally { loading.value = false }
}
async function loadFlash() {
  if (document.hidden) return
  try {
    const { data } = await api.get('/flash-sales')
    flash.value = data.filter(e => e.live).slice(0, 4)
  } catch {}
}
onMounted(() => {
  Promise.resolve(loadCatalog()).catch(() => {})
  loadProducts(); loadFlash()
  api.get('/auctions').then(({ data }) => {
    const active = data.filter(a => a.status === 'LIVE' || a.status === 'SCHEDULED')
    auctions.value = (active.length ? active : data).slice(0, 3)
  }).catch(() => {})
  flashTimer = setInterval(loadFlash, 15000)
})
onUnmounted(() => clearInterval(flashTimer))
</script>
<style scoped>
.hsections { display: flex; flex-direction: column; }
.block { margin-top: 24px; }
.bh { display: flex; justify-content: space-between; align-items: baseline; }
.bh h2 { font-size: 1.15rem; margin-bottom: 10px; }
.bh a { color: var(--muted); font-size: .85rem; }
.bh .cd { font-size: .8rem; color: var(--danger); margin-left: 8px; font-weight: 600; }
.tile { aspect-ratio: 16/9.5; }
.live { position: absolute; top: 10px; left: 10px; background: rgba(0,0,0,.6); color: #fff; font-size: .72rem; font-weight: 700; padding: 4px 8px; border-radius: 4px; z-index: 1; }
.live.LIVE { background: var(--danger); }
</style>
