<script setup lang="ts">
import type { DataTableColumns, FormInst, FormRules } from 'naive-ui'
import {
  NButton,
  NCard,
  NDataTable,
  NEmpty,
  NForm,
  NFormItem,
  NIcon,
  NInput,
  NInputNumber,
  NPagination,
  NRadio,
  NRadioGroup,
  NSpace,
  NSpin,
  NTag,
  useMessage,
} from 'naive-ui'
import { Icon } from '@iconify/vue'
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCustomers } from '@/service/api/admin/users/customer/customer'
import {
  createVoucher,
  getVoucherById,
  getVoucherCustomers,
  updateVoucher,
  type ADVoucherUpsertPayload,
  type VoucherCustomerOption,
  type VoucherTargetType,
  type VoucherType,
} from '@/service/api/admin/discount/api.voucher'

const route = useRoute()
const router = useRouter()
const message = useMessage()

const formRef = ref<FormInst | null>(null)
const loading = ref(false)
const loadingCustomers = ref(false)
const submitting = ref(false)

const isAddMode = computed(() => route.path.includes('/add'))
const isDetailMode = computed(() => route.path.includes('/detail/'))
const voucherId = computed(() => route.params.id as string | undefined)

const pageTitle = computed(() => {
  if (isAddMode.value)
    return 'Thêm phiếu giảm giá'

  return isDetailMode.value ? 'Chi tiết phiếu giảm giá' : 'Cập nhật phiếu giảm giá'
})

const formModel = reactive<ADVoucherUpsertPayload>({
  name: '',
  startDate: Date.now(),
  endDate: Date.now() + 7 * 24 * 60 * 60 * 1000,
  typeVoucher: 'PERCENTAGE',
  discountValue: 5,
  maxValue: null,
  targetType: 'ALL_CUSTOMERS',
  note: '',
  customerIds: [],
})

const customerFilter = reactive({
  keyword: '',
})

const customerPagination = reactive({
  page: 1,
  pageSize: 10,
  itemCount: 0,
})

const customerData = ref<VoucherCustomerOption[]>([])
const customerLookup = ref<Record<string, VoucherCustomerOption>>({})
const checkedCustomerKeys = ref<(string | number)[]>([])

const rules: FormRules = {
  name: [
    {
      required: true,
      message: 'Vui lòng nhập tên phiếu giảm giá',
      trigger: 'blur',
    },
  ],
  startDate: [
    {
      required: true,
      type: 'number',
      message: 'Vui lòng chọn ngày bắt đầu',
      trigger: ['change', 'blur'],
    },
  ],
  endDate: [
    {
      required: true,
      type: 'number',
      message: 'Vui lòng chọn ngày kết thúc',
      trigger: ['change', 'blur'],
    },
    {
      validator: () => {
        if (!formModel.startDate || !formModel.endDate) {
          return true
        }

        if (Number(formModel.endDate) <= Number(formModel.startDate)) {
          return new Error('Ngày kết thúc phải sau ngày bắt đầu')
        }

        return true
      },
      trigger: ['change', 'blur'],
    },
  ],
  discountValue: [
    {
      required: true,
      type: 'number',
      message: 'Vui lòng nhập giá trị giảm',
      trigger: ['change', 'blur'],
    },
    {
      validator: () => {
        if (!formModel.discountValue || Number(formModel.discountValue) <= 0) {
          return new Error('Giá trị giảm phải lớn hơn 0')
        }

        if (formModel.typeVoucher === 'PERCENTAGE' && Number(formModel.discountValue) > 100) {
          return new Error('Giảm phần trăm không được vượt quá 100')
        }

        return true
      },
      trigger: ['change', 'blur'],
    },
  ],
  customerIds: [
    {
      validator: () => {
        if (formModel.targetType === 'INDIVIDUAL' && (!formModel.customerIds || formModel.customerIds.length === 0)) {
          return new Error('Vui lòng chọn ít nhất một khách hàng')
        }

        return true
      },
      trigger: ['change'],
    },
  ],
}

function updateCustomerLookup(items: VoucherCustomerOption[]) {
  items.forEach((item) => {
    customerLookup.value[item.id] = item
  })
}

function mapCustomerRow(row: any): VoucherCustomerOption {
  return {
    id: String(row.id),
    customerCode: row.customerCode || '',
    customerName: row.customerName || '',
    customerPhone: row.customerPhone || '',
    customerEmail: row.customerEmail || '',
    customerStatus: row.customerStatus ?? null,
  }
}

async function fetchCustomers() {
  loadingCustomers.value = true
  try {
    const response = await getCustomers({
      page: 1,
      size: 100,
      keyword: customerFilter.keyword || undefined,
    })

    const pageData = response.data.data
    const rows = Array.isArray(pageData?.data) ? pageData.data : []
    const mapped = rows.map(mapCustomerRow)

    customerData.value = mapped
    customerPagination.itemCount = mapped.length
    updateCustomerLookup(mapped)
  }
  catch (error: any) {
    customerData.value = []
    customerPagination.itemCount = 0
    message.error(error?.response?.data?.message || 'Không thể tải danh sách khách hàng')
  }
  finally {
    loadingCustomers.value = false
  }
}

async function loadVoucherDetail() {
  if (!voucherId.value) {
    return
  }

  loading.value = true
  try {
    const voucher = await getVoucherById(voucherId.value)

    formModel.name = voucher.name
    formModel.startDate = voucher.startDate || Date.now()
    formModel.endDate = voucher.endDate || Date.now()
    formModel.typeVoucher = voucher.typeVoucher
    formModel.discountValue = Number(voucher.discountValue || 0)
    formModel.maxValue = voucher.maxValue
    formModel.targetType = voucher.targetType
    formModel.note = voucher.note || ''
    formModel.customerIds = []

    if (voucher.targetType === 'INDIVIDUAL') {
      const assignedCustomers = await getVoucherCustomers(voucherId.value, false)
      updateCustomerLookup(assignedCustomers)
      checkedCustomerKeys.value = assignedCustomers.map(item => item.id)
      formModel.customerIds = assignedCustomers.map(item => item.id)
    }
  }
  catch (error: any) {
    message.error(error?.response?.data?.message || 'Không thể tải chi tiết phiếu giảm giá')
    router.push({ name: 'discounts_voucher' })
  }
  finally {
    loading.value = false
  }
}

function handleSelectionChange(keys: (string | number)[]) {
  checkedCustomerKeys.value = keys
  formModel.customerIds = keys.map(key => String(key))
}

function handleResetCustomerFilter() {
  customerFilter.keyword = ''
  fetchCustomers()
}

function handleBack() {
  router.push({ name: 'discounts_voucher' })
}

async function handleSubmit() {
  if (isDetailMode.value) {
    handleBack()
    return
  }

  formRef.value?.validate(async (errors) => {
    if (errors) {
      return
    }

    submitting.value = true
    try {
      if (isAddMode.value) {
        await createVoucher(formModel)
        message.success('Tạo phiếu giảm giá thành công')
      }
      else if (voucherId.value) {
        await updateVoucher(voucherId.value, formModel)
        message.success('Cập nhật phiếu giảm giá thành công')
      }

      handleBack()
    }
    catch (error: any) {
      message.error(error?.response?.data?.message || 'Không thể lưu phiếu giảm giá')
    }
    finally {
      submitting.value = false
    }
  })
}

const selectedCustomers = computed(() => {
  return (formModel.customerIds || [])
    .map(id => customerLookup.value[id])
    .filter(Boolean)
})

const pagedCustomers = computed(() => {
  const start = (customerPagination.page - 1) * customerPagination.pageSize
  return customerData.value.slice(start, start + customerPagination.pageSize)
})

watch(() => formModel.typeVoucher, (value) => {
  if (value === 'FIXED_AMOUNT') {
    formModel.maxValue = null
  }
})

watch(() => formModel.targetType, (value) => {
  if (value === 'ALL_CUSTOMERS') {
    checkedCustomerKeys.value = []
    formModel.customerIds = []
  }
  else if (customerData.value.length === 0) {
    fetchCustomers()
  }
})

watch(() => customerFilter.keyword, () => {
  customerPagination.page = 1
})

watch(() => customerPagination.pageSize, () => {
  customerPagination.page = 1
})

const customerColumns: DataTableColumns<VoucherCustomerOption> = [
  {
    type: 'selection',
    width: 50,
    disabled: () => isDetailMode.value,
  },
  {
    title: 'Mã KH',
    key: 'customerCode',
    width: 120,
    render: row => row.customerCode || '--',
  },
  {
    title: 'Khách hàng',
    key: 'customerName',
    minWidth: 180,
  },
  {
    title: 'Số điện thoại',
    key: 'customerPhone',
    width: 140,
  },
  {
    title: 'Email',
    key: 'customerEmail',
    minWidth: 220,
    ellipsis: { tooltip: true },
  },
]

onMounted(async () => {
  await fetchCustomers()

  if (!isAddMode.value) {
    await loadVoucherDetail()
  }
})
</script>

<template>
  <div class="flex flex-col gap-4">
    <NCard class="shadow-sm border-none">
      <NSpace vertical :size="8">
        <NSpace align="center">
          <NButton quaternary circle @click="handleBack">
            <template #icon>
              <NIcon>
                <Icon icon="carbon:arrow-left" />
              </NIcon>
            </template>
          </NButton>
          <NIcon size="24" class="text-sky-700">
            <Icon :icon="isAddMode ? 'carbon:add' : (isDetailMode ? 'carbon:view' : 'carbon:edit')" />
          </NIcon>
          <span class="text-2xl font-semibold text-slate-900">{{ pageTitle }}</span>
        </NSpace>
        <span class="text-slate-500">Form và layout vẫn đi theo style module discount của project C, nhưng field đã được giản lược đúng schema voucher của backend hiện tại.</span>
      </NSpace>
    </NCard>

    <NSpin :show="loading || submitting">
      <div class="grid grid-cols-1 gap-4 xl:grid-cols-[1.1fr_0.9fr]">
        <NCard title="Thông tin phiếu giảm giá" class="shadow-sm border border-slate-100">
          <NForm ref="formRef" :model="formModel" :rules="rules" label-placement="top" :disabled="isDetailMode">
            <div class="grid grid-cols-1 gap-4 md:grid-cols-2">
              <NFormItem label="Tên phiếu giảm giá" path="name" class="md:col-span-2">
                <NInput v-model:value="formModel.name" maxlength="255" show-count placeholder="Ví dụ: Voucher khách hàng thân thiết" />
              </NFormItem>

              <NFormItem label="Loại giảm" path="typeVoucher">
                <NRadioGroup v-model:value="formModel.typeVoucher">
                  <NSpace>
                    <NRadio value="PERCENTAGE">Giảm phần trăm</NRadio>
                    <NRadio value="FIXED_AMOUNT">Giảm tiền</NRadio>
                  </NSpace>
                </NRadioGroup>
              </NFormItem>

              <NFormItem label="Đối tượng áp dụng" path="targetType">
                <NRadioGroup v-model:value="formModel.targetType">
                  <NSpace>
                    <NRadio value="ALL_CUSTOMERS">Công khai</NRadio>
                    <NRadio value="INDIVIDUAL">Khách hàng chỉ định</NRadio>
                  </NSpace>
                </NRadioGroup>
              </NFormItem>

              <NFormItem label="Giá trị giảm" path="discountValue">
                <NInputNumber
                  v-model:value="formModel.discountValue"
                  :show-button="false"
                  :min="0"
                  :max="formModel.typeVoucher === 'PERCENTAGE' ? 100 : undefined"
                  class="w-full"
                >
                  <template #suffix>
                    {{ formModel.typeVoucher === 'PERCENTAGE' ? '%' : 'VND' }}
                  </template>
                </NInputNumber>
              </NFormItem>

              <NFormItem label="Giảm tối đa">
                <NInputNumber
                  v-model:value="formModel.maxValue"
                  :show-button="false"
                  :disabled="formModel.typeVoucher !== 'PERCENTAGE'"
                  class="w-full"
                  placeholder="Bỏ trống nếu không giới hạn"
                >
                  <template #suffix>
                    VND
                  </template>
                </NInputNumber>
              </NFormItem>

              <NFormItem label="Ngày bắt đầu" path="startDate">
                <n-date-picker
                  v-model:value="formModel.startDate"
                  type="datetime"
                  format="dd/MM/yyyy HH:mm"
                  class="w-full"
                  clearable
                />
              </NFormItem>

              <NFormItem label="Ngày kết thúc" path="endDate">
                <n-date-picker
                  v-model:value="formModel.endDate"
                  type="datetime"
                  format="dd/MM/yyyy HH:mm"
                  class="w-full"
                  clearable
                />
              </NFormItem>

              <NFormItem label="Ghi chú" class="md:col-span-2">
                <NInput
                  v-model:value="formModel.note"
                  type="textarea"
                  :rows="4"
                  placeholder="Ghi chú nội bộ cho phiếu giảm giá"
                />
              </NFormItem>
            </div>

            <div class="mt-4 flex justify-end gap-3">
              <NButton @click="handleBack">
                {{ isDetailMode ? 'Quay lại' : 'Hủy' }}
              </NButton>
              <NButton v-if="!isDetailMode" type="primary" :loading="submitting" @click="handleSubmit">
                Lưu dữ liệu
              </NButton>
            </div>
          </NForm>
        </NCard>

        <NCard v-if="formModel.targetType === 'INDIVIDUAL'" title="Gán khách hàng" class="shadow-sm border border-slate-100">
          <template #header-extra>
            <div class="mr-5">
              <NSpace>
                <NButton secondary type="primary" @click="fetchCustomers">
                  <template #icon>
                    <NIcon>
                      <Icon icon="carbon:search" />
                    </NIcon>
                  </template>
                  Tìm
                </NButton>
                <NButton secondary @click="handleResetCustomerFilter">
                  <template #icon>
                    <NIcon>
                      <Icon icon="carbon:filter-reset" />
                    </NIcon>
                  </template>
                  Làm mới
                </NButton>
              </NSpace>
            </div>
          </template>

          <div class="mb-4 grid grid-cols-1 gap-3">
            <NInput
              v-model:value="customerFilter.keyword"
              placeholder="Tìm kiếm theo tên, email hoặc số điện thoại"
              clearable
              @keyup.enter="fetchCustomers"
            />
          </div>

          <NSpin :show="loadingCustomers">
            <NDataTable
              v-model:checked-row-keys="checkedCustomerKeys"
              :columns="customerColumns"
              :data="pagedCustomers"
              :pagination="false"
              :row-key="(row) => row.id"
              size="small"
              @update:checked-row-keys="handleSelectionChange"
            >
              <template #empty>
                <NEmpty description="Không có khách hàng phù hợp" />
              </template>
            </NDataTable>

            <div class="mt-4 flex justify-end">
              <NPagination
                v-model:page="customerPagination.page"
                v-model:page-size="customerPagination.pageSize"
                :item-count="customerPagination.itemCount"
                :page-sizes="[5, 10, 20]"
                show-size-picker
              />
            </div>

            <div class="mt-4">
              <div class="mb-2 text-sm font-medium text-slate-700">Khách hàng đã chọn</div>
              <div v-if="selectedCustomers.length" class="flex flex-wrap gap-2">
                <NTag v-for="item in selectedCustomers" :key="item.id" type="info" bordered>
                  {{ item.customerName }}
                </NTag>
              </div>
              <div v-else class="text-sm text-slate-400">
                Chưa có khách hàng nào được gán cho phiếu giảm giá này.
              </div>
            </div>
          </NSpin>
        </NCard>
      </div>
    </NSpin>
  </div>
</template>
