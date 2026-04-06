<script setup lang="tsx">
import { h, onMounted, reactive, ref } from 'vue'
import {
  NButton,
  NCard,
  NDataTable,
  NForm,
  NFormItem,
  NIcon,
  NInput,
  NPagination,
  NSpace,
  NTag,
  useMessage,
} from 'naive-ui'
import { Icon } from '@iconify/vue'
import { getAuditLogs } from '@/service/api/admin/audit/api'
import type { AuditLogItem } from '@/service/api/admin/audit/api'

const message = useMessage()

const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const totalElements = ref(0)
const logs = ref<AuditLogItem[]>([])

const filter = reactive({
  keyword: '',
})

async function fetchLogs() {
  loading.value = true
  try {
    const data = await getAuditLogs({
      page: currentPage.value,
      size: pageSize.value,
      keyword: filter.keyword || undefined,
    })
    logs.value = data.data || []
    totalElements.value = data.totalElements || 0
  }
  catch (error: any) {
    message.error(error?.response?.data?.message || 'Không thể tải audit log')
  }
  finally {
    loading.value = false
  }
}

const columns = [
  {
    title: 'STT',
    key: 'stt',
    width: 60,
    align: 'center',
    render: (_row: AuditLogItem, index: number) => index + 1 + (currentPage.value - 1) * pageSize.value,
  },
  { title: 'Tài khoản', key: 'actorUsername', width: 180 },
  {
    title: 'Vai trò',
    key: 'actorRole',
    width: 120,
    render: (row: AuditLogItem) => h(NTag, { type: 'info', bordered: false, size: 'small' }, { default: () => row.actorRole || '---' }),
  },
  { title: 'Hành động', key: 'actionName', width: 180 },
  { title: 'Method', key: 'httpMethod', width: 100 },
  { title: 'Endpoint', key: 'endpoint', minWidth: 220 },
  { title: 'Status', key: 'statusCode', width: 100 },
  { title: 'Ghi chú', key: 'note', minWidth: 220 },
  { title: 'IP', key: 'ipAddress', width: 140 },
  {
    title: 'Thời gian',
    key: 'actionAt',
    width: 180,
    render: (row: AuditLogItem) => row.actionAt ? new Date(row.actionAt).toLocaleString('vi-VN') : '---',
  },
]

onMounted(() => {
  fetchLogs()
})
</script>

<template>
  <div>
    <NCard class="mb-3">
      <NSpace vertical :size="8">
        <NSpace align="center">
          <NIcon size="24" class="text-blue-600">
            <Icon icon="icon-park-outline:file-lock-two" />
          </NIcon>
          <span style="font-weight: 600; font-size: 24px">Nhật ký hệ thống</span>
        </NSpace>
        <span>Theo dõi hoạt động đăng nhập và thao tác admin theo dữ liệu audit từ backend.</span>
      </NSpace>
    </NCard>

    <NCard title="Bộ lọc" class="rounded-2xl shadow-md mb-4">
      <NForm label-placement="top" :model="filter">
        <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mt-2">
          <NFormItem label="Từ khóa">
            <NInput v-model:value="filter.keyword" placeholder="Tài khoản, endpoint, hành động" clearable @keydown.enter="fetchLogs" />
          </NFormItem>
          <NFormItem label="Thao tác nhanh">
            <NButton type="primary" @click="fetchLogs">
              Tải lại log
            </NButton>
          </NFormItem>
        </div>
      </NForm>
    </NCard>

    <NCard title="Danh sách audit log" class="shadow-sm rounded-xl border border-gray-100">
      <NDataTable :columns="columns" :data="logs" :loading="loading" :pagination="false" :scroll-x="1500" striped />
      <div class="flex justify-end mt-4">
        <NPagination
          v-model:page="currentPage"
          v-model:page-size="pageSize"
          :item-count="totalElements"
          :page-sizes="[5, 10, 20, 50]"
          show-size-picker
          @update:page="fetchLogs"
          @update:page-size="() => { currentPage = 1; fetchLogs() }"
        />
      </div>
    </NCard>
  </div>
</template>
