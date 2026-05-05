<template>
  <div class="dashboard-container home">
    <!-- 钀ヤ笟鏁版嵁 -->
    <Overview :overviewData="overviewData" />
    <!-- end -->
    <!-- 璁㈠崟绠＄悊 -->
    <Orderview :orderviewData="orderviewData" />
    <!-- end -->
    <div class="homeMain">
      <!-- 鑿滃搧鎬昏 -->
      <CuisineStatistics :dishesData="dishesData" />
      <!-- end -->
      <!-- 濂楅鎬昏 -->
      <SetMealStatistics :setMealData="setMealData" />
      <!-- end -->
    </div>
    <!-- 璁㈠崟淇℃伅 -->
    <OrderList
      :order-statics="orderStatics"
      @getOrderListBy3Status="getOrderListBy3Status"
    />
    <!-- end -->
  </div>
</template>

<script lang="ts">
import { Component, Vue } from 'vue-property-decorator'
import {
  getBusinessData,
  getDataOverView, //钀ヤ笟鏁版嵁
  getOrderData, //璁㈠崟绠＄悊浠婃棩璁㈠崟
  getOverviewDishes, //鑿滃搧鎬昏
  getSetMealStatistics, //濂楅鎬昏
} from '@/api/index'
import { getOrderListBy } from '@/api/order'
import { addAdminRefreshListener } from '@/utils/adminRefresh'
// 缁勪欢
// 钀ヤ笟鏁版嵁
import Overview from './components/overview.vue'
// 璁㈠崟绠＄悊
import Orderview from './components/orderview.vue'
// 鑿滃搧鎬昏
import CuisineStatistics from './components/cuisineStatistics.vue'
// 濂楅鎬昏
import SetMealStatistics from './components/setMealStatistics.vue'
// 璁㈠崟鍒楄〃
import OrderList from './components/orderList.vue'
@Component({
  name: 'Dashboard',
  components: {
    Overview,
    Orderview,
    CuisineStatistics,
    SetMealStatistics,
    OrderList,
  },
})
export default class extends Vue {
  private removeRefreshListener: null | (() => void) = null
  private todayData = {} as any
  private overviewData = {}
  private orderviewData = {} as any
  private flag = 2
  private tateData = []
  private dishesData = {} as any
  private setMealData = {}
  private orderListData = []
  private counts = 0
  private page: number = 1
  private pageSize: number = 10
  private status = 2
  private orderStatics = {} as any

  created() {
    this.init()
  }

  mounted() {
    this.removeRefreshListener = addAdminRefreshListener(() => {
      this.init()
      this.getOrderListBy3Status()
    })
  }

  beforeDestroy() {
    if (this.removeRefreshListener) {
      this.removeRefreshListener()
      this.removeRefreshListener = null
    }
  }

  init() {
    this.$nextTick(() => {
      this.getBusinessData()
      this.getOrderStatisticsData()
      this.getOverStatisticsData()
      this.getSetMealStatisticsData()
    })
  }

  // 鑾峰彇钀ヤ笟鏁版嵁
  async getBusinessData() {
    const data = await getBusinessData()
    this.overviewData = data.data.data
  }

  // 鑾峰彇浠婃棩璁㈠崟
  async getOrderStatisticsData() {
    const data = await getOrderData()
    this.orderviewData = data.data.data
  }

  // 鑾峰彇鑿滃搧鎬昏鏁版嵁
  async getOverStatisticsData() {
    const data = await getOverviewDishes()
    this.dishesData = data.data.data
  }

  // 鑾峰彇濂楅鎬昏鏁版嵁
  async getSetMealStatisticsData() {
    const data = await getSetMealStatistics()
    this.setMealData = data.data.data
  }

  //鑾峰彇寰呭鐞嗭紝寰呮淳閫侊紝娲鹃€佷腑鏁伴噺
  getOrderListBy3Status() {
    getOrderListBy({})
      .then((res) => {
        if (res.data.code === 1) {
          this.orderStatics = res.data.data
        } else {
          this.$message.error(res.data.msg)
        }
      })
      .catch(() => {})
  }
}
</script>

<style lang="scss">
</style>
