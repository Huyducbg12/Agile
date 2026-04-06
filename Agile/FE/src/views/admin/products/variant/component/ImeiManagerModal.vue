<script setup lang="tsx">
import { computed, ref, watch } from 'vue'
import { h } from 'vue'
import { NButton, NDataTable, NEmpty, NTag, useMessage } from 'naive-ui'
import type { DataTableColumns } from 'naive-ui'
import defaultAvatar from '@/assets/svg/default-avatar.svg'
import { VITE_BASE_URL_SERVER } from '@/constants/url'
import type { RawVariant, VariantImeiResponse } from '@/service/api/admin/product/catalog.api'
import { buildGeneratedCode, getVariantImeis, saveImeiRecord } from '@/service/api/admin/product/catalog.api'

interface Props {
  show: boolean
  variant: RawVariant | null
}

const props = defineProps<Props>()
const emit = defineEmits<{
  (e: 'update:show', value: boolean): void
  (e: 'saved'): void
}>()

const message = useMessage()
const loading = ref(false)
const saving = ref(false)
const imeiInput = ref('')
const imeiRows = ref<VariantImeiResponse[]>([])

function resolveMediaUrl(value?: string) {
  if (!value) {
    return defaultAvatar
  }
  if (/^https?:\/\//i.test(value)) {
    return value
  }
  if (value.startsWith('/')) {
    return `${VITE_BASE_URL_SERVER}${value}`
  }
  return `${VITE_BASE_URL_SERVER}/${value}`
}

function closeModal() {
  emit('update:show', false)
}

function parseImeiInput() {
  return [...new Set(
    imeiInput.value
      .split(/\r?\n|,|;/)
      .map(item => item.trim())
      .filter(Boolean),
  )]
}

async function loadData() {
  if (!props.variant?.id) {
    imeiRows.value = []
    return
  }

  loading.value = true
  try {
    imeiRows.value = await getVariantImeis(props.variant.id)
  }
  catch (error: any) {
    imeiRows.value = []
    message.error(error?.response?.data?.message || 'Không thể tải danh sách IMEI của biến thể.')
  }
  finally {
    loading.value = false
  }
}

async function handleAddImei() {
  const imeis = parseImeiInput()
  if (!props.variant?.id) {
    message.error('Biến thể sản phẩm không hợp lệ.')
    return
  }
  if (imeis.length === 0) {
    message.error('Vui lòng nhập ít nhất một IMEI.')
    return
  }

  saving.value = true
  try {
    for (const imei of imeis) {
      await saveImeiRecord({
        ma: buildGeneratedCode('IMEI'),
        imei,
        sanPhamChiTietId: props.variant.id,
      })
    }

    imeiInput.value = ''
    await loadData()
    emit('saved')
    message.success(`Đã thêm ${imeis.length} IMEI cho biến thể.`)
  }
  catch (error: any) {
    message.error(error?.response?.data?.message || error?.message || 'Không thể thêm IMEI.')
  }
  finally {
    saving.value = false
  }
}

const columns: DataTableColumns<VariantImeiResponse> = [
  {
    title: 'STT',
    key: 'stt',
    width: 70,
    align: 'center',
    render: (_row, index) => index + 1,
  },
  {
    title: 'Mã IMEI',
    key: 'ma',
    minWidth: 150,
  },
  {
    title: 'IMEI / serial',
    key: 'imei',
    minWidth: 220,
    render: row => h('span', { class: 'font-medium text-slate-700' }, row.imei),
  },
  {
    title: 'Trạng thái',
    key: 'status',
    width: 120,
    align: 'center',
    render: row => h(
      NTag,
      { type: Number(row.status) === 1 ? 'success' : 'warning', bordered: false },
      { default: () => (Number(row.status) === 1 ? 'Hoạt động' : 'Ngưng') },
    ),
  },
]

const heroImage = computed(() => resolveMediaUrl(props.variant?.anhSanPham?.duongDanAnh))
const variantConfiguration = computed(() =>
  [
    props.variant?.cpu?.tenCpu,
    props.variant?.gpu?.tenGpu,
    props.variant?.ram?.tenRam,
    props.variant?.oCung?.tenOCung,
    props.variant?.mauSac?.tenMauSac,
    props.variant?.chatLieu?.maChatLieu,
  ].filter(Boolean).join(' / ') || '---',
)

watch(
  () => props.show,
  (visible) => {
    if (visible) {
      loadData()
    }
  },
)
</script>

<template>
  <n-modal
    :show="show"
    preset="card"
    segmented
    style="width: min(96vw, 1080px)"
    title="Quản lý IMEI theo từng máy"
    :mask-closable="false"
    @update:show="emit('update:show', $event)"
  >
    <div class="grid gap-4 lg:grid-cols-[0.9fr_1.1fr]">
      <n-card embedded>
        <div class="grid gap-4">
          <img :src="heroImage" class="h-56 w-full rounded-2xl object-cover border border-slate-200 bg-slate-50">

          <div class="grid gap-2 text-sm">
            <div><strong>Sản phẩm:</strong> {{ variant?.sanPham?.tenSanPham || '---' }}</div>
            <div><strong>Biến thể:</strong> {{ variant?.ma || '---' }}</div>
            <div><strong>Cấu hình:</strong> {{ variantConfiguration }}</div>
            <div><strong>Số máy thật hiện có:</strong> {{ imeiRows.length }}</div>
          </div>

          <n-alert type="info" :show-icon="false">
            Mỗi laptop thật là một IMEI riêng. Khi thêm IMEI vào biến thể này, backend sẽ tự đồng bộ lại số lượng tồn của biến thể.
          </n-alert>
        </div>
      </n-card>

      <n-card embedded>
        <div class="grid gap-4">
          <n-input
            v-model:value="imeiInput"
            type="textarea"
            :autosize="{ minRows: 4, maxRows: 6 }"
            placeholder="Nhập IMEI, mỗi dòng một giá trị hoặc phân tách bằng dấu phẩy"
          />

          <div class="flex justify-end gap-3">
            <n-button @click="loadData">
              Tải lại
            </n-button>
            <n-button type="primary" :loading="saving" @click="handleAddImei">
              Thêm IMEI
            </n-button>
          </div>

          <n-data-table
            :columns="columns"
            :data="imeiRows"
            :loading="loading"
            :bordered="false"
            max-height="420"
          />

          <n-empty
            v-if="!loading && imeiRows.length === 0"
            description="Biến thể này chưa có máy thực tế nào được gán IMEI"
          />
        </div>
      </n-card>
    </div>

    <template #footer>
      <div class="flex justify-end gap-3">
        <n-button @click="closeModal">
          Đóng
        </n-button>
      </div>
    </template>
  </n-modal>
</template>
