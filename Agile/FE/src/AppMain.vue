<script setup lang="ts">
import type { App } from 'vue'
import { computed, getCurrentInstance, ref } from 'vue'
import { darkTheme } from 'naive-ui'
import { installRouter } from '@/router'
import { installPinia, useAppStore } from '@/store'
import { naiveI18nOptions } from '@/utils'

const initializationPromise = (async () => {
  const app = getCurrentInstance()?.appContext.app
  if (!app) {
    return false
  }

  await installPinia(app)
  await installRouter(app)

  const modules = import.meta.glob<{ install: (app: App) => void }>(
    './modules/*.ts',
    { eager: true },
  )

  Object.values(modules).forEach(module => app.use(module))
  return true
})()

await initializationPromise

const appStore = useAppStore()
const isReady = ref(true)

const naiveLocale = computed(() => {
  return (naiveI18nOptions as any)[appStore.lang]
    ? (naiveI18nOptions as any)[appStore.lang]
    : naiveI18nOptions.enUS
})
</script>

<template>
  <n-config-provider
    class="wh-full"
    inline-theme-disabled
    :theme="appStore.colorMode === 'dark' ? darkTheme : null"
    :locale="naiveLocale.locale"
    :date-locale="naiveLocale.dateLocale"
    :theme-overrides="appStore.theme"
  >
    <naive-provider>
      <router-view v-if="isReady" />
      <Watermark :show-watermark="appStore.showWatermark" />
    </naive-provider>
  </n-config-provider>
</template>
