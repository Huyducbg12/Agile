<script setup lang="tsx">
import { debounce } from 'lodash'
import { h, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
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
import defaultAvatar from '@/assets/svg/default-avatar.svg'
import { getAllStaff, resetStaffPassword, updateStaffStatus } from '@/service/api/admin/users/staff.api'
import type { ParamGetStaff, StaffResponse } from '@/service/api/admin/users/staff.api'
import { normalizeTextInput } from '@/utils/user-form'

const router = useRouter()
const message = useMessage()
const dialog = useDialog()

const tableData = ref<StaffResponse[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)
const loadError = ref('')

const filter = reactive({
  name: '',
  key: '',
  role: null as string | null,
  status: null as number | null,
})

function formatDate(value?: string) {
  return value ? new Date(value).toLocaleDateString('vi-VN') : '---'
}

function resolveFullAddress(row: StaffResponse) {
  return [row.detailAddress, row.ward, row.provinceCity].filter(Boolean).join(', ')
}

async function fetchStaff() {
  loading.value = true
  loadError.value = ''
  try {
    const params: ParamGetStaff = {
      page: currentPage.value,
      size: pageSize.value,
      name: normalizeTextInput(filter.name) || undefined,
      key: normalizeTextInput(filter.key) || undefined,
      role: filter.role || undefined,
      status: filter.status,
    }

    const res = await getAllStaff(params)
    tableData.value = res.items || []
    total.value = res.totalItems || 0
  }
  catch (error: any) {
    tableData.value = []
    total.value = 0
    loadError.value = error?.response?.data?.message || 'Không thể tải danh sách nhân viên.'
    message.error(loadError.value)
  }
  finally {
    loading.value = false
  }
}

const handleSearch = debounce(() => {
  currentPage.value = 1
  fetchStaff()
}, 400)

function handlePageChange(page: number) {
  currentPage.value = page
  fetchStaff()
}

function handlePageSizeChange(size: number) {
  pageSize.value = size
  currentPage.value = 1
  fetchStaff()
}

function handleRoleChange(value: string | null) {
  filter.role = value
  currentPage.value = 1
  fetchStaff()
}

function handleStatusFilterChange(value: number | null) {
  filter.status = value
  currentPage.value = 1
  fetchStaff()
}

function resetFilters() {
  filter.name = ''
  filter.key = ''
  filter.role = null
  filter.status = null
  currentPage.value = 1
  fetchStaff()
}

function navigateToAdd() {
  router.push('/users/staff/add')
}

function navigateToEdit(row: StaffResponse) {
  router.push(`/users/staff/edit/${row.id}`)
}

function navigateToDetail(row: StaffResponse) {
  router.push(`/users/staff/detail/${row.id}`)
}

async function handleStatusChange(row: StaffResponse) {
  try {
    loading.value = true
    await updateStaffStatus(row.id)
    row.status = row.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE'
    message.success('Đã cập nhật trạng thái nhân viên.')
  }
  catch (error: any) {
    message.error(error?.response?.data?.message || 'Không thể cập nhật trạng thái.')
  }
  finally {
    loading.value = false
  }
}

function handleResetPassword(row: StaffResponse) {
  dialog.warning({
    title: 'Đặt lại mật khẩu',
    content: `Bạn có chắc chắn muốn đặt lại mật khẩu cho nhân viên ${row.fullName}?`,
    positiveText: 'Đồng ý',
    negativeText: 'Hủy',
    async onPositiveClick() {
      try {
        const result = await resetStaffPassword(row.id)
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

const columns = [
  {
    title: 'STT',
    key: 'stt',
    width: 60,
    align: 'center',
    render: (_row: StaffResponse, index: number) => index + 1 + (currentPage.value - 1) * pageSize.value,
  },
  {
    title: 'Nhân viên',
    key: 'fullName',
    minWidth: 250,
    sorter: (a: StaffResponse, b: StaffResponse) => (a.fullName || '').localeCompare(b.fullName || ''),
    render: (row: StaffResponse) => h(NSpace, { align: 'center' }, {
      default: () => [
        h(NAvatar, { round: true, size: 'medium', src: row.avatarUrl, fallbackSrc: defaultAvatar }),
        h('div', [
          h('div', { class: 'font-semibold' }, row.fullName),
          h('div', { class: 'text-xs text-slate-400' }, row.code || '---'),
        ]),
      ],
    }),
  },
  {
    title: 'Vai trò',
    key: 'role',
    width: 120,
    align: 'center',
    render: (row: StaffResponse) => h(
      NTag,
      { type: row.role === 'QUAN_LY' ? 'warning' : 'info', bordered: false, size: 'small' },
      { default: () => row.role === 'QUAN_LY' ? 'Quản lý' : 'Nhân viên' },
    ),
  },
  {
    title: 'Giới tính',
    key: 'gender',
    width: 100,
    align: 'center',
    render: (row: StaffResponse) => row.gender === 'NAM' ? 'Nam' : row.gender === 'NU' ? 'Nữ' : '---',
  },
  {
    title: 'Ngày sinh',
    key: 'birthday',
    width: 120,
    align: 'center',
    sorter: (a: StaffResponse, b: StaffResponse) =>
      new Date(a.birthday || '').getTime() - new Date(b.birthday || '').getTime(),
    render: (row: StaffResponse) => formatDate(row.birthday),
  },
  {
    title: 'Liên hệ',
    key: 'contact',
    minWidth: 240,
    render: (row: StaffResponse) => h('div', { class: 'text-sm' }, [
      h('div', row.phone || '---'),
      h('div', { class: 'text-slate-400 mt-1' }, row.email || '---'),
    ]),
  },
  {
    title: 'Địa chỉ',
    key: 'address',
    minWidth: 220,
    render: (row: StaffResponse) => resolveFullAddress(row) || h('span', { class: 'text-slate-400 italic text-xs' }, 'Chưa cập nhật'),
  },
  {
    title: 'Trạng thái',
    key: 'status',
    width: 120,
    align: 'center',
    render: (row: StaffResponse) => h(NPopconfirm, {
      positiveText: 'Đồng ý',
      negativeText: 'Hủy',
      onPositiveClick: () => handleStatusChange(row),
    }, {
      trigger: () => h(NSwitch, { value: row.status === 'ACTIVE', size: 'small', loading: loading.value }),
      default: () => `Bạn có chắc muốn ${row.status === 'ACTIVE' ? 'ngưng hoạt động' : 'kích hoạt'} nhân viên này?`,
    }),
  },
  {
    title: 'Thao tác',
    key: 'actions',
    width: 170,
    align: 'center',
    render: (row: StaffResponse) => h(NSpace, { justify: 'center' }, {
      default: () => [
        h(NTooltip, { trigger: 'hover' }, {
          trigger: () => h(NButton, {
            size: 'small',
            secondary: true,
            type: 'info',
            circle: true,
            onClick: () => navigateToDetail(row),
          }, { icon: () => h(NIcon, null, { default: () => h(Icon, { icon: 'carbon:view' }) }) }),
          default: () => 'Xem chi tiết',
        }),
        h(NTooltip, { trigger: 'hover' }, {
          trigger: () => h(NButton, {
            size: 'small',
            secondary: true,
            type: 'warning',
            circle: true,
            onClick: () => navigateToEdit(row),
          }, { icon: () => h(NIcon, null, { default: () => h(Icon, { icon: 'carbon:edit' }) }) }),
          default: () => 'Cập nhật nhân viên',
        }),
        h(NTooltip, { trigger: 'hover' }, {
          trigger: () => h(NButton, {
            size: 'small',
            secondary: true,
            type: 'primary',
            circle: true,
            onClick: () => handleResetPassword(row),
          }, { icon: () => h(NIcon, null, { default: () => h(Icon, { icon: 'carbon:password' }) }) }),
          default: () => 'Reset mật khẩu',
        }),
      ],
    }),
  },
]

onMounted(() => {
  fetchStaff()
})
</script>

<template>
  <div>
    <NCard class="mb-3">
      <NSpace vertical :size="8">
        <NSpace align="center">
          <NIcon size="24" class="text-sky-700">
            <Icon icon="icon-park-outline:address-book" />
          </NIcon>
          <span style="font-weight: 600; font-size: 24px">Quản lý Nhân viên</span>
        </NSpace>
        <span>Quản lý tài khoản nhân sự theo đúng flow CRUD, role và reset password của backend hiện tại.</span>
      </NSpace>
    </NCard>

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
        <div class="grid grid-cols-1 md:grid-cols-4 gap-4 mt-2">
          <NFormItem label="Tên nhân viên">
            <NInput v-model:value="filter.name" placeholder="Nhập tên nhân viên" clearable @input="handleSearch" />
          </NFormItem>
          <NFormItem label="Số điện thoại / Email">
            <NInput v-model:value="filter.key" placeholder="Nhập số điện thoại hoặc email" clearable @input="handleSearch" />
          </NFormItem>
          <NFormItem label="Vai trò">
            <NSelect
              v-model:value="filter.role"
              clearable
              placeholder="Tất cả"
              :options="[
                { label: 'Quản lý', value: 'QUAN_LY' },
                { label: 'Nhân viên', value: 'NHAN_VIEN' },
              ]"
              @update:value="handleRoleChange"
            />
          </NFormItem>
          <NFormItem label="Trạng thái">
            <NRadioGroup v-model:value="filter.status" @update:value="handleStatusFilterChange">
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

    <NCard title="Danh sách nhân viên" class="shadow-sm rounded-xl border border-gray-100">
      <template #header-extra>
        <div class="mr-5">
          <NSpace>
            <NButton type="primary" secondary class="group rounded-full px-4" @click="navigateToAdd">
              <template #icon>
                <NIcon size="20">
                  <Icon icon="carbon:add" />
                </NIcon>
              </template>
              <span class="max-w-0 overflow-hidden whitespace-nowrap opacity-0 transition-all group-hover:max-w-[150px] group-hover:opacity-100 group-hover:ml-2">
                Thêm mới
              </span>
            </NButton>

            <NButton type="info" secondary class="group rounded-full px-4" @click="fetchStaff">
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

      <NDataTable :columns="columns" :data="tableData" :row-key="(row) => row.id" :loading="loading" :pagination="false" :scroll-x="1250" striped>
        <template #empty>
          <NEmpty :description="loadError || 'Chưa có nhân viên phù hợp với bộ lọc hiện tại.'" />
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
  </div>
</template>
