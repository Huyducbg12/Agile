<template>
  <div class="flex flex-col gap-4">
    <NCard class="shadow-sm border-none">
      <NSpace vertical :size="8">
        <NSpace align="center">
          <NButton quaternary circle @click="$router.back()">
            <template #icon>
              <NIcon size="20">
                <Icon icon="carbon:arrow-left" />
              </NIcon>
            </template>
          </NButton>
          <NIcon size="24" class="text-sky-700">
            <Icon icon="carbon:edit" />
          </NIcon>
          <span class="text-2xl font-semibold text-slate-900">Cập nhật đợt giảm giá</span>
        </NSpace>
        <span class="text-slate-500">Giữ layout và flow quản trị của project C, nhưng thay lại luồng chọn sản phẩm theo đúng response promotion của backend hiện tại.</span>
      </NSpace>
    </NCard>

    <NSpin :show="loadingDiscount || submitting || bulkApplying || bulkRemoving">
      <div class="grid grid-cols-1 gap-4 xl:grid-cols-[1.05fr_0.95fr]">
        <NCard title="Thông tin đợt giảm giá" class="shadow-sm border border-slate-100">
          <NForm ref="formRef" :model="formData" :rules="formRules" label-placement="top" :disabled="!canEditInfo">
            <div class="grid grid-cols-1 gap-4 md:grid-cols-2">
              <NFormItem label="Trạng thái hiện tại">
                <NTag :type="statusInfo.type" :bordered="false">
                  {{ statusInfo.text }}
                </NTag>
              </NFormItem>

              <NFormItem label="Mức áp dụng">
                <NTag type="info" :bordered="false">
                  {{ originalDiscount?.scope || 'THEO_SAN_PHAM' }}
                </NTag>
              </NFormItem>

              <NFormItem label="Tên đợt giảm giá" path="discountName" class="md:col-span-2">
                <NInput v-model:value="formData.discountName" maxlength="100" show-count />
              </NFormItem>

              <NFormItem label="Mã đợt giảm giá" path="discountCode">
                <NInput v-model:value="formData.discountCode" disabled />
              </NFormItem>

              <NFormItem label="Phần trăm giảm giá (%)" path="percentage">
                <NInputNumber v-model:value="formData.percentage" :show-button="false" :min="1" :max="100" class="w-full" />
              </NFormItem>

              <NFormItem label="Ngày bắt đầu" path="startDate">
                <n-date-picker v-model:value="formData.startDate" type="datetime" format="dd/MM/yyyy HH:mm" class="w-full" clearable />
              </NFormItem>

              <NFormItem label="Ngày kết thúc" path="endDate">
                <n-date-picker v-model:value="formData.endDate" type="datetime" format="dd/MM/yyyy HH:mm" class="w-full" clearable />
              </NFormItem>

              <NFormItem label="Mô tả" class="md:col-span-2">
                <NInput v-model:value="formData.description" type="textarea" :rows="4" />
              </NFormItem>
            </div>

            <div class="mt-4 flex justify-end gap-3">
              <NButton @click="$router.back()">Quay lại</NButton>
              <NButton v-if="canEditInfo" type="primary" :loading="submitting" @click="handleSubmit">
                Cập nhật thông tin
              </NButton>
              <NButton v-else secondary type="warning" disabled>
                Chỉ có thể sửa thông tin trước khi chương trình bắt đầu
              </NButton>
            </div>
          </NForm>
        </NCard>

        <NCard title="Chọn sản phẩm để áp dụng thêm" class="shadow-sm border border-slate-100">
          <template #header-extra>
            <div class="mr-5">
              <NSpace>
                <NButton secondary type="info" @click="fetchProducts">
                  <template #icon>
                    <NIcon>
                      <Icon icon="carbon:rotate" />
                    </NIcon>
                  </template>
                  Tải lại
                </NButton>
              </NSpace>
            </div>
          </template>

          <div class="mb-4">
            <NInput v-model:value="productKeyword" placeholder="Tìm theo tên hoặc mã sản phẩm" clearable />
          </div>

          <NDataTable
            v-model:checked-row-keys="checkedProductKeys"
            :columns="productColumns"
            :data="pagedProducts"
            :loading="loadingProducts"
            :pagination="false"
            :row-key="(row) => row.id"
            size="small"
            @update:checked-row-keys="handleProductSelectionChange"
          />

          <div class="mt-4 flex justify-end">
            <NPagination
              v-model:page="productPagination.page"
              v-model:page-size="productPagination.pageSize"
              :item-count="filteredProducts.length"
              :page-sizes="[5, 10, 20]"
              show-size-picker
            />
          </div>
        </NCard>
      </div>

      <NCard title="Biến thể chờ áp dụng" class="shadow-sm border border-slate-100">
        <template #header-extra>
          <div class="mr-5">
            <NSpace>
              <NTag type="info" :bordered="false">
                Đã chọn {{ selectedCandidateKeys.length }} biến thể
              </NTag>
              <NButton
                type="primary"
                :disabled="!selectedCandidateKeys.length || !canManageProducts"
                :loading="bulkApplying"
                @click="handleApplySelected"
              >
                Áp dụng giảm giá
              </NButton>
            </NSpace>
          </div>
        </template>

        <NDataTable
          v-model:checked-row-keys="selectedCandidateKeys"
          :columns="candidateColumns"
          :data="candidateDetails"
          :pagination="false"
          :row-key="(row) => row.id"
          size="small"
        >
          <template #empty>
            <NEmpty description="Chọn sản phẩm ở bảng trên để lấy danh sách biến thể chưa áp dụng" />
          </template>
        </NDataTable>
      </NCard>

      <NCard title="Biến thể đã áp dụng" class="shadow-sm border border-slate-100">
        <template #header-extra>
          <div class="mr-5">
            <NSpace>
              <NTag type="success" :bordered="false">
                {{ appliedProducts.length }} biến thể đang áp dụng
              </NTag>
              <NButton
                type="error"
                secondary
                :disabled="!selectedAppliedKeys.length || !canManageProducts"
                :loading="bulkRemoving"
                @click="handleRemoveSelected"
              >
                Gỡ các mục đã chọn
              </NButton>
            </NSpace>
          </div>
        </template>

        <NDataTable
          v-model:checked-row-keys="selectedAppliedKeys"
          :columns="appliedColumns"
          :data="appliedProducts"
          :loading="loadingApplied"
          :pagination="false"
          :row-key="(row) => row.id"
          size="small"
        >
          <template #empty>
            <NEmpty description="Chưa có biến thể nào được áp dụng vào chương trình này" />
          </template>
        </NDataTable>
      </NCard>
    </NSpin>
  </div>
</template>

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
  NSpin,
  NSpace,
  NTag,
  useMessage,
} from 'naive-ui'
import { Icon } from '@iconify/vue'
import { computed, h, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  applyMultipleProducts,
  getAllProducts,
  getAppliedProducts,
  getDiscountById,
  getProductDetailsByProductId,
  removeProductsFromDiscount,
  updateDiscount,
  type AppliedProductResponse,
  type ProductDetailResponse,
  type ProductResponse,
  type UpdateDiscountRequest,
} from '@/service/api/admin/discount/discountApi'

interface CandidateDetail extends ProductDetailResponse {
  parentProductId?: string
}

const route = useRoute()
const router = useRouter()
const message = useMessage()

const discountId = computed(() => route.params.id as string)
const formRef = ref<FormInst | null>(null)

const loadingDiscount = ref(false)
const loadingProducts = ref(false)
const loadingApplied = ref(false)
const submitting = ref(false)
const bulkApplying = ref(false)
const bulkRemoving = ref(false)

const originalDiscount = ref<any>(null)
const productKeyword = ref('')
const checkedProductKeys = ref<(string | number)[]>([])
const selectedCandidateKeys = ref<(string | number)[]>([])
const selectedAppliedKeys = ref<(string | number)[]>([])

const products = ref<ProductResponse[]>([])
const appliedProducts = ref<AppliedProductResponse[]>([])
const candidateDetails = ref<CandidateDetail[]>([])

const productPagination = reactive({
  page: 1,
  pageSize: 10,
})

const formData = reactive<UpdateDiscountRequest>({
  discountName: '',
  discountCode: '',
  percentage: 10,
  startDate: Date.now(),
  endDate: Date.now() + 7 * 24 * 60 * 60 * 1000,
  description: '',
})

const formRules: FormRules = {
  discountName: [
    { required: true, message: 'Vui lòng nhập tên đợt giảm giá', trigger: 'blur' },
  ],
  startDate: [
    { required: true, type: 'number', message: 'Vui lòng chọn ngày bắt đầu', trigger: ['change', 'blur'] },
  ],
  endDate: [
    { required: true, type: 'number', message: 'Vui lòng chọn ngày kết thúc', trigger: ['change', 'blur'] },
    {
      validator: () => {
        if (Number(formData.endDate) <= Number(formData.startDate)) {
          return new Error('Ngày kết thúc phải sau ngày bắt đầu')
        }
        return true
      },
      trigger: ['change', 'blur'],
    },
  ],
  percentage: [
    { required: true, type: 'number', message: 'Vui lòng nhập phần trăm giảm giá', trigger: ['change', 'blur'] },
  ],
}

function getDiscountState() {
  if (!originalDiscount.value) {
    return 'UNKNOWN'
  }

  const now = Date.now()
  if (originalDiscount.value.endTime <= now) {
    return 'ENDED'
  }

  if (originalDiscount.value.status === 'INACTIVE') {
    return 'PAUSED'
  }

  if (originalDiscount.value.startTime > now) {
    return 'UPCOMING'
  }

  return 'ONGOING'
}

const statusInfo = computed(() => {
  const state = getDiscountState()

  if (state === 'UPCOMING') {
    return { text: 'Sắp diễn ra', type: 'info' as const }
  }

  if (state === 'ONGOING') {
    return { text: 'Đang diễn ra', type: 'success' as const }
  }

  if (state === 'PAUSED') {
    return { text: 'Tạm dừng', type: 'warning' as const }
  }

  return { text: 'Đã kết thúc', type: 'default' as const }
})

const canEditInfo = computed(() => getDiscountState() === 'UPCOMING')
const canManageProducts = computed(() => getDiscountState() !== 'ENDED')

const filteredProducts = computed(() => {
  const keyword = productKeyword.value.trim().toLowerCase()
  if (!keyword) {
    return products.value
  }

  return products.value.filter(item =>
    item.productName.toLowerCase().includes(keyword)
    || item.productCode.toLowerCase().includes(keyword),
  )
})

const pagedProducts = computed(() => {
  const start = (productPagination.page - 1) * productPagination.pageSize
  return filteredProducts.value.slice(start, start + productPagination.pageSize)
})

watch(() => productKeyword.value, () => {
  productPagination.page = 1
})

watch(() => productPagination.pageSize, () => {
  productPagination.page = 1
})

async function fetchDiscount() {
  loadingDiscount.value = true
  try {
    const discount = await getDiscountById(discountId.value)
    if (!discount) {
      throw new Error('Không tìm thấy đợt giảm giá')
    }

    originalDiscount.value = discount
    formData.discountName = discount.discountName
    formData.discountCode = discount.discountCode
    formData.percentage = discount.percentage
    formData.startDate = discount.startTime
    formData.endDate = discount.endTime
    formData.description = discount.description || ''
  }
  catch (error: any) {
    message.error(error?.message || 'Không thể tải thông tin đợt giảm giá')
    router.back()
  }
  finally {
    loadingDiscount.value = false
  }
}

async function fetchProducts() {
  loadingProducts.value = true
  try {
    const response = await getAllProducts({ page: 1, size: 200 })
    products.value = response.items
  }
  catch (error: any) {
    products.value = []
    message.error(error?.response?.data?.message || 'Không thể tải danh sách sản phẩm')
  }
  finally {
    loadingProducts.value = false
  }
}

async function fetchAppliedProducts() {
  loadingApplied.value = true
  try {
    const response = await getAppliedProducts(discountId.value, { page: 1, size: 500 })
    appliedProducts.value = response.items
  }
  catch (error: any) {
    appliedProducts.value = []
    message.error(error?.response?.data?.message || 'Không thể tải danh sách biến thể đã áp dụng')
  }
  finally {
    loadingApplied.value = false
  }
}

async function appendProductDetails(productId: string) {
  const response = await getProductDetailsByProductId(productId)
  const appliedDetailIds = new Set(appliedProducts.value.map(item => item.productDetailId || item.id))

  const nextItems = response.data
    .filter(item => !appliedDetailIds.has(item.id))
    .map(item => ({ ...item, parentProductId: productId }))
    .filter(item => !candidateDetails.value.some(existing => existing.id === item.id))

  candidateDetails.value = [...candidateDetails.value, ...nextItems]
  selectedCandidateKeys.value = Array.from(new Set([...selectedCandidateKeys.value, ...nextItems.map(item => item.id)]))
}

function removeProductDetails(productId: string) {
  candidateDetails.value = candidateDetails.value.filter(item => item.parentProductId !== productId)
  selectedCandidateKeys.value = selectedCandidateKeys.value.filter((key) => {
    return candidateDetails.value.some(item => item.id === key)
  })
}

async function handleProductSelectionChange(keys: (string | number)[]) {
  const previousKeys = checkedProductKeys.value.map(String)
  const nextKeys = keys.map(String)

  const addedKeys = nextKeys.filter(key => !previousKeys.includes(key))
  const removedKeys = previousKeys.filter(key => !nextKeys.includes(key))

  checkedProductKeys.value = keys

  for (const productId of addedKeys) {
    await appendProductDetails(productId)
  }

  removedKeys.forEach(removeProductDetails)
}

async function handleApplySelected() {
  if (!selectedCandidateKeys.value.length) {
    return
  }

  bulkApplying.value = true
  try {
    const payload = selectedCandidateKeys.value
      .map((key) => {
        const item = candidateDetails.value.find(detail => detail.id === key)
        if (!item) {
          return null
        }

        return {
          productDetailId: item.id,
          originalPrice: item.price,
          salePrice: Math.round(item.price * (100 - formData.percentage) / 100),
          description: formData.description || 'Áp dụng từ màn hình cập nhật',
        }
      })
      .filter(Boolean) as { productDetailId: string, originalPrice: number, salePrice: number, description?: string }[]

    await applyMultipleProducts(discountId.value, payload)
    message.success(`Đã áp dụng giảm giá cho ${payload.length} biến thể`)

    checkedProductKeys.value = []
    selectedCandidateKeys.value = []
    candidateDetails.value = []
    await fetchAppliedProducts()
  }
  catch (error: any) {
    message.error(error?.response?.data?.message || 'Không thể áp dụng giảm giá cho các biến thể đã chọn')
  }
  finally {
    bulkApplying.value = false
  }
}

async function handleRemoveOne(id: string) {
  try {
    await removeProductsFromDiscount(id)
    message.success('Đã gỡ biến thể khỏi đợt giảm giá')
    await fetchAppliedProducts()
  }
  catch (error: any) {
    message.error(error?.response?.data?.message || 'Không thể gỡ biến thể khỏi đợt giảm giá')
  }
}

async function handleRemoveSelected() {
  if (!selectedAppliedKeys.value.length) {
    return
  }

  bulkRemoving.value = true
  try {
    for (const id of selectedAppliedKeys.value) {
      await removeProductsFromDiscount(String(id))
    }

    message.success(`Đã gỡ ${selectedAppliedKeys.value.length} biến thể`)
    selectedAppliedKeys.value = []
    await fetchAppliedProducts()
  }
  catch (error: any) {
    message.error(error?.response?.data?.message || 'Không thể gỡ các biến thể đã chọn')
  }
  finally {
    bulkRemoving.value = false
  }
}

async function handleSubmit() {
  if (!canEditInfo.value) {
    return
  }

  formRef.value?.validate(async (errors) => {
    if (errors) {
      return
    }

    submitting.value = true
    try {
      await updateDiscount(discountId.value, formData)
      message.success('Cập nhật thông tin đợt giảm giá thành công')
      await fetchDiscount()
    }
    catch (error: any) {
      message.error(error?.response?.data?.message || 'Không thể cập nhật thông tin đợt giảm giá')
    }
    finally {
      submitting.value = false
    }
  })
}

function formatCurrency(value: number) {
  return new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: 'VND',
    maximumFractionDigits: 0,
  }).format(value)
}

const productColumns: DataTableColumns<ProductResponse> = [
  {
    type: 'selection',
    width: 50,
    disabled: () => !canManageProducts.value,
  },
  {
    title: 'Mã SP',
    key: 'productCode',
    width: 120,
    render: row => h('strong', row.productCode),
  },
  {
    title: 'Tên sản phẩm',
    key: 'productName',
    minWidth: 220,
    ellipsis: { tooltip: true },
  },
  {
    title: 'Thương hiệu',
    key: 'productBrand',
    width: 140,
  },
]

const candidateColumns: DataTableColumns<CandidateDetail> = [
  {
    type: 'selection',
    width: 50,
    disabled: () => !canManageProducts.value,
  },
  {
    title: 'Mã biến thể',
    key: 'productDetailCode',
    width: 150,
    render: row => h('strong', row.productDetailCode),
  },
  {
    title: 'Sản phẩm',
    key: 'productName',
    minWidth: 220,
    ellipsis: { tooltip: true },
  },
  {
    title: 'Thông số',
    key: 'spec',
    minWidth: 200,
    render: row => `${row.colorName || '--'} | ${row.ramName || '--'} | ${row.hardDriveName || '--'}`,
  },
  {
    title: 'Giá hiện tại',
    key: 'price',
    width: 150,
    render: row => formatCurrency(row.price),
  },
  {
    title: 'Giá sau giảm',
    key: 'salePrice',
    width: 150,
    render: row => formatCurrency(Math.round(row.price * (100 - formData.percentage) / 100)),
  },
]

const appliedColumns: DataTableColumns<AppliedProductResponse> = [
  {
    type: 'selection',
    width: 50,
    disabled: () => !canManageProducts.value,
  },
  {
    title: 'Mã biến thể',
    key: 'productDetailCode',
    width: 150,
    render: row => h('strong', row.productDetailCode),
  },
  {
    title: 'Sản phẩm',
    key: 'productName',
    minWidth: 220,
    ellipsis: { tooltip: true },
  },
  {
    title: 'Giá gốc',
    key: 'price',
    width: 140,
    render: row => formatCurrency(row.price),
  },
  {
    title: 'Giá sau giảm',
    key: 'salePrice',
    width: 140,
    render: row => formatCurrency(row.salePrice || 0),
  },
  {
    title: 'Thao tác',
    key: 'actions',
    width: 90,
    align: 'center',
    render: row => {
      if (!canManageProducts.value) {
        return null
      }

      return h(NButton, {
        size: 'small',
        quaternary: true,
        type: 'error',
        circle: true,
        onClick: () => handleRemoveOne(row.id),
      }, {
        icon: () => h(Icon, { icon: 'carbon:trash-can' }),
      })
    },
  },
]

onMounted(async () => {
  await fetchDiscount()
  await fetchProducts()
  await fetchAppliedProducts()
})
</script>
