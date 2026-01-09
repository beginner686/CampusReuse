<template>
  <div class="dashboard-container">
    <!-- 1. 顶部核心指标卡片 -->
    <el-row :gutter="20" class="panel-group">
      <el-col :span="6" class="card-panel-col">
        <div class="card-panel" @click="handleSetLineChartData('users')">
          <div class="card-panel-icon-wrapper icon-people">
            <el-icon class="card-panel-icon"><User /></el-icon>
          </div>
          <div class="card-panel-description">
            <div class="card-panel-text">注册学生数</div>
            <div class="card-panel-num">{{ statistics.userCount }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6" class="card-panel-col">
        <div class="card-panel" @click="handleSetLineChartData('goods')">
          <div class="card-panel-icon-wrapper icon-message">
            <el-icon class="card-panel-icon"><Goods /></el-icon>
          </div>
          <div class="card-panel-description">
            <div class="card-panel-text">上架商品数</div>
            <div class="card-panel-num">{{ statistics.goodsTotal }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6" class="card-panel-col">
        <div class="card-panel">
          <div class="card-panel-icon-wrapper icon-money">
            <el-icon class="card-panel-icon"><Money /></el-icon>
          </div>
          <div class="card-panel-description">
            <div class="card-panel-text">成交总金额</div>
            <div class="card-panel-num">￥{{ statistics.tradeAmount }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6" class="card-panel-col">
        <div class="card-panel" @click="handleSetLineChartData('audit')">
          <div class="card-panel-icon-wrapper icon-shopping">
            <el-icon class="card-panel-icon" :class="{ 'warning-icon': statistics.auditCount > 0 }"><Bell /></el-icon>
          </div>
          <div class="card-panel-description">
            <div class="card-panel-text">待审核预警</div>
            <div class="card-panel-num" :class="{ 'danger-text': statistics.auditCount > 0 }">{{ statistics.auditCount }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 2. 业务图表区 -->
    <el-row :gutter="32">
      <el-col :xs="24" :sm="24" :lg="16">
        <el-card shadow="hover" header="近一周交易热度 (订单量与交易额)">
          <div class="chart-wrapper">
             <div ref="lineChart" style="height: 350px;"></div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="24" :lg="8">
        <el-card shadow="hover" header="闲置物品分类占比">
          <div class="chart-wrapper">
            <div ref="pieChart" style="height: 350px;"></div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 3. 待办事项区 (最新待审核商品) -->
    <el-row class="mt20">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span class="title">最新待审核商品</span>
              <el-button type="text" @click="$router.push('/market/goods')">全部待审核</el-button>
            </div>
          </template>
          <el-table :data="auditList" style="width: 100%" v-loading="loading">
            <el-table-column label="商品图" width="100">
              <template #default="scope">
                <el-image 
                  style="width: 50px; height: 50px; border-radius: 4px;"
                  :src="getFirstImage(scope.row.images)" 
                  :preview-src-list="[getFirstImage(scope.row.images)]"
                  fit="cover"
                />
              </template>
            </el-table-column>
            <el-table-column prop="goodsTitle" label="商品标题" show-overflow-tooltip />
            <el-table-column prop="sellerNickName" label="发布人" width="150" />
            <el-table-column prop="price" label="价格" width="120">
               <template #default="scope">￥{{ scope.row.price }}</template>
            </el-table-column>
            <el-table-column prop="createTime" label="发布时间" width="180" />
            <el-table-column label="操作" width="120" align="center">
              <template #default="scope">
                <el-button type="primary" size="small" link @click="handleAudit(scope.row)">立即审核</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
// 第一步：模拟引入 API 接口
// 注意：以下接口为业务驾驶舱定制，如后端尚未实现，请参照底部“后端小抄”进行开发
import { getUserCount } from '@/api/system/user'
import { getGoodsStatistical, listAuditGoods } from '@/api/market/goods'
import { getOrderTrend } from '@/api/market/order'
import * as echarts from 'echarts'

export default {
  name: 'Index',
  data() {
    return {
      // 核心统计指标
      statistics: {
        userCount: 0,
        goodsTotal: 0,
        tradeAmount: 0,
        auditCount: 0
      },
      // 待审核列表
      auditList: [],
      loading: false,
      // 趋势图数据
      orderTrendData: {
        dateList: [],
        orderList: [],
        amountList: []
      },
      // 分类饼图数据
      categoryData: [],
      // 图表实例
      lineChartInstance: null,
      pieChartInstance: null
    }
  },
  created() {
    this.getDashboardData()
  },
  mounted() {
    this.initChart()
    window.addEventListener('resize', this.handleResize)
  },
  unmounted() {
    window.removeEventListener('resize', this.handleResize)
  },
  methods: {
    /** 第三步：异步数据加载逻辑 */
    async getDashboardData() {
      this.loading = true
      try {
        // 使用 Promise.all 并发请求，提高加载效率
        const [userCountRes, goodsStatRes, orderTrendRes, auditListRes] = await Promise.all([
          getUserCount().catch(() => ({ data: 0 })),
          getGoodsStatistical().catch(() => ({ data: { goodsTotal: 0, auditCount: 0, categoryData: [] } })),
          getOrderTrend().catch(() => ({ data: { dateList: [], orderList: [], amountList: [], tradeAmount: 0 } })),
          listAuditGoods({ pageNum: 1, pageSize: 5 }).catch(() => ({ rows: [] }))
        ])

        // 1. 绑定核心指标 (增加防御性校验)
        this.statistics.userCount = userCountRes?.data || 0
        this.statistics.goodsTotal = goodsStatRes?.data?.goodsTotal || 0
        this.statistics.auditCount = goodsStatRes?.data?.auditCount || 0
        this.statistics.tradeAmount = orderTrendRes?.data?.tradeAmount || 0

        // 2. 绑定图表数据
        this.orderTrendData = orderTrendRes?.data || { dateList: [], orderList: [], amountList: [] }
        this.categoryData = goodsStatRes?.data?.categoryData || []

        // 3. 绑定待审核列表
        this.auditList = auditListRes?.rows || []

        // 数据加载后更新图表
        this.$nextTick(() => {
          this.updateCharts()
        })
      } catch (error) {
        console.error('驾驶舱数据加载异常:', error)
        this.$modal.msgError('部分业务数据加载失败，请检查后端聚合接口')
      } finally {
        this.loading = false
      }
    },

    /** 初始化图表容器 */
    initChart() {
      this.lineChartInstance = echarts.init(this.$refs.lineChart)
      this.pieChartInstance = echarts.init(this.$refs.pieChart)
    },

    /** 更新图表内容 */
    updateCharts() {
      // 交易热度折线图配置
      this.lineChartInstance.setOption({
        tooltip: { trigger: 'axis', axisPointer: { type: 'cross' } },
        legend: { data: ['订单量', '交易额'] },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: { type: 'category', boundaryGap: false, data: this.orderTrendData.dateList || [] },
        yAxis: [
          { type: 'value', name: '单数' },
          { type: 'value', name: '金额', axisLabel: { formatter: '￥{value}' } }
        ],
        series: [
          {
            name: '订单量',
            type: 'line',
            smooth: true,
            data: this.orderTrendData.orderList || [],
            itemStyle: { color: '#409EFF' },
            areaStyle: { opacity: 0.1 }
          },
          {
            name: '交易额',
            type: 'line',
            yAxisIndex: 1,
            smooth: true,
            data: this.orderTrendData.amountList || [],
            itemStyle: { color: '#67C23A' }
          }
        ]
      })

      // 分类占比饼图配置
      this.pieChartInstance.setOption({
        tooltip: { trigger: 'item', formatter: '{a} <br/>{b} : {c} ({d}%)' },
        series: [
          {
            name: '商品分类占比',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
            label: { show: false, position: 'center' },
            emphasis: { label: { show: true, fontSize: '18', fontWeight: 'bold' } },
            data: this.categoryData.length > 0 ? this.categoryData : [{ value: 0, name: '暂无数据' }]
          }
        ]
      })
    },

    handleResize() {
      this.lineChartInstance && this.lineChartInstance.resize()
      this.pieChartInstance && this.pieChartInstance.resize()
    },

    handleAudit(row) {
      this.$router.push({ path: '/market/goods', query: { goodsId: row.goodsId } })
    },

    handleSetLineChartData(type) {
      // 快速跳转逻辑
      if (type === 'users') this.$router.push('/system/user')
      if (type === 'goods') this.$router.push('/market/goods')
      if (type === 'audit') this.$router.push({ path: '/market/goods', query: { status: '0' } })
    },

    getFirstImage(images) {
      if (!images) return ''
      const first = images.split(',')[0]
      if (first.startsWith('http')) return first
      return import.meta.env.VITE_APP_BASE_API + first
    }
  }
}
</script>

<style lang="scss" scoped>
.dashboard-container {
  padding: 32px;
  background-color: rgb(240, 242, 245);
  position: relative;

  .panel-group {
    margin-bottom: 32px;

    .card-panel-col {
      margin-bottom: 32px;
    }

    .card-panel {
      height: 108px;
      cursor: pointer;
      font-size: 12px;
      position: relative;
      overflow: hidden;
      color: #666;
      background: #fff;
      box-shadow: 4px 4px 40px rgba(0, 0, 0, .05);
      border-radius: 8px;
      display: flex;
      align-items: center;

      &:hover {
        .card-panel-icon-wrapper { color: #fff; }
        .icon-people { background: #40c9c6; }
        .icon-message { background: #36a3f7; }
        .icon-money { background: #f4516c; }
        .icon-shopping { background: #34bfa3; }
      }

      .icon-people { color: #40c9c6; }
      .icon-message { color: #36a3f7; }
      .icon-money { color: #f4516c; }
      .icon-shopping { color: #34bfa3; }

      .card-panel-icon-wrapper {
        margin: 14px;
        padding: 16px;
        transition: all 0.38s ease-out;
        border-radius: 6px;
      }

      .card-panel-icon {
        font-size: 48px;
      }

      .warning-icon { color: #f56c6c !important; }

      .card-panel-description {
        flex: 1;
        margin-left: 0px;

        .card-panel-text {
          line-height: 18px;
          color: rgba(0, 0, 0, 0.45);
          font-size: 16px;
          margin-bottom: 12px;
        }

        .card-panel-num {
          font-size: 20px;
          font-weight: bold;
        }

        .danger-text { color: #f56c6c; }
      }
    }
  }

  .chart-wrapper {
    background: #fff;
    padding: 16px 16px 0;
    margin-bottom: 32px;
  }

  .mt20 { margin-top: 20px; }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    .title { font-weight: bold; font-size: 16px; }
  }
}
</style>

<!-- 💡 后端开发小抄（Aggregation API Requirements）
1. [GET] /system/user/count
   - 响应内容：Integer (总人数)

2. [GET] /market/goods/statistical
   - 响应内容：{ 
       "goodsTotal": 520, 
       "auditCount": 12, 
       "categoryData": [
          {"name": "书籍", "value": 150},
          {"name": "数码", "value": 100}
       ] 
     }

3. [GET] /market/order/trend
   - 响应内容：{
       "tradeAmount": 12840.50,
       "dateList": ["01-01", "01-02", ...],
       "orderList": [10, 15, ...],
       "amountList": [1000.5, 2000.0, ...]
     }

4. [GET] /market/goods/list (带 auditStatus=0 参数)
   - 复用现有列表接口，确保返回字段包含 sellerNickName, price, createTime 等。
-->
