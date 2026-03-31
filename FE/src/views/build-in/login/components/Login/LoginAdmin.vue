<script setup lang="ts">
import type { FormInst } from 'naive-ui'
import { postLogin } from '@/service/api/auth/auth.api'
import { useAuthStore } from '@/store'
import { local } from '@/utils'
import projectLogo from '@/assets/svg-icons/logo.png'

const { t } = useI18n()
const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const ADMIN_PANEL_ROLES = ['QUAN_LY', 'NHAN_VIEN']

const rules = computed(() => {
  return {
    account: {
      required: true,
      trigger: 'blur',
      message: t('login.accountRuleTip'),
    },
    pwd: {
      required: true,
      trigger: 'blur',
      message: t('login.passwordRuleTip'),
    },
  }
})

const formValue = ref({
  account: '',
  pwd: '',
})

const isRemember = ref(false)
const isLoading = ref(false)
const notication = useNotification()
const formRef = ref<FormInst | null>(null)

function handleLogin() {
  formRef.value?.validate(async (errors) => {
    if (errors) {
      return
    }

    isLoading.value = true
    const { account, pwd } = formValue.value

    if (isRemember.value) {
      local.set('loginAccount', { account, pwd })
    }
    else {
      local.remove('loginAccount')
    }

    try {
      const loginInfo = await postLogin(account, pwd)
      if (!ADMIN_PANEL_ROLES.includes(loginInfo.userInfo.roleCode || '')) {
        authStore.clearAuthStorage()
        notication.error({
          content: 'Tài khoản khách hàng không đăng nhập tại màn hình quản trị. Vui lòng dùng giao diện khách hàng/public.',
        })
        return
      }

      await authStore.handleLoginInfo(loginInfo)
      notication.success({ content: 'Đăng nhập thành công' })

      const redirect = Array.isArray(route.query.redirect)
        ? route.query.redirect[0]
        : route.query.redirect

      router.push(redirect || (import.meta.env.VITE_HOME_PATH || '/monitor/stats'))
    }
    catch (error: any) {
      notication.error({
        content: error?.response?.data?.message || 'Đăng nhập thất bại. Vui lòng kiểm tra lại tài khoản hoặc mật khẩu.',
      })
    }
    finally {
      isLoading.value = false
    }
  })
}

onMounted(() => {
  const loginAccount = local.get('loginAccount')
  if (!loginAccount) {
    return
  }

  formValue.value = loginAccount
  isRemember.value = true
})

const appName = import.meta.env.VITE_APP_NAME
</script>

<template>
  <n-el class="login-page">
    <div class="fixed top-40px right-40px text-lg">
      <DarkModeSwitch />
      <LangsSwitch />
    </div>
    <div class="login-shell">
      <div class="login-side">
        <div class="brand-mark">
          <img :src="projectLogo" alt="TechFlow Logo" class="brand-mark-image">
        </div>
        <h1 class="brand-name">
          {{ appName }}
        </h1>
        <p class="brand-copy">
          Trang điều hành dành cho quản trị viên TechFlow Laptop.
        </p>
      </div>

      <div class="login-card">
        <n-h2 depth="3" class="text-center mb-2">
          Đăng nhập Admin
        </n-h2>
        <p class="login-helper">
          Sử dụng tài khoản backend để truy cập hệ thống quản trị.
        </p>

        <n-form ref="formRef" :rules="rules" :model="formValue" :show-label="false" size="large">
          <n-form-item path="account">
            <n-input v-model:value="formValue.account" clearable placeholder="Tên đăng nhập" />
          </n-form-item>
          <n-form-item path="pwd">
            <n-input
              v-model:value="formValue.pwd"
              type="password"
              placeholder="Mật khẩu"
              clearable
              show-password-on="click"
            >
              <template #password-invisible-icon>
                <icon-park-outline-preview-close-one />
              </template>
              <template #password-visible-icon>
                <icon-park-outline-preview-open />
              </template>
            </n-input>
          </n-form-item>

          <n-space vertical :size="20">
            <div class="text-xs text-slate-500">
              Tài khoản demo mặc định từ BE: `admin / 123456`
            </div>
            <n-button block type="primary" size="large" :loading="isLoading" :disabled="isLoading" @click="handleLogin">
              Đăng nhập
            </n-button>
          </n-space>
        </n-form>
      </div>
    </div>
  </n-el>
</template>

<style scoped>
.login-page {
  width: 100%;
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 24px;
  background:
    radial-gradient(circle at top left, rgba(15, 108, 189, 0.22), transparent 28%),
    radial-gradient(circle at bottom right, rgba(6, 35, 63, 0.16), transparent 30%),
    linear-gradient(135deg, #eff6ff 0%, #ffffff 42%, #eef2ff 100%);
}

.login-shell {
  width: min(1120px, 100%);
  min-height: 640px;
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
  border-radius: 32px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.94);
  box-shadow: 0 40px 80px rgba(15, 23, 42, 0.12);
  border: 1px solid rgba(148, 163, 184, 0.18);
}

.login-side {
  padding: 56px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  background: linear-gradient(160deg, #06233f 0%, #0f6cbd 100%);
  color: #f8fafc;
}

.brand-mark {
  width: 112px;
  height: 112px;
  display: grid;
  place-items: center;
  border-radius: 28px;
  background: rgba(255, 255, 255, 0.14);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.16);
}

.brand-mark-image {
  width: 78px;
  height: 78px;
  object-fit: contain;
}

.brand-name {
  margin: 28px 0 12px;
  font-size: clamp(2.2rem, 4vw, 3.5rem);
  line-height: 0.95;
  font-weight: 900;
  letter-spacing: 0.04em;
  text-transform: uppercase;
}

.brand-copy {
  max-width: 420px;
  margin: 0;
  font-size: 1rem;
  line-height: 1.8;
  color: rgba(248, 250, 252, 0.82);
}

.login-card {
  padding: 56px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.login-helper {
  margin: 0 0 24px;
  color: #475569;
  text-align: center;
}

@media (max-width: 960px) {
  .login-shell {
    grid-template-columns: 1fr;
  }

  .login-side,
  .login-card {
    padding: 32px 24px;
  }
}
</style>
