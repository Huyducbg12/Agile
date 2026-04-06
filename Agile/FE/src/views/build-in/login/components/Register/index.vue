<script setup lang="ts">
const router = useRouter()

function goToAdminLogin() {
  router.push({ name: 'login_admin' })
}
</script>

<template>
  <div class="flex flex-col gap-4 text-center">
    <n-h3 class="mb-0">
      Đăng ký không khả dụng trên giao diện admin
    </n-h3>
    <p class="text-slate-500">
      Frontend này được dựng cho vai trò quản trị hệ thống. Tài khoản mới cần được tạo từ backend hoặc màn quản trị nhân sự/khách hàng.
    </p>
    <n-button type="primary" @click="goToAdminLogin">
      Quay lại đăng nhập admin
    </n-button>
  </div>
</template>
