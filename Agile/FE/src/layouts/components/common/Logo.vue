<script setup lang="ts">
import { useAppStore } from '@/store'
import projectLogo from '@/assets/svg-icons/logo.png'

const router = useRouter()
const appStore = useAppStore()

const name = import.meta.env.VITE_APP_NAME || 'TechFlow Laptop'

const hidenLogoText = computed(() => {
  if (['sidebar', 'mixed-sidebar', 'horizontal'].includes(appStore.layoutMode)) {
    return false
  }
  if (['two-column', 'mixed-two-column'].includes(appStore.layoutMode)) {
    return true
  }
  return appStore.collapsed
})

const homePath = computed(() => import.meta.env.VITE_HOME_PATH || '/monitor/stats')
</script>

<template>
  <div
    class="h-60px flex-center cursor-pointer gap-3 p-x-2 brand-text"
    @click="router.push(homePath)"
  >
    <div class="brand-badge">
      <img :src="projectLogo" alt="TechFlow Logo" class="brand-logo">
    </div>
    <div
      v-show="!hidenLogoText"
      class="brand-copy"
    >
      <span class="brand-title text-ellipsis overflow-hidden whitespace-nowrap">{{ name }}</span>
      <span class="brand-subtitle">Trung tâm quản trị</span>
    </div>
  </div>
</template>

<style scoped>
.brand-text {
  color: #0f172a;
}

.brand-badge {
  display: grid;
  place-items: center;
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: linear-gradient(145deg, #0f6cbd, #06233f);
  color: #f8fafc;
  box-shadow: 0 10px 25px rgba(15, 108, 189, 0.25);
}

.brand-logo {
  width: 28px;
  height: 28px;
  object-fit: contain;
}

.brand-copy {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.brand-title {
  font-size: 1rem;
  font-weight: 900;
  letter-spacing: 0.04em;
  color: #0f172a;
}

.brand-subtitle {
  font-size: 0.68rem;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  color: #0f6cbd;
}
</style>
