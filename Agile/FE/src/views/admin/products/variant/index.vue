<script setup lang="tsx">
import { debounce } from 'lodash'
import { h, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  NAlert,
  NAvatar,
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
import ProductVariantModal from './component/ProductVariantModal.vue'
import ImeiManagerModal from './component/ImeiManagerModal.vue'
import type { EntityLookupOption, ProductResponse, RawVariant, VariantResponse } from '@/service/api/admin/product/catalog.api'
import {
  changeVariantStatus,
  deleteVariant,
  getColorOptions,
  getCpuOptions,
  getGpuOptions,
  getMaterialOptions,
  getProducts,
  getRamOptions,
  getStorageOptions,
  getVariants,
  isEntityActive,
} from '@/service/api/admin/product/catalog.api'
import { normalizeTextInput } from '@/utils/user-form'
import { VITE_BASE_URL_SERVER } from '@/constants/url'

const route = useRoute()
const router = useRouter()
const message = useMessage()
const dialog = useDialog()

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)
const loadError = ref('')
const variantModalVisible = ref(false)
const imeiModalVisible = ref(false)
const selectedVariant = ref<RawVariant | null>(null)
const selectedProductId = ref<string | null>((route.query.productId as string) || null)

const tableData = ref<VariantResponse[]>([])
const productRows = ref<ProductResponse[]>([])

const lookups = reactive({
  products: [] as EntityLookupOption<ProductResponse>[],
  colors: [] as EntityLookupOption[],
  rams: [] as EntityLookupOption[],
  storages: [] as EntityLookupOption[],
  materials: [] as EntityLookupOption[],
  cpus: [] as EntityLookupOption[],
  gpus: [] as EntityLookupOption[],
})

const filter = reactive({
  keyword: '',
  status: null as number | null,
})

const currentProduct = () => productRows.value.find(product => product.id === selectedProductId.value) || null

function currentVariantCount() {
  return Number(currentProduct()?.variantCount ?? total.value ?? 0)
}

function totalQuantityOfProduct() {
  const backendQuantity = currentProduct()?.totalQuantity
  if (backendQuantity !== undefined && backendQuantity !== null) {
    return Number(backendQuantity)
  }
  return tableData.value.reduce((sum, variant) => sum + Number(variant.soLuong || 0), 0)
}

async function loadLookups() {
  const [productsPage, colors, rams, storages, materials, cpus, gpus] = await Promise.all([
    getProducts({ page: 1, size: 500 }),
    getColorOptions(),
    getRamOptions(),
    getStorageOptions(),
    getMaterialOptions(),
    getCpuOptions(),
    getGpuOptions(),
  ])

  productRows.value = productsPage.items
  lookups.products = productsPage.items.map(product => ({
    label: `${product.ma} - ${product.tenSanPham}`,
    value: product.id,
    raw: product,
  }))
  lookups.colors = colors
  lookups.rams = rams
  lookups.storages = storages
  lookups.materials = materials
  lookups.cpus = cpus
  lookups.gpus = gpus
}

async function fetchVariantsByProduct() {
  if (!selectedProductId.value) {
    tableData.value = []
    total.value = 0
    return
  }

  loading.value = true
  loadError.value = ''
  try {
    const keyword = normalizeTextInput(filter.keyword)
    const response = await getVariants({
      page: currentPage.value,
      size: pageSize.value,
      ma: keyword || undefined,
      sanPhamId: selectedProductId.value,
      status: filter.status,
    })
    tableData.value = response.items
    total.value = response.totalItems
  }
  catch (error: any) {
    tableData.value = []
    total.value = 0
    loadError.value = error?.response?.data?.message || 'Không thể tải danh sách biến thể.'
    message.error(loadError.value)
  }
  finally {
    loading.value = false
  }
}

async function refreshData() {
  await Promise.all([loadLookups(), fetchVariantsByProduct()])
}

const handleSearch = debounce(() => {
  currentPage.value = 1
  fetchVariantsByProduct()
}, 350)

function resetFilters() {
  filter.keyword = ''
  filter.status = null
  currentPage.value = 1
  fetchVariantsByProduct()
}

function goBack() {
  router.push('/products/list')
}

function updateSelectedProduct(productId: string | null) {
  selectedProductId.value = productId
  currentPage.value = 1
  router.replace({
    path: '/products/variant',
    query: productId ? { productId } : {},
  })
}

function openCreateModal() {
  if (!selectedProductId.value) {
    message.warning('Vui lòng chọn sản phẩm trước khi thêm biến thể.')
    return
  }
  selectedVariant.value = buildDraftVariant()
  variantModalVisible.value = true
}

function openEditModal(variantRow: VariantResponse) {
  selectedVariant.value = resolveVariantRecord(variantRow)
  variantModalVisible.value = true
}

function openImeiModal(variantRow: VariantResponse) {
  selectedVariant.value = resolveVariantRecord(variantRow)
  imeiModalVisible.value = true
}

function closeVariantModal() {
  variantModalVisible.value = false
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

function handleSaved() {
  void refreshData()
}

function resolveVariantRecord(variantRow: VariantResponse): RawVariant | null {
  const selectedProduct = currentProduct()
  return {
    id: variantRow.id,
    ma: variantRow.ma,
    giaBan: Number(variantRow.giaBan || 0),
    soLuong: Number(variantRow.soLuong || 0),
    status: variantRow.status,
    ghiChu: '',
    sanPham: selectedProduct
      ? {
          id: selectedProduct.id,
          ma: selectedProduct.ma,
          tenSanPham: selectedProduct.tenSanPham,
          status: selectedProduct.status,
        }
      : undefined,
    imei: variantRow.imeiId || variantRow.imei
      ? {
          id: variantRow.imeiId || '',
          ma: variantRow.ma,
          imei: variantRow.imei,
        }
      : undefined,
    anhSanPham: variantRow.anhSanPhamId || variantRow.duongDanAnh
      ? {
          id: variantRow.anhSanPhamId || '',
          maAnhSanPham: variantRow.maAnhSanPham,
          thuTu: variantRow.thuTuAnhSanPham,
          duongDanAnh: variantRow.duongDanAnh,
        }
      : undefined,
    mauSac: variantRow.mauSacId
      ? {
          id: variantRow.mauSacId,
          tenMauSac: variantRow.tenMauSac,
        }
      : undefined,
    ram: variantRow.ramId
      ? {
          id: variantRow.ramId,
          tenRam: variantRow.tenRam,
        }
      : undefined,
    oCung: variantRow.oCungId
      ? {
          id: variantRow.oCungId,
          tenOCung: variantRow.tenOCung,
        }
      : undefined,
    chatLieu: variantRow.chatLieuId
      ? {
          id: variantRow.chatLieuId,
          maChatLieu: variantRow.maChatLieu,
        }
      : undefined,
    gpu: variantRow.gpuId
      ? {
          id: variantRow.gpuId,
          tenGpu: variantRow.tenGpu,
        }
      : undefined,
    cpu: variantRow.cpuId
      ? {
          id: variantRow.cpuId,
          tenCpu: variantRow.tenCpu,
        }
      : undefined,
  }
}

function buildDraftVariant(): RawVariant | null {
  const selectedProduct = currentProduct()
  if (!selectedProduct) {
    return null
  }

  const fallbackImage = tableData.value.find(item => item.duongDanAnh || item.anhSanPhamId)

  return {
    id: '',
    ma: '',
    giaBan: 0,
    soLuong: 0,
    status: 1,
    ghiChu: '',
    sanPham: {
      id: selectedProduct.id,
      ma: selectedProduct.ma,
      tenSanPham: selectedProduct.tenSanPham,
      status: selectedProduct.status,
    },
    anhSanPham: fallbackImage
      ? {
          id: fallbackImage.anhSanPhamId || '',
          maAnhSanPham: fallbackImage.maAnhSanPham,
          thuTu: fallbackImage.thuTuAnhSanPham,
          duongDanAnh: fallbackImage.duongDanAnh,
        }
      : undefined,
  }
}

async function handleStatusChange(variant: VariantResponse) {
  try {
    loading.value = true
    await changeVariantStatus(variant.id)
    message.success('Đã cập nhật trạng thái biến thể.')
    await refreshData()
  }
  catch (error: any) {
    message.error(error?.response?.data?.message || 'Không thể cập nhật trạng thái biến thể.')
  }
  finally {
    loading.value = false
  }
}

function handleDelete(variant: VariantResponse) {
  dialog.warning({
    title: 'Xóa biến thể',
    content: `Bạn có chắc chắn muốn xóa biến thể ${variant.ma}?`,
    positiveText: 'Đồng ý',
    negativeText: 'Hủy',
    async onPositiveClick() {
      try {
        await deleteVariant(variant.id)
        message.success('Đã xóa biến thể.')
        await refreshData()
      }
      catch (error: any) {
        message.error(error?.response?.data?.message || 'Không thể xóa biến thể.')
      }
    },
  })
}

function handlePageChange(page: number) {
  currentPage.value = page
  fetchVariantsByProduct()
}

function handlePageSizeChange(size: number) {
  pageSize.value = size
  currentPage.value = 1
  fetchVariantsByProduct()
}

const columns = [
  {
    title: 'STT',
    key: 'stt',
    width: 70,
    align: 'center',
    render: (_row: VariantResponse, index: number) => index + 1 + (currentPage.value - 1) * pageSize.value,
  },
  {
    title: 'Biến thể',
    key: 'variant',
    minWidth: 220,
    render: (row: VariantResponse) => h('div', { class: 'grid gap-1' }, [
      h('div', { class: 'font-semibold text-slate-800' }, row.ma || '---'),
      h('div', { class: 'text-xs text-slate-400' }, row.imei || 'Chưa có IMEI đại diện'),
    ]),
  },
  {
    title: 'Ảnh',
    key: 'image',
    width: 90,
    align: 'center',
    render: (row: VariantResponse) => h(NAvatar, {
      round: false,
      size: 56,
      src: resolveMediaUrl(row.duongDanAnh),
    }),
  },
  {
    title: 'Cấu hình',
    key: 'configuration',
    minWidth: 280,
    render: (row: VariantResponse) => h('div', { class: 'grid gap-1 text-sm text-slate-600' }, [
      h('div', `CPU: ${row.tenCpu || '---'}`),
      h('div', `GPU: ${row.tenGpu || '---'}`),
      h('div', `RAM: ${row.tenRam || '---'}`),
      h('div', `Ổ cứng: ${row.tenOCung || '---'}`),
      h('div', `Màu sắc: ${row.tenMauSac || '---'}`),
    ]),
  },
  {
    title: 'Chất liệu',
    key: 'chatLieu',
    width: 170,
    render: (row: VariantResponse) => row.maChatLieu || '---',
  },
  {
    title: 'Giá bán',
    key: 'giaBan',
    width: 130,
    align: 'right',
    render: (row: VariantResponse) => `${Number(row.giaBan || 0).toLocaleString('vi-VN')} đ`,
  },
  {
    title: 'Số lượng',
    key: 'soLuong',
    width: 110,
    align: 'center',
    render: (row: VariantResponse) => h(
      NTag,
      {
        type: Number(row.soLuong || 0) > 0 ? 'success' : 'error',
        bordered: false,
      },
      { default: () => `${row.soLuong || 0}` },
    ),
  },
  {
    title: 'Trạng thái',
    key: 'status',
    width: 130,
    align: 'center',
    render: (row: VariantResponse) => h(NPopconfirm, {
      positiveText: 'Đồng ý',
      negativeText: 'Hủy',
      onPositiveClick: () => handleStatusChange(row),
    }, {
      trigger: () => h(NSwitch, { value: isEntityActive(row.status), size: 'small', loading: loading.value }),
      default: () => `Bạn có chắc muốn ${isEntityActive(row.status) ? 'ngưng hoạt động' : 'kích hoạt'} biến thể này?`,
    }),
  },
  {
    title: 'Thao tác',
    key: 'actions',
    width: 220,
    align: 'center',
    render: (row: VariantResponse) => h(NSpace, { justify: 'center' }, {
      default: () => [
        h(NTooltip, { trigger: 'hover' }, {
          trigger: () => h(NButton, {
            size: 'small',
            secondary: true,
            type: 'primary',
            circle: true,
            onClick: () => openImeiModal(row),
          }, { icon: () => h(NIcon, null, { default: () => h(Icon, { icon: 'carbon:barcode' }) }) }),
          default: () => 'Quản lý IMEI theo từng máy',
        }),
        h(NTooltip, { trigger: 'hover' }, {
          trigger: () => h(NButton, {
            size: 'small',
            secondary: true,
            type: 'warning',
            circle: true,
            onClick: () => openEditModal(row),
          }, { icon: () => h(NIcon, null, { default: () => h(Icon, { icon: 'carbon:edit' }) }) }),
          default: () => 'Cập nhật biến thể',
        }),
        h(NTooltip, { trigger: 'hover' }, {
          trigger: () => h(NButton, {
            size: 'small',
            secondary: true,
            type: 'error',
            circle: true,
            onClick: () => handleDelete(row),
          }, { icon: () => h(NIcon, null, { default: () => h(Icon, { icon: 'carbon:trash-can' }) }) }),
          default: () => 'Xóa biến thể',
        }),
      ],
    }),
  },
]

watch(
  () => route.query.productId,
  (value) => {
    selectedProductId.value = (value as string) || null
    currentPage.value = 1
    fetchVariantsByProduct()
  },
)

onMounted(async () => {
  await loadLookups()
  await refreshData()
})
</script>

<template>
  <div>
    <div class="flex items-center justify-between gap-3 mb-4">
      <div class="flex items-center gap-3">
        <NButton circle secondary @click="goBack">
          <template #icon>
            <NIcon>
              <Icon icon="mdi:arrow-left" />
            </NIcon>
          </template>
        </NButton>
        <div>
          <div class="font-bold text-xl text-slate-900">
            Biến thể sản phẩm
          </div>
          <div class="text-sm text-slate-500">
            Quản lý biến thể theo từng sản phẩm. Tổng số lượng sản phẩm bằng tổng số lượng tất cả biến thể của sản phẩm đó.
          </div>
        </div>
      </div>
    </div>

    <div class="grid gap-4 mb-4 md:grid-cols-3">
      <NCard size="small" embedded>
        <div class="text-sm text-slate-500">Sản phẩm đang chọn</div>
          <div class="text-lg font-bold text-slate-900 mt-2">
          {{ currentProduct()?.tenSanPham || 'Chưa chọn sản phẩm' }}
        </div>
      </NCard>
      <NCard size="small" embedded>
        <div class="text-sm text-slate-500">Số biến thể</div>
        <div class="text-2xl font-bold text-sky-700 mt-2">{{ currentVariantCount() }}</div>
      </NCard>
      <NCard size="small" embedded>
        <div class="text-sm text-slate-500">Tổng số lượng sản phẩm</div>
        <div class="text-2xl font-bold text-emerald-700 mt-2">{{ totalQuantityOfProduct() }}</div>
      </NCard>
    </div>

    <NAlert type="info" class="mb-4" :show-icon="false">
      Quy ước logic hiện tại: <strong>tổng số lượng sản phẩm = tổng số lượng tất cả biến thể</strong>. Vì BE không lưu riêng số lượng ở bảng sản phẩm cha nên màn này luôn tính tổng trực tiếp từ biến thể.
    </NAlert>

    <NCard title="Chọn sản phẩm và bộ lọc" class="rounded-2xl shadow-md mb-4">
      <template #header-extra>
        <div class="mr-5">
          <NButton size="large" circle secondary type="primary" @click="resetFilters">
            <NIcon size="24">
              <Icon icon="carbon:filter-reset" />
            </NIcon>
          </NButton>
        </div>
      </template>

      <NForm label-placement="top">
        <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
          <NFormItem label="Sản phẩm">
            <NSelect
              v-model:value="selectedProductId"
              :options="lookups.products"
              filterable
              clearable
              placeholder="Chọn sản phẩm để xem biến thể"
              @update:value="updateSelectedProduct"
            />
          </NFormItem>

          <NFormItem label="Mã biến thể">
            <NInput
              v-model:value="filter.keyword"
              clearable
              placeholder="Nhập mã biến thể"
              @input="handleSearch"
            />
          </NFormItem>

          <NFormItem label="Trạng thái">
            <NRadioGroup v-model:value="filter.status" @update:value="() => { currentPage = 1; fetchVariantsByProduct() }">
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

    <NCard title="Danh sách biến thể" class="shadow-sm rounded-xl border border-slate-100">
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
                Thêm biến thể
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
        :scroll-x="1260"
        striped
      >
        <template #empty>
          <NEmpty :description="selectedProductId ? (loadError || 'Chưa có biến thể cho sản phẩm đã chọn.') : 'Hãy chọn một sản phẩm để xem biến thể.'" />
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

    <ProductVariantModal
      v-model:show="variantModalVisible"
      :product-id="selectedProductId || undefined"
      :variant="selectedVariant"
      :colors="lookups.colors"
      :rams="lookups.rams"
      :storages="lookups.storages"
      :materials="lookups.materials"
      :cpus="lookups.cpus"
      :gpus="lookups.gpus"
      @saved="handleSaved"
    />

    <ImeiManagerModal
      v-model:show="imeiModalVisible"
      :variant="selectedVariant"
      @saved="refreshData"
    />
  </div>
</template>
