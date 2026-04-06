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
  NInputNumber,
  NModal,
  NPagination,
  NPopconfirm,
  NSpace,
  NTag,
  useMessage,
} from 'naive-ui'
import { Icon } from '@iconify/vue'
import { adjustStock, exportStock, getInventoryPage, importStock } from '@/service/api/admin/inventory/api'
import type { InventoryItem, InventoryTransactionPayload } from '@/service/api/admin/inventory/api'

const message = useMessage()

const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const totalElements = ref(0)
const items = ref<InventoryItem[]>([])

const filter = reactive({
  keyword: '',
  lowStockOnly: 0,
})

const actionModal = reactive({
  show: false,
  type: 'import' as 'import' | 'export' | 'adjust',
  item: null as InventoryItem | null,
  quantity: 1,
  reason: '',
  referenceCode: '',
  note: '',
})

function formatMoney(value: number) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value || 0)
}

async function fetchInventory() {
  loading.value = true
  try {
    const data = await getInventoryPage({
      page: currentPage.value,
      size: pageSize.value,
      keyword: filter.keyword || undefined,
      lowStockOnly: filter.lowStockOnly,
    })
    items.value = data.data || []
    totalElements.value = data.totalElements || 0
  }
  catch (error: any) {
    message.error(error?.response?.data?.message || 'Không thể tải tồn kho')
  }
  finally {
    loading.value = false
  }
}

function openModal(type: 'import' | 'export' | 'adjust', item: InventoryItem) {
  actionModal.show = true
  actionModal.type = type
  actionModal.item = item
  actionModal.quantity = 1
  actionModal.reason = ''
  actionModal.referenceCode = ''
  actionModal.note = ''
}

async function submitInventoryAction() {
  if (!actionModal.item) {
    return
  }

  const payload: InventoryTransactionPayload = {
    productDetailId: actionModal.item.id,
    expectedCurrentQuantity: actionModal.item.quantity,
    quantity: actionModal.quantity,
    reason: actionModal.reason,
    referenceCode: actionModal.referenceCode || undefined,
    note: actionModal.note || undefined,
  }

  try {
    if (actionModal.type === 'import') {
      await importStock(payload)
    }
    else if (actionModal.type === 'export') {
      await exportStock(payload)
    }
    else {
      await adjustStock({
        ...payload,
        quantity: actionModal.quantity,
      })
    }

    message.success('Cập nhật tồn kho thành công')
    actionModal.show = false
    fetchInventory()
  }
  catch (error: any) {
    message.error(error?.response?.data?.message || 'Không thể cập nhật tồn kho')
  }
}

const columns = [
  {
    title: 'STT',
    key: 'stt',
    width: 60,
    align: 'center',
    render: (_row: InventoryItem, index: number) => index + 1 + (currentPage.value - 1) * pageSize.value,
  },
  { title: 'Mã SP', key: 'productCode', width: 120 },
  { title: 'Mã biến thể', key: 'productDetailCode', width: 140 },
  { title: 'Sản phẩm', key: 'productName', minWidth: 220 },
  {
    title: 'Cấu hình',
    key: 'config',
    minWidth: 220,
    render: (row: InventoryItem) => [row.colorName, row.ramName, row.storageName, row.cpuName, row.gpuName].filter(Boolean).join(' | '),
  },
  {
    title: 'Giá bán',
    key: 'price',
    width: 140,
    render: (row: InventoryItem) => formatMoney(row.price),
  },
  {
    title: 'Số lượng',
    key: 'quantity',
    width: 110,
    align: 'center',
    render: (row: InventoryItem) => h(
      NTag,
      { type: row.quantity <= 5 ? 'warning' : 'info', bordered: false, size: 'small' },
      { default: () => String(row.quantity) },
    ),
  },
  {
    title: 'Thao tác',
    key: 'actions',
    width: 220,
    render: (row: InventoryItem) => h(NSpace, null, {
      default: () => [
        h(NButton, { size: 'small', type: 'primary', secondary: true, onClick: () => openModal('import', row) }, { default: () => 'Nhập' }),
        h(NButton, { size: 'small', type: 'warning', secondary: true, onClick: () => openModal('export', row) }, { default: () => 'Xuất' }),
        h(NButton, { size: 'small', type: 'info', secondary: true, onClick: () => openModal('adjust', row) }, { default: () => 'Điều chỉnh' }),
      ],
    }),
  },
]

onMounted(() => {
  fetchInventory()
})
</script>

<template>
  <div>
    <NCard class="mb-3">
      <NSpace vertical :size="8">
        <NSpace align="center">
          <NIcon size="24" class="text-blue-600">
            <Icon icon="icon-park-outline:inventory" />
          </NIcon>
          <span style="font-weight: 600; font-size: 24px">Quản lý tồn kho</span>
        </NSpace>
        <span>Module mới được thêm theo BE admin hiện tại để quản lý nhập, xuất và điều chỉnh tồn.</span>
      </NSpace>
    </NCard>

    <NCard title="Bộ lọc" class="rounded-2xl shadow-md mb-4">
      <NForm label-placement="top" :model="filter">
        <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mt-2">
          <NFormItem label="Từ khóa">
            <NInput v-model:value="filter.keyword" placeholder="Tên sản phẩm, mã sản phẩm, mã biến thể" clearable @keydown.enter="fetchInventory" />
          </NFormItem>
          <NFormItem label="Chế độ">
            <n-select
              v-model:value="filter.lowStockOnly"
              :options="[
                { label: 'Tất cả', value: 0 },
                { label: 'Chỉ sản phẩm sắp hết', value: 1 },
              ]"
              @update:value="fetchInventory"
            />
          </NFormItem>
          <NFormItem label="Thao tác nhanh">
            <NButton type="primary" @click="fetchInventory">
              Tải lại tồn kho
            </NButton>
          </NFormItem>
        </div>
      </NForm>
    </NCard>

    <NCard title="Danh sách tồn kho" class="shadow-sm rounded-xl border border-gray-100">
      <NDataTable :columns="columns" :data="items" :loading="loading" :pagination="false" :scroll-x="1250" striped />
      <div class="flex justify-end mt-4">
        <NPagination
          v-model:page="currentPage"
          v-model:page-size="pageSize"
          :item-count="totalElements"
          :page-sizes="[5, 10, 20, 50]"
          show-size-picker
          @update:page="fetchInventory"
          @update:page-size="() => { currentPage = 1; fetchInventory() }"
        />
      </div>
    </NCard>

    <NModal v-model:show="actionModal.show" preset="card" :title="`Cập nhật tồn kho - ${actionModal.item?.productDetailCode || ''}`" style="width: 520px">
      <NForm label-placement="top">
        <NFormItem label="Số lượng thao tác">
          <NInputNumber v-model:value="actionModal.quantity" :min="1" class="w-full" />
        </NFormItem>
        <NFormItem label="Lý do">
          <NInput v-model:value="actionModal.reason" placeholder="Nhập lý do thao tác kho" />
        </NFormItem>
        <NFormItem label="Mã tham chiếu">
          <NInput v-model:value="actionModal.referenceCode" placeholder="Ví dụ: PN_0001 hoặc HD_0002" />
        </NFormItem>
        <NFormItem label="Ghi chú">
          <NInput v-model:value="actionModal.note" type="textarea" :autosize="{ minRows: 2, maxRows: 4 }" />
        </NFormItem>
      </NForm>

      <template #action>
        <NSpace justify="end">
          <NButton @click="actionModal.show = false">
            Hủy
          </NButton>
          <NButton type="primary" @click="submitInventoryAction">
            Xác nhận
          </NButton>
        </NSpace>
      </template>
    </NModal>
  </div>
</template>
