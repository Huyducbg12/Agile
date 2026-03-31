<script setup lang="ts">
import { nextTick, onMounted, onUnmounted, ref, watch } from 'vue'
import * as echarts from 'echarts'
import { statisticsApi } from '@/service/api/admin/statistics/api'

const props = defineProps<{
  filterType: string
  rangeDate?: [number, number] | null
}>()

const chartDom = ref<HTMLElement | null>(null)
let myChart: echarts.ECharts | null = null

const initChart = async () => {
  if (!chartDom.value) {
    return
  }

  if (!myChart) {
    myChart = echarts.init(chartDom.value)
  }

  myChart.showLoading()

  try {
    const data = await statisticsApi.getOrderStatusChart(props.filterType)
    myChart.hideLoading()

    if (data && data.length > 0) {
      myChart.setOption({
        tooltip: {
          trigger: 'axis',
        },
        xAxis: {
          type: 'category',
          data: data.map(item => item.name),
          axisTick: { alignWithLabel: true },
        },
        yAxis: {
          type: 'value',
        },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        series: [
          {
            name: 'Số đơn',
            type: 'bar',
            barWidth: 20,
            itemStyle: {
              color: '#06233f',
              borderRadius: [10, 10, 0, 0],
            },
            data: data.map(item => item.value),
          },
        ],
      }, true)
    }
    else {
      myChart.setOption({
        title: { text: 'Chưa có đơn hàng', left: 'center', top: 'center', textStyle: { color: '#999' } },
        xAxis: { data: [] },
        yAxis: {},
        series: [],
      })
    }
  }
  catch (error) {
    console.error(error)
    myChart.hideLoading()
  }
}

watch(() => props.filterType, () => {
  initChart()
})

const handleResize = () => myChart?.resize()

onMounted(() => {
  nextTick(() => {
    initChart()
    window.addEventListener('resize', handleResize)
  })
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  myChart?.dispose()
})
</script>

<template>
  <div ref="chartDom" style="width: 100%; height: 350px;" />
</template>
