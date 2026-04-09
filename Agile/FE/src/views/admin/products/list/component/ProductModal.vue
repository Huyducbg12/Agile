<script setup lang="ts">
import type { FormInst, FormRules } from 'naive-ui'
import { useDialog, useMessage } from 'naive-ui'
import { computed, reactive, ref, watch } from 'vue'
import LookupQuickCreateModal from '@/views/admin/products/components/LookupQuickCreateModal.vue'
import type { EntityLookupOption, ProductPayload, ProductResponse } from '@/service/api/admin/product/catalog.api'
import type { LookupQuickCreateType } from '@/service/api/admin/product/catalog.api'
import { saveProduct } from '@/service/api/admin/product/catalog.api'
import { normalizeTextInput } from '@/utils/user-form'

interface Props {
  show: boolean
  product?: ProductResponse | null
  brands: EntityLookupOption[]
  screens: EntityLookupOption[]
  batteries: EntityLookupOption[]
  connectors: EntityLookupOption[]
  operatingSystems: EntityLookupOption[]
}

const props = defineProps<Props>()

const emit = defineEmits<{
  (e: 'update:show', value: boolean): void
  (e: 'saved'): void
}>()

const message = useMessage()
const dialog = useDialog()
const formRef = ref<FormInst | null>(null)
const loading = ref(false)
const quickCreateVisible = ref(false)
const quickCreateType = ref<LookupQuickCreateType | null>(null)

const optionState = reactive({
  brands: [] as EntityLookupOption[],
  screens: [] as EntityLookupOption[],
  batteries: [] as EntityLookupOption[],
  connectors: [] as EntityLookupOption[],
  operatingSystems: [] as EntityLookupOption[],
})

const formData = reactive<ProductPayload>({
  ma: '',
  tenSanPham: '',
  manHinhId: '',
  thuongHieuId: '',
  pinId: '',
  congKetNoiId: '',
  heDieuHanhId: '',
})

const modalTitle = computed(() => props.product?.id ? 'Cập nhật sản phẩm' : 'Thêm sản phẩm')

const rules: FormRules = {
  ma: [
    {
      required: true,
      trigger: ['blur', 'input'],
      validator: () => {
        const value = normalizeTextInput(formData.ma)
        if (!value) {
          return new Error('Mã sản phẩm không được để trống.')
        }
        if (value.length > 120) {
          return new Error('Mã sản phẩm không được vượt quá 120 ký tự.')
        }
        return true
      },
    },
  ],
  tenSanPham: [
    {
      required: true,
      trigger: ['blur', 'input'],
      validator: () => {
        const value = normalizeTextInput(formData.tenSanPham)
        if (!value) {
          return new Error('Tên sản phẩm không được để trống.')
        }
        if (value.length > 255) {
          return new Error('Tên sản phẩm không được vượt quá 255 ký tự.')
        }
        return true
      },
    },
  ],
  manHinhId: [{ required: true, message: 'Vui lòng chọn màn hình.', trigger: ['change', 'blur'] }],
  thuongHieuId: [{ required: true, message: 'Vui lòng chọn thương hiệu.', trigger: ['change', 'blur'] }],
  pinId: [{ required: true, message: 'Vui lòng chọn pin.', trigger: ['change', 'blur'] }],
  congKetNoiId: [{ required: true, message: 'Vui lòng chọn cổng kết nối.', trigger: ['change', 'blur'] }],
  heDieuHanhId: [{ required: true, message: 'Vui lòng chọn hệ điều hành.', trigger: ['change', 'blur'] }],
}

function closeModal() {
  emit('update:show', false)
}

function openQuickCreate(type: LookupQuickCreateType) {
  quickCreateType.value = type
  quickCreateVisible.value = true
}

function handleQuickCreated(payload: { type: LookupQuickCreateType, option: { label: string, value: string } }) {
  const nextOption = {
    label: payload.option.label,
    value: payload.option.value,
    raw: null,
  }

  if (payload.type === 'brand') {
    optionState.brands = [...optionState.brands, nextOption]
    formData.thuongHieuId = payload.option.value
  }
  if (payload.type === 'screen') {
    optionState.screens = [...optionState.screens, nextOption]
    formData.manHinhId = payload.option.value
  }
  if (payload.type === 'battery') {
    optionState.batteries = [...optionState.batteries, nextOption]
    formData.pinId = payload.option.value
  }
  if (payload.type === 'connector') {
    optionState.connectors = [...optionState.connectors, nextOption]
    formData.congKetNoiId = payload.option.value
  }
  if (payload.type === 'operatingSystem') {
    optionState.operatingSystems = [...optionState.operatingSystems, nextOption]
    formData.heDieuHanhId = payload.option.value
  }
}

function resetForm() {
  formData.id = undefined
  formData.ma = ''
  formData.tenSanPham = ''
  formData.manHinhId = ''
  formData.thuongHieuId = ''
  formData.pinId = ''
  formData.congKetNoiId = ''
  formData.heDieuHanhId = ''
}

function patchForm(product?: ProductResponse | null) {
  if (!product) {
    resetForm()
    return
  }

  formData.id = product.id
  formData.ma = product.ma || ''
  formData.tenSanPham = product.tenSanPham || ''
  formData.manHinhId = product.manHinhId || ''
  formData.thuongHieuId = product.thuongHieuId || ''
  formData.pinId = product.pinId || ''
  formData.congKetNoiId = product.congKetNoiId || ''
  formData.heDieuHanhId = product.heDieuHanhId || ''
}

async function submitForm() {
  if (loading.value) {
    return
  }

  try {
    await formRef.value?.validate()
  }
  catch {
    message.error('Vui lòng kiểm tra lại dữ liệu sản phẩm.')
    return
  }

  dialog.warning({
    title: modalTitle.value,
    content: props.product?.id
      ? 'Bạn có chắc chắn muốn cập nhật sản phẩm này?'
      : 'Bạn có chắc chắn muốn thêm sản phẩm mới?',
    positiveText: 'Đồng ý',
    negativeText: 'Hủy',
    async onPositiveClick() {
      loading.value = true
      try {
        await saveProduct({
          id: formData.id,
          ma: normalizeTextInput(formData.ma),
          tenSanPham: normalizeTextInput(formData.tenSanPham),
          manHinhId: formData.manHinhId,
          thuongHieuId: formData.thuongHieuId,
          pinId: formData.pinId,
          congKetNoiId: formData.congKetNoiId,
          heDieuHanhId: formData.heDieuHanhId,
        })
        message.success(props.product?.id ? 'Cập nhật sản phẩm thành công.' : 'Thêm sản phẩm thành công.')
        emit('saved')
        closeModal()
      }
      catch (error: any) {
        message.error(error?.response?.data?.message || 'Không thể lưu sản phẩm.')
      }
      finally {
        loading.value = false
      }
    },
  })
}

watch(
  () => props.show,
  (visible) => {
    if (!visible) {
      return
    }
    patchForm(props.product)
  },
  { immediate: true },
)

watch(
  () => props.product,
  value => patchForm(value),
)

watch(
  () => [props.brands, props.screens, props.batteries, props.connectors, props.operatingSystems],
  ([brands, screens, batteries, connectors, operatingSystems]) => {
    optionState.brands = [...brands]
    optionState.screens = [...screens]
    optionState.batteries = [...batteries]
    optionState.connectors = [...connectors]
    optionState.operatingSystems = [...operatingSystems]
  },
  { immediate: true },
)
</script>

<template>
  <n-modal
    :show="show"
    preset="card"
    style="width: min(92vw, 760px)"
    :title="modalTitle"
    :mask-closable="false"
    @update:show="emit('update:show', $event)"
  >
    <n-form ref="formRef" :model="formData" :rules="rules" label-placement="top">
      <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
        <n-form-item label="Mã sản phẩm" path="ma">
          <n-input v-model:value="formData.ma" clearable placeholder="Ví dụ: LAPTOP_GAMING_ASUS" maxlength="120" />
        </n-form-item>

        <n-form-item label="Tên sản phẩm" path="tenSanPham">
          <n-input v-model:value="formData.tenSanPham" clearable placeholder="Ví dụ: Asus ROG Strix G16" maxlength="255" />
        </n-form-item>

        <n-form-item path="thuongHieuId">
          <template #label>
            <div class="flex items-center justify-between gap-3">
              <span>Thương hiệu</span>
              <n-button text type="primary" size="small" @click="openQuickCreate('brand')">
                Thêm nhanh
              </n-button>
            </div>
          </template>
          <n-select v-model:value="formData.thuongHieuId" :options="optionState.brands" filterable placeholder="Chọn thương hiệu" />
        </n-form-item>

        <n-form-item path="manHinhId">
          <template #label>
            <div class="flex items-center justify-between gap-3">
              <span>Màn hình</span>
              <n-button text type="primary" size="small" @click="openQuickCreate('screen')">
                Thêm nhanh
              </n-button>
            </div>
          </template>
          <n-select v-model:value="formData.manHinhId" :options="optionState.screens" filterable placeholder="Chọn màn hình" />
        </n-form-item>

        <n-form-item path="pinId">
          <template #label>
            <div class="flex items-center justify-between gap-3">
              <span>Pin</span>
              <n-button text type="primary" size="small" @click="openQuickCreate('battery')">
                Thêm nhanh
              </n-button>
            </div>
          </template>
          <n-select v-model:value="formData.pinId" :options="optionState.batteries" filterable placeholder="Chọn pin" />
        </n-form-item>

        <n-form-item path="congKetNoiId">
          <template #label>
            <div class="flex items-center justify-between gap-3">
              <span>Cổng kết nối</span>
              <n-button text type="primary" size="small" @click="openQuickCreate('connector')">
                Thêm nhanh
              </n-button>
            </div>
          </template>
          <n-select v-model:value="formData.congKetNoiId" :options="optionState.connectors" filterable placeholder="Chọn cổng kết nối" />
        </n-form-item>

        <n-form-item path="heDieuHanhId" class="md:col-span-2">
          <template #label>
            <div class="flex items-center justify-between gap-3">
              <span>Hệ điều hành</span>
              <n-button text type="primary" size="small" @click="openQuickCreate('operatingSystem')">
                Thêm nhanh
              </n-button>
            </div>
          </template>
          <n-select v-model:value="formData.heDieuHanhId" :options="optionState.operatingSystems" filterable placeholder="Chọn hệ điều hành" />
        </n-form-item>
      </div>
    </n-form>

    <template #footer>
      <div class="flex justify-end gap-3">
        <n-button @click="closeModal">
          Đóng
        </n-button>
        <n-button type="primary" :loading="loading" @click="submitForm">
          {{ product?.id ? 'Cập nhật' : 'Thêm mới' }}
        </n-button>
      </div>
    </template>
  </n-modal>

  <LookupQuickCreateModal
    v-model:show="quickCreateVisible"
    :type="quickCreateType"
    @saved="handleQuickCreated"
  />
</template>
