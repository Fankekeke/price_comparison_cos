
<template>
  <div class="admin-home">
    <!-- 1. 核心经营概览 -->
    <a-row :gutter="15" style="margin-bottom: 15px">
      <a-col :span="6">
        <a-card hoverable :bordered="false" class="stat-card">
          <a-statistic title="GMV总销售额" :value="marketData.gmv" :precision="2" prefix="¥">
            <template slot="formatter">{{ formatNumber(marketData.gmv) }}</template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card hoverable :bordered="false" class="stat-card">
          <a-statistic title="客单价ARPU" :value="marketData.arpu" :precision="2" prefix="¥">
            <template slot="formatter">{{ formatNumber(marketData.arpu) }}</template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card hoverable :bordered="false" class="stat-card">
          <a-statistic title="实付优惠比" :value="marketData.discountRatio" :precision="2" suffix="%">
            <template slot="formatter">{{ marketData.discountRatio }}</template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card hoverable :bordered="false" class="stat-card">
          <a-statistic title="总订单数" :value="operationsData.returnFunnel.totalOrders">
            <template slot="formatter">{{ operationsData.returnFunnel.totalOrders }}</template>
          </a-statistic>
        </a-card>
      </a-col>
    </a-row>

    <!-- 热门品类Top5 -->
    <a-row :gutter="15" style="margin-bottom: 15px">
      <a-col :span="24">
        <a-card title="热门品类Top5" :bordered="false" hoverable>
          <apexchart v-if="!loading" type="bar" height="300" :options="categoryChartOptions" :series="categorySeries"></apexchart>
          <a-skeleton active v-if="loading" />
        </a-card>
      </a-col>
    </a-row>

    <!-- 2. 用户画像分析 -->
    <a-row :gutter="15" style="margin-bottom: 15px">
      <a-col :span="8">
        <a-card title="性别分布" :bordered="false" hoverable>
          <apexchart v-if="!loading" type="donut" height="280" :options="genderChartOptions" :series="genderSeries"></apexchart>
          <a-skeleton active v-if="loading" />
        </a-card>
      </a-col>
      <a-col :span="8">
        <a-card title="年龄分布" :bordered="false" hoverable>
          <apexchart v-if="!loading" type="pie" height="280" :options="ageChartOptions" :series="ageSeries"></apexchart>
          <a-skeleton active v-if="loading" />
        </a-card>
      </a-col>
      <a-col :span="8">
        <a-card title="城市等级分布" :bordered="false" hoverable>
          <apexchart v-if="!loading" type="pie" height="280" :options="cityLevelChartOptions" :series="cityLevelSeries"></apexchart>
          <a-skeleton active v-if="loading" />
        </a-card>
      </a-col>
    </a-row>

    <!-- 热门城市Top10 -->
    <a-row :gutter="15" style="margin-bottom: 15px">
      <a-col :span="24">
        <a-card title="热门城市Top10" :bordered="false" hoverable>
          <apexchart v-if="!loading" type="bar" height="300" :options="cityChartOptions" :series="citySeries"></apexchart>
          <a-skeleton active v-if="loading" />
        </a-card>
      </a-col>
    </a-row>

    <!-- 3. 运营与营销转化 -->
    <a-row :gutter="15" style="margin-bottom: 15px">
      <a-col :span="12">
        <a-card title="复购预警" :bordered="false" hoverable>
          <a-statistic title="预警用户数" :value="marketingData.repurchaseWarning.warningCount" style="margin-bottom: 20px">
            <template slot="suffix">人</template>
          </a-statistic>
          <a-divider />
          <p style="margin-bottom: 10px"><strong>复购周期阈值：</strong>{{ marketingData.repurchaseWarning.threshold }}天</p>
          <apexchart v-if="!loading" type="line" height="250" :options="repurchaseChartOptions" :series="repurchaseSeries"></apexchart>
          <a-skeleton active v-if="loading" />
        </a-card>
      </a-col>
      <a-col :span="12">
        <a-card title="渠道转化分析" :bordered="false" hoverable>
          <apexchart v-if="!loading" type="donut" height="300" :options="channelChartOptions" :series="channelSeries"></apexchart>
          <a-skeleton active v-if="loading" />
        </a-card>
      </a-col>
    </a-row>

    <!-- 4. 履约与售后监控 -->
    <a-row :gutter="15" style="margin-bottom: 15px">
      <a-col :span="4">
        <a-card title="退换货漏斗" :bordered="false" hoverable>
          <a-statistic title="总订单数" :value="operationsData.returnFunnel.totalOrders" style="margin-bottom: 15px" />
          <a-statistic title="退换货订单" :value="operationsData.returnFunnel.returnOrders" style="margin-bottom: 15px" />
          <a-statistic title="退换货率" :value="operationsData.returnFunnel.returnRate" suffix="%" :precision="2" />
        </a-card>
      </a-col>
      <a-col :span="10">
        <a-card title="售后原因排行" :bordered="false" hoverable>
          <apexchart v-if="!loading" type="bar" height="280" :options="returnReasonChartOptions" :series="returnReasonSeries"></apexchart>
          <a-skeleton active v-if="loading" />
        </a-card>
      </a-col>
      <a-col :span="10">
        <a-card title="物流时效监控" :bordered="false" hoverable>
          <apexchart v-if="!loading" type="bar" height="280" :options="logisticsChartOptions" :series="logisticsSeries"></apexchart>
          <a-skeleton active v-if="loading" />
        </a-card>
      </a-col>
    </a-row>

    <!-- 差评拦截Top10 -->
    <a-row :gutter="15">
      <a-col :span="24">
        <a-card title="差评拦截（差评率>10%的商品Top10）" :bordered="false" hoverable>
          <a-table
            :columns="negativeReviewColumns"
            :dataSource="operationsData.highNegativeReviewProducts"
            :pagination="false"
            :loading="loading"
            rowKey="productId"
          >
            <template slot="negativeReviewRate" slot-scope="text">
              <a-tag color="red">{{ (text * 100).toFixed(2) }}%</a-tag>
            </template>
          </a-table>
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script>export default {
  name: 'AdminHome',
  data () {
    return {
      loading: true,
      marketData: {
        gmv: 0,
        arpu: 0,
        discountRatio: 0,
        topCategories: []
      },
      customerData: {
        genderDistribution: {},
        ageDistribution: {},
        cityLevelDistribution: {},
        topCities: [],
        loyaltyDistribution: {}
      },
      marketingData: {
        repurchaseWarning: {
          warningCount: 0,
          threshold: 30,
          cycleDistribution: {}
        },
        channelAnalysis: []
      },
      operationsData: {
        returnFunnel: {
          totalOrders: 0,
          returnOrders: 0,
          returnRate: 0
        },
        topReturnReasons: [],
        logisticsPerformance: [],
        highNegativeReviewProducts: []
      },
      categorySeries: [],
      categoryChartOptions: {
        chart: {
          type: 'bar',
          height: 300
        },
        plotOptions: {
          bar: {
            horizontal: false,
            columnWidth: '55%'
          }
        },
        dataLabels: {
          enabled: false
        },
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
            text: '销售额（元）'
          }
        },
        fill: {
          opacity: 1
        },
        tooltip: {
          y: {
            formatter: function (val) {
              return '¥' + val.toFixed(2)
            }
          }
        }
      },
      genderSeries: [],
      genderChartOptions: {
        chart: {
          type: 'donut',
          height: 280
        },
        labels: ['男性', '女性'],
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
        }]
      },
      ageSeries: [],
      ageChartOptions: {
        chart: {
          type: 'pie',
          height: 280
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
        }]
      },
      cityLevelSeries: [],
      cityLevelChartOptions: {
        chart: {
          type: 'pie',
          height: 280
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
        }]
      },
      citySeries: [],
      cityChartOptions: {
        chart: {
          type: 'bar',
          height: 300
        },
        plotOptions: {
          bar: {
            horizontal: true
          }
        },
        dataLabels: {
          enabled: false
        },
        xaxis: {
          categories: []
        },
        tooltip: {
          y: {
            formatter: function (val) {
              return val + ' 单'
            }
          }
        }
      },
      repurchaseSeries: [],
      repurchaseChartOptions: {
        chart: {
          type: 'line',
          height: 250
        },
        stroke: {
          curve: 'smooth'
        },
        dataLabels: {
          enabled: false
        },
        xaxis: {
          title: {
            text: '复购周期（天）'
          }
        },
        yaxis: {
          title: {
            text: '用户数'
          }
        }
      },
      channelSeries: [],
      channelChartOptions: {
        chart: {
          type: 'donut',
          height: 300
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
        }]
      },
      returnReasonSeries: [],
      returnReasonChartOptions: {
        chart: {
          type: 'bar',
          height: 280
        },
        plotOptions: {
          bar: {
            horizontal: true
          }
        },
        dataLabels: {
          enabled: false
        },
        xaxis: {
          categories: []
        }
      },
      logisticsSeries: [],
      logisticsChartOptions: {
        chart: {
          type: 'bar',
          height: 280
        },
        plotOptions: {
          bar: {
            horizontal: false,
            columnWidth: '55%'
          }
        },
        dataLabels: {
          enabled: false
        },
        xaxis: {
          categories: []
        },
        yaxis: {
          title: {
            text: '平均时效（天）'
          }
        },
        tooltip: {
          y: {
            formatter: function (val) {
              return val.toFixed(2) + ' 天'
            }
          }
        }
      },
      negativeReviewColumns: [
        {
          title: '商品ID',
          dataIndex: 'productId',
          key: 'productId',
          width: 120
        },
        {
          title: '商品名称',
          dataIndex: 'productName',
          key: 'productName',
          width: 200
        },
        {
          title: '品牌',
          dataIndex: 'brand',
          key: 'brand',
          width: 120
        },
        {
          title: '差评率',
          dataIndex: 'negativeReviewRate',
          key: 'negativeReviewRate',
          scopedSlots: { customRender: 'negativeReviewRate' },
          width: 120
        }
      ]
    }
  },
  mounted () {
    this.queryAdminHome()
  },
  methods: {
    formatNumber (num) {
      return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',')
    },
    queryAdminHome () {
      this.loading = true
      this.$get('/business/user-purchase-behavior/queryHomeData').then((r) => {
        const data = r.data

        // 1. 核心经营概览
        this.marketData = data.marketAndSales || {}

        // 热门品类Top5图表
        if (this.marketData.topCategories && this.marketData.topCategories.length > 0) {
          this.categorySeries = [{
            name: '销售额',
            data: this.marketData.topCategories.map(item => item.totalSales)
          }]
          this.categoryChartOptions.xaxis.categories = this.marketData.topCategories.map(item => item.categoryName)
        }

        // 2. 用户画像分析
        this.customerData = data.customerInsights || {}

        // 性别分布
        if (this.customerData.genderDistribution) {
          this.genderSeries = [
            this.customerData.genderDistribution.M || 0,
            this.customerData.genderDistribution.F || 0
          ]
        }

        // 年龄分布
        if (this.customerData.ageDistribution) {
          const ageKeys = Object.keys(this.customerData.ageDistribution)
          this.ageSeries = ageKeys.map(key => this.customerData.ageDistribution[key])
          this.ageChartOptions.labels = ageKeys
        }

        // 城市等级分布
        if (this.customerData.cityLevelDistribution) {
          const cityLevelKeys = Object.keys(this.customerData.cityLevelDistribution)
          this.cityLevelSeries = cityLevelKeys.map(key => this.customerData.cityLevelDistribution[key])
          this.cityLevelChartOptions.labels = cityLevelKeys
        }

        // 热门城市Top10
        if (this.customerData.topCities && this.customerData.topCities.length > 0) {
          const cities = this.customerData.topCities.map(item => {
            const key = Object.keys(item)[0]
            return { name: key, value: item[key] }
          })
          this.citySeries = [{
            name: '订单数',
            data: cities.map(item => item.value)
          }]
          this.cityChartOptions.xaxis.categories = cities.map(item => item.name)
        }

        // 3. 运营与营销转化
        this.marketingData = data.marketingAndRetention || {}

        // 复购预警分布
        if (this.marketingData.repurchaseWarning && this.marketingData.repurchaseWarning.cycleDistribution) {
          const cycles = Object.keys(this.marketingData.repurchaseWarning.cycleDistribution).map(Number).sort((a, b) => a - b)
          this.repurchaseSeries = [{
            name: '用户数',
            data: cycles.map(cycle => this.marketingData.repurchaseWarning.cycleDistribution[cycle])
          }]
          this.repurchaseChartOptions.xaxis.categories = cycles
        }

        // 渠道转化分析
        if (this.marketingData.channelAnalysis && this.marketingData.channelAnalysis.length > 0) {
          this.channelSeries = this.marketingData.channelAnalysis.map(item => item.orderCount)
          this.channelChartOptions.labels = this.marketingData.channelAnalysis.map(item => item.channelName)
        }

        // 4. 履约与售后监控
        this.operationsData = data.operationsAndQuality || {}

        // 售后原因排行
        if (this.operationsData.topReturnReasons && this.operationsData.topReturnReasons.length > 0) {
          const reasons = this.operationsData.topReturnReasons.map(item => {
            const key = Object.keys(item)[0]
            return { name: key, value: item[key] }
          })
          this.returnReasonSeries = [{
            name: '数量',
            data: reasons.map(item => item.value)
          }]
          this.returnReasonChartOptions.xaxis.categories = reasons.map(item => item.name)
        }

        // 物流时效监控
        if (this.operationsData.logisticsPerformance && this.operationsData.logisticsPerformance.length > 0) {
          const validLogistics = this.operationsData.logisticsPerformance.filter(item => item.method !== '无需物流')
          this.logisticsSeries = [{
            name: '平均时效',
            data: validLogistics.map(item => item.avgDuration)
          }]
          this.logisticsChartOptions.xaxis.categories = validLogistics.map(item => item.method)
        }
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    }
  },
  beforeDestroy () {
    // 清理工作
  }
}
</script>

<style scoped lang="less">.admin-home {
  padding: 0;

  .stat-card {
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    transition: all 0.3s;

    &:hover {
      box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
      transform: translateY(-2px);
    }
  }
}
</style>
