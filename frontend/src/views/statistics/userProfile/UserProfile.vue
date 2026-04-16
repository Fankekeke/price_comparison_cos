
<template>
  <div class="user-profile" style="width: 100%">
    <a-card title="品类与品牌分析报告" :bordered="false" style="margin-bottom: 16px;">
      <a-row :gutter="16">
        <a-col :span="6">
          <a-statistic title="总订单数" :value="totalOrders" />
        </a-col>
        <a-col :span="6">
          <a-statistic title="总GMV" :value="totalGMV" prefix="¥" :precision="2" />
        </a-col>
        <a-col :span="6">
          <a-statistic title="品类数量" :value="categoryCount" />
        </a-col>
        <a-col :span="6">
          <a-statistic title="品牌数量" :value="brandCount" />
        </a-col>
      </a-row>
    </a-card>

    <a-row :gutter="16" style="margin-bottom: 16px;">
      <a-col :span="12">
        <a-card title="一级分类销售分析" :bordered="false">
          <apexchart
            type="bar"
            height="350"
            :options="categorySalesChartOptions"
            :series="categorySalesChartSeries"
          />
        </a-card>
      </a-col>
      <a-col :span="12">
        <a-card title="品类销售占比" :bordered="false">
          <apexchart
            type="pie"
            height="350"
            :options="categoryPieOptions"
            :series="categoryPieSeries"
          />
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="16" style="margin-bottom: 16px;">
      <a-col :span="24">
        <a-card title="二级分类销售分析" :bordered="false">
          <a-table
            :columns="level2Columns"
            :data-source="level2CategoryStats"
            :pagination="{ pageSize: 10 }"
            size="middle"
            bordered
          >
            <template slot="totalAmount" slot-scope="text">
              ¥{{ text.toFixed(2) }}
            </template>
            <template slot="averagePrice" slot-scope="text">
              ¥{{ text.toFixed(2) }}
            </template>
            <template slot="avgNegativeReviewRate" slot-scope="text">
              {{ (text * 100).toFixed(2) }}%
            </template>
          </a-table>
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="16" style="margin-bottom: 16px;">
      <a-col :span="12">
        <a-card title="Top 10 品牌贡献度分析" :bordered="false">
          <apexchart
            type="bar"
            height="400"
            :options="topBrandsChartOptions"
            :series="topBrandsChartSeries"
          />
        </a-card>
      </a-col>
      <a-col :span="12">
        <a-card title="品牌GMV贡献分布" :bordered="false">
          <apexchart
            type="donut"
            height="400"
            :options="brandContributionOptions"
            :series="brandContributionSeries"
          />
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="16" style="margin-bottom: 16px;">
      <a-col :span="24">
        <a-card title="高差评率品牌预警" :bordered="false">
          <a-alert
            message="以下品牌差评率超过10%，需要重点关注"
            type="warning"
            show-icon            style="margin-bottom: 16px;"
          />
          <a-table
            :columns="highNegativeReviewColumns"
            :data-source="highNegativeReviewBrands"
            :pagination="false"
            size="middle"
            bordered
          >
            <template slot="totalAmount" slot-scope="text">
              ¥{{ text.toFixed(2) }}
            </template>
            <template slot="averagePrice" slot-scope="text">
              ¥{{ text.toFixed(2) }}
            </template>
            <template slot="avgNegativeReviewRate" slot-scope="text">
              <a-tag color="red">{{ (text * 100).toFixed(2) }}%</a-tag>
            </template>
            <template slot="returnRate" slot-scope="text">
              {{ text.toFixed(2) }}%
            </template>
          </a-table>
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="16">
      <a-col :span="24">
        <a-card title="品类洞察与建议" :bordered="false">
          <a-row :gutter="16">
            <a-col
              :span="6"
              v-for="(insight, index) in insights"
              :key="index"              style="margin-bottom: 16px;"
            >
              <a-card size="small" :title="insight.categoryName" style="height: 380px; overflow-y: auto;">
                <p><strong>订单数:</strong> {{ insight.orderCount }}</p>
                <p><strong>总金额:</strong> ¥{{ insight.totalAmount.toFixed(2) }}</p>
                <p><strong>客单价:</strong> ¥{{ insight.averagePrice.toFixed(2) }}</p>
                <p><strong>差评率:</strong>
                  <a-tag :color="insight.avgNegativeReviewRate > 0.1 ? 'red' : 'green'">
                    {{ (insight.avgNegativeReviewRate * 100).toFixed(2) }}%
                  </a-tag>
                </p>
                <a-divider />
                <div v-for="(suggestion, idx) in insight.suggestions" :key="idx">
                  <a-alert
                    :message="suggestion"
                    type="info"
                    show-icon                    style="margin-bottom: 8px;"
                  />
                </div>
              </a-card>
            </a-col>
          </a-row>
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script>import VueApexCharts from 'vue-apexcharts'

export default {
  name: "UserProfile",
  components: {
    apexchart: VueApexCharts
  },
  data() {
    return {
      totalOrders: 0,
      totalGMV: 0,
      categoryCount: 0,
      brandCount: 0,
      categoryStats: [],
      level2CategoryStats: [],
      brandStats: [],
      topBrands: [],
      highNegativeReviewBrands: [],
      insights: [],

      categorySalesChartOptions: {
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
            text: '消费金额 (¥)'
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
        },
        colors: ['#5470c6']
      },
      categorySalesChartSeries: [],

      categoryPieOptions: {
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
        colors: ['#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de', '#3ba272', '#fc8452', '#9a60b4']
      },
      categoryPieSeries: [],

      topBrandsChartOptions: {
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
            text: '消费金额 (¥)'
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
        },
        colors: ['#91cc75']
      },
      topBrandsChartSeries: [],

      brandContributionOptions: {
        chart: {
          type: 'donut',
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
        tooltip: {
          y: {
            formatter: function (val) {
              return val.toFixed(2) + '%'
            }
          }
        },
        colors: ['#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de', '#3ba272', '#fc8452', '#9a60b4', '#ea7ccc', '#5470c6']
      },
      brandContributionSeries: [],

      level2Columns: [
        {
          title: '一级分类',
          dataIndex: 'categoryLv1',
          key: 'categoryLv1',
          width: 120
        },
        {
          title: '二级分类',
          dataIndex: 'categoryLv2',
          key: 'categoryLv2',
          width: 120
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
        },
        {
          title: '平均购买数量',
          dataIndex: 'averageQuantity',
          key: 'averageQuantity',
          width: 120
        },
        {
          title: '差评率',
          dataIndex: 'avgNegativeReviewRate',
          key: 'avgNegativeReviewRate',
          width: 100,
          scopedSlots: { customRender: 'avgNegativeReviewRate' },
          sorter: (a, b) => a.avgNegativeReviewRate - b.avgNegativeReviewRate
        }
      ],

      highNegativeReviewColumns: [
        {
          title: '品牌名称',
          dataIndex: 'brandName',
          key: 'brandName',
          width: 150
        },
        {
          title: '订单数',
          dataIndex: 'orderCount',
          key: 'orderCount',
          width: 100
        },
        {
          title: 'GMV贡献',
          dataIndex: 'gmvContribution',
          key: 'gmvContribution',
          width: 120,
          customRender: (text) => (text * 100).toFixed(2) + '%'
        },
        {
          title: '总消费金额',
          dataIndex: 'totalAmount',
          key: 'totalAmount',
          width: 150,
          scopedSlots: { customRender: 'totalAmount' }
        },
        {
          title: '客单价',
          dataIndex: 'averagePrice',
          key: 'averagePrice',
          width: 120,
          scopedSlots: { customRender: 'averagePrice' }
        },
        {
          title: '购买数量',
          dataIndex: 'purchaseQuantity',
          key: 'purchaseQuantity',
          width: 100
        },
        {
          title: '平均购买数量',
          dataIndex: 'averageQuantity',
          key: 'averageQuantity',
          width: 120
        },
        {
          title: '差评率',
          dataIndex: 'avgNegativeReviewRate',
          key: 'avgNegativeReviewRate',
          width: 100,
          scopedSlots: { customRender: 'avgNegativeReviewRate' }
        },
        {
          title: '退货率',
          dataIndex: 'returnRate',
          key: 'returnRate',
          width: 100,
          scopedSlots: { customRender: 'returnRate' }
        },
        {
          title: '优惠金额',
          dataIndex: 'totalDiscount',
          key: 'totalDiscount',
          width: 120,
          customRender: (text) => '¥' + text.toFixed(2)
        }
      ]
    }
  },
  mounted() {
    this.queryData()
  },
  methods: {
    queryData() {
      this.$get(`/business/web/category-brand`).then((r) => {
        this.processData(r.data)
      })
    },
    processData(data) {
      const {
        categorySalesAnalysis,
        categoryLevel2Analysis,
        brandContributionAnalysis,
        categoryInsights
      } = data

      this.totalOrders = categorySalesAnalysis.totalOrders || 0
      this.totalGMV = categorySalesAnalysis.totalGMV || 0
      this.categoryStats = categorySalesAnalysis.categoryStats || []
      this.level2CategoryStats = categoryLevel2Analysis.level2CategoryStats || []
      this.brandStats = brandContributionAnalysis.brandStats || []
      this.topBrands = brandContributionAnalysis.topBrands || []
      this.highNegativeReviewBrands = brandContributionAnalysis.highNegativeReviewBrands || []
      this.insights = categoryInsights.insights || []

      this.categoryCount = this.categoryStats.length
      this.brandCount = this.brandStats.length

      this.initCategorySalesChart()
      this.initCategoryPieChart()
      this.initTopBrandsChart()
      this.initBrandContributionChart()
    },
    initCategorySalesChart() {
      const categories = this.categoryStats.map(item => item.categoryName)
      const amounts = this.categoryStats.map(item => item.totalAmount)

      this.categorySalesChartOptions = {
        ...this.categorySalesChartOptions,
        xaxis: {
          ...this.categorySalesChartOptions.xaxis,
          categories: categories
        }
      }
      this.categorySalesChartSeries = [
        {
          name: '总消费金额',
          data: amounts
        }
      ]
    },
    initCategoryPieChart() {
      const labels = this.categoryStats.map(item => item.categoryName)
      const series = this.categoryStats.map(item => item.totalAmount)

      this.categoryPieOptions = {
        ...this.categoryPieOptions,
        labels: labels
      }
      this.categoryPieSeries = series
    },
    initTopBrandsChart() {
      const brands = this.topBrands.map(item => item.brandName)
      const amounts = this.topBrands.map(item => item.totalAmount)

      this.topBrandsChartOptions = {
        ...this.topBrandsChartOptions,
        xaxis: {
          ...this.topBrandsChartOptions.xaxis,
          categories: brands
        }
      }
      this.topBrandsChartSeries = [
        {
          name: '总消费金额',
          data: amounts
        }
      ]
    },
    initBrandContributionChart() {
      const brands = this.topBrands.map(item => item.brandName)
      const contributions = this.topBrands.map(item => item.gmvContribution * 100)

      this.brandContributionOptions = {
        ...this.brandContributionOptions,
        labels: brands
      }
      this.brandContributionSeries = contributions
    }
  }
}
</script>

<style scoped>.user-profile {
  padding: 20px;
  background-color: #f0f2f5;
  min-height: calc(100vh - 64px);
}
</style>
