<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <!-- 数据概览卡片 -->
      <el-col :span="6" v-for="(item, index) in statCards" :key="index">
        <el-card class="stat-card" :body-style="{ padding: '20px' }">
          <div class="card-content">
            <div class="card-icon" :style="{ backgroundColor: item.color }">
              <el-icon>
                <component :is="item.icon" />
              </el-icon>
            </div>
            <div class="card-info">
              <div class="card-title">{{ item.title }}</div>
              <div class="card-value">{{ item.value }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <!-- 用户增长趋势图 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>用户增长趋势</span>
            </div>
          </template>
          <div class="chart-container">
            <v-chart class="chart" :option="userGrowthOption" autoresize />
          </div>
        </el-card>
      </el-col>

      <!-- 内容分布饼图 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>内容分布</span>
            </div>
          </template>
          <div class="chart-container">
            <v-chart class="chart" :option="contentDistributionOption" autoresize />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <!-- 最近活动列表 -->
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>最近活动</span>
            </div>
          </template>
          <el-table :data="recentActivities" style="width: 100%">
            <el-table-column prop="time" label="时间" width="180" />
            <el-table-column prop="user" label="用户" width="180" />
            <el-table-column prop="action" label="操作" />
            <el-table-column prop="target" label="对象" />
            <el-table-column prop="status" label="状态">
              <template #default="scope">
                <el-tag :type="scope.row.status === '成功' ? 'success' : 'danger'">
                  {{ scope.row.status }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, PieChart } from 'echarts/charts'
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent
} from 'echarts/components'
import VChart from 'vue-echarts'
import service from '@/api'
// 导入仪表盘API
import {
  getUserStatistics,
  getArticleStatistics,
  getPostStatistics,
  getConsultationStatistics,
  getCommentStatistics,  // 添加这一行
  getZonePostStatistics,
  getContentDistribution,
  getUserGrowthTrend,
  getRecentActivities
} from '@/api/dashboard'

// 注册 ECharts 组件
use([
  CanvasRenderer,
  LineChart,
  PieChart,
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent
])

// 统计卡片数据
const statCards = ref([
  { title: '用户总数', value: 0, icon: 'User', color: '#409EFF' },
  { title: '文章总数', value: 0, icon: 'Document', color: '#67C23A' },
  { title: '帖子总数', value: 0, icon: 'ChatSquare', color: '#E6A23C' },
  { title: '咨询总数', value: 0, icon: 'Service', color: '#F56C6C' }
])

// 用户增长趋势图配置
const userGrowthOption = ref({
  tooltip: {
    trigger: 'axis'
  },
  xAxis: {
    type: 'category',
    data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月']
  },
  yAxis: {
    type: 'value'
  },
  series: [
    {
      name: '用户数',
      type: 'line',
      data: [0, 0, 0, 0, 0, 0, 0],
      smooth: true,
      lineStyle: {
        width: 3,
        color: '#409EFF'
      },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
          ]
        }
      }
    }
  ]
})

// 内容分布饼图配置
const contentDistributionOption = ref({
  tooltip: {
    trigger: 'item',
    formatter: '{a} <br/>{b}: {c} ({d}%)'
  },
  legend: {
    orient: 'vertical',
    left: 'left'
  },
  series: [
    {
      name: '内容分布',
      type: 'pie',
      radius: ['50%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: false,
        position: 'center'
      },
      emphasis: {
        label: {
          show: true,
          fontSize: '18',
          fontWeight: 'bold'
        }
      },
      labelLine: {
        show: false
      },
      data: []
    }
  ]
})

// 最近活动数据
const recentActivities = ref([])

// 获取统计数据
// 获取统计数据
const fetchStatData = async () => {
  try {
    // 获取用户统计数据
    const userStatsPromise = getUserStatistics()
    // 获取文章统计数据
    const articleStatsPromise = getArticleStatistics()
    // 获取帖子统计数据
    const postStatsPromise = getPostStatistics()
    // 获取咨询统计数据
    const consultationStatsPromise = getConsultationStatistics()
    
    // 并行请求数据
    const [userStats, articleStats, postStats, consultationStats] = await Promise.all([
      userStatsPromise,
      articleStatsPromise,
      postStatsPromise,
      consultationStatsPromise
    ])
    
    // 更新统计卡片数据 - 修改数据访问路径
    statCards.value[0].value = userStats?.totalUsers || 0
    statCards.value[1].value = articleStats?.totalArticles || 0
    statCards.value[2].value = postStats?.totalPosts || 0
    statCards.value[3].value = consultationStats?.totalConsultations || 0
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

// 获取用户增长趋势数据
const fetchUserGrowthTrend = async () => {
  try {
    const response = await getUserGrowthTrend()
    if (response.data && response.data.months && response.data.counts) {
      userGrowthOption.value.xAxis.data = response.data.months
      userGrowthOption.value.series[0].data = response.data.counts
    }
  } catch (error) {
    console.error('获取用户增长趋势数据失败:', error)
  }
}

// 获取内容分布数据
const fetchContentDistribution = async () => {
  try {
    const response = await getContentDistribution()
    if (response) {
      contentDistributionOption.value.series[0].data = [
        { value: response.articles || 0, name: '文章' },
        { value: response.posts || 0, name: '帖子' },
        { value: response.comments || 0, name: '评论' },
        { value: response.consultations || 0, name: '咨询' }
      ]
    }
  } catch (error) {
    console.error('获取内容分布数据失败:', error)
    // 使用备选方案：从各个统计API获取数据
    try {
      const [articleStats, postStats, commentStats, consultationStats] = await Promise.all([
        getArticleStatistics(),
        getPostStatistics(),
        getCommentStatistics(),
        getConsultationStatistics()
      ])
      
      contentDistributionOption.value.series[0].data = [
        { value: articleStats?.totalArticles || 0, name: '文章' },
        { value: postStats?.totalPosts || 0, name: '帖子' },
        { value: commentStats?.totalComments || 0, name: '评论' },
        { value: consultationStats?.totalConsultations || 0, name: '咨询' }
      ]
    } catch (fallbackError) {
      console.error('备选方案获取内容分布数据失败:', fallbackError)
    }
  }
}

// 获取最近活动数据
const fetchRecentActivities = async () => {
  try {
    const response = await getRecentActivities()
    if (response.data) {
      recentActivities.value = response.data
    }
  } catch (error) {
    console.error('获取最近活动数据失败:', error)
  }
}

onMounted(() => {
  fetchStatData()
  fetchUserGrowthTrend()
  fetchContentDistribution()
  fetchRecentActivities()
})
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
}

.stat-card {
  margin-bottom: 20px;
}

.card-content {
  display: flex;
  align-items: center;
}

.card-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  justify-content: center;
  align-items: center;
  margin-right: 15px;
}

.card-icon .el-icon {
  font-size: 30px;
  color: #fff;
}

.card-info {
  flex: 1;
}

.card-title {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.card-value {
  font-size: 24px;
  font-weight: bold;
}

.chart-row {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-container {
  height: 300px;
}

.chart {
  height: 100%;
}
</style>