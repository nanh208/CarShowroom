<template>
  <div class="cw">
    <button class="cw-fab" :aria-expanded="open" aria-label="Trợ lý AI ARES" @click="open = !open">{{ open ? '✕' : '💬 Trợ lý AI' }}</button>
    <div v-if="open" class="cw-box card">
      <div class="cw-head"><b>Trợ lý ARES Toys</b><button class="cw-x" @click="open = false">✕</button></div>
      <div ref="log" class="cw-log">
        <div v-for="(m, i) in msgs" :key="i" :class="['cw-m', m.role]">{{ m.text }}</div>
      </div>
      <form class="cw-in" @submit.prevent="send">
        <input v-model.trim="text" class="input" placeholder="Hỏi tìm xe, giá, đơn hàng…" :disabled="busy" />
        <button class="btn btn-sm" :disabled="busy || !text">Gửi</button>
      </form>
    </div>
  </div>
</template>
<script setup>
import { ref, nextTick } from 'vue'
import api from '../api'
const open = ref(false), text = ref(''), busy = ref(false), log = ref(null)
const msgs = ref([{ role: 'bot', text: 'Xin chào! Mình là trợ lý ARES Toys. Bạn cần tìm mẫu xe hay hỏi thông tin đơn hàng?' }])
async function send() {
  if (!text.value || busy.value) return
  const q = text.value; text.value = ''
  msgs.value.push({ role: 'user', text: q }); busy.value = true
  try {
    const { data } = await api.post('/ai/chat', { message: q })
    msgs.value.push({ role: 'bot', text: data.reply || data.answer || data.message || 'Cảm ơn bạn đã liên hệ ARES Toys.' })
  } catch { msgs.value.push({ role: 'bot', text: 'Hiện trợ lý đang bận, bạn vui lòng thử lại sau ít giây.' }) }
  finally { busy.value = false; await nextTick(); if (log.value) log.value.scrollTop = log.value.scrollHeight }
}
</script>
<style scoped>
.cw { position: fixed; right: 18px; bottom: 20px; z-index: 120; }
.cw-fab { border: none; border-radius: 999px; background: var(--accent); color: #fff; padding: 10px 16px; font-weight: 700; cursor: pointer; box-shadow: 0 6px 20px rgba(0,0,0,.2); }
.cw-box { position: absolute; right: 0; bottom: 52px; width: min(360px, 90vw); padding: 0; overflow: hidden; box-shadow: 0 12px 36px rgba(0,0,0,.25); }
.cw-head { display: flex; justify-content: space-between; align-items: center; padding: 10px 14px; background: var(--accent); color: #fff; }
.cw-x { background: none; border: none; color: #fff; font-size: 1rem; cursor: pointer; }
.cw-log { height: 280px; overflow-y: auto; padding: 12px; display: flex; flex-direction: column; gap: 8px; }
.cw-m { padding: 8px 10px; border-radius: 8px; font-size: .86rem; max-width: 85%; white-space: pre-wrap; }
.cw-m.bot { background: var(--bg-2, #f3f4f6); align-self: flex-start; }
.cw-m.user { background: var(--accent); color: #fff; align-self: flex-end; }
.cw-in { display: flex; gap: 6px; padding: 10px; border-top: 1px solid var(--border); }
.cw-in input { flex: 1; }
</style>
