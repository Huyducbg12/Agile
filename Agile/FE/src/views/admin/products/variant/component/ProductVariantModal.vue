<script setup lang="ts">
import type { FormInst, FormRules, UploadFileInfo } from 'naive-ui'
import { useDialog, useMessage } from 'naive-ui'
import { computed, reactive, ref, watch } from 'vue'
import defaultAvatar from '@/assets/svg/default-avatar.svg'
import LookupQuickCreateModal from '@/views/admin/products/components/LookupQuickCreateModal.vue'
import type {
  EntityLookupOption,
  LookupQuickCreateType,
  MediaUploadResponse,
  RawVariant,
  VariantPayload,
} from '@/service/api/admin/product/catalog.api'
import {
  buildGeneratedCode,
  saveProductImageRecord,
  saveVariant,
  uploadProductImage,
} from '@/service/api/admin/product/catalog.api'
import { VITE_BASE_URL_SERVER } from '@/constants/url'
import { normalizeTextInput } from '@/utils/user-form'

interface Props {
  show: boolean
  productId?: string
  variant?: RawVariant | null
  colors: EntityLookupOption[]
  rams: EntityLookupOption[]
  storages: EntityLookupOption[]
  materials: EntityLookupOption[]
  cpus: EntityLookupOption[]
  gpus: EntityLookupOption[]
}

interface VariantFormModel {
  id?: string
  ma: string
  imageUrl: string
  anhSanPhamId?: string
  maAnhSanPham?: string
  thuTu: number
  mauSacId: string
  ramId: string
  oCungId: string
  chatLieuId: string
  gpuId: string
  cpuId: string
  giaBan: number | null
  soLuong: number | null
  ghiChu: string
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
const imageFile = ref<File | null>(null)
const uploadKey = ref(0)
const quickCreateVisible = ref(false)
const quickCreateType = ref<LookupQuickCreateType | null>(null)

const optionState = reactive({
  colors: [] as EntityLookupOption[],
  rams: [] as EntityLookupOption[],
  storages: [] as EntityLookupOption[],
  materials: [] as EntityLookupOption[],
  cpus: [] as EntityLookupOption[],
  gpus: [] as EntityLookupOption[],
})

const formData = reactive<VariantFormModel>({
  ma: '',
  imageUrl: '',
  thuTu: 1,
  mauSacId: '',
  ramId: '',
  oCungId: '',
  chatLieuId: '',
  gpuId: '',
  cpuId: '',
  giaBan: null,
  soLuong: null,
  ghiChu: '',
})

const imagePreview = computed(() => resolveMediaUrl(formData.imageUrl) || defaultAvatar)
const modalTitle = computed(() => props.variant?.id ? 'Cập nhật biến thể sản phẩm' : 'Thêm biến thể sản phẩm')

const rules: FormRules = {
  ma: [
    {
      required: true,
      trigger: ['blur', 'input'],
      validator: () => {
        const value = normalizeTextInput(formData.ma)
        if (!value) {
          return new Error('Mã biến thể không được để trống.')
        }
        if (value.length > 120) {
          return new Error('Mã biến thể không được vượt quá 120 ký tự.')
        }
        return true
      },
    },
  ],
  mauSacId: [{ required: true, message: 'Vui lòng chọn màu sắc.', trigger: ['change', 'blur'] }],
  ramId: [{ required: true, message: 'Vui lòng chọn RAM.', trigger: ['change', 'blur'] }],
  oCungId: [{ required: true, message: 'Vui lòng chọn ổ cứng.', trigger: ['change', 'blur'] }],
  chatLieuId: [{ required: true, message: 'Vui lòng chọn chất liệu.', trigger: ['change', 'blur'] }],
  gpuId: [{ required: true, message: 'Vui lòng chọn GPU.', trigger: ['change', 'blur'] }],
  cpuId: [{ required: true, message: 'Vui lòng chọn CPU.', trigger: ['change', 'blur'] }],
  giaBan: [
    {
      required: true,
      trigger: ['blur', 'change'],
      validator: () => {
        if (formData.giaBan === null || Number.isNaN(Number(formData.giaBan))) {
          return new Error('Giá bán không được để trống.')
        }
        if (Number(formData.giaBan) <= 0) {
          return new Error('Giá bán phải lớn hơn 0.')
        }
        return true
      },
    },
  ],
  soLuong: [
    {
      required: true,
      trigger: ['blur', 'change'],
      validator: () => {
        if (formData.soLuong === null || Number.isNaN(Number(formData.soLuong))) {
          return new Error('Số lượng không được để trống.')
        }
        if (!Number.isInteger(Number(formData.soLuong)) || Number(formData.soLuong) < 0) {
          return new Error('Số lượng phải là số nguyên từ 0 trở lên.')
        }
        return true
      },
    },
  ],
}

function resolveMediaUrl(value?: string) {
  if (!value) {
    return ''
  }
  if (/^https?:\/\//i.test(value)) {
    return value
  }
  if (value.startsWith('/')) {
    return `${VITE_BASE_URL_SERVER}${value}`
  }
  return `${VITE_BASE_URL_SERVER}/${value}`
}

function resetForm() {
  formData.id = undefined
  formData.ma = ''
  formData.imageUrl = ''
  formData.anhSanPhamId = undefined
  formData.maAnhSanPham = undefined
  formData.thuTu = 1
  formData.mauSacId = ''
  formData.ramId = ''
  formData.oCungId = ''
  formData.chatLieuId = ''
  formData.gpuId = ''
  formData.cpuId = ''
  formData.giaBan = null
  formData.soLuong = 0
  formData.ghiChu = ''
  imageFile.value = null
  uploadKey.value += 1
}

function patchForm(variant?: RawVariant | null) {
  if (!variant) {
    resetForm()
    return
  }

  const isEditing = Boolean(variant.id)

  formData.id = isEditing ? variant.id : undefined
  formData.ma = variant.ma || ''
  formData.imageUrl = variant.anhSanPham?.duongDanAnh || ''
  formData.anhSanPhamId = isEditing ? variant.anhSanPham?.id : undefined
  formData.maAnhSanPham = isEditing ? variant.anhSanPham?.maAnhSanPham : undefined
  formData.thuTu = variant.anhSanPham?.thuTu || 1
  formData.mauSacId = variant.mauSac?.id || ''
  formData.ramId = variant.ram?.id || ''
  formData.oCungId = variant.oCung?.id || ''
  formData.chatLieuId = variant.chatLieu?.id || ''
  formData.gpuId = variant.gpu?.id || ''
  formData.cpuId = variant.cpu?.id || ''
  formData.giaBan = isEditing ? (variant.giaBan ?? null) : null
  formData.soLuong = isEditing ? (variant.soLuong ?? null) : 0
  formData.ghiChu = variant.ghiChu || ''
  imageFile.value = null
  uploadKey.value += 1
}

async function handleFileChange({ file }: { file: UploadFileInfo }) {
  const rawFile = file?.file as File | undefined
  if (!rawFile || file.status === 'removed') {
    return
  }

  imageFile.value = rawFile
  formData.imageUrl = URL.createObjectURL(rawFile)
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

  if (payload.type === 'color') {
    optionState.colors = [...optionState.colors, nextOption]
    formData.mauSacId = payload.option.value
  }
  if (payload.type === 'ram') {
    optionState.rams = [...optionState.rams, nextOption]
    formData.ramId = payload.option.value
  }
  if (payload.type === 'storage') {
    optionState.storages = [...optionState.storages, nextOption]
    formData.oCungId = payload.option.value
  }
  if (payload.type === 'material') {
    optionState.materials = [...optionState.materials, nextOption]
    formData.chatLieuId = payload.option.value
  }
  if (payload.type === 'cpu') {
    optionState.cpus = [...optionState.cpus, nextOption]
    formData.cpuId = payload.option.value
  }
  if (payload.type === 'gpu') {
    optionState.gpus = [...optionState.gpus, nextOption]
    formData.gpuId = payload.option.value
  }
}

async function ensureImageRecord() {
  let nextImage = formData.imageUrl
  if (imageFile.value) {
    const uploaded: MediaUploadResponse = await uploadProductImage(imageFile.value)
    nextImage = uploaded.url
  }

  if (!nextImage) {
    throw new Error('Vui lòng chọn ảnh cho biến thể sản phẩm.')
  }

  const imageRecord = await saveProductImageRecord({
    id: formData.anhSanPhamId,
    maAnhSanPham: formData.maAnhSanPham || buildGeneratedCode('ANHSP'),
    thuTu: formData.thuTu || 1,
    duongDanAnh: nextImage,
  })

  return imageRecord.id
}

function closeModal() {
  emit('update:show', false)
}

async function handleSubmit() {
  if (!props.productId) {
    message.error('Vui lòng chọn sản phẩm trước khi thêm biến thể.')
    return
  }

  try {
    await formRef.value?.validate()
  }
  catch {
    message.error('Vui lòng kiểm tra lại dữ liệu biến thể.')
    return
  }

  dialog.warning({
    title: modalTitle.value,
    content: props.variant?.id
      ? 'Bạn có chắc chắn muốn cập nhật biến thể này?'
      : 'Bạn có chắc chắn muốn thêm biến thể mới?',
    positiveText: 'Đồng ý',
    negativeText: 'Hủy',
    async onPositiveClick() {
      loading.value = true
      try {
        const anhSanPhamId = await ensureImageRecord()

        const payload: VariantPayload = {
          id: formData.id,
          ma: normalizeTextInput(formData.ma),
          sanPhamId: props.productId as string,
          imeiId: props.variant?.imei?.id,
          anhSanPhamId,
          mauSacId: formData.mauSacId,
          ramId: formData.ramId,
          oCungId: formData.oCungId,
          chatLieuId: formData.chatLieuId,
          gpuId: formData.gpuId,
          cpuId: formData.cpuId,
          giaBan: Number(formData.giaBan),
          soLuong: Number(formData.soLuong),
          ghiChu: normalizeTextInput(formData.ghiChu) || undefined,
        }

        await saveVariant(payload)
        message.success(props.variant?.id ? 'Cập nhật biến thể thành công.' : 'Thêm biến thể thành công.')
        emit('saved')
        closeModal()
      }
      catch (error: any) {
        message.error(error?.response?.data?.message || error?.message || 'Không thể lưu biến thể.')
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
    patchForm(props.variant)
  },
  { immediate: true },
)

watch(
  () => props.variant,
  value => patchForm(value),
)

watch(
  () => [props.colors, props.rams, props.storages, props.materials, props.cpus, props.gpus],
  ([colors, rams, storages, materials, cpus, gpus]) => {
    optionState.colors = [...colors]
    optionState.rams = [...rams]
    optionState.storages = [...storages]
    optionState.materials = [...materials]
    optionState.cpus = [...cpus]
    optionState.gpus = [...gpus]
  },
  { immediate: true },
)
</script>

<template>
  <n-modal
    :show="show"
    preset="card"
    segmented
    style="width: min(94vw, 980px)"
    :title="modalTitle"
    :mask-closable="false"
    @update:show="emit('update:show', $event)"
  >
    <div class="grid gap-4 xl:grid-cols-[0.82fr_1.18fr]">
      <n-card embedded>
        <div class="flex flex-col items-center gap-4">
          <img :src="imagePreview" class="w-48 h-48 rounded-2xl object-cover border border-slate-200 bg-slate-50">

          <n-upload
            :key="uploadKey"
            accept="image/*"
            :max="1"
            :default-upload="false"
            :show-file-list="false"
            :on-change="handleFileChange"
          >
            <n-button secondary>
              Chọn ảnh biến thể
            </n-button>
          </n-upload>

          <n-alert type="info" :show-icon="false">
            Ảnh biến thể sẽ được upload lên BE và gắn với biến thể hiện tại.
          </n-alert>
          <n-alert type="warning" :show-icon="false">
            IMEI được quản lý theo từng máy thật. Sau khi tạo biến thể, hãy vào nút <strong>Quản lý IMEI</strong> để thêm từng laptop và hệ thống sẽ tự đồng bộ số lượng.
          </n-alert>
        </div>
      </n-card>

      <n-card embedded>
        <n-form ref="formRef" :model="formData" :rules="rules" label-placement="top">
          <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <n-form-item label="Mã biến thể" path="ma">
              <n-input v-model:value="formData.ma" clearable maxlength="120" placeholder="Ví dụ: ASUS_ROG_G16_4060" />
            </n-form-item>

            <n-form-item path="mauSacId">
              <template #label>
                <div class="flex items-center justify-between gap-3">
                  <span>Màu sắc</span>
                  <n-button text type="primary" size="small" @click="openQuickCreate('color')">
                    Thêm nhanh
                  </n-button>
                </div>
              </template>
              <n-select v-model:value="formData.mauSacId" :options="optionState.colors" filterable placeholder="Chọn màu sắc" />
            </n-form-item>

            <n-form-item path="ramId">
              <template #label>
                <div class="flex items-center justify-between gap-3">
                  <span>RAM</span>
                  <n-button text type="primary" size="small" @click="openQuickCreate('ram')">
                    Thêm nhanh
                  </n-button>
                </div>
              </template>
              <n-select v-model:value="formData.ramId" :options="optionState.rams" filterable placeholder="Chọn RAM" />
            </n-form-item>

            <n-form-item path="oCungId">
              <template #label>
                <div class="flex items-center justify-between gap-3">
                  <span>Ổ cứng</span>
                  <n-button text type="primary" size="small" @click="openQuickCreate('storage')">
                    Thêm nhanh
                  </n-button>
                </div>
              </template>
              <n-select v-model:value="formData.oCungId" :options="optionState.storages" filterable placeholder="Chọn ổ cứng" />
            </n-form-item>

            <n-form-item path="chatLieuId">
              <template #label>
                <div class="flex items-center justify-between gap-3">
                  <span>Chất liệu</span>
                  <n-button text type="primary" size="small" @click="openQuickCreate('material')">
                    Thêm nhanh
                  </n-button>
                </div>
              </template>
              <n-select v-model:value="formData.chatLieuId" :options="optionState.materials" filterable placeholder="Chọn chất liệu" />
            </n-form-item>

            <n-form-item path="cpuId">
              <template #label>
                <div class="flex items-center justify-between gap-3">
                  <span>CPU</span>
                  <n-button text type="primary" size="small" @click="openQuickCreate('cpu')">
                    Thêm nhanh
                  </n-button>
                </div>
              </template>
              <n-select v-model:value="formData.cpuId" :options="optionState.cpus" filterable placeholder="Chọn CPU" />
            </n-form-item>

            <n-form-item path="gpuId">
              <template #label>
                <div class="flex items-center justify-between gap-3">
                  <span>GPU</span>
                  <n-button text type="primary" size="small" @click="openQuickCreate('gpu')">
                    Thêm nhanh
                  </n-button>
                </div>
              </template>
              <n-select v-model:value="formData.gpuId" :options="optionState.gpus" filterable placeholder="Chọn GPU" />
            </n-form-item>

            <n-form-item label="Giá bán" path="giaBan">
              <n-input-number v-model:value="formData.giaBan" class="w-full" clearable :min="0" placeholder="Nhập giá bán" />
            </n-form-item>

            <n-form-item label="Số lượng hiện tại (đồng bộ theo IMEI)" path="soLuong">
              <n-input-number
                v-model:value="formData.soLuong"
                class="w-full"
                clearable
                :min="0"
                :disabled="true"
                placeholder="Tự đồng bộ sau khi thêm IMEI"
              />
            </n-form-item>

            <n-form-item class="md:col-span-2">
              <n-alert type="info" :show-icon="false">
                Mỗi laptop thật là một IMEI riêng. Sau khi tạo biến thể, hãy thêm IMEI ở màn quản lý IMEI để hệ thống tự cập nhật số lượng tồn chính xác.
              </n-alert>
            </n-form-item>

            <n-form-item label="Ghi chú" class="md:col-span-2">
              <n-input
                v-model:value="formData.ghiChu"
                type="textarea"
                :autosize="{ minRows: 3, maxRows: 4 }"
                maxlength="255"
                show-count
                placeholder="Thông tin thêm cho biến thể sản phẩm"
              />
            </n-form-item>
          </div>
        </n-form>
      </n-card>
    </div>

    <template #footer>
      <div class="flex justify-end gap-3">
        <n-button @click="closeModal">
          Đóng
        </n-button>
        <n-button type="primary" :loading="loading" @click="handleSubmit">
          {{ variant?.id ? 'Cập nhật' : 'Thêm biến thể' }}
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
