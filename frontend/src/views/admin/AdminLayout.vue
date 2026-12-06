<template>
  <div :class="['admin', { mini: collapsed }]">
    <div v-if="navigating || apiPending > 0" class="admin-top-loader" aria-hidden="true" />
    <transition name="adm-fade"><div v-if="drawer" class="scrim" @click="drawer = false" /></transition>
    <aside :class="['side', { open: drawer }]" aria-label="Menu quản trị">
      <div class="side-top">
        <router-link to="/" class="logo"><img src="/images/logo-mark.png" alt="Ares Toys" /><span class="lbl"><b>Ares</b> <em>Toys</em></span></router-link>
        <button class="collapse" :title="collapsed ? 'Mở rộng' : 'Thu gọn'" @click="collapsed = !collapsed">{{ collapsed ? '»' : '«' }}</button>
      </div>
      <nav>
        <router-link v-for="m in menu" :key="m.to" :to="m.to" :exact-active-class="m.exact ? 'on' : ''" :active-class="m.exact ? '' : 'on'" :title="collapsed ? m.label : null"><svg viewBox="0 0 24 24" aria-hidden="true"><path :d="m.d"/></svg><span class="lbl">{{ m.label }}</span></router-link>
      </nav>
      <div class="foot">
        <div class="admin-user-row lbl">
          <div class="admin-avatar"><span>{{ (auth.user?.fullName || '?').split(' ').pop()[0] }}</span></div>
          <div class="admin-user-info"><b>{{ auth.user?.fullName }}</b><small class="muted">{{ auth.user?.role }}</small></div>
        </div>
        <router-link to="/" class="small lbl">← Về cửa hàng</router-link>
        <a href="#" class="small lbl" @click.prevent="logout">Đăng xuất</a>
      </div>
    </aside>
    <div class="main">
      <header class="topbar">
        <button class="burger" aria-label="Mở menu" @click="drawer = true"><i /><i /><i /></button>
        <button class="kbtn" @click="pal?.toggle()"><svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2.2"><circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/></svg><span>Tìm nhanh…</span><kbd>Ctrl K</kbd></button>
        <div v-if="apiPending > 0" class="adm-sync-pill"><i class="adm-sync-dot" /><span>Đang đồng bộ…</span></div>
        <div v-else class="adm-live-pill"><i class="adm-live-led" /><span>Trực tuyến</span><time class="adm-clock">{{ clockStr }}</time></div>
        <div class="bellwrap">
          <button :class="['bell', { 'has-unread': unread > 0 }]" @click="toggleBell"><svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2"><path d="M18 8a6 6 0 0 0-12 0c0 7-3 9-3 9h18s-3-2-3-9M13.7 21a2 2 0 0 1-3.4 0"/></svg><b v-if="unread" class="cnt">{{ unread }}</b></button>
          <div v-if="bell" class="npanel">
            <div class="nh"><b>Thông báo</b><button v-if="unread" class="lnk" @click="readAll">Đánh dấu đã đọc</button></div>
            <div v-if="!notes.length" class="none">Chưa có thông báo.</div>
            <router-link v-for="n in notes" :key="n.id" :to="n.link || '/admin'" :class="['ni', { unread: !n.read }]" @click="bell = false"><b>{{ n.title }}</b><small>{{ n.body }}</small></router-link>
          </div>
        </div>
      </header>
      <main class="content">
        <div v-if="denied" class="card"><h1>Không có quyền</h1><p class="muted">Tài khoản nhân viên chưa được cấp quyền truy cập mục này.</p></div>
        <router-view v-else v-slot="{ Component, route: r }">
          <transition name="adm-page" mode="out-in"><component :is="Component" :key="r.path" /></transition>
        </router-view>
      </main>
    </div>
    <CommandPalette ref="pal" :pages="menu" />
  </div>
</template>
<script setup>
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
import CommandPalette from '../../components/CommandPalette.vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuth } from '../../stores/auth'
import api, { apiPending } from '../../api'
const auth = useAuth(), router = useRouter(), route = useRoute()
const navigating = ref(false)
const fmtClock = () => new Date().toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit', second: '2-digit', hour12: false })
const clockStr = ref(fmtClock())
let stopBeforeResolve, stopAfterEach, clockTimer
const ALL = [
  { to: '/admin', label: 'Tổng quan', d: 'M3 13h8V3H3zm10 8h8V11h-8zM3 21h8v-6H3zm10-18v6h8V3z', exact: true },
  { to: '/admin/products', key: 'products', label: 'Sản phẩm', d: 'M5 17h14l-1.5-6.5A2 2 0 0 0 15.6 9H8.4a2 2 0 0 0-1.9 1.5zM7 17v2m10-2v2' },
  { to: '/admin/catalog', key: 'catalog', label: 'Danh mục & hãng', d: 'M4 4h7v7H4zm9 0h7v7h-7zM4 13h7v7H4zm9 0h7v7h-7z' },
  { to: '/admin/inventory', key: 'inventory', label: 'Kho hàng', d: 'M3 7l9-4 9 4v10l-9 4-9-4zM3 7l9 4 9-4M12 11v10' },
  { to: '/admin/orders', key: 'orders', label: 'Đơn hàng', d: 'M6 2h12v20l-3-2-3 2-3-2-3 2zM9 7h6M9 11h6M9 15h4' },
  { to: '/admin/returns', key: 'returns', label: 'Đổi trả / hoàn tiền', d: 'M3 12a9 9 0 1 0 3-6.7L3 8M3 3v5h5' },
  { to: '/admin/customers', key: 'customers', label: 'Khách hàng', d: 'M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2M9 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8' },
  { to: '/admin/promotions', key: 'promotions', label: 'Voucher', d: 'M20 12v9H4v-9M2 7h20v5H2zm10 14V7' },
  { to: '/admin/auctions', key: 'auctions', label: 'Đấu giá hàng hiếm', d: 'm14 13-8.5 8.5a2.1 2.1 0 0 1-3-3L11 10m5 6 6-6m-14-2 6-6m-3 3 8 8' },
  { to: '/admin/tickets', key: 'tickets', label: 'Phiếu hỗ trợ', d: 'M4 4h16v12H8l-4 4zM8 9h8M8 12h5' },
  { to: '/admin/analytics', key: 'analytics', label: 'Doanh số theo nhóm', d: 'M3 3v18h18M7 15v3m4-7v7m4-10v10m4-6v6' },
  { to: '/admin/bots', label: 'Bot Zalo · Tele · Discord', d: 'M12 2a4 4 0 0 1 4 4v2h2a2 2 0 0 1 2 2v6a2 2 0 0 1-2 2h-3l-3 3-3-3H6a2 2 0 0 1-2-2v-6a2 2 0 0 1 2-2h2V6a4 4 0 0 1 4-4z', admin: true }
]
const allowed = ref(null)
const menu = computed(() => ALL.filter(m => (!m.admin || auth.isAdmin) && (auth.isAdmin || !m.key || !allowed.value || allowed.value.includes(m.key))))
const denied = computed(() => { if (auth.isAdmin || !allowed.value) return false; const m = ALL.find(x => x.key && route.path.startsWith(x.to)); return !!m && !allowed.value.includes(m.key) })
const collapsed = ref(localStorage.getItem('adminMini') === '1'), drawer = ref(false)
watch(collapsed, v => localStorage.setItem('adminMini', v ? '1' : '0'))
watch(() => route.fullPath, () => { drawer.value = false })
const pal = ref(), bell = ref(false), notes = ref([]), unread = ref(0)
let poll
const loadNotes = async (force = false) => { if (!force && document.hidden) return; try { const r = await api.get('/account/notifications'); notes.value = r.data.items.slice(0, 15); unread.value = r.data.unread } catch {} }
const toggleBell = () => { bell.value = !bell.value; if (bell.value) loadNotes(true) }
const readAll = async () => { await api.post('/account/notifications/read'); notes.value.forEach(n => (n.read = true)); unread.value = 0 }
const outside = e => { if (bell.value && !e.target.closest('.bellwrap')) bell.value = false }
onMounted(async () => {
  stopBeforeResolve = router.beforeResolve((to, from) => { if (to.path !== from.path) navigating.value = true })
  stopAfterEach = router.afterEach(() => { navigating.value = false })
  clockTimer = setInterval(() => { clockStr.value = fmtClock() }, 1000)
  loadNotes(); poll = setInterval(loadNotes, 30000); document.addEventListener('click', outside)
  if (!auth.isAdmin) try { allowed.value = (await api.get('/admin/permissions')).data.staff } catch {}
})
onUnmounted(() => { stopBeforeResolve?.(); stopAfterEach?.(); clearInterval(clockTimer); clearInterval(poll); document.removeEventListener('click', outside) })
const logout = () => { auth.logout(); router.push('/login') }
</script>
<style scoped>
.admin { display: flex; min-height: 100vh; background: var(--bg); }
.side { width: 248px; flex-shrink: 0; background: var(--surface); border-right: 1px solid var(--border); padding: 18px 12px; display: flex; flex-direction: column; position: sticky; top: 0; height: 100vh; }
.side-top { display: flex; align-items: center; justify-content: space-between; margin: 0 4px 18px 8px; }
.logo { display: inline-flex; align-items: center; gap: 8px; color: var(--text); font-size: 1.15rem; font-weight: 700; text-decoration: none; }
.logo img { height: 28px; } .logo b { color: #f05a1a; } .logo em { font-style: normal; }
.collapse { width: 30px; height: 30px; border: 1px solid var(--border); background: none; color: var(--text); cursor: pointer; }
nav a { display: flex; align-items: center; gap: 12px; color: var(--text-2); padding: 9px 12px; margin-bottom: 2px; font-size: .92rem; }
nav svg { width: 20px; height: 20px; flex-shrink: 0; fill: none; stroke: currentColor; stroke-width: 1.8; }
nav a:hover { background: rgba(0,0,0,.05); color: var(--text); } nav a.on { background: var(--bronze-soft); color: var(--text); }
.foot { margin-top: auto; display: flex; flex-direction: column; gap: 8px; padding: 14px 8px 4px; border-top: 1px solid var(--border); }
.admin-user-row { display: flex; align-items: center; gap: 10px; }
.admin-avatar { width: 34px; height: 34px; border-radius: 50%; background: var(--accent); color: #fff; display: flex; align-items: center; justify-content: center; font-weight: 800; }
.admin-user-info { display: flex; flex-direction: column; } .foot a { color: var(--muted); }
.mini .side { width: 68px; } .mini .lbl, .mini .logo span { display: none; } .mini nav a { justify-content: center; padding: 10px 0; }
.main { flex: 1; min-width: 0; display: flex; flex-direction: column; }
.topbar { position: sticky; top: 0; z-index: 30; display: flex; align-items: center; gap: 10px; height: 56px; padding: 0 24px; background: var(--surface); border-bottom: 1px solid var(--border); }
.burger { display: none; width: 40px; height: 40px; border: none; background: none; flex-direction: column; justify-content: center; align-items: center; gap: 5px; color: var(--text); }
.burger i { width: 20px; height: 2px; background: currentColor; }
.kbtn { display: flex; align-items: center; gap: 8px; height: 38px; padding: 0 12px; width: min(360px, 100%); border: 1px solid var(--border); background: var(--bg); color: var(--muted); cursor: pointer; }
.kbtn span { flex: 1; text-align: left; }
.bellwrap { position: relative; margin-left: auto; }
.adm-sync-pill, .adm-live-pill { display: inline-flex; align-items: center; gap: 7px; padding: 5px 11px; border-radius: 999px; background: var(--bg-2); border: 1px solid var(--border); font-size: .76rem; font-weight: 600; }
.adm-live-led { width: 8px; height: 8px; border-radius: 50%; background: #22c55e; }
.adm-clock { font-family: ui-monospace, monospace; font-size: .74rem; color: var(--muted); }
.bell { position: relative; width: 40px; height: 40px; border: none; background: none; color: var(--text); cursor: pointer; }
.cnt { position: absolute; top: 2px; right: 0; min-width: 18px; height: 18px; border-radius: 9px; background: var(--danger); color: #fff; font-size: .66rem; display: grid; place-items: center; }
.npanel { position: absolute; right: 0; top: 46px; width: min(360px, 92vw); max-height: 440px; overflow-y: auto; background: var(--surface); border: 1px solid var(--border); z-index: 60; }
.nh { display: flex; justify-content: space-between; padding: 12px 14px; border-bottom: 1px solid var(--border); }
.ni { display: block; padding: 10px 14px; border-bottom: 1px solid var(--border); color: var(--text); }
.none { padding: 16px; color: var(--muted); }
.content { flex: 1; padding: 24px; min-width: 0; }
@media (max-width: 899px) { .side { position: fixed; z-index: 200; left: 0; top: 0; bottom: 0; transform: translateX(-100%); } .side.open { transform: none; } .burger { display: flex; } .scrim { position: fixed; inset: 0; z-index: 190; background: rgba(0,0,0,.4); } }
</style>
