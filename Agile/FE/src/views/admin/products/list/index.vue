<script setup lang="tsx">
import { debounce } from 'lodash'
import { computed, h, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  NButton,
  NCard,
  NDataTable,
  NEmpty,
  NForm,
  NFormItem,
  NIcon,
  NInput,
  NPagination,
  NPopconfirm,
  NRadio,
  NRadioGroup,
  NSelect,
  NSpace,
  NSwitch,
  NTag,
  NTooltip,
  useDialog,
  useMessage,
} from 'naive-ui'
import { Icon } from '@iconify/vue'
import ProductModal from './component/ProductModal.vue'
import type { EntityLookupOption, ProductResponse } from '@/service/api/admin/product/catalog.api'
import {
  changeProductStatus,
  deleteProduct,
  getBatteryOptions,
  getBrandOptions,
  getConnectorOptions,
  getOperatingSystemOptions,
  getProducts,
  getScreenOptions,
  isEntityActive,
} from '@/service/api/admin/product/catalog.api'
import { normalizeTextInput } from '@/utils/user-form'

const router = useRouter()
const message = useMessage()
const dialog = useDialog()

const tableData = ref<ProductResponse[]>([])
const loading = ref(false)
const loadError = ref('')
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const productModalVisible = ref(false)
const selectedProduct = ref<ProductResponse | null>(null)

const lookups = reactive({
  brands: [] as EntityLookupOption[],
  screens: [] as EntityLookupOption[],
  batteries: [] as EntityLookupOption[],
  connectors: [] as EntityLookupOption[],
  operatingSystems: [] as EntityLookupOption[],
})

const filter = reactive({
  keyword: '',
  brandId: null as string | null,
  status: null as number | null,
})

function resolveStatusLabel(status?: number | string | null) {
  return isEntityActive(status) ? 'Hoạt động' : 'Ngưng hoạt động'
}

async function loadLookups() {
  const [brands, screens, batteries, connectors, operatingSystems] = await Promise.all([
    getBrandOptions(),
    getScreenOptions(),
    getBatteryOptions(),
    getConnectorOptions(),
    getOperatingSystemOptions(),
  ])

  lookups.brands = brands
  lookups.screens = screens
  lookups.batteries = batteries
  lookups.connectors = connectors
  lookups.operatingSystems = operatingSystems
}

const overallVariantCount = computed(() =>
  tableData.value.reduce((sum, product) => sum + Number(product.variantCount || 0), 0),
)

const overallQuantity = computed(() =>
  tableData.value.reduce((sum, product) => sum + Number(product.totalQuantity || 0), 0),
)

async function fetchProducts() {
  loading.value = true
  loadError.value = ''

  try {
    const keyword = normalizeTextInput(filter.keyword)
    const response = await getProducts({
      page: currentPage.value,
      size: pageSize.value,
      ma: keyword || undefined,
      tenSanPham: keyword || undefined,
      thuongHieuId: filter.brandId || undefined,
      status: filter.status,
    })

    tableData.value = response.items
    total.value = response.totalItems
  }
  catch (error: any) {
    tableData.value = []
    total.value = 0
    loadError.value = error?.response?.data?.message || 'Không thể tải danh sách sản phẩm.'
    message.error(loadError.value)
  }
  finally {
    loading.value = false
  }
}

async function refreshData() {
  await fetchProducts()
}

const handleSearch = debounce(() => {
  currentPage.value = 1
  fetchProducts()
}, 350)

function resetFilters() {
  filter.keyword = ''
  filter.brandId = null
  filter.status = null
  currentPage.value = 1
  fetchProducts()
}

function openCreateModal() {
  selectedProduct.value = null
  productModalVisible.value = true
}

function openEditModal(product: ProductResponse) {
  selectedProduct.value = product
  productModalVisible.value = true
}

function closeProductModal() {
  productModalVisible.value = false
}

function handleSaved() {
  refreshData()
}

function openVariants(product: ProductResponse) {
  router.push({
    path: '/products/variant',
    query: {
      productId: product.id,
    },
  })
}

async function handleStatusChange(product: ProductResponse) {
  try {
    loading.value = true
    await changeProductStatus(product.id)
    message.success('Đã cập nhật trạng thái sản phẩm.')
    await refreshData()
  }
  catch (error: any) {
    message.error(error?.response?.data?.message || 'Không thể cập nhật trạng thái sản phẩm.')
  }
  finally {
    loading.value = false
  }
}

function handleDelete(product: ProductResponse) {
  dialog.warning({
    title: 'Xóa sản phẩm',
    content: `Bạn có chắc chắn muốn xóa sản phẩm ${product.tenSanPham}?`,
    positiveText: 'Đồng ý',
    negativeText: 'Hủy',
    async onPositiveClick() {
      try {
        await deleteProduct(product.id)
        message.success('Đã xóa sản phẩm.')
        await refreshData()
      }
      catch (error: any) {
        message.error(error?.response?.data?.message || 'Không thể xóa sản phẩm.')
      }
    },
  })
}

function handlePageChange(page: number) {
  currentPage.value = page
  fetchProducts()
}

function handlePageSizeChange(size: number) {
  pageSize.value = size
  currentPage.value = 1
  fetchProducts()
}

const columns = [
  {
    title: 'STT',
    key: 'stt',
    width: 70,
    align: 'center',
    render: (_row: ProductResponse, index: number) => index + 1 + (currentPage.value - 1) * pageSize.value,
  },
  {
    title: 'Sản phẩm',
    key: 'tenSanPham',
    minWidth: 260,
    render: (row: ProductResponse) => h('div', { class: 'grid gap-1' }, [
      h('div', { class: 'font-semibold text-slate-800' }, row.tenSanPham),
      h('div', { class: 'text-xs text-slate-400' }, row.ma || '---'),
    ]),
  },
  {
    title: 'Thông tin chính',
    key: 'info',
    minWidth: 280,
    render: (row: ProductResponse) => h('div', { class: 'grid gap-1 text-sm text-slate-600' }, [
      h('div', `Thương hiệu: ${row.tenThuongHieu || '---'}`),
      h('div', `Màn hình: ${row.tenManHinh || '---'}`),
      h('div', `Pin: ${row.tenPin || '---'}`),
      h('div', `Hệ điều hành: ${row.tenHeDieuHanh || '---'}`),
    ]),
  },
  {
    title: 'Biến thể',
    key: 'variantCount',
    width: 120,
    align: 'center',
    render: (row: ProductResponse) => {
      return h(
        NTag,
        { type: Number(row.variantCount || 0) > 0 ? 'info' : 'default', bordered: false },
        { default: () => `${Number(row.variantCount || 0)} biến thể` },
      )
    },
  },
  {
    title: 'Tổng số lượng',
    key: 'totalQuantity',
    width: 130,
    align: 'center',
    render: (row: ProductResponse) => h('span', { class: 'font-semibold text-sky-700' }, `${Number(row.totalQuantity || 0)} sản phẩm`),
  },
  {
    title: 'Trạng thái',
    key: 'status',
    width: 130,
    align: 'center',
    render: (row: ProductResponse) => h(NPopconfirm, {
      positiveText: 'Đồng ý',
      negativeText: 'Hủy',
      onPositiveClick: () => handleStatusChange(row),
    }, {
      trigger: () => h(NSwitch, { value: isEntityActive(row.status), size: 'small', loading: loading.value }),
      default: () => `Bạn có chắc muốn ${isEntityActive(row.status) ? 'ngưng hoạt động' : 'kích hoạt'} sản phẩm này?`,
    }),
  },
  {
    title: 'Thao tác',
    key: 'actions',
    width: 190,
    align: 'center',
    render: (row: ProductResponse) => h(NSpace, { justify: 'center' }, {
      default: () => [
        h(NTooltip, { trigger: 'hover' }, {
          trigger: () => h(NButton, {
            size: 'small',
            secondary: true,
            type: 'info',
            circle: true,
            onClick: () => openVariants(row),
          }, { icon: () => h(NIcon, null, { default: () => h(Icon, { icon: 'carbon:list-boxes' }) }) }),
          default: () => 'Xem biến thể',
        }),
        h(NTooltip, { trigger: 'hover' }, {
          trigger: () => h(NButton, {
            size: 'small',
            secondary: true,
            type: 'warning',
            circle: true,
            onClick: () => openEditModal(row),
          }, { icon: () => h(NIcon, null, { default: () => h(Icon, { icon: 'carbon:edit' }) }) }),
          default: () => 'Cập nhật sản phẩm',
        }),
        h(NTooltip, { trigger: 'hover' }, {
          trigger: () => h(NButton, {
            size: 'small',
            secondary: true,
            type: 'error',
            circle: true,
            onClick: () => handleDelete(row),
          }, { icon: () => h(NIcon, null, { default: () => h(Icon, { icon: 'carbon:trash-can' }) }) }),
          default: () => 'Xóa sản phẩm',
        }),
      ],
    }),
  },
]

onMounted(async () => {
  await loadLookups()
  await refreshData()
})
</script>

<template>
  <div>
    <NCard class="mb-3">
      <NSpace vertical :size="8">
        <NSpace align="center">
          <NIcon size="24" class="text-sky-700">
            <Icon icon="icon-park-outline:ad-product" />
          </NIcon>
          <span style="font-weight: 600; font-size: 24px">Quản lý Sản phẩm</span>
        </NSpace>
        <span>
          Quản lý sản phẩm cha và điều hướng sang màn biến thể. Tổng số lượng sản phẩm luôn được tính bằng tổng số lượng các biến thể.
        </span>
      </NSpace>
    </NCard>

    <div class="grid gap-4 mb-4 md:grid-cols-3">
      <NCard size="small" embedded>
        <div class="text-sm text-slate-500">Tổng sản phẩm</div>
        <div class="text-2xl font-bold text-slate-900 mt-2">{{ total }}</div>
      </NCard>
      <NCard size="small" embedded>
        <div class="text-sm text-slate-500">Tổng biến thể</div>
        <div class="text-2xl font-bold text-sky-700 mt-2">{{ overallVariantCount }}</div>
      </NCard>
      <NCard size="small" embedded>
        <div class="text-sm text-slate-500">Tổng số lượng toàn kho</div>
        <div class="text-2xl font-bold text-emerald-700 mt-2">{{ overallQuantity }}</div>
      </NCard>
    </div>

    <NCard title="Bộ lọc tìm kiếm" class="rounded-2xl shadow-md mb-4">
      <template #header-extra>
        <div class="mr-5">
          <NButton size="large" circle secondary type="primary" @click="resetFilters">
            <NIcon size="24">
              <Icon icon="carbon:filter-reset" />
            </NIcon>
          </NButton>
        </div>
      </template>

      <NForm label-placement="top" :model="filter">
        <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mt-2">
          <NFormItem label="Từ khóa">
            <NInput
              v-model:value="filter.keyword"
              placeholder="Nhập mã hoặc tên sản phẩm"
              clearable
              @input="handleSearch"
            />
          </NFormItem>

          <NFormItem label="Thương hiệu">
            <NSelect
              v-model:value="filter.brandId"
              clearable
              filterable
              placeholder="Tất cả thương hiệu"
              :options="lookups.brands"
              @update:value="() => { currentPage = 1; fetchProducts() }"
            />
          </NFormItem>

          <NFormItem label="Trạng thái">
            <NRadioGroup v-model:value="filter.status" @update:value="() => { currentPage = 1; fetchProducts() }">
              <NSpace>
                <NRadio :value="null">Tất cả</NRadio>
                <NRadio :value="1">Hoạt động</NRadio>
                <NRadio :value="0">Ngưng</NRadio>
              </NSpace>
            </NRadioGroup>
          </NFormItem>
        </div>
      </NForm>
    </NCard>

    <NCard title="Danh sách sản phẩm" class="shadow-sm rounded-xl border border-slate-100">
      <template #header-extra>
        <div class="mr-5">
          <NSpace>
            <NButton type="primary" secondary class="group rounded-full px-4" @click="openCreateModal">
              <template #icon>
                <NIcon size="20">
                  <Icon icon="carbon:add" />
                </NIcon>
              </template>
              <span class="max-w-0 overflow-hidden whitespace-nowrap opacity-0 transition-all group-hover:max-w-[150px] group-hover:opacity-100 group-hover:ml-2">
                Thêm sản phẩm
              </span>
            </NButton>

            <NButton type="info" secondary class="group rounded-full px-4" @click="refreshData">
              <template #icon>
                <NIcon size="20">
                  <Icon icon="carbon:rotate" />
                </NIcon>
              </template>
              <span class="max-w-0 overflow-hidden whitespace-nowrap opacity-0 transition-all group-hover:max-w-[150px] group-hover:opacity-100 group-hover:ml-2">
                Tải lại
              </span>
            </NButton>
          </NSpace>
        </div>
      </template>

      <NDataTable
        :columns="columns"
        :data="tableData"
        :loading="loading"
        :row-key="(row) => row.id"
        :pagination="false"
        :scroll-x="1180"
        striped
      >
        <template #empty>
          <NEmpty :description="loadError || 'Chưa có sản phẩm phù hợp với bộ lọc hiện tại.'" />
        </template>
      </NDataTable>

      <div class="flex justify-end mt-4">
        <NPagination
          v-model:page="currentPage"
          v-model:page-size="pageSize"
          :item-count="total"
          :page-sizes="[5, 10, 20, 50]"
          show-size-picker
          @update:page="handlePageChange"
          @update:page-size="handlePageSizeChange"
        />
      </div>
    </NCard>

    <ProductModal
      v-model:show="productModalVisible"
      :product="selectedProduct"
      :brands="lookups.brands"
      :screens="lookups.screens"
      :batteries="lookups.batteries"
      :connectors="lookups.connectors"
      :operating-systems="lookups.operatingSystems"
      @saved="handleSaved"
    />
  </div>
</template>
