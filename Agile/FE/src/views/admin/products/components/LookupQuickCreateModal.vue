<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useMessage } from 'naive-ui'
import type { LookupQuickCreateType } from '@/service/api/admin/product/catalog.api'
import { saveLookupEntity } from '@/service/api/admin/product/catalog.api'
import { normalizeTextInput } from '@/utils/user-form'

interface Props {
  show: boolean
  type: LookupQuickCreateType | null
}

const props = defineProps<Props>()
const emit = defineEmits<{
  (e: 'update:show', value: boolean): void
  (e: 'saved', payload: { type: LookupQuickCreateType, option: { label: string, value: string } }): void
}>()

const message = useMessage()
const loading = ref(false)
const value = ref('')

const modalTitle = computed(() => {
  const labelMap: Record<LookupQuickCreateType, string> = {
    brand: 'thương hiệu',
    screen: 'màn hình',
    battery: 'pin',
    connector: 'cổng kết nối',
    operatingSystem: 'hệ điều hành',
    color: 'màu sắc',
    ram: 'RAM',
    storage: 'ổ cứng',
    material: 'chất liệu',
    cpu: 'CPU',
    gpu: 'GPU',
  }

  return props.type ? `Thêm nhanh ${labelMap[props.type]}` : 'Thêm nhanh thuộc tính'
})

function closeModal() {
  emit('update:show', false)
}

async function handleSubmit() {
  if (!props.type) {
    return
  }

  const normalizedValue = normalizeTextInput(value.value)
  if (!normalizedValue) {
    message.error('Vui lòng nhập giá trị thuộc tính.')
    return
  }

  loading.value = true
  try {
    const option = await saveLookupEntity(props.type, normalizedValue)
    message.success(`Đã thêm nhanh ${normalizedValue}.`)
    emit('saved', { type: props.type, option })
    closeModal()
  }
  catch (error: any) {
    message.error(error?.response?.data?.message || error?.message || 'Không thể thêm nhanh thuộc tính.')
  }
  finally {
    loading.value = false
  }
}

watch(
  () => props.show,
  (visible) => {
    if (visible) {
      value.value = ''
    }
  },
)
</script>

<template>
  <n-modal
    :show="show"
    preset="card"
    style="width: min(92vw, 520px)"
    :title="modalTitle"
    :mask-closable="false"
    @update:show="emit('update:show', $event)"
  >
    <div class="grid gap-4">
      <n-alert type="info" :show-icon="false">
        Hệ thống sẽ tạo nhanh thuộc tính với các thông tin mặc định tối thiểu, bạn có thể chỉnh sâu hơn sau ở màn quản trị dữ liệu.
      </n-alert>

      <n-input
        v-model:value="value"
        clearable
        maxlength="120"
        placeholder="Nhập tên thuộc tính cần thêm nhanh"
        @keydown.enter.prevent="handleSubmit"
      />
    </div>

    <template #footer>
      <div class="flex justify-end gap-3">
        <n-button @click="closeModal">
          Đóng
        </n-button>
        <n-button type="primary" :loading="loading" @click="handleSubmit">
          Lưu nhanh
        </n-button>
      </div>
    </template>
  </n-modal>
</template>
