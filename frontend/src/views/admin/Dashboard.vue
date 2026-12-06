<template>
  <div>
    <div class="row between" style="margin-bottom:16px">
      <h1>Tổng quan quản trị</h1>
      <button class="btn btn-sm btn-outline" :disabled="loading" @click="load">{{ loading ? 'Đang tải…' : 'Làm mới' }}</button>
    </div>
    <div v-if="err" class="alert alert-error">{{ err }}</div>
    <div class="grid grid-4" style="margin-bottom:18px">
      <div class="card"><div class="small muted">Tổng doanh thu</div><div class="price" style="font-size:1.3rem">{{ vnd(stats.revenue || 0) }}</div></div>
      <div class="card"><div class="small muted">Tổng đơn hàng</div><div class="price" style="font-size:1.3rem">{{ stats.orders || 0 }}</div></div>
      <div class="card"><div class="small muted">Chờ xác nhận</div><div class="price" style="font-size:1.3rem">{{ stats.pending || 0 }}</div></div>
      <div class="card"><div class="small muted">Khách hàng / SP</div><div class="price" style="font-size:1.3rem">{{ stats.customers || 0 }} / {{ stats.products || 0 }}</div></div>
    </div>
    <div class="grid grid-2">
      <div class="card table-wrap">
        <div class="row between" style="margin-bottom:10px"><h3>Đơn hàng gần đây</h3><router-link to="/admin/orders" class="small">Xem tất cả →</router-link></div>
        <table class="table">
          <thead><tr><th>Mã đơn</th><th>Khách</th><th>Tổng</th><th>Trạng thái</th></tr></thead>
          <tbody>
            <tr v-for="o in recentOrders" :key="o.id">
              <td><b>{{ o.code }}</b></td>
              <td>{{ o.buyerName }}</td>
              <td>{{ vnd(o.total) }}</td>
              <td><span :class="['badge', 'badge-' + o.status]">{{ ORDER_STATUS[o.status] || o.status }}</span></td>
            </tr>
          </tbody>
        </table>
      </div>
      <div class="card">
        <div class="row between" style="margin-bottom:10px"><h3>Cảnh báo tồn kho thấp</h3><router-link to="/admin/inventory" class="small">Kho hàng →</router-link></div>
        <p v-if="!lowStock.length" class="small muted">Kho hàng ổn định.</p>
        <div v-for="p in lowStock" :key="p.id" class="row between" style="padding:6px 0;border-bottom:1px solid var(--border)">
          <span class="small">{{ p.name }}</span>
          <b class="small" style="color:var(--danger)">Còn {{ p.stock }}</b>
        </div>
      </div>
    </div>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import api, { errMsg } from '../../api'
import { vnd, ORDER_STATUS } from '../../format'
const stats = ref({}), recentOrders = ref([]), lowStock = ref([]), loading = ref(false), err = ref('')
async function load() {
  loading.value = true; err.value = ''
  try {
    const [d, o, inv] = await Promise.all([
      api.get('/admin/dashboard').catch(() => ({ data: {} })),
      api.get('/admin/orders').catch(() => ({ data: [] })),
      api.get('/admin/products').catch(() => ({ data: [] }))
    ])
    const ds = d.data || {}
    const orderList = Array.isArray(o.data) ? o.data : (o.data?.content || [])
    const prodList = Array.isArray(inv.data) ? inv.data : (inv.data?.content || [])
    stats.value = {
      revenue: ds.revenue ?? orderList.filter(x => x.status !== 'CANCELLED').reduce((s, x) => s + (x.total || 0), 0),
      orders: ds.totalOrders ?? orderList.length,
      pending: ds.pendingOrders ?? orderList.filter(x => x.status === 'PENDING').length,
      customers: ds.totalCustomers ?? ds.customers ?? 0,
      products: ds.totalProducts ?? prodList.length
    }
    recentOrders.value = orderList.slice(0, 8)
    lowStock.value = prodList.filter(p => (p.stock ?? 0) <= 5).slice(0, 8)
  } catch (e) { err.value = errMsg(e) } finally { loading.value = false }
}
onMounted(load)
</script>
