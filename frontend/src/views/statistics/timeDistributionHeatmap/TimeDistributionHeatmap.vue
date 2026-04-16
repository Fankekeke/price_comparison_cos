
<template>
  <div class="regional-analysis" style="width: 100%">
    <a-card title="地域消费分析报告" :bordered="false" style="margin-bottom: 16px;">
      <a-row :gutter="16">
        <a-col :span="6">
          <a-statistic title="总消费金额" :value="totalAmount" prefix="¥" :precision="2" />
        </a-col>
        <a-col :span="6">
          <a-statistic title="Top城市数量" :value="topCities.length" />
        </a-col>
      </a-row>
    </a-card>

    <a-row :gutter="16" style="margin-bottom: 16px;">
      <a-col :span="12">
        <a-card title="城市等级对比分析" :bordered="false">
          <apexchart
            type="bar"
            height="350"
            :options="cityLevelChartOptions"
            :series="cityLevelChartSeries"
          />
        </a-card>
      </a-col>
      <a-col :span="12">
        <a-card title="城市分类对比分析" :bordered="false">
          <apexchart
            type="bar"
            height="350"
            :options="cityCategoryChartOptions"
            :series="cityCategoryChartSeries"
          />
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="16" style="margin-bottom: 16px;">
      <a-col :span="24">
        <a-card title="Top 15 城市分析" :bordered="false">
          <apexchart
            type="bar"
            height="400"
            :options="topCitiesChartOptions"
            :series="topCitiesChartSeries"
          />
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="16" style="margin-bottom: 16px;">
      <a-col :span="12">
        <a-card title="城市等级品类偏好分析" :bordered="false">
          <apexchart
            type="heatmap"
            height="350"
            :options="cityLevelCategoryChartOptions"
            :series="cityLevelCategoryChartSeries"
          />
        </a-card>
      </a-col>
      <a-col :span="12">
        <a-card title="城市分类品类偏好分析" :bordered="false">
          <apexchart
            type="heatmap"
            height="350"
            :options="cityCategoryPreferenceChartOptions"
            :series="cityCategoryPreferenceChartSeries"
          />
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="16" style="margin-bottom: 16px;">
      <a-col :span="24">
        <a-card title="地域消费模式分析" :bordered="false">
          <a-tabs v-model="activePatternTab">
            <a-tab-pane
              v-for="pattern in consumptionPatterns"
              :key="pattern.cityLevel"
              :tab="pattern.cityLevel"
            >
              <a-row :gutter="16">
                <a-col :span="12">
                  <a-card title="购买渠道分布" size="small" style="margin-bottom: 16px;">
                    <apexchart
                      type="donut"
                      height="300"
                      :options="getChannelChartOptions(pattern.channelDistribution)"
                      :series="getChannelChartSeries(pattern.channelDistribution)"
                    />
                  </a-card>
                </a-col>
                <a-col :span="12">
                  <a-card title="支付方式分布" size="small" style="margin-bottom: 16px;">
                    <apexchart
                      type="donut"
                      height="300"
                      :options="getPaymentChartOptions(pattern.paymentDistribution)"
                      :series="getPaymentChartSeries(pattern.paymentDistribution)"
                    />
                  </a-card>
                </a-col>
              </a-row>
              <a-row :gutter="16">
                <a-col :span="8">
                  <a-card title="促销敏感度" size="small">
                    <apexchart
                      type="pie"
                      height="280"
                      :options="getPromotionChartOptions(pattern.promotionDistribution)"
                      :series="getPromotionChartSeries(pattern.promotionDistribution)"
                    />
                  </a-card>
                </a-col>
                <a-col :span="8">
                  <a-card title="消费时段分布" size="small">
                    <apexchart
                      type="bar"
                      height="280"
                      :options="getTimeSlotChartOptions(pattern.timeSlotDistribution)"
                      :series="getTimeSlotChartSeries(pattern.timeSlotDistribution)"
                    />
                  </a-card>
                </a-col>
                <a-col :span="8">
                  <a-card title="消费季节分布" size="small">
                    <apexchart
                      type="bar"
                      height="280"
                      :options="getSeasonChartOptions(pattern.seasonDistribution)"
                      :series="getSeasonChartSeries(pattern.seasonDistribution)"
                    />
                  </a-card>
                </a-col>
              </a-row>
            </a-tab-pane>
          </a-tabs>
        </a-card>
      </a-col>
    </a-row>

<!--    <a-row :gutter="16">-->
<!--      <a-col :span="24">-->
<!--        <a-card title="城市等级订单分布" :bordered="false">-->
<!--          <apexchart-->
<!--            type="pie"-->
<!--            height="350"-->
<!--            :options="cityLevelPieOptions"-->
<!--            :series="cityLevelPieSeries"-->
<!--          />-->
<!--        </a-card>-->
<!--      </a-col>-->
<!--    </a-row>-->
  </div>
</template>

<script>import VueApexCharts from 'vue-apexcharts'

export default {
  name: "TimeDistributionHeatmap",
  components: {
    apexchart: VueApexCharts
  },
  data() {
    return {
      totalOrders: 0,
      totalAmount: 0,
      cityLevelCount: 0,
      topCities: [],
      cityLevelStats: [],
      cityCategoryStats: [],
      cityLevelCategoryPreference: [],
      cityCategoryPreference: [],
      consumptionPatterns: [],
      cityLevelOrderCount: {},
      activePatternTab: '',

      cityLevelChartOptions: {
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
        stroke: {
          show: true,
          width: 2,
          colors: ['transparent']
        },
        xaxis: {
          categories: []
        },
        yaxis: {
          title: {
            text: '数值'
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
        colors: ['#5470c6', '#91cc75', '#fac858', '#ee6666']
      },
      cityLevelChartSeries: [],

      cityCategoryChartOptions: {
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
        stroke: {
          show: true,
          width: 2,
          colors: ['transparent']
        },
        xaxis: {
          categories: []
        },
        yaxis: {
          title: {
            text: '数值'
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
        colors: ['#73c0de', '#3ba272', '#fc8452', '#9a60b4']
      },
      cityCategoryChartSeries: [],

      topCitiesChartOptions: {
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
        colors: ['#5470c6']
      },
      topCitiesChartSeries: [],

      cityLevelCategoryChartOptions: {
        chart: {
          type: 'heatmap',
          toolbar: { show: false }
        },
        plotOptions: {
          heatmap: {
            shadeIntensity: 0.5,
            radius: 0,
            useFillColorAsStroke: true,
            colorScale: {
              ranges: [
                { from: 0, to: 50, name: '低', color: '#ffffff' },
                { from: 51, to: 100, name: '中', color: '#43a047' },
                { from: 101, to: 200, name: '高', color: '#1e88e5' },
                { from: 201, to: 1000, name: '极高', color: '#e53935' }
              ]
            }
          }
        },
        dataLabels: { enabled: true },
        stroke: {
          width: 1
        },
        xaxis: {
          type: 'category'
        }
      },
      cityLevelCategoryChartSeries: [],

      cityCategoryPreferenceChartOptions: {
        chart: {
          type: 'heatmap',
          toolbar: { show: false }
        },
        plotOptions: {
          heatmap: {
            shadeIntensity: 0.5,
            radius: 0,
            useFillColorAsStroke: true,
            colorScale: {
              ranges: [
                { from: 0, to: 50, name: '低', color: '#ffffff' },
                { from: 51, to: 100, name: '中', color: '#43a047' },
                { from: 101, to: 200, name: '高', color: '#1e88e5' },
                { from: 201, to: 1000, name: '极高', color: '#e53935' }
              ]
            }
          }
        },
        dataLabels: { enabled: true },
        stroke: {
          width: 1
        },
        xaxis: {
          type: 'category'
        }
      },
      cityCategoryPreferenceChartSeries: [],

      cityLevelPieOptions: {
        chart: {
          type: 'pie',
          toolbar: { show: false }
        },
        labels: [],
        responsive: [{
          breakpoint: 480,
          options: {
            chart: {
              width: 200
            },
            legend: {
              position: 'bottom'
            }
          }
        }],
        colors: ['#5470c6', '#91cc75', '#fac858', '#ee6666']
      },
      cityLevelPieSeries: []
    }
  },
  mounted() {
    this.queryData()
  },
  methods: {
    queryData() {
      this.$get(`/business/web/regional`).then((r) => {
        this.processData(r.data)
      })
    },
    processData(data) {
      const {
        topCitiesAnalysis,
        cityCategoryComparison,
        regionalCategoryPreference,
        regionalConsumptionPatterns
      } = data

      this.topCities = topCitiesAnalysis.topCities || []
      this.cityLevelOrderCount = topCitiesAnalysis.cityLevelOrderCount || {}
      this.cityCategoryStats = cityCategoryComparison.cityCategoryStats || []
      this.cityLevelCategoryPreference = regionalCategoryPreference.cityLevelCategoryPreference || []
      this.cityCategoryPreference = regionalCategoryPreference.cityCategoryPreference || []
      this.consumptionPatterns = regionalConsumptionPatterns.consumptionPatterns || []

      if (this.consumptionPatterns.length > 0) {
        this.activePatternTab = this.consumptionPatterns[0].cityLevel
      }

      this.calculateCityLevelStats()
      this.initCityLevelChart()
      this.initCityCategoryChart()
      this.initTopCitiesChart()
      this.initCityLevelCategoryChart()
      this.initCityCategoryPreferenceChart()
      this.initCityLevelPieChart()
    },
    calculateCityLevelStats() {
      const levelMap = {}
      this.topCities.forEach(city => {
        const level = this.getCityLevel(city.city)
        if (!levelMap[level]) {
          levelMap[level] = {
            cityLevel: level,
            orderCount: 0,
            purchaseQuantity: 0,
            totalAmount: 0,
            averagePrice: 0,
            averageQuantity: 0
          }
        }
        levelMap[level].orderCount += city.orderCount
        levelMap[level].purchaseQuantity += city.purchaseQuantity
        levelMap[level].totalAmount += city.totalAmount
      })

      Object.values(levelMap).forEach(item => {
        item.averagePrice = item.totalAmount / item.orderCount
        item.averageQuantity = item.purchaseQuantity / item.orderCount
      })

      this.cityLevelStats = Object.values(levelMap)
      this.totalOrders = Object.values(this.cityLevelOrderCount).reduce((sum, count) => sum + count, 0)
      this.totalAmount = this.cityCategoryStats.reduce((sum, item) => sum + item.totalAmount, 0)
      this.cityLevelCount = Object.keys(this.cityLevelOrderCount).length
    },
    getCityLevel(cityName) {
      const levelMap = {
        '北京': '一线城市',
        '上海': '一线城市',
        '广州': '一线城市',
        '深圳': '一线城市'
      }
      return levelMap[cityName] || '其他城市'
    },
    initCityLevelChart() {
      const categories = this.cityLevelStats.map(item => item.cityLevel)
      const orderCounts = this.cityLevelStats.map(item => item.orderCount)
      const amounts = this.cityLevelStats.map(item => item.totalAmount)
      const avgPrices = this.cityLevelStats.map(item => item.averagePrice)

      this.cityLevelChartOptions.xaxis.categories = categories
      this.cityLevelChartSeries = [
        {
          name: '订单数',
          data: orderCounts
        },
        {
          name: '总消费金额',
          data: amounts
        },
        {
          name: '客单价',
          data: avgPrices
        }
      ]
    },
    initCityCategoryChart() {
      const categories = this.cityCategoryStats.map(item => item.cityCategory)
      const orderCounts = this.cityCategoryStats.map(item => item.orderCount)
      const amounts = this.cityCategoryStats.map(item => item.totalAmount)
      const avgPrices = this.cityCategoryStats.map(item => item.averagePrice)
      const discountRatios = this.cityCategoryStats.map(item => item.discountRatio)
      const returnRates = this.cityCategoryStats.map(item => item.returnRate)

      this.cityCategoryChartOptions.xaxis.categories = categories
      this.cityCategoryChartSeries = [
        {
          name: '订单数',
          data: orderCounts
        },
        {
          name: '总消费金额',
          data: amounts
        },
        {
          name: '客单价',
          data: avgPrices
        },
        {
          name: '优惠比例(%)',
          data: discountRatios
        },
        {
          name: '退货率(%)',
          data: returnRates
        }
      ]
    },
    initTopCitiesChart() {
      const cities = this.topCities.map(item => item.city)
      const orderCounts = this.topCities.map(item => item.orderCount)
      const amounts = this.topCities.map(item => item.totalAmount)

      this.topCitiesChartOptions.xaxis.categories = cities
      this.topCitiesChartSeries = [
        {
          name: '订单数',
          data: orderCounts
        },
        {
          name: '总消费金额',
          data: amounts
        }
      ]
    },
    initCityLevelCategoryChart() {
      const categoryMap = {}
      this.cityLevelCategoryPreference.forEach(item => {
        if (!categoryMap[item.cityLevel]) {
          categoryMap[item.cityLevel] = {
            name: item.cityLevel,
            data: []
          }
        }
        categoryMap[item.cityLevel].data.push({
          x: item.category,
          y: item.orderCount
        })
      })

      this.cityLevelCategoryChartSeries = Object.values(categoryMap)
    },
    initCityCategoryPreferenceChart() {
      const categoryMap = {}
      this.cityCategoryPreference.forEach(item => {
        if (!categoryMap[item.cityCategory]) {
          categoryMap[item.cityCategory] = {
            name: item.cityCategory,
            data: []
          }
        }
        categoryMap[item.cityCategory].data.push({
          x: item.category,
          y: item.orderCount
        })
      })

      this.cityCategoryPreferenceChartSeries = Object.values(categoryMap)
    },
    initCityLevelPieChart() {
      const labels = Object.keys(this.cityLevelOrderCount)
      const series = Object.values(this.cityLevelOrderCount)

      this.cityLevelPieOptions.labels = labels
      this.cityLevelPieSeries = series
    },
    getChannelChartOptions(distribution) {
      return {
        chart: {
          type: 'donut',
          toolbar: { show: false }
        },
        labels: distribution.map(item => item.channel),
        responsive: [{
          breakpoint: 480,
          options: {
            chart: { width: 200 },
            legend: { position: 'bottom' }
          }
        }],
        tooltip: {
          y: {
            formatter: function(val) {
              return val + ' (' + val.toFixed(2) + '%)'
            }
          }
        }
      }
    },
    getChannelChartSeries(distribution) {
      return distribution.map(item => item.orderCount)
    },
    getPaymentChartOptions(distribution) {
      return {
        chart: {
          type: 'donut',
          toolbar: { show: false }
        },
        labels: distribution.map(item => item.paymentMethod),
        responsive: [{
          breakpoint: 480,
          options: {
            chart: { width: 200 },
            legend: { position: 'bottom' }
          }
        }],
        tooltip: {
          y: {
            formatter: function(val) {
              return val + ' (' + val.toFixed(2) + '%)'
            }
          }
        }
      }
    },
    getPaymentChartSeries(distribution) {
      return distribution.map(item => item.orderCount)
    },
    getPromotionChartOptions(distribution) {
      return {
        chart: {
          type: 'pie',
          toolbar: { show: false }
        },
        labels: distribution.map(item => item.isPromotion === '是' ? '参与促销' : '未参与促销'),
        responsive: [{
          breakpoint: 480,
          options: {
            chart: { width: 200 },
            legend: { position: 'bottom' }
          }
        }]
      }
    },
    getPromotionChartSeries(distribution) {
      return distribution.map(item => item.orderCount)
    },
    getTimeSlotChartOptions(distribution) {
      return {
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
        xaxis: {
          categories: distribution.map(item => item.timeSlot)
        },
        dataLabels: {
          enabled: true,
          formatter: function(val) {
            return val.toFixed(2) + '%'
          }
        }
      }
    },
    getTimeSlotChartSeries(distribution) {
      return [{
        name: '订单占比',
        data: distribution.map(item => item.percentage)
      }]
    },
    getSeasonChartOptions(distribution) {
      return {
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
        xaxis: {
          categories: distribution.map(item => item.season)
        },
        dataLabels: {
          enabled: true,
          formatter: function(val) {
            return val.toFixed(2) + '%'
          }
        }
      }
    },
    getSeasonChartSeries(distribution) {
      return [{
        name: '订单占比',
        data: distribution.map(item => item.percentage)
      }]
    }
  }
}
</script>

<style scoped>.regional-analysis {
  padding: 20px;
  background-color: #f0f2f5;
  min-height: calc(100vh - 64px);
}
</style>
