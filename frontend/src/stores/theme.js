import { ref, watch, reactive, computed } from 'vue'
export const theme = ref('v2')
document.documentElement.dataset.theme = 'v2'
export const toggleTheme = () => { theme.value = theme.value === 'v1' ? 'v2' : 'v1' }
const ls = (k, d) => { try { return localStorage.getItem(k) ?? d } catch { return d } }
export const mode = ref(ls('mode', 'light'))
export const fontScale = ref(+ls('fontScale', 1))
export const contrast = ref(ls('contrast', '0') === '1')
export const density = ref(ls('density', 'comfy'))
export const FONT_STEPS = [0.9, 1, 1.125, 1.25]
export const holiday = ref('none')
export const holidayEffect = ref(false)
export const holidayIntensity = ref('medium')
export const holidayBanner = ref('')
export const holidayAuto = ref(false)
export const holidayDecor = ref(false)
export const holidayCursor = ref(false)
export const assistant3d = ref(false)
export const visitorAssistantHidden = ref(true)
export const showAssistant3d = computed(() => false)
export const visitorEffectsPaused = ref(true)
export const effectiveHoliday = computed(() => 'none')
const applyA11y = () => {
  const h = document.documentElement
  h.dataset.mode = mode.value
  h.style.setProperty('--fs', fontScale.value)
  h.dataset.contrast = contrast.value ? 'high' : 'normal'
  h.style.colorScheme = mode.value
  h.dataset.density = density.value
}
applyA11y()
watch([mode, fontScale, contrast, density], () => {
  try {
    localStorage.setItem('mode', mode.value)
    localStorage.setItem('fontScale', fontScale.value)
    localStorage.setItem('contrast', contrast.value ? '1' : '0')
    localStorage.setItem('density', density.value)
  } catch {}
  applyA11y()
})
export const BG_DEFAULT = { bgImage: '', bgOverlay: 0.78, bgBlur: 0, bgFit: 'cover', bgAttach: 'fixed', bgPages: 'all' }
export const bg = reactive({ ...BG_DEFAULT })
export function applyAppearance(a) {
  if (!a) return
  if (a.mode && !ls('ares_user_mode', '')) mode.value = a.mode
  if (a.fontScale) fontScale.value = +a.fontScale
  if (a.density) density.value = a.density
}
export async function loadAppearance() {
  try { const r = await fetch('/api/public/appearance'); if (r.ok) applyAppearance(await r.json()) } catch {}
}
