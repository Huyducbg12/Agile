<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { Icon } from '@iconify/vue'
import { NAvatar, NTag, useMessage } from 'naive-ui'
import Chart from './components/chart.vue'
import Chart3 from './components/chart3.vue'
import { statisticsApi } from '@/service/api/admin/statistics/api'

const message = useMessage()
const loading = ref(false)
const filterType = ref('month')
const overviewData = ref<any>(null)

const periodMap: Record<string, { label: string }> = {
  today: { label: 'Hôm nay' },
  week: { label: 'Tuần này' },
  month: { label: 'Tháng này' },
  year: { label: 'Năm nay' },
}

const cards = computed(() => {
  if (!overviewData.value) {
    return []
  }

  return [
    { key: 'today', title: 'Doanh thu hôm nay', value: overviewData.value.today?.revenue || 0 },
    { key: 'week', title: 'Doanh thu tuần', value: overviewData.value.week?.revenue || 0 },
    { key: 'month', title: 'Doanh thu tháng', value: overviewData.value.month?.revenue || 0 },
    { key: 'year', title: 'Doanh thu năm', value: overviewData.value.year?.revenue || 0 },
    { key: 'customers', title: 'Khách hàng hoạt động', value: overviewData.value.totalCustomers || 0, isMoney: false },
    { key: 'staff', title: 'Nhân viên đang hoạt động', value: overviewData.value.activeStaff || 0, isMoney: false },
    { key: 'voucher', title: 'Voucher đang hoạt động', value: overviewData.value.activeVouchers || 0, isMoney: false },
    { key: 'promotion', title: 'Đợt giảm giá đang hoạt động', value: overviewData.value.activePromotions || 0, isMoney: false },
  ]
})

function formatMoney(value: number) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value || 0)
}

async function fetchOverviewData() {
  loading.value = true
  try {
    overviewData.value = await statisticsApi.getOverview()
  }
  catch (error) {
    console.error(error)
    message.error('Không thể tải dữ liệu dashboard')
  }
  finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchOverviewData()
})
</script>

<template>
  <n-space vertical :size="20" style="padding: 16px;">
    <n-card :bordered="false" class="shadow-sm dashboard-hero">
      <n-space vertical :size="8">
        <n-space align="center">
          <n-icon size="24" style="color: #0f6cbd">
            <Icon icon="icon-park-outline:analysis" />
          </n-icon>
          <span style="font-weight: 700; font-size: 24px">Dashboard Admin</span>
        </n-space>
        <span style="color: #475569">
          Theo dõi nhanh doanh thu, tồn kho, voucher và khách hàng của TechFlow Laptop.
        </span>
      </n-space>
    </n-card>

    <n-grid :x-gap="16" :y-gap="16" :cols="4" item-responsive responsive="screen">
      <n-gi v-for="card in cards" :key="card.key" span="1 640:2 1200:1">
        <n-card :bordered="false" class="shadow-sm stat-card">
          <div class="stat-title">
            {{ card.title }}
          </div>
          <div class="stat-value">
            {{ card.isMoney === false ? card.value : formatMoney(card.value) }}
          </div>
        </n-card>
      </n-gi>
    </n-grid>

    <n-grid :x-gap="16" :cols="12">
      <n-gi span="7">
        <n-card title="Biểu đồ doanh thu" :bordered="false" class="shadow-sm">
          <template #header-extra>
            <n-radio-group v-model:value="filterType" size="small">
              <n-radio-button v-for="(info, key) in periodMap" :key="key" :value="key">
                {{ info.label }}
              </n-radio-button>
            </n-radio-group>
          </template>
          <Chart :filter-type="filterType" />
        </n-card>
      </n-gi>
      <n-gi span="5">
        <n-card title="Biểu đồ số đơn" :bordered="false" class="shadow-sm">
          <Chart3 :filter-type="filterType" />
        </n-card>
      </n-gi>
    </n-grid>

    <n-grid :x-gap="16" :cols="12">
      <n-gi span="6">
        <n-card title="Top sản phẩm bán chạy" :bordered="false" class="shadow-sm">
          <n-table :single-line="false" size="small">
            <thead>
              <tr>
                <th>#</th>
                <th>Ảnh</th>
                <th>Tên sản phẩm</th>
                <th>Đã bán</th>
                <th>Doanh thu</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(item, index) in overviewData?.topSellingProducts || []" :key="item.productId">
                <td>{{ index + 1 }}</td>
                <td>
                  <NAvatar round size="small" :src="item.image" fallback-src="https://via.placeholder.com/40" />
                </td>
                <td>{{ item.productName }}</td>
                <td>
                  <NTag type="info" size="small" round>
                    {{ item.quantitySold }}
                  </NTag>
                </td>
                <td class="text-blue-600 font-bold">
                  {{ formatMoney(item.revenue) }}
                </td>
              </tr>
              <tr v-if="!overviewData?.topSellingProducts?.length">
                <td colspan="5" class="text-center text-slate-400 py-6">
                  Chưa có dữ liệu bán chạy.
                </td>
              </tr>
            </tbody>
          </n-table>
        </n-card>
      </n-gi>
      <n-gi span="6">
        <n-space vertical :size="16">
          <n-card title="Sản phẩm sắp hết hàng" :bordered="false" class="shadow-sm">
            <n-table :single-line="false" size="small">
              <thead>
                <tr>
                  <th>#</th>
                  <th>Mã</th>
                  <th>Sản phẩm</th>
                  <th>Tồn kho</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="(item, index) in overviewData?.lowStockProducts || []" :key="item.productDetailId">
                  <td>{{ index + 1 }}</td>
                  <td>{{ item.productCode }}</td>
                  <td>{{ item.productName }}</td>
                  <td>
                    <NTag type="warning" size="small" round>
                      {{ item.quantity }}
                    </NTag>
                  </td>
                </tr>
                <tr v-if="!overviewData?.lowStockProducts?.length">
                  <td colspan="4" class="text-center text-slate-400 py-6">
                    Kho hàng đang ổn định.
                  </td>
                </tr>
              </tbody>
            </n-table>
          </n-card>

          <n-card title="Top khách hàng" :bordered="false" class="shadow-sm">
            <n-table :single-line="false" size="small">
              <thead>
                <tr>
                  <th>#</th>
                  <th>Khách hàng</th>
                  <th>Đơn</th>
                  <th>Chi tiêu</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="(item, index) in overviewData?.topCustomers || []" :key="item.customerId">
                  <td>{{ index + 1 }}</td>
                  <td>{{ item.customerName }}</td>
                  <td>{{ item.totalOrders }}</td>
                  <td class="text-blue-600 font-bold">
                    {{ formatMoney(item.totalSpent) }}
                  </td>
                </tr>
                <tr v-if="!overviewData?.topCustomers?.length">
                  <td colspan="4" class="text-center text-slate-400 py-6">
                    Chưa có dữ liệu khách hàng.
                  </td>
                </tr>
              </tbody>
            </n-table>
          </n-card>
        </n-space>
      </n-gi>
    </n-grid>

    <n-card title="Cảnh báo hệ thống" :bordered="false" class="shadow-sm">
      <n-space vertical :size="10">
        <div
          v-for="warning in overviewData?.warnings || []"
          :key="warning"
          class="rounded-xl bg-slate-50 px-4 py-3 text-sm text-slate-600"
        >
          {{ warning }}
        </div>
        <div v-if="!overviewData?.warnings?.length" class="rounded-xl bg-slate-50 px-4 py-3 text-sm text-slate-400">
          Chưa có cảnh báo quan trọng.
        </div>
      </n-space>
    </n-card>
  </n-space>
</template>

<style scoped>
.dashboard-hero {
  background: linear-gradient(135deg, rgba(15, 108, 189, 0.08), rgba(15, 23, 42, 0.02));
}

.stat-card {
  min-height: 132px;
}

.stat-title {
  color: #64748b;
  font-size: 0.9rem;
}

.stat-value {
  margin-top: 10px;
  font-size: 1.5rem;
  line-height: 1.3;
  font-weight: 800;
  color: #0f172a;
}
</style>
