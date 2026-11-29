<template>
  <div>
    <h1>Quản lý khách hàng</h1>
    <div class="row" style="margin-bottom:14px"><input v-model="pg.q.value" class="input" style="max-width:320px" placeholder="Tìm theo tên, email, SĐT..." aria-label="Tìm khách" />
      <select v-model="roleF" class="input" style="width:auto" aria-label="Lọc vai trò"><option value="">Mọi vai trò</option><option>USER</option><option>STAFF</option><option>ADMIN</option></select>
      <select v-model="pg.sort.value" class="input" style="width:auto" aria-label="Sắp xếp"><option v-for="(o, k) in pg.sorts" :key="k" :value="k">{{ o.label }}</option></select>
      <span class="small muted">{{ pg.total.value }} khách</span></div>
    <div class="card table-wrap">
      <table class="table">
        <thead><tr><th>ID</th><th>Họ tên</th><th>Email</th><th>SĐT</th><th>Đăng nhập</th><th>Vai trò</th><th>Hạng / Điểm</th><th>Số đơn</th><th>Tổng chi tiêu</th><th>Ngày tạo</th><th /></tr></thead>
        <tbody><tr v-for="c in pg.items.value" :key="c.user.id" :class="{ off: c.user.locked }">
          <td>{{ c.user.id }}</td><td><b>{{ c.user.fullName }}</b></td><td>{{ c.user.email }}</td><td>{{ c.user.phone }}</td>
          <td class="small">{{ c.user.provider }}</td>
          <td><select v-if="auth.isAdmin" class="input sel" :value="c.user.role" @change="setRole(c.user, $event.target.value)"><option>USER</option><option>STAFF</option><option>ADMIN</option></select><span v-else class="badge">{{ c.user.role }}</span></td>
          <td><b>{{ c.user.tier }}</b><div class="small">{{ c.user.points }} điểm <a href="#" @click.prevent="points(c.user)">± điều chỉnh</a></div></td>
          <td>{{ c.orderCount }}</td><td class="price">{{ vnd(c.totalSpent) }}</td><td class="small">{{ d(c.user.createdAt) }}</td>
          <td><button :class="['btn btn-sm', c.user.locked ? '' : 'btn-danger']" @click="patch(c.user, { locked: !c.user.locked })">{{ c.user.locked ? 'Mở khoá' : 'Khoá' }}</button></td>
        </tr></tbody>
      </table>
      <p v-if="!pg.items.value.length && !pg.loading.value" class="muted" style="padding:12px">Không có khách hàng phù hợp.</p>
      <Pager :p="pg" />
    </div>
    <div v-if="err" class="alert alert-error" style="margin-top:12px">{{ err }}</div>

  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import Pager from '../../components/Pager.vue'
import { useServerPaged } from '../../composables/usePaged'
import api, { errMsg } from '../../api'
import { vnd, d } from '../../format'
import { useAuth } from '../../stores/auth'
const auth = useAuth()
import { useRoute } from 'vue-router'
const roleF = ref(''), err = ref('')
const pg = useServerPaged('/admin/customers', { size: 25, filters: () => ({ 'f.role': roleF.value }),
  sorts: { new: { label: 'Mới nhất', sort: 'user.id,desc' }, spent: { label: 'Chi tiêu cao', sort: 'totalSpent,desc' }, orders: { label: 'Nhiều đơn', sort: 'orderCount,desc' }, name: { label: 'Tên A→Z', sort: 'user.fullName' } } })
const route = useRoute(); if (route.query.q) pg.q.value = String(route.query.q)
async function load() { await pg.reload() }
async function patch(u, body) { err.value = ''; try { await api.patch(`/admin/customers/${u.id}`, body) } catch (e) { err.value = errMsg(e) } load() }
async function setRole(u, role) { err.value = ''; try { await api.patch(`/admin/staff/${u.id}/role`, { role }) } catch (e) { err.value = errMsg(e) } load() }
function points(u) {
  const v = prompt(`Cộng/trừ điểm cho ${u.fullName} (vd 50 hoặc -20):`); if (!v || isNaN(+v)) return
  const reason = prompt('Lý do:', +v > 0 ? 'Tặng điểm tri ân' : 'Điều chỉnh điểm') || undefined
  patch(u, { pointsDelta: +v, reason })
}
onMounted(load)
</script>
<style scoped>
.sel { padding: 5px 8px; width: 100px; } .off { opacity: .55; }
</style>
