<script setup lang="ts">
import type { FormInst } from 'naive-ui'
import { postLogin } from '@/service/api/auth/auth.api'
import { useAuthStore } from '@/store'
import horseLogo from '@/assets/svg-icons/logo.png'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const notification = useNotification()
const formRef = ref<FormInst | null>(null)

const formValue = ref({
  account: '',
  pwd: '',
})

const isLoading = ref(false)

const rules = {
  account: {
    required: true,
    trigger: 'blur',
    message: 'Vui lòng nhập số điện thoại hoặc tên đăng nhập',
  },
  pwd: {
    required: true,
    trigger: 'blur',
    message: 'Vui lòng nhập mật khẩu',
  },
}

async function handleLogin() {
  formRef.value?.validate(async (errors) => {
    if (errors) {
      return
    }

    isLoading.value = true

    try {
      const loginInfo = await postLogin(formValue.value.account, formValue.value.pwd)

      if (loginInfo.userInfo.roleCode !== 'KHACH_HANG') {
        authStore.clearAuthStorage()
        notification.error({
          content: 'Tài khoản quản trị hoặc nhân viên vui lòng đăng nhập tại màn hình quản trị.',
        })
        return
      }

      await authStore.handleLoginInfo(loginInfo)
      notification.success({ content: 'Đăng nhập khách hàng thành công' })

      const redirect = Array.isArray(route.query.redirect)
        ? route.query.redirect[0]
        : route.query.redirect

      router.push((redirect as string) || '/tai-khoan/ho-so')
    }
    catch (error: any) {
      notification.error({
        content: error?.response?.data?.message || 'Đăng nhập thất bại. Vui lòng kiểm tra lại thông tin.',
      })
    }
    finally {
      isLoading.value = false
    }
  })
}
</script>

<template>
  <div class="customer-login-page">
    <div class="customer-login-shell">
      <div class="hero-side">
        <div class="hero-badge">
          <img :src="horseLogo" alt="TechFlow Logo" class="hero-logo">
        </div>

        <div class="hero-copy">
          <div class="eyebrow">
            TechFlow Laptop
          </div>
          <h1>Mua laptop chuẩn hãng theo phong cách hiện đại</h1>
          <p>
            Đăng nhập để theo dõi đơn hàng, lưu sản phẩm yêu thích, thanh toán nhanh và nhận ưu đãi riêng cho thành viên.
          </p>

          <div class="feature-list">
            <div class="feature-item">
              <span class="dot" />
              Xem lịch sử đơn hàng của riêng bạn
            </div>
            <div class="feature-item">
              <span class="dot" />
              Lưu giỏ hàng và thanh toán nhanh hơn
            </div>
            <div class="feature-item">
              <span class="dot" />
              Nhận voucher và khuyến mãi cá nhân hóa
            </div>
          </div>
        </div>
      </div>

      <div class="form-side">
        <div class="form-card">
          <div class="form-header">
            <p class="mini-title">
              Đăng nhập khách hàng
            </p>
            <h2>Chào mừng quay lại</h2>
            <p class="helper">
              Dùng tài khoản khách hàng để tiếp tục mua sắm và quản lý đơn hàng.
            </p>
          </div>

          <n-form ref="formRef" :rules="rules" :model="formValue" :show-label="false" size="large">
            <n-form-item path="account">
              <n-input v-model:value="formValue.account" clearable placeholder="Số điện thoại hoặc tên đăng nhập" />
            </n-form-item>
            <n-form-item path="pwd">
              <n-input
                v-model:value="formValue.pwd"
                type="password"
                placeholder="Mật khẩu"
                clearable
                show-password-on="click"
              />
            </n-form-item>

            <n-space vertical :size="16">
              <n-button block type="primary" size="large" :loading="isLoading" :disabled="isLoading" @click="handleLogin">
                Đăng nhập
              </n-button>

              <n-button block tertiary size="large" @click="router.push('/')">
                Về trang chủ mua sắm
              </n-button>
            </n-space>
          </n-form>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.customer-login-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 32px 20px;
  background:
    radial-gradient(circle at top right, rgba(15, 76, 129, 0.16), transparent 28%),
    radial-gradient(circle at bottom left, rgba(20, 184, 166, 0.12), transparent 22%),
    linear-gradient(180deg, #f8fbff 0%, #eef4fb 100%);
}

.customer-login-shell {
  width: min(1180px, 100%);
  min-height: 680px;
  display: grid;
  grid-template-columns: 1.15fr 0.85fr;
  background: rgba(255, 255, 255, 0.94);
  border: 1px solid rgba(203, 213, 225, 0.65);
  border-radius: 32px;
  overflow: hidden;
  box-shadow: 0 24px 70px rgba(15, 23, 42, 0.12);
}

.hero-side {
  padding: 56px;
  color: #eff6ff;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 28px;
  background:
    linear-gradient(155deg, rgba(6, 35, 63, 0.96) 0%, rgba(18, 78, 141, 0.96) 54%, rgba(31, 108, 188, 0.92) 100%);
}

.hero-badge {
  width: 112px;
  height: 112px;
  border-radius: 28px;
  background: rgba(255, 255, 255, 0.12);
  display: grid;
  place-items: center;
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.16);
}

.hero-logo {
  width: 72px;
  height: 72px;
  object-fit: contain;
}

.eyebrow {
  font-size: 0.95rem;
  letter-spacing: 0.2em;
  text-transform: uppercase;
  color: rgba(226, 232, 240, 0.82);
}

.hero-copy h1 {
  margin: 10px 0 14px;
  font-size: clamp(2.3rem, 4vw, 4rem);
  line-height: 1.02;
  font-weight: 900;
}

.hero-copy p {
  max-width: 460px;
  margin: 0;
  font-size: 1rem;
  line-height: 1.8;
  color: rgba(239, 246, 255, 0.84);
}

.feature-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
  margin-top: 12px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 0.95rem;
}

.dot {
  width: 12px;
  height: 12px;
  border-radius: 999px;
  background: linear-gradient(135deg, #6ee7b7, #38bdf8);
  box-shadow: 0 0 0 4px rgba(110, 231, 183, 0.16);
}

.form-side {
  padding: 56px 44px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.form-card {
  width: min(460px, 100%);
}

.form-header {
  margin-bottom: 24px;
}

.mini-title {
  margin: 0 0 8px;
  font-size: 0.9rem;
  font-weight: 700;
  color: #0f6cbd;
  text-transform: uppercase;
  letter-spacing: 0.12em;
}

.form-header h2 {
  margin: 0 0 8px;
  font-size: 2rem;
  line-height: 1.1;
  color: #0f172a;
}

.helper {
  margin: 0;
  color: #475569;
  line-height: 1.7;
}

@media (max-width: 980px) {
  .customer-login-shell {
    grid-template-columns: 1fr;
  }

  .hero-side,
  .form-side {
    padding: 32px 24px;
  }
}
</style>
