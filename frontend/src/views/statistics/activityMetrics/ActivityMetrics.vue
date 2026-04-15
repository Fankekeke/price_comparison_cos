
<template>
  <div class="activity-metrics" style="width: 100%">
    <a-card title="人口统计学分析报告" :bordered="false" style="margin-bottom: 16px;">
      <a-row :gutter="16">
        <a-col :span="6">
          <a-statistic title="总订单数" :value="totalOrders" />
        </a-col>
        <a-col :span="6">
          <a-statistic title="总消费金额" :value="totalAmount" prefix="¥" :precision="2" />
        </a-col>
        <a-col :span="6">
          <a-statistic title="男性订单数" :value="genderStats.M || 0" />
        </a-col>
        <a-col :span="6">
          <a-statistic title="女性订单数" :value="genderStats.F || 0" />
        </a-col>
      </a-row>
    </a-card>

    <a-row :gutter="16" style="margin-bottom: 16px;">
      <a-col :span="12">
        <a-card title="年龄段与性别交叉分析" :bordered="false">
          <div ref="ageGenderChart" style="height: 400px;"></div>
        </a-card>
      </a-col>
      <a-col :span="12">
        <a-card title="职业分布分析" :bordered="false">
          <div ref="occupationChart" style="height: 400px;"></div>
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="16" style="margin-bottom: 16px;">
      <a-col :span="24">
        <a-card title="年龄-职业-性别三维交叉分析 (Top 20)" :bordered="false">
          <a-table
            :columns="demographicColumns"
            :data-source="topDemographicGroups"
            :pagination="false"
            size="middle"
            bordered
          >
            <template slot="rank" slot-scope="text, record, index">
              {{ index + 1 }}
            </template>
            <template slot="totalAmount" slot-scope="text">
              ¥{{ text.toFixed(2) }}
            </template>
            <template slot="averagePrice" slot-scope="text">
              ¥{{ text.toFixed(2) }}
            </template>
          </a-table>
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="16">
      <a-col :span="12">
        <a-card title="品类性别偏好分析" :bordered="false">
          <div ref="categoryGenderChart" style="height: 400px;"></div>
        </a-card>
      </a-col>
      <a-col :span="12">
        <a-card title="品类年龄偏好分析" :bordered="false">
          <div ref="categoryAgeChart" style="height: 400px;"></div>
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script>import * as echarts from 'echarts'

export default {
  name: "ActivityMetrics",
  data () {
    return {
      totalOrders: 0,
      totalAmount: 0,
      genderStats: { M: 0, F: 0 },
      ageGenderData: [],
      occupationStats: [],
      topDemographicGroups: [],
      categoryGenderPreference: [],
      categoryAgePreference: [],
      demographicColumns: [
        {
          title: '排名',
          scopedSlots: { customRender: 'rank' },
          width: 80,
          align: 'center'
        },
        {
          title: '年龄段',
          dataIndex: 'ageRange',
          key: 'ageRange',
          width: 100
        },
        {
          title: '职业',
          dataIndex: 'occupation',
          key: 'occupation',
          width: 120
        },
        {
          title: '性别',
          dataIndex: 'gender',
          key: 'gender',
          width: 80,
          customRender: (text) => text === 'M' ? '男' : '女'
        },
        {
          title: '订单数',
          dataIndex: 'orderCount',
          key: 'orderCount',
          width: 100,
          sorter: (a, b) => a.orderCount - b.orderCount
        },
        {
          title: '购买数量',
          dataIndex: 'purchaseQuantity',
          key: 'purchaseQuantity',
          width: 100
        },
        {
          title: '总消费金额',
          dataIndex: 'totalAmount',
          key: 'totalAmount',
          width: 150,
          scopedSlots: { customRender: 'totalAmount' },
          sorter: (a, b) => a.totalAmount - b.totalAmount
        },
        {
          title: '客单价',
          dataIndex: 'averagePrice',
          key: 'averagePrice',
          width: 120,
          scopedSlots: { customRender: 'averagePrice' }
        }
      ]
    }
  },
  mounted () {
    this.queryData()
  },
  methods: {
    queryData() {
      this.$get(`/business/web/demographics`).then((r) => {
        this.processData(r.data)
        this.$nextTick(() => {
          this.initCharts()
        })
      })
    },
    processData(data) {
      const { ageGenderAnalysis, occupationAnalysis, ageOccupationGenderAnalysis, categoryPreferenceByDemographics } = data

      this.genderStats = ageGenderAnalysis.genderOrderCount || { M: 0, F: 0 }
      this.totalOrders = (this.genderStats.M || 0) + (this.genderStats.F || 0)

      this.ageGenderData = ageGenderAnalysis.details || []
      this.occupationStats = occupationAnalysis.occupationStats || []
      this.topDemographicGroups = ageOccupationGenderAnalysis.topDemographicGroups || []
      this.categoryGenderPreference = categoryPreferenceByDemographics.categoryGenderPreference || []
      this.categoryAgePreference = categoryPreferenceByDemographics.categoryAgePreference || []

      this.totalAmount = this.occupationStats.reduce((sum, item) => sum + item.totalAmount, 0)
    },
    initCharts() {
      this.initAgeGenderChart()
      this.initOccupationChart()
      this.initCategoryGenderChart()
      this.initCategoryAgeChart()
    },
    initAgeGenderChart() {
      const chart = echarts.init(this.$refs.ageGenderChart)

      const ageRanges = ['0-17', '18-25', '26-35', '36-45', '46-55', '55+']
      const maleData = []
      const femaleData = []

      ageRanges.forEach(age => {
        const maleItem = this.ageGenderData.find(item => item.ageRange === age && item.gender === '男')
        const femaleItem = this.ageGenderData.find(item => item.ageRange === age && item.gender === '女')
        maleData.push(maleItem ? maleItem.orderCount : 0)
        femaleData.push(femaleItem ? femaleItem.orderCount : 0)
      })

      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'shadow' }
        },
        legend: {
          data: ['男性', '女性']
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: ageRanges,
          axisLabel: { interval: 0 }
        },
        yAxis: {
          type: 'value',
          name: '订单数'
        },
        series: [
          {
            name: '男性',
            type: 'bar',
            data: maleData,
            itemStyle: { color: '#5470c6' }
          },
          {
            name: '女性',
            type: 'bar',
            data: femaleData,
            itemStyle: { color: '#ee6666' }
          }
        ]
      }

      chart.setOption(option)
      window.addEventListener('resize', () => chart.resize())
    },
    initOccupationChart() {
      const chart = echarts.init(this.$refs.occupationChart)

      const occupations = this.occupationStats.map(item => item.occupation)
      const orderCounts = this.occupationStats.map(item => item.orderCount)
      const amounts = this.occupationStats.map(item => item.totalAmount)

      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'shadow' },
          formatter: function(params) {
            let result = params[0].name + '<br/>'
            params.forEach(param => {
              if (param.seriesName === '订单数') {
                result += param.marker + param.seriesName + ': ' + param.value + '<br/>'
              } else {
                result += param.marker + param.seriesName + ': ¥' + param.value.toFixed(2) + '<br/>'
              }
            })
            return result
          }
        },
        legend: {
          data: ['订单数', '消费金额']
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: occupations,
          axisLabel: {
            interval: 0,
            rotate: 30
          }
        },
        yAxis: [
          {
            type: 'value',
            name: '订单数',
            position: 'left'
          },
          {
            type: 'value',
            name: '消费金额(¥)',
            position: 'right'
          }
        ],
        series: [
          {
            name: '订单数',
            type: 'bar',
            data: orderCounts,
            itemStyle: { color: '#91cc75' }
          },
          {
            name: '消费金额',
            type: 'line',
            yAxisIndex: 1,
            data: amounts,
            itemStyle: { color: '#fac858' }
          }
        ]
      }

      chart.setOption(option)
      window.addEventListener('resize', () => chart.resize())
    },
    initCategoryGenderChart() {
      const chart = echarts.init(this.$refs.categoryGenderChart)

      const categories = [...new Set(this.categoryGenderPreference.map(item => item.category))]
      const maleData = []
      const femaleData = []

      categories.forEach(category => {
        const maleItem = this.categoryGenderPreference.find(item => item.category === category && item.gender === '男')
        const femaleItem = this.categoryGenderPreference.find(item => item.category === category && item.gender === '女')
        maleData.push(maleItem ? maleItem.orderCount : 0)
        femaleData.push(femaleItem ? femaleItem.orderCount : 0)
      })

      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'shadow' }
        },
        legend: {
          data: ['男性', '女性']
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'value',
          name: '订单数'
        },
        yAxis: {
          type: 'category',
          data: categories,
          axisLabel: { interval: 0 }
        },
        series: [
          {
            name: '男性',
            type: 'bar',
            stack: 'total',
            data: maleData,
            itemStyle: { color: '#5470c6' }
          },
          {
            name: '女性',
            type: 'bar',
            stack: 'total',
            data: femaleData,
            itemStyle: { color: '#ee6666' }
          }
        ]
      }

      chart.setOption(option)
      window.addEventListener('resize', () => chart.resize())
    },
    initCategoryAgeChart() {
      const chart = echarts.init(this.$refs.categoryAgeChart)

      const categories = [...new Set(this.categoryAgePreference.map(item => item.category))]
      const ageRanges = [...new Set(this.categoryAgePreference.map(item => item.ageRange))]

      const series = ageRanges.map(age => {
        const data = categories.map(category => {
          const item = this.categoryAgePreference.find(
            pref => pref.category === category && pref.ageRange === age
          )
          return item ? item.orderCount : 0
        })

        return {
          name: age,
          type: 'bar',
          stack: 'total',
          data: data
        }
      })

      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'shadow' }
        },
        legend: {
          data: ageRanges,
          type: 'scroll'
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'value',
          name: '订单数'
        },
        yAxis: {
          type: 'category',
          data: categories,
          axisLabel: { interval: 0 }
        },
        series: series
      }

      chart.setOption(option)
      window.addEventListener('resize', () => chart.resize())
    }
  }
}
</script>

<style scoped>.activity-metrics {
  padding: 20px;
  background-color: #f0f2f5;
  min-height: calc(100vh - 64px);
}
</style>
