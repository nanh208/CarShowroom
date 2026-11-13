<template>
  <div :class="['admin', { mini: collapsed }]">
    <div v-if="drawer" class="scrim" @click="drawer = false" />
    <aside :class="['side', { open: drawer }]" aria-label="Menu quản trị">
      <div class="side-top">
        <router-link to="/" class="logo"><span>ARES</span> <b>TOYS</b></router-link>
        <button class="collapse" :aria-label="collapsed ? 'Mở rộng menu' : 'Thu gọn menu'" :title="collapsed ? 'Mở rộng' : 'Thu gọn'" @click="collapsed = !collapsed">{{ collapsed ? '»' : '«' }}</button>
      </div>
      <nav>
        <router-link v-for="m in menu" :key="m.to" :to="m.to" :exact-active-class="m.exact ? 'on' : ''" :active-class="m.exact ? '' : 'on'" :title="collapsed ? m.label : null"><svg viewBox="0 0 24 24" aria-hidden="true"><path :d="m.d"/></svg><span class="lbl">{{ m.label }}</span></router-link>
      </nav>
      <div class="foot">
        <div class="small muted lbl">{{ auth.user?.fullName }} · <b>{{ auth.user?.role }}</b></div>
        <router-link v-if="auth.isAdmin" to="/admin/appearance" class="small lbl">🎨 Giao diện toàn site</router-link>
        <router-link to="/" class="small lbl">← Về cửa hàng</router-link>
        <a href="#" class="small lbl" @click.prevent="logout">Đăng xuất</a>
      </div>
    </aside>
    <div class="main">
      <header class="topbar">
        <button class="burger" aria-label="Mở menu" @click="drawer = true"><i /><i /><i /></button>
        <button class="kbtn" @click="pal?.toggle()"><svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2.2" aria-hidden="true"><circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/></svg><span>Tìm nhanh…</span><kbd>Ctrl K</kbd></button>
        <div class="bellwrap">
          <button class="bell" :aria-label="`Thông báo (${unread} chưa đọc)`" @click="toggleBell"><svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><path d="M18 8a6 6 0 0 0-12 0c0 7-3 9-3 9h18s-3-2-3-9M13.7 21a2 2 0 0 1-3.4 0"/></svg><b v-if="unread" class="cnt">{{ unread }}</b></button>
          <div v-if="bell" class="npanel">
            <div class="nh"><b>Thông báo</b><button v-if="unread" class="lnk" @click="readAll">Đánh dấu đã đọc</button></div>
            <div v-if="!notes.length" class="none">Chưa có thông báo.</div>
            <router-link v-for="n in notes" :key="n.id" :to="n.link || '/admin'" :class="['ni', { unread: !n.read }]" @click="bell = false"><b>{{ n.title }}</b><small>{{ n.body }}</small></router-link>
          </div>
        </div>
      </header>
      <main class="content">
        <div v-if="denied" class="card"><h1>Không có quyền</h1><p class="muted">Tài khoản nhân viên chưa được cấp quyền truy cập mục này. Liên hệ quản trị viên.</p></div>
        <router-view v-else />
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
import api from '../../api'
const auth = useAuth(), router = useRouter(), route = useRoute()
const allowed = ref(null)
const menu = computed(() => ALL.filter(m => (!m.admin || auth.isAdmin) && (auth.isAdmin || !m.key || !allowed.value || allowed.value.includes(m.key))))
const denied = computed(() => { if (auth.isAdmin || !allowed.value) return false; const m = ALL.find(x => x.key && route.path.startsWith(x.to)); return !!m && !allowed.value.includes(m.key) })
const collapsed = ref(localStorage.getItem('adminMini') === '1'), drawer = ref(false)
watch(collapsed, v => localStorage.setItem('adminMini', v ? '1' : '0'))
watch(() => route.fullPath, () => { drawer.value = false })
const pal = ref()
// Thông báo cho nhân viên (tồn kho thấp, …)
const bell = ref(false), notes = ref([]), unread = ref(0)
let poll
const loadNotes = async () => { try { const r = await api.get('/account/notifications'); notes.value = r.data.items.slice(0, 15); unread.value = r.data.unread } catch {} }
const toggleBell = () => { bell.value = !bell.value; if (bell.value) loadNotes() }
const readAll = async () => { await api.post('/account/notifications/read'); notes.value.forEach(n => (n.read = true)); unread.value = 0 }
const outside = e => { if (bell.value && !e.target.closest('.bellwrap')) bell.value = false }
onMounted(async () => {
  loadNotes(); poll = setInterval(loadNotes, 30000); document.addEventListener('click', outside)
  if (!auth.isAdmin) try { allowed.value = (await api.get('/admin/permissions')).data.staff } catch {}
})
onUnmounted(() => { clearInterval(poll); document.removeEventListener('click', outside) })
const logout = () => { auth.logout(); router.push('/login') }
</script>
<style scoped>
.admin { display: flex; min-height: 100vh; background: var(--bg); }
.side { width: 248px; flex-shrink: 0; background: var(--surface); border-right: 1px solid var(--border); padding: 18px 12px; overflow-y: auto; overscroll-behavior: contain; display: flex; flex-direction: column; position: sticky; top: 0; height: 100vh; transition: width .2s ease-out; }
.side-top { display: flex; align-items: center; justify-content: space-between; margin: 0 4px 18px 8px; }
.logo { color: var(--text); font-size: 1.05rem; letter-spacing: .14em; white-space: nowrap; overflow: hidden; } .logo b { color: var(--accent); }
.collapse { width: 30px; height: 30px; border: 1px solid var(--border); background: none; color: var(--text); cursor: pointer; flex-shrink: 0; }
nav a { display: flex; align-items: center; gap: 12px; color: var(--text-2); padding: 9px 12px; margin-bottom: 2px; font-size: .92rem; font-weight: 500; position: relative; white-space: nowrap; }
nav svg { width: 20px; height: 20px; flex-shrink: 0; fill: none; stroke: currentColor; stroke-width: 1.8; stroke-linecap: round; stroke-linejoin: round; }
nav a:hover { background: rgba(0,0,0,.05); color: var(--text); }
nav a.on { background: var(--bronze-soft); color: var(--text); } nav a.on svg { color: var(--accent); }
nav a.on::before { content: ''; position: absolute; left: -12px; top: 8px; bottom: 8px; width: 3px; background: var(--accent); }
.foot { margin-top: auto; display: flex; flex-direction: column; gap: 8px; padding: 14px 8px 4px; border-top: 1px solid var(--border); }
.foot a { color: var(--muted); } .foot a:hover { color: var(--text); }
.mini .side { width: 68px; } .mini .lbl, .mini .logo span { display: none; } .mini .side-top { flex-direction: column; gap: 10px; margin-left: 4px; } .mini nav a { justify-content: center; padding: 10px 0; }
.main { flex: 1; min-width: 0; display: flex; flex-direction: column; }
.topbar { position: sticky; top: 0; z-index: 30; display: flex; align-items: center; gap: 10px; height: 56px; padding: 0 clamp(14px, 3vw, 40px); background: var(--surface); border-bottom: 1px solid var(--border); }
.burger { display: none; width: 40px; height: 40px; border: none; background: none; flex-direction: column; justify-content: center; align-items: center; gap: 5px; cursor: pointer; color: var(--text); }
.burger i { width: 20px; height: 2px; background: currentColor; }
.kbtn { display: flex; align-items: center; gap: 8px; height: 38px; padding: 0 12px; width: min(420px, 100%); border: 1px solid var(--border); background: var(--bg); color: var(--muted); font: 500 .88rem inherit; font-family: inherit; cursor: pointer; }
.kbtn span { flex: 1; text-align: left; } .kbtn kbd { font: 600 .68rem ui-monospace, monospace; padding: 2px 6px; border: 1px solid var(--border); background: var(--surface); }
.bellwrap { position: relative; margin-left: auto; }
.bell { position: relative; width: 40px; height: 40px; border: none; background: none; color: var(--text); cursor: pointer; display: grid; place-items: center; }
.cnt { position: absolute; top: 2px; right: 0; min-width: 18px; height: 18px; padding: 0 4px; border-radius: 9px; background: var(--danger); color: #fff; font-size: .66rem; display: grid; place-items: center; }
.npanel { position: absolute; right: 0; top: 46px; width: min(360px, calc(100vw - 24px)); max-height: 440px; overflow-y: auto; background: var(--surface); border: 1px solid var(--border); box-shadow: 0 24px 48px -12px rgba(0,0,0,.3); z-index: 60; }
.nh { display: flex; justify-content: space-between; padding: 12px 14px; border-bottom: 1px solid var(--border); position: sticky; top: 0; background: var(--surface); }
.lnk { background: none; border: none; color: var(--accent); font: 600 .8rem inherit; font-family: inherit; cursor: pointer; }
.ni { display: block; padding: 10px 14px; border-bottom: 1px solid var(--border); color: var(--text); } .ni.unread { background: var(--bronze-soft); } .ni b { display: block; font-size: .86rem; } .ni small { color: var(--muted); }
.none { padding: 16px; color: var(--muted); }
.content { flex: 1; padding: clamp(16px, 3vw, 40px) clamp(14px, 3vw, 44px); min-width: 0; }
.scrim { display: none; }
:deep(.card) { padding: clamp(14px, 2vw, 24px); }
:deep(h1) { font-size: clamp(1.5rem, 1.1rem + 1.6vw, 2rem); font-weight: 800; letter-spacing: -.02em; margin-bottom: clamp(16px, 2.5vw, 32px); }
@media (max-width: 899px) {
  .side { position: fixed; z-index: 200; left: 0; top: 0; bottom: 0; width: min(280px, 84vw) !important; transform: translateX(-100%); transition: transform .22s ease-out; box-shadow: 12px 0 40px rgba(0,0,0,.25); }
  .side.open { transform: none; } .mini .lbl, .mini .logo span { display: initial; } .mini nav a { justify-content: flex-start; padding: 9px 12px; }
  .collapse { display: none; } .burger { display: flex; }
  .scrim { display: block; position: fixed; inset: 0; z-index: 190; background: rgba(0,0,0,.4); }
  .kbtn kbd { display: none; }
  :deep(.row.between) { flex-wrap: wrap; gap: 10px; }
  :deep(.row.between > .input) { max-width: 100% !important; width: 100%; }
}
@media (prefers-reduced-motion: reduce) { .side { transition: none; } }
</style>
