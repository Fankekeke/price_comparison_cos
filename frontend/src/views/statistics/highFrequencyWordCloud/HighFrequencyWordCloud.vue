
<template>
  <div class="after-sales-analysis" style="width: 100%">
    <a-card title="售后分析报告" :bordered="false" style="margin-bottom: 16px;">
      <a-row :gutter="16">
        <a-col :span="6">
          <a-statistic title="总订单数" :value="totalOrders" />
        </a-col>
        <a-col :span="6">
          <a-statistic title="退货订单数" :value="returnOrders" />
        </a-col>
        <a-col :span="6">
          <a-statistic title="退货率" :value="returnRate" suffix="%" :precision="2" />
        </a-col>
        <a-col :span="6">
          <a-statistic title="退货金额占比" :value="returnAmountRatio" suffix="%" :precision="2" />
        </a-col>
      </a-row>
    </a-card>

    <a-row :gutter="16" style="margin-bottom: 16px;">
      <a-col :span="12">
        <a-card title="售后漏斗概览" :bordered="false">
          <apexchart
            type="donut"
            height="350"
            :options="funnelChartOptions"
            :series="funnelChartSeries"
          />
        </a-card>
      </a-col>
      <a-col :span="12">
        <a-card title="退货原因词云" :bordered="false">
          <div ref="wordCloud" style="height: 350px; display: flex; align-items: center; justify-content: center;">
            <div v-for="(count, word) in wordCloudData"
                 :key="word"
                 :style="{
                   fontSize: Math.max(12, Math.min(36, count * 0.8)) + 'px',
                   fontWeight: 'bold',
                   color: getColorByCount(count),
                   margin: '8px',
                   display: 'inline-block',
                   cursor: 'pointer'
                 }"
                 :title="word + ': ' + count + '次'"
            >
              {{ word }}
            </div>
          </div>
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="16" style="margin-bottom: 16px;">
      <a-col :span="24">
        <a-card title="Top 10 退货原因分析" :bordered="false">
          <apexchart
            type="bar"
            height="350"
            :options="returnReasonChartOptions"
            :series="returnReasonChartSeries"
          />
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="16" style="margin-bottom: 16px;">
      <a-col :span="12">
        <a-card title="品类退货原因分析" :bordered="false">
          <a-table
            :columns="categoryReasonColumns"
            :data-source="categorySummary"
            :pagination="false"
            size="middle"
            bordered
          >
            <template slot="topReturnReasons" slot-scope="text">
              <a-tag v-for="(reason, idx) in text" :key="idx" style="margin-bottom: 4px;">
                {{ reason }}
              </a-tag>
            </template>
          </a-table>
        </a-card>
      </a-col>
      <a-col :span="12">
        <a-card title="品牌退货原因分析 (Top 10)" :bordered="false">
          <a-collapse v-model="activeBrandKeys">
            <a-collapse-panel
              v-for="(brand, index) in brandReturnStats.slice(0, 10)"
              :key="index.toString()"
              :header="`${brand.brandName} (退货${brand.totalReturnCount}次)`"
            >
              <a-table
                :columns="brandReasonColumns"
                :data-source="brand.reasonDetails"
                :pagination="false"
                size="small"
                bordered
              >
                <template slot="percentage" slot-scope="text">
                  {{ text.toFixed(2) }}%
                </template>
              </a-table>
            </a-collapse-panel>
          </a-collapse>
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="16" style="margin-bottom: 16px;">
      <a-col :span="24">
        <a-card title="高风险产品识别" :bordered="false">
          <a-alert
            :message="`发现 ${criticalRiskCount} 个严重风险产品`"
            type="error"
            show-icon            style="margin-bottom: 16px;"
          />
          <a-table
            :columns="highRiskColumns"
            :data-source="highRiskProducts"
            :pagination="{ pageSize: 10 }"
            size="middle"
            bordered
          >
            <template slot="riskLevel" slot-scope="text">
              <a-tag :color="getRiskColor(text)">
                {{ text }}
              </a-tag>
            </template>
            <template slot="returnRate" slot-scope="text">
              <a-tag :color="text >= 50 ? 'red' : text >= 30 ? 'orange' : 'yellow'">
                {{ text.toFixed(2) }}%
              </a-tag>
            </template>
            <template slot="topReturnReasons" slot-scope="text">
              <div v-for="(reason, idx) in text" :key="idx" style="margin-bottom: 4px;">
                <a-tag color="red">{{ reason }}</a-tag>
              </div>
            </template>
            <template slot="avgNegativeReviewRate" slot-scope="text">
              {{ (text * 100).toFixed(2) }}%
            </template>
            <template slot="totalAmount" slot-scope="text">
              ¥{{ text.toFixed(2) }}
            </template>
          </a-table>
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="16" style="margin-bottom: 16px;">
      <a-col :span="12">
        <a-card title="退货模式 - 人群特征" :bordered="false">
          <a-tabs default-active-key="1">
            <a-tab-pane key="1" tab="性别分布">
              <apexchart
                type="pie"
                height="300"
                :options="genderReturnOptions"
                :series="genderReturnSeries"
              />
            </a-tab-pane>
            <a-tab-pane key="2" tab="年龄分布">
              <apexchart
                type="bar"
                height="300"
                :options="ageReturnOptions"
                :series="ageReturnSeries"
              />
            </a-tab-pane>
          </a-tabs>
        </a-card>
      </a-col>
      <a-col :span="12">
        <a-card title="退货模式 - 渠道与时段" :bordered="false">
          <a-tabs default-active-key="1">
            <a-tab-pane key="1" tab="渠道分布">
              <apexchart
                type="donut"
                height="300"
                :options="channelReturnOptions"
                :series="channelReturnSeries"
              />
            </a-tab-pane>
            <a-tab-pane key="2" tab="时段分布">
              <apexchart
                type="bar"
                height="300"
                :options="timeSlotReturnOptions"
                :series="timeSlotReturnSeries"
              />
            </a-tab-pane>
          </a-tabs>
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="16" style="margin-bottom: 16px;">
      <a-col :span="12">
        <a-card title="退货原因聚类分析" :bordered="false">
          <apexchart
            type="donut"
            height="350"
            :options="reasonClusterOptions"
            :series="reasonClusterSeries"
          />
        </a-card>
      </a-col>
      <a-col :span="12">
        <a-card title="物流时效对比" :bordered="false">
          <apexchart
            type="bar"
            height="350"
            :options="logisticsDurationOptions"
            :series="logisticsDurationSeries"
          />
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script>import VueApexCharts from 'vue-apexcharts'

export default {
  name: "HighFrequencyWordCloud",
  components: {
    apexchart: VueApexCharts
  },
  data() {
    return {
      totalOrders: 0,
      returnOrders: 0,
      noReturnOrders: 0,
      returnRate: 0,
      returnAmount: 0,
      totalAmount: 0,
      returnAmountRatio: 0,
      wordCloudData: {},
      returnReasonStats: [],
      topReasons: [],
      categorySummary: [],
      categoryReasonStats: [],
      brandReturnStats: [],
      highRiskProducts: [],
      criticalRiskCount: 0,
      highRiskCount: 0,
      mediumRiskCount: 0,
      activeBrandKeys: [],

      funnelChartOptions: {
        chart: {
          type: 'donut',
          toolbar: { show: false }
        },
        labels: ['未退货', '已退货'],
        responsive: [{
          breakpoint: 480,
          options: {
            chart: { width: 200 },
            legend: { position: 'bottom' }
          }
        }],
        colors: ['#91cc75', '#ee6666']
      },
      funnelChartSeries: [],

      returnReasonChartOptions: {
        chart: {
          type: 'bar',
          toolbar: { show: false }
        },
        plotOptions: {
          bar: {
            horizontal: true,
            barHeight: '60%'
          }
        },
        dataLabels: { enabled: false },
        xaxis: {
          categories: []
        },
        yaxis: {
          title: {
            text: '订单数'
          }
        },
        fill: {
          opacity: 1
        },
        tooltip: {
          y: {
            formatter: function (val) {
              return val.toFixed(2)
            }
          }
        },
        colors: ['#fac858']
      },
      returnReasonChartSeries: [],

      categoryReasonColumns: [
        {
          title: '品类',
          dataIndex: 'category',
          key: 'category',
          width: 120
        },
        {
          title: '退货总数',
          dataIndex: 'totalReturnCount',
          key: 'totalReturnCount',
          width: 100,
          sorter: (a, b) => a.totalReturnCount - b.totalReturnCount
        },
        {
          title: 'Top 3 退货原因',
          dataIndex: 'topReturnReasons',
          key: 'topReturnReasons',
          scopedSlots: { customRender: 'topReturnReasons' }
        }
      ],

      brandReasonColumns: [
        {
          title: '退货原因',
          dataIndex: 'returnReason',
          key: 'returnReason'
        },
        {
          title: '次数',
          dataIndex: 'count',
          key: 'count',
          width: 80
        },
        {
          title: '占比',
          dataIndex: 'percentage',
          key: 'percentage',
          width: 100,
          scopedSlots: { customRender: 'percentage' }
        }
      ],

      highRiskColumns: [
        {
          title: '产品ID',
          dataIndex: 'productId',
          key: 'productId',
          width: 120
        },
        {
          title: '产品名称',
          dataIndex: 'productName',
          key: 'productName',
          width: 200
        },
        {
          title: '品牌',
          dataIndex: 'brand',
          key: 'brand',
          width: 100
        },
        {
          title: '分类',
          dataIndex: 'category',
          key: 'category',
          width: 100
        },
        {
          title: '风险等级',
          dataIndex: 'riskLevel',
          key: 'riskLevel',
          width: 100,
          scopedSlots: { customRender: 'riskLevel' }
        },
        {
          title: '总订单数',
          dataIndex: 'totalOrders',
          key: 'totalOrders',
          width: 100
        },
        {
          title: '退货订单数',
          dataIndex: 'returnOrders',
          key: 'returnOrders',
          width: 100
        },
        {
          title: '退货率',
          dataIndex: 'returnRate',
          key: 'returnRate',
          width: 100,
          scopedSlots: { customRender: 'returnRate' },
          sorter: (a, b) => a.returnRate - b.returnRate
        },
        {
          title: 'Top 退货原因',
          dataIndex: 'topReturnReasons',
          key: 'topReturnReasons',
          width: 200,
          scopedSlots: { customRender: 'topReturnReasons' }
        },
        {
          title: '差评率',
          dataIndex: 'avgNegativeReviewRate',
          key: 'avgNegativeReviewRate',
          width: 100,
          scopedSlots: { customRender: 'avgNegativeReviewRate' }
        },
        {
          title: '销售额',
          dataIndex: 'totalAmount',
          key: 'totalAmount',
          width: 120,
          scopedSlots: { customRender: 'totalAmount' }
        }
      ],

      genderReturnOptions: {
        chart: {
          type: 'pie',
          toolbar: { show: false }
        },
        labels: ['女性', '男性'],
        responsive: [{
          breakpoint: 480,
          options: {
            chart: { width: 200 },
            legend: { position: 'bottom' }
          }
        }]
      },
      genderReturnSeries: [],

      ageReturnOptions: {
        chart: {
          type: 'bar',
          toolbar: { show: false }
        },
        plotOptions: {
          bar: {
            horizontal: true,
            barHeight: '60%'
          }
        },
        dataLabels: { enabled: false },
        xaxis: {
          categories: []
        }
      },
      ageReturnSeries: [],

      channelReturnOptions: {
        chart: {
          type: 'donut',
          toolbar: { show: false }
        },
        labels: [],
        responsive: [{
          breakpoint: 480,
          options: {
            chart: { width: 200 },
            legend: { position: 'bottom' }
          }
        }]
      },
      channelReturnSeries: [],

      timeSlotReturnOptions: {
        chart: {
          type: 'bar',
          toolbar: { show: false }
        },
        plotOptions: {
          bar: {
            horizontal: true,
            barHeight: '60%'
          }
        },
        dataLabels: { enabled: false },
        xaxis: {
          categories: []
        }
      },
      timeSlotReturnSeries: [],

      reasonClusterOptions: {
        chart: {
          type: 'donut',
          toolbar: { show: false }
        },
        labels: ['质量问题类', '描述不符类', '主观原因类', '其他原因', '物流问题类'],
        responsive: [{
          breakpoint: 480,
          options: {
            chart: { width: 200 },
            legend: { position: 'bottom' }
          }
        }],
        colors: ['#ee6666', '#fac858', '#91cc75', '#73c0de', '#fc8452']
      },
      reasonClusterSeries: [],

      logisticsDurationOptions: {
        chart: {
          type: 'bar',
          toolbar: { show: false }
        },
        plotOptions: {
          bar: {
            horizontal: false,
            columnWidth: '55%'
          }
        },
        dataLabels: { enabled: false },
        xaxis: {
          categories: ['退货订单', '全部订单']
        },
        yaxis: {
          title: {
            text: '平均物流时效 (天)'
          }
        },
        colors: ['#ee6666', '#91cc75']
      },
      logisticsDurationSeries: []
    }
  },
  mounted() {
    this.queryData()
  },
  methods: {
    queryData() {
      this.$get(`/business/web/after-sales`).then((r) => {
        this.processData(r.data)
      })
    },
    processData(data) {
      const {
        returnFunnelOverview,
        returnReasonAnalysis,
        returnReasonByCategory,
        returnReasonByBrand,
        highRiskProducts,
        returnPatterns
      } = data

      this.totalOrders = returnFunnelOverview.totalOrders || 0
      this.returnOrders = returnFunnelOverview.returnOrders || 0
      this.noReturnOrders = returnFunnelOverview.noReturnOrders || 0
      this.returnRate = returnFunnelOverview.returnRate || 0
      this.returnAmount = returnFunnelOverview.returnAmount || 0
      this.totalAmount = returnFunnelOverview.totalAmount || 0
      this.returnAmountRatio = returnFunnelOverview.returnAmountRatio || 0

      this.wordCloudData = returnReasonAnalysis.wordCloudData || {}
      this.returnReasonStats = returnReasonAnalysis.reasonStats || []
      this.topReasons = returnReasonAnalysis.topReasons || []

      this.categorySummary = returnReasonByCategory.categorySummary || []
      this.categoryReasonStats = returnReasonByCategory.categoryReasonStats || []

      this.brandReturnStats = returnReasonByBrand.brandReturnStats || []

      this.highRiskProducts = this.calculateRiskLevel(highRiskProducts.highRiskProducts || [])
      this.criticalRiskCount = highRiskProducts.criticalRiskCount || 0
      this.highRiskCount = highRiskProducts.highRiskCount || 0
      this.mediumRiskCount = highRiskProducts.mediumRiskCount || 0

      this.initFunnelChart()
      this.initReturnReasonChart()
      this.initGenderReturnChart(returnPatterns.genderReturnDistribution)
      this.initAgeReturnChart(returnPatterns.ageRangeReturnDistribution)
      this.initChannelReturnChart(returnPatterns.channelReturnDistribution)
      this.initTimeSlotReturnChart(returnPatterns.timeSlotReturnDistribution)
      this.initReasonClusterChart(returnPatterns.returnReasonClusters)
      this.initLogisticsDurationChart(returnPatterns.avgLogisticsDurationForReturns, returnPatterns.avgLogisticsDurationForAll)
    },
    calculateRiskLevel(products) {
      return products.map(product => {
        let riskLevel = ''
        if (product.returnRate >= 50) {
          riskLevel = '严重风险'
        } else if (product.returnRate >= 30) {
          riskLevel = '高风险'
        } else if (product.returnRate >= 20) {
          riskLevel = '中等风险'
        } else {
          riskLevel = '低风险'
        }
        return {
          ...product,
          riskLevel
        }
      })
    },
    getRiskColor(level) {
      const colorMap = {
        '严重风险': 'red',
        '高风险': 'orange',
        '中等风险': 'yellow',
        '低风险': 'green'
      }
      return colorMap[level] || 'default'
    },
    getColorByCount(count) {
      const colors = ['#ee6666', '#fac858', '#91cc75', '#73c0de', '#fc8452', '#9a60b4']
      const index = Math.min(Math.floor(count / 20), colors.length - 1)
      return colors[index]
    },
    initFunnelChart() {
      this.funnelChartSeries = [this.noReturnOrders, this.returnOrders]
    },
    initReturnReasonChart() {
      const reasons = this.topReasons.slice(0, 10).map(item => item.returnReason)
      const counts = this.topReasons.slice(0, 10).map(item => item.count)

      this.returnReasonChartOptions = {
        ...this.returnReasonChartOptions,
        xaxis: {
          ...this.returnReasonChartOptions.xaxis,
          categories: reasons
        }
      }
      this.returnReasonChartSeries = [
        {
          name: '退货订单数',
          data: counts
        }
      ]
    },
    initGenderReturnChart(distribution) {
      this.genderReturnSeries = [distribution.F || 0, distribution.M || 0]
    },
    initAgeReturnChart(distribution) {
      const ageRanges = Object.keys(distribution)
      const counts = Object.values(distribution)

      this.ageReturnOptions = {
        ...this.ageReturnOptions,
        xaxis: {
          ...this.ageReturnOptions.xaxis,
          categories: ageRanges
        }
      }
      this.ageReturnSeries = [
        {
          name: '退货订单数',
          data: counts
        }
      ]
    },
    initChannelReturnChart(distribution) {
      const channels = Object.keys(distribution)
      const counts = Object.values(distribution)

      this.channelReturnOptions = {
        ...this.channelReturnOptions,
        labels: channels
      }
      this.channelReturnSeries = counts
    },
    initTimeSlotReturnChart(distribution) {
      const timeSlots = Object.keys(distribution)
      const counts = Object.values(distribution)

      this.timeSlotReturnOptions = {
        ...this.timeSlotReturnOptions,
        xaxis: {
          ...this.timeSlotReturnOptions.xaxis,
          categories: timeSlots
        }
      }
      this.timeSlotReturnSeries = [
        {
          name: '退货订单数',
          data: counts
        }
      ]
    },
    initReasonClusterChart(clusters) {
      this.reasonClusterSeries = [
        clusters.qualityIssues || 0,
        clusters.descriptionMismatch || 0,
        clusters.subjectiveReasons || 0,
        clusters.other || 0,
        clusters.logisticsIssues || 0
      ]
    },
    initLogisticsDurationChart(returnDuration, allDuration) {
      this.logisticsDurationSeries = [
        {
          name: '平均物流时效 (天)',
          data: [returnDuration, allDuration]
        }
      ]
    }
  }
}
</script>

<style scoped>.after-sales-analysis {
  padding: 20px;
  background-color: #f0f2f5;
  min-height: calc(100vh - 64px);
}
</style>
