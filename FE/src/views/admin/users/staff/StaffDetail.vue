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
import { uploadAvatar } from '@/service/api/admin/users/customer/customer'
import { createStaff, getStaffById, resetStaffPassword, updateStaff, updateStaffStatus } from '@/service/api/admin/users/staff.api'
import type { CreateStaffRequest, StaffResponse } from '@/service/api/admin/users/staff.api'
import { getMinimumAgeMessage, isFutureDate } from '@/utils/age'
import type { CitizenIdQrData } from '@/utils/parseCitizenIdQr'
import {
  hasMeaningfulText,
  isValidCitizenIdentifyCard,
  isValidVietnamPhone,
  normalizeCitizenIdentifyCard,
  normalizeEmailValue,
  normalizePhoneNumber,
  normalizeTextInput,
} from '@/utils/user-form'

dayjs.extend(customParseFormat)

interface StaffFormModel extends Omit<CreateStaffRequest, 'birthday'> {
  birthday: string | null
  status: 'ACTIVE' | 'INACTIVE'
}

const router = useRouter()
const route = useRoute()
const message = useMessage()
const dialog = useDialog()
const staffId = computed(() => route.params.id as string | undefined)
const isEditMode = computed(() => Boolean(staffId.value))
const isDetailMode = computed(() => route.path.includes('/detail/'))

const formRef = ref<FormInst | null>(null)
const submitting = ref(false)
const isAvatarUploading = ref(false)
const uploadKey = ref(0)
const scannerVisible = ref(false)
const lastScan = ref<CitizenIdQrData | null>(null)
const initialSnapshot = ref('')
const originalStatus = ref<'ACTIVE' | 'INACTIVE'>('ACTIVE')

const serverFieldErrors = reactive({
  phone: '',
  email: '',
  citizenIdentifyCard: '',
  role: '',
})

const formData = reactive<StaffFormModel>({
  fullName: '',
  role: 'NHAN_VIEN',
  citizenIdentifyCard: '',
  birthday: null,
  hometown: '',
  gender: 'NAM',
  email: '',
  phone: '',
  avatarUrl: '',
  provinceCity: '',
  ward: '',
  detailAddress: '',
  status: 'ACTIVE',
})

const ageValidationMessage = computed(() =>
  getMinimumAgeMessage(formData.birthday, 16, 'Nhân viên'),
)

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
  fullName: [
    {
      required: true,
      trigger: ['blur', 'input'],
      validator: () => {
        const value = normalizeTextInput(formData.fullName)
        if (!value) {
          return new Error('Họ tên không được để trống.')
        }
        if (!hasMeaningfulText(value)) {
          return new Error('Họ tên không hợp lệ.')
        }
        if (value.length > 100) {
          return new Error('Họ tên không được vượt quá 100 ký tự.')
        }
        return true
      },
    },
  ],
  role: [
    {
      required: true,
      trigger: ['change', 'blur'],
      validator: () => {
        if (!['QUAN_LY', 'NHAN_VIEN'].includes(formData.role)) {
          return new Error('Vai trò không hợp lệ.')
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
        const value = normalizeCitizenIdentifyCard(formData.citizenIdentifyCard)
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
  birthday: [
    {
      required: true,
      trigger: ['change', 'blur'],
      validator: () => {
        const birthday = normalizeBirthdayValue(formData.birthday)
        if (!birthday) {
          return new Error('Vui lòng chọn ngày sinh.')
        }
        if (isFutureDate(birthday)) {
          return new Error('Ngày sinh không được ở tương lai.')
        }
        if (ageValidationMessage.value) {
          return new Error(ageValidationMessage.value)
        }
        return true
      },
    },
  ],
  email: [
    {
      required: true,
      trigger: ['blur', 'input'],
      validator: () => {
        const value = normalizeEmailValue(formData.email)
        if (!value) {
          return new Error('Email không được để trống.')
        }
        if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value)) {
          return new Error('Email không hợp lệ.')
        }
        return true
      },
    },
  ],
  phone: [
    {
      required: true,
      trigger: ['blur', 'input'],
      validator: () => {
        const value = normalizePhoneNumber(formData.phone)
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
  provinceCity: [
    {
      trigger: ['blur', 'input'],
      validator: () => {
        if (normalizeTextInput(formData.provinceCity).length > 120) {
          return new Error('Tỉnh / thành phố không được vượt quá 120 ký tự.')
        }
        return true
      },
    },
  ],
  ward: [
    {
      trigger: ['blur', 'input'],
      validator: () => {
        if (normalizeTextInput(formData.ward).length > 120) {
          return new Error('Phường / xã không được vượt quá 120 ký tự.')
        }
        return true
      },
    },
  ],
  detailAddress: [
    {
      trigger: ['blur', 'input'],
      validator: () => {
        if (normalizeTextInput(formData.detailAddress).length > 255) {
          return new Error('Địa chỉ chi tiết không được vượt quá 255 ký tự.')
        }
        return true
      },
    },
  ],
}

const avatarPreview = computed(() =>
  formData.avatarUrl || defaultAvatar,
)

const isDirty = computed(() => initialSnapshot.value !== serializeForm())

function serializeForm() {
  return JSON.stringify({
    ...formData,
    fullName: normalizeTextInput(formData.fullName),
    citizenIdentifyCard: normalizeCitizenIdentifyCard(formData.citizenIdentifyCard),
    hometown: normalizeTextInput(formData.hometown),
    email: normalizeEmailValue(formData.email),
    phone: normalizePhoneNumber(formData.phone),
    provinceCity: normalizeTextInput(formData.provinceCity),
    ward: normalizeTextInput(formData.ward),
    detailAddress: normalizeTextInput(formData.detailAddress),
    birthday: normalizeBirthdayValue(formData.birthday),
  })
}

function refreshSnapshot() {
  initialSnapshot.value = serializeForm()
}

function clearServerFieldError(field: keyof typeof serverFieldErrors) {
  serverFieldErrors[field] = ''
}

function buildPayload(): CreateStaffRequest {
  return {
    fullName: normalizeTextInput(formData.fullName),
    role: formData.role,
    citizenIdentifyCard: normalizeCitizenIdentifyCard(formData.citizenIdentifyCard),
    birthday: normalizeBirthdayValue(formData.birthday) || undefined,
    hometown: normalizeTextInput(formData.hometown) || undefined,
    gender: formData.gender,
    email: normalizeEmailValue(formData.email),
    phone: normalizePhoneNumber(formData.phone),
    avatarUrl: formData.avatarUrl || undefined,
    provinceCity: normalizeTextInput(formData.provinceCity) || undefined,
    ward: normalizeTextInput(formData.ward) || undefined,
    detailAddress: normalizeTextInput(formData.detailAddress) || undefined,
  }
}

function resolveServerError(error: any) {
  const backendMessage = error?.response?.data?.message || error?.message || 'Không thể lưu nhân viên.'

  if (/So dien thoai da ton tai/i.test(backendMessage)) {
    serverFieldErrors.phone = 'Số điện thoại đã tồn tại.'
  }
  if (/Email da ton tai/i.test(backendMessage)) {
    serverFieldErrors.email = 'Email đã tồn tại.'
  }
  if (/CCCD da ton tai/i.test(backendMessage)) {
    serverFieldErrors.citizenIdentifyCard = 'CCCD đã tồn tại.'
  }
  if (/Vai tro khong ton tai/i.test(backendMessage)) {
    serverFieldErrors.role = 'Vai trò không hợp lệ.'
  }

  return backendMessage
}

function applyCitizenData(data: CitizenIdQrData) {
  lastScan.value = data
  formData.fullName = data.fullName
  formData.citizenIdentifyCard = data.citizenIdentifyCard
  formData.birthday = normalizeBirthdayValue(data.birthday)
  formData.detailAddress = data.address || formData.detailAddress
  formData.hometown = data.address || formData.hometown
  if (data.gender) {
    formData.gender = data.gender
  }
  message.success('Đã điền nhanh thông tin nhân viên từ CCCD.')
}

async function handleUploadChange({ file }: { file: UploadFileInfo }) {
  const rawFile = file?.file as File | undefined
  if (!rawFile || file.status === 'removed') {
    return
  }

  isAvatarUploading.value = true
  try {
    const { url } = await uploadAvatar(rawFile)
    formData.avatarUrl = url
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

function patchStaffDetail(data: StaffResponse) {
  formData.fullName = data.fullName || ''
  formData.role = data.role || 'NHAN_VIEN'
  formData.citizenIdentifyCard = data.citizenIdentifyCard || ''
  formData.birthday = normalizeBirthdayValue(data.birthday)
  formData.hometown = data.hometown || ''
  formData.gender = data.gender || 'NAM'
  formData.email = data.email || ''
  formData.phone = data.phone || ''
  formData.avatarUrl = data.avatarUrl || ''
  formData.provinceCity = data.provinceCity || ''
  formData.ward = data.ward || ''
  formData.detailAddress = data.detailAddress || ''
  formData.status = data.status || 'ACTIVE'
  originalStatus.value = data.status || 'ACTIVE'
}

async function loadStaffDetail() {
  if (!staffId.value) {
    return
  }

  try {
    const data = await getStaffById(staffId.value)
    patchStaffDetail(data)
    refreshSnapshot()
  }
  catch (error: any) {
    message.error(error?.response?.data?.message || 'Không thể tải chi tiết nhân viên.')
    router.push('/users/staff')
  }
}

async function handleResetPassword() {
  if (!staffId.value) {
    return
  }

  dialog.warning({
    title: 'Đặt lại mật khẩu',
    content: 'Bạn có chắc chắn muốn đặt lại mật khẩu cho nhân viên này?',
    positiveText: 'Đồng ý',
    negativeText: 'Hủy',
    async onPositiveClick() {
      try {
        const result = await resetStaffPassword(staffId.value as string)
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
  if (isDetailMode.value || submitting.value || ageValidationMessage.value) {
    if (ageValidationMessage.value) {
      message.error(ageValidationMessage.value)
    }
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
    content: isEditMode.value ? 'Bạn có chắc chắn muốn cập nhật nhân viên?' : 'Bạn có chắc chắn muốn thêm nhân viên?',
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
  if (submitting.value) {
    return
  }

  submitting.value = true
  try {
    const payload = buildPayload()

    if (staffId.value) {
      await updateStaff(staffId.value, payload)
      if (formData.status !== originalStatus.value) {
        await updateStaffStatus(staffId.value)
      }
      message.success('Cập nhật nhân viên thành công.')
    }
    else {
      const created = await createStaff(payload)
      if (formData.status === 'INACTIVE') {
        await updateStaffStatus(created.id)
      }
      message.success('Thêm nhân viên thành công.')
    }

    refreshSnapshot()
    router.push('/users/staff')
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
  router.push('/users/staff')
}

watch(() => formData.phone, () => clearServerFieldError('phone'))
watch(() => formData.email, () => clearServerFieldError('email'))
watch(() => formData.citizenIdentifyCard, () => clearServerFieldError('citizenIdentifyCard'))
watch(() => formData.role, () => clearServerFieldError('role'))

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
    loadStaffDetail()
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
                ? 'Chi tiết nhân viên'
                : (isEditMode ? 'Cập nhật nhân viên' : 'Thêm nhân viên mới')
            }}
          </div>
          <div class="text-sm text-slate-500">
            Quản lý hồ sơ nhân viên, quyền và thông tin định danh.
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
            QR CCCD vừa nhận: <strong>{{ lastScan.citizenIdentifyCard }}</strong> - {{ lastScan.fullName }}
          </n-alert>

          <n-card size="small" embedded>
            <div class="grid gap-2 text-sm text-slate-600">
              <div><strong>CCCD:</strong> {{ formData.citizenIdentifyCard || '---' }}</div>
              <div><strong>Vai trò:</strong> {{ formData.role === 'QUAN_LY' ? 'Quản lý' : 'Nhân viên' }}</div>
              <div><strong>Trạng thái:</strong> {{ formData.status === 'ACTIVE' ? 'Hoạt động' : 'Ngưng hoạt động' }}</div>
              <div><strong>Tuổi hiện tại:</strong> {{ formData.birthday ? (ageValidationMessage || 'Đạt yêu cầu') : '---' }}</div>
            </div>
          </n-card>

          <n-alert v-if="ageValidationMessage" type="error" :show-icon="false">
            {{ ageValidationMessage }}
          </n-alert>
        </div>
      </n-card>

      <n-card class="shadow-sm rounded-xl border border-slate-100" content-style="padding: 24px;">
        <n-form ref="formRef" :model="formData" :rules="rules" label-placement="top" :disabled="isDetailMode">
          <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <n-form-item label="Họ và tên" path="fullName">
              <n-input v-model:value="formData.fullName" clearable maxlength="100" show-count placeholder="Nhập họ tên nhân viên" />
            </n-form-item>

            <n-form-item label="Vai trò" path="role" :validation-status="serverFieldErrors.role ? 'error' : undefined" :feedback="serverFieldErrors.role">
              <n-select
                v-model:value="formData.role"
                :options="[
                  { label: 'Quản lý', value: 'QUAN_LY' },
                  { label: 'Nhân viên', value: 'NHAN_VIEN' },
                ]"
              />
            </n-form-item>

            <n-form-item
              label="CCCD"
              path="citizenIdentifyCard"
              :validation-status="serverFieldErrors.citizenIdentifyCard ? 'error' : undefined"
              :feedback="serverFieldErrors.citizenIdentifyCard"
            >
              <n-input
                v-model:value="formData.citizenIdentifyCard"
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

            <n-form-item label="Ngày sinh" path="birthday">
              <n-date-picker
                v-model:formatted-value="formData.birthday"
                value-format="yyyy-MM-dd"
                type="date"
                class="w-full"
                clearable
              />
            </n-form-item>

            <n-form-item label="Giới tính">
              <n-radio-group v-model:value="formData.gender">
                <n-space>
                  <n-radio value="NAM">Nam</n-radio>
                  <n-radio value="NU">Nữ</n-radio>
                </n-space>
              </n-radio-group>
            </n-form-item>

            <n-form-item
              label="Số điện thoại"
              path="phone"
              :validation-status="serverFieldErrors.phone ? 'error' : undefined"
              :feedback="serverFieldErrors.phone"
            >
              <n-input v-model:value="formData.phone" clearable maxlength="10" placeholder="Nhập số điện thoại" />
            </n-form-item>

            <n-form-item
              label="Email"
              path="email"
              :validation-status="serverFieldErrors.email ? 'error' : undefined"
              :feedback="serverFieldErrors.email"
            >
              <n-input v-model:value="formData.email" clearable maxlength="255" placeholder="Nhập email" />
            </n-form-item>

            <n-form-item label="Quê quán" class="md:col-span-2">
              <n-input v-model:value="formData.hometown" clearable maxlength="255" placeholder="Nhập quê quán" />
            </n-form-item>

            <n-form-item label="Tỉnh / Thành phố" path="provinceCity">
              <n-input v-model:value="formData.provinceCity" clearable maxlength="120" placeholder="Ví dụ: Hà Nội" />
            </n-form-item>

            <n-form-item label="Phường / Xã" path="ward">
              <n-input v-model:value="formData.ward" clearable maxlength="120" placeholder="Ví dụ: Phường Dịch Vọng" />
            </n-form-item>

            <n-form-item label="Địa chỉ chi tiết" path="detailAddress" class="md:col-span-2">
              <n-input
                v-model:value="formData.detailAddress"
                type="textarea"
                :autosize="{ minRows: 3, maxRows: 4 }"
                maxlength="255"
                show-count
                placeholder="Số nhà, tên đường, thông tin bổ sung"
              />
            </n-form-item>

            <n-form-item label="Trạng thái">
              <n-select
                v-model:value="formData.status"
                :options="[
                  { label: 'Hoạt động', value: 'ACTIVE' },
                  { label: 'Ngưng hoạt động', value: 'INACTIVE' },
                ]"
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
      <n-button type="primary" :loading="submitting" :disabled="!!ageValidationMessage || isAvatarUploading" size="large" class="px-8" @click="handleSubmit">
        {{ isEditMode ? 'Cập nhật' : 'Thêm mới' }}
      </n-button>
    </div>

    <CitizenIdQrScanner
      v-model:show="scannerVisible"
      title="Quét CCCD nhân viên"
      @detected="applyCitizenData"
    />
  </div>
</template>
