<script setup lang="ts">
import type { FormInst, FormRules, UploadFileInfo } from 'naive-ui'
import { useDialog, useMessage } from 'naive-ui'
import { Icon } from '@iconify/vue'
import dayjs from 'dayjs'
import customParseFormat from 'dayjs/plugin/customParseFormat'
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { onBeforeRouteLeave, useRoute, useRouter } from 'vue-router'
import CitizenIdQrScanner from '@/components/scanner/CitizenIdQrScanner.vue'
import defaultAvatar from '@/assets/svg/default-avatar.svg'
import { createCustomer, getCustomerById, resetCustomerPassword, updateCustomer, uploadAvatar } from '@/service/api/admin/users/customer/customer'
import { isFutureDate } from '@/utils/age'
import type { CitizenIdQrData } from '@/utils/parseCitizenIdQr'
import {
  buildCustomerDescription,
  extractCustomerMeta,
  hasMeaningfulText,
  isValidCitizenIdentifyCard,
  isValidVietnamPhone,
  normalizeCitizenIdentifyCard,
  normalizeEmailValue,
  normalizePhoneNumber,
  normalizeTextInput,
} from '@/utils/user-form'

dayjs.extend(customParseFormat)

interface CustomerFormModel {
  customerName: string
  customerPhone: string
  customerEmail: string
  customerAvatar: string
  customerNote: string
  customerAddress: string
  citizenIdentifyCard: string
  customerStatus: number
  customerGender: 'NAM' | 'NU'
  customerBirthday: string | null
}

const router = useRouter()
const route = useRoute()
const message = useMessage()
const dialog = useDialog()

const customerId = computed(() => route.params.id as string | undefined)
const isEditMode = computed(() => Boolean(customerId.value))
const isDetailMode = computed(() => route.path.includes('/detail/'))

const formRef = ref<FormInst | null>(null)
const submitting = ref(false)
const isAvatarUploading = ref(false)
const uploadKey = ref(0)
const scannerVisible = ref(false)
const lastScan = ref<CitizenIdQrData | null>(null)
const initialSnapshot = ref('')

const serverFieldErrors = reactive({
  customerPhone: '',
  customerEmail: '',
  citizenIdentifyCard: '',
})

const form = reactive<CustomerFormModel>({
  customerName: '',
  customerPhone: '',
  customerEmail: '',
  customerAvatar: '',
  customerNote: '',
  customerAddress: '',
  citizenIdentifyCard: '',
  customerStatus: 1,
  customerGender: 'NAM',
  customerBirthday: null,
})

function normalizeBirthdayValue(value: string | number | Date | null | undefined): string | null {
  if (value === null || value === undefined) {
    return null
  }

  const normalizedValue = normalizeTextInput(String(value))
  if (!normalizedValue) {
    return null
  }

  const strictDate = dayjs(normalizedValue, ['YYYY-MM-DD', 'DD/MM/YYYY', 'D/M/YYYY', 'YYYY/MM/DD'], true)
  if (strictDate.isValid()) {
    return strictDate.format('YYYY-MM-DD')
  }

  const fallbackDate = dayjs(normalizedValue)
  return fallbackDate.isValid() ? fallbackDate.format('YYYY-MM-DD') : null
}

const rules: FormRules = {
  customerName: [
    {
      required: true,
      trigger: ['blur', 'input'],
      validator: () => {
        const value = normalizeTextInput(form.customerName)
        if (!value) {
          return new Error('Tên khách hàng không được để trống.')
        }
        if (!hasMeaningfulText(value)) {
          return new Error('Tên khách hàng không hợp lệ.')
        }
        if (value.length > 100) {
          return new Error('Tên khách hàng không được vượt quá 100 ký tự.')
        }
        return true
      },
    },
  ],
  customerPhone: [
    {
      required: true,
      trigger: ['blur', 'input'],
      validator: () => {
        const value = normalizePhoneNumber(form.customerPhone)
        if (!value) {
          return new Error('Số điện thoại không được để trống.')
        }
        if (!isValidVietnamPhone(value)) {
          return new Error('Số điện thoại không hợp lệ.')
        }
        return true
      },
    },
  ],
  customerEmail: [
    {
      trigger: ['blur', 'input'],
      validator: () => {
        const value = normalizeEmailValue(form.customerEmail)
        if (!value) {
          return true
        }
        if (value.length > 255) {
          return new Error('Email không được vượt quá 255 ký tự.')
        }
        if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value)) {
          return new Error('Email không hợp lệ.')
        }
        return true
      },
    },
  ],
  citizenIdentifyCard: [
    {
      required: true,
      trigger: ['blur', 'input'],
      validator: () => {
        const value = normalizeCitizenIdentifyCard(form.citizenIdentifyCard)
        if (!value) {
          return new Error('CCCD không được để trống.')
        }
        if (!isValidCitizenIdentifyCard(value)) {
          return new Error('CCCD phải gồm đúng 12 chữ số.')
        }
        return true
      },
    },
  ],
  customerBirthday: [
    {
      required: true,
      trigger: ['change', 'blur'],
      validator: () => {
        const birthday = normalizeBirthdayValue(form.customerBirthday)
        if (!birthday) {
          return new Error('Vui lòng chọn ngày sinh.')
        }
        if (isFutureDate(birthday)) {
          return new Error('Ngày sinh không được ở tương lai.')
        }
        return true
      },
    },
  ],
  customerAddress: [
    {
      required: true,
      trigger: ['blur', 'input'],
      validator: () => {
        const value = normalizeTextInput(form.customerAddress)
        if (!value) {
          return new Error('Địa chỉ không được để trống.')
        }
        if (value.length > 255) {
          return new Error('Địa chỉ không được vượt quá 255 ký tự.')
        }
        return true
      },
    },
  ],
}

const avatarPreview = computed(() =>
  form.customerAvatar || defaultAvatar,
)

const isDirty = computed(() => initialSnapshot.value !== serializeForm())

function serializeForm() {
  return JSON.stringify({
    ...form,
    customerName: normalizeTextInput(form.customerName),
    customerPhone: normalizePhoneNumber(form.customerPhone),
    customerEmail: normalizeEmailValue(form.customerEmail),
    customerNote: normalizeTextInput(form.customerNote),
    customerAddress: normalizeTextInput(form.customerAddress),
    citizenIdentifyCard: normalizeCitizenIdentifyCard(form.citizenIdentifyCard),
    customerBirthday: normalizeBirthdayValue(form.customerBirthday),
  })
}

function refreshSnapshot() {
  initialSnapshot.value = serializeForm()
}

function clearServerFieldError(field: keyof typeof serverFieldErrors) {
  serverFieldErrors[field] = ''
}

function hydrateCustomerMeta(description?: string | null) {
  const metadata = extractCustomerMeta(description)
  form.customerNote = metadata.note
  form.citizenIdentifyCard = metadata.citizenIdentifyCard
  form.customerAddress = metadata.address
}

function buildPayload() {
  return {
    customerName: normalizeTextInput(form.customerName),
    customerPhone: normalizePhoneNumber(form.customerPhone),
    customerEmail: normalizeEmailValue(form.customerEmail) || undefined,
    customerAvatar: form.customerAvatar || undefined,
    customerDescription: buildCustomerDescription(
      form.customerNote,
      form.citizenIdentifyCard,
      form.customerAddress,
    ),
    customerStatus: form.customerStatus,
    customerGender: form.customerGender,
    customerBirthday: normalizeBirthdayValue(form.customerBirthday),
  }
}

function resolveServerError(error: any) {
  const backendMessage = error?.response?.data?.message || error?.message || 'Không thể lưu khách hàng.'

  if (/So dien thoai da ton tai/i.test(backendMessage)) {
    serverFieldErrors.customerPhone = 'Số điện thoại đã tồn tại.'
  }
  if (/Email da ton tai/i.test(backendMessage)) {
    serverFieldErrors.customerEmail = 'Email đã tồn tại.'
  }
  if (/CCCD da ton tai/i.test(backendMessage)) {
    serverFieldErrors.citizenIdentifyCard = 'CCCD đã tồn tại.'
  }

  return backendMessage
}

function applyCitizenData(data: CitizenIdQrData) {
  lastScan.value = data
  form.customerName = data.fullName
  form.customerBirthday = normalizeBirthdayValue(data.birthday)
  form.citizenIdentifyCard = data.citizenIdentifyCard
  form.customerAddress = data.address || form.customerAddress
  if (data.gender) {
    form.customerGender = data.gender
  }
  message.success('Đã điền nhanh dữ liệu từ CCCD.')
}

async function handleUploadChange({ file }: { file: UploadFileInfo }) {
  const rawFile = file?.file as File | undefined
  if (!rawFile || file.status === 'removed') {
    return
  }

  isAvatarUploading.value = true
  try {
    const { url } = await uploadAvatar(rawFile)
    form.customerAvatar = url
    message.success('Tải ảnh thành công.')
  }
  catch (error: any) {
    message.error(error?.response?.data?.message || 'Tải ảnh thất bại.')
  }
  finally {
    isAvatarUploading.value = false
    uploadKey.value += 1
  }
}

async function loadCustomer() {
  if (!customerId.value) {
    return
  }

  try {
    const response = await getCustomerById(customerId.value)
    const customer = response.data.data

    form.customerName = customer.customerName || ''
    form.customerPhone = customer.customerPhone || ''
    form.customerEmail = customer.customerEmail || ''
    form.customerAvatar = customer.customerAvatar || ''
    form.customerStatus = customer.customerStatus ?? 1
    form.customerGender = (customer.customerGender as 'NAM' | 'NU') || 'NAM'
    form.customerBirthday = normalizeBirthdayValue(customer.customerBirthday)
    hydrateCustomerMeta(customer.customerDescription)

    refreshSnapshot()
  }
  catch (error: any) {
    message.error(error?.response?.data?.message || 'Không thể tải chi tiết khách hàng.')
    router.push('/users/customer')
  }
}

async function handleResetPassword() {
  if (!customerId.value) {
    return
  }

  dialog.warning({
    title: 'Đặt lại mật khẩu',
    content: 'Bạn có chắc chắn muốn đặt lại mật khẩu cho khách hàng này?',
    positiveText: 'Đồng ý',
    negativeText: 'Hủy',
    async onPositiveClick() {
      try {
        const result = await resetCustomerPassword(customerId.value as string)
        dialog.success({
          title: 'Đặt lại mật khẩu thành công',
          content: `Tài khoản: ${result.username}\nMật khẩu tạm thời: ${result.temporaryPassword}`,
          positiveText: 'Đã hiểu',
        })
      }
      catch (error: any) {
        message.error(error?.response?.data?.message || 'Không thể đặt lại mật khẩu.')
      }
    },
  })
}

async function handleSubmit() {
  if (isDetailMode.value || submitting.value) {
    return
  }

  Object.keys(serverFieldErrors).forEach((key) => {
    serverFieldErrors[key as keyof typeof serverFieldErrors] = ''
  })

  try {
    await formRef.value?.validate()
  }
  catch {
    message.error('Vui lòng kiểm tra lại dữ liệu form.')
    return
  }

  dialog.warning({
    title: 'Xác nhận',
    content: isEditMode.value ? 'Bạn có chắc chắn muốn cập nhật khách hàng?' : 'Bạn có chắc chắn muốn thêm khách hàng?',
    positiveText: 'Đồng ý',
    negativeText: 'Hủy',
    onPositiveClick: async () => {
      if (submitting.value) {
        return false
      }
      await processSubmit()
      return true
    },
  })
}

async function processSubmit() {
  submitting.value = true
  try {
    const payload = buildPayload()
    if (customerId.value) {
      await updateCustomer(customerId.value, payload as any)
      message.success('Cập nhật khách hàng thành công.')
    }
    else {
      await createCustomer(payload as any)
      message.success('Thêm khách hàng thành công.')
    }

    refreshSnapshot()
    router.push('/users/customer')
  }
  catch (error: any) {
    const backendMessage = resolveServerError(error)
    message.error(backendMessage)
  }
  finally {
    submitting.value = false
  }
}

function handleBack() {
  router.push('/users/customer')
}

watch(() => form.customerPhone, () => clearServerFieldError('customerPhone'))
watch(() => form.customerEmail, () => clearServerFieldError('customerEmail'))
watch(() => form.citizenIdentifyCard, () => clearServerFieldError('citizenIdentifyCard'))

onBeforeRouteLeave(async () => {
  if (!isDirty.value || submitting.value) {
    return true
  }

  return await new Promise<boolean>((resolve) => {
    dialog.warning({
      title: 'Dữ liệu chưa lưu',
      content: 'Bạn đang có thay đổi chưa lưu. Bạn có chắc chắn muốn rời trang?',
      positiveText: 'Rời trang',
      negativeText: 'Ở lại',
      onPositiveClick: () => resolve(true),
      onNegativeClick: () => resolve(false),
      onClose: () => resolve(false),
    })
  })
})

onMounted(() => {
  refreshSnapshot()
  if (isEditMode.value) {
    loadCustomer()
  }
})
</script>

<template>
  <div class="p-4 md:p-6 bg-slate-50/60 min-h-screen">
    <div class="flex items-center justify-between gap-3 mb-4">
      <div class="flex items-center gap-3">
        <n-button circle secondary @click="handleBack">
          <template #icon>
            <n-icon><Icon icon="mdi:arrow-left" /></n-icon>
          </template>
        </n-button>
        <div>
          <div class="font-bold text-xl text-slate-900">
            {{
              isDetailMode
                ? 'Chi tiết khách hàng'
                : (isEditMode ? 'Cập nhật khách hàng' : 'Thêm khách hàng mới')
            }}
          </div>
          <div class="text-sm text-slate-500">
            Quản lý hồ sơ khách hàng theo đúng luồng admin hiện tại.
          </div>
        </div>
      </div>

      <n-space v-if="isEditMode && !isDetailMode">
        <n-button secondary type="warning" @click="handleResetPassword">
          <template #icon>
            <n-icon><Icon icon="carbon:password" /></n-icon>
          </template>
          Reset mật khẩu
        </n-button>
      </n-space>
    </div>

    <div class="grid gap-4 xl:grid-cols-[0.95fr_1.05fr]">
      <n-card class="shadow-sm rounded-xl border border-slate-100" content-style="padding: 24px;">
        <div class="flex flex-col items-center">
          <img :src="avatarPreview" class="w-36 h-36 rounded-full object-cover border-4 border-white shadow-lg">
          <div class="mt-4">
            <n-upload
              v-if="!isDetailMode"
              :key="uploadKey"
              :max="1"
              accept="image/*"
              :default-upload="false"
              :show-file-list="false"
              :on-change="handleUploadChange"
            >
              <n-button secondary :loading="isAvatarUploading">
                Chọn ảnh
              </n-button>
            </n-upload>
          </div>
        </div>

        <n-divider />

        <div class="flex flex-col gap-3">
          <n-button v-if="!isDetailMode" type="primary" secondary @click="scannerVisible = true">
            <template #icon>
              <n-icon><Icon icon="carbon:scan-alt" /></n-icon>
            </template>
            Quét CCCD bằng camera
          </n-button>

          <n-alert v-if="lastScan" type="success" :show-icon="false">
            Đã đọc QR CCCD: <strong>{{ lastScan.citizenIdentifyCard }}</strong> - {{ lastScan.fullName }}
          </n-alert>

          <n-card size="small" embedded>
            <div class="grid gap-2 text-sm text-slate-600">
              <div><strong>CCCD:</strong> {{ form.citizenIdentifyCard || '---' }}</div>
              <div><strong>Địa chỉ:</strong> {{ form.customerAddress || '---' }}</div>
              <div><strong>Ngày sinh:</strong> {{ form.customerBirthday || '---' }}</div>
              <div><strong>Giới tính:</strong> {{ form.customerGender === 'NAM' ? 'Nam' : 'Nữ' }}</div>
            </div>
          </n-card>

          <n-alert type="info" :show-icon="false">
            Dữ liệu CCCD được dùng để điền nhanh hồ sơ khách hàng và vẫn cho phép chỉnh sửa lại trước khi lưu.
          </n-alert>
        </div>
      </n-card>

      <n-card class="shadow-sm rounded-xl border border-slate-100" content-style="padding: 24px;">
        <n-form ref="formRef" :model="form" :rules="rules" label-placement="top" :disabled="isDetailMode">
          <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <n-form-item label="Họ và tên" path="customerName">
              <n-input v-model:value="form.customerName" clearable maxlength="100" show-count placeholder="Nhập họ tên khách hàng" />
            </n-form-item>

            <n-form-item
              label="CCCD"
              path="citizenIdentifyCard"
              :validation-status="serverFieldErrors.citizenIdentifyCard ? 'error' : undefined"
              :feedback="serverFieldErrors.citizenIdentifyCard"
            >
              <n-input
                v-model:value="form.citizenIdentifyCard"
                clearable
                maxlength="12"
                placeholder="Nhập số CCCD"
              >
                <template #suffix>
                  <n-button quaternary circle :focusable="false" @click="scannerVisible = true">
                    <template #icon>
                      <n-icon><Icon icon="carbon:scan-alt" /></n-icon>
                    </template>
                  </n-button>
                </template>
              </n-input>
            </n-form-item>

            <n-form-item
              label="Số điện thoại"
              path="customerPhone"
              :validation-status="serverFieldErrors.customerPhone ? 'error' : undefined"
              :feedback="serverFieldErrors.customerPhone"
            >
              <n-input v-model:value="form.customerPhone" clearable maxlength="10" placeholder="Nhập số điện thoại" />
            </n-form-item>

            <n-form-item
              label="Email"
              path="customerEmail"
              :validation-status="serverFieldErrors.customerEmail ? 'error' : undefined"
              :feedback="serverFieldErrors.customerEmail"
            >
              <n-input v-model:value="form.customerEmail" clearable maxlength="255" placeholder="Nhập email" />
            </n-form-item>

            <n-form-item label="Ngày sinh" path="customerBirthday">
              <n-date-picker
                v-model:formatted-value="form.customerBirthday"
                value-format="yyyy-MM-dd"
                type="date"
                class="w-full"
                clearable
              />
            </n-form-item>

            <n-form-item label="Giới tính">
              <n-radio-group v-model:value="form.customerGender">
                <n-space>
                  <n-radio value="NAM">Nam</n-radio>
                  <n-radio value="NU">Nữ</n-radio>
                </n-space>
              </n-radio-group>
            </n-form-item>

            <n-form-item label="Địa chỉ" path="customerAddress" class="md:col-span-2">
              <n-input
                v-model:value="form.customerAddress"
                type="textarea"
                :autosize="{ minRows: 3, maxRows: 4 }"
                maxlength="255"
                show-count
                placeholder="Nhập địa chỉ theo CCCD hoặc địa chỉ liên hệ"
              />
            </n-form-item>

            <n-form-item label="Trạng thái">
              <n-switch v-model:value="form.customerStatus" :checked-value="1" :unchecked-value="0" />
            </n-form-item>

            <n-form-item label="Ghi chú" class="md:col-span-2">
              <n-input
                v-model:value="form.customerNote"
                type="textarea"
                :autosize="{ minRows: 3, maxRows: 5 }"
                placeholder="Ghi chú chăm sóc khách hàng"
              />
            </n-form-item>
          </div>
        </n-form>
      </n-card>
    </div>

    <div v-if="!isDetailMode" class="sticky bottom-0 bg-white/90 backdrop-blur border-t p-4 mt-8 flex justify-end gap-3 z-20 shadow-lg">
      <n-button size="large" @click="handleBack">
        Hủy bỏ
      </n-button>
      <n-button type="primary" :loading="submitting" :disabled="isAvatarUploading" size="large" class="px-8" @click="handleSubmit">
        {{ isEditMode ? 'Cập nhật' : 'Thêm mới' }}
      </n-button>
    </div>

    <CitizenIdQrScanner
      v-model:show="scannerVisible"
      title="Quét CCCD khách hàng"
      @detected="applyCitizenData"
    />
  </div>
</template>
