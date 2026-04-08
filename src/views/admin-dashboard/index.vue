<template>
  <div class="workbench-container">

    <h1 >工作台</h1>
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <div slot="header">用户年龄分布</div>
          <div ref="ageChart" style="height: 300px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <div slot="header">康复状态统计</div>
          <div ref="recoveryChart" style="height: 300px;"></div>
        </el-card>
      </el-col>
      <el-col :span="24">
        <el-card>
          <div slot="header">体重区间分布</div>
          <div ref="weightChart" style="height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import { getAgeStatistics, getRecoveryStatistics, getWeightStatistics } from '@/api/userManage'

export default {
  data() {
    return {
      ageData: [],
      recoveryData: [],
      weightData: [],
      ageChart: null,
      recoveryChart: null,
      weightChart: null
    }
  },
  created() {
    this.fetchStatistics()
  },
  mounted() {
    console.log('体重数据', this.weightData)
    // 在mounted中初始化图表，确保DOM已经渲染
    this.initCharts()
  },
  beforeDestroy() {
    // 组件销毁前销毁图表实例，防止内存泄漏
    if (this.ageChart) {
      this.ageChart.dispose()
    }
    if (this.recoveryChart) {
      this.recoveryChart.dispose()
    }
    if (this.weightChart) {
      this.weightChart.dispose()
    }
  },
  methods: {
    async fetchStatistics() {
      try {
        const ageResponse = await getAgeStatistics()
        const recoveryResponse = await getRecoveryStatistics()
        const weightResponse = await getWeightStatistics()
        console.log('体重数据数据', weightResponse.data)
        this.ageData = ageResponse.data
        this.recoveryData = recoveryResponse.data
        this.weightData = weightResponse.data

        // 数据获取后重新渲染图表
        this.initCharts()
      } catch (error) {
        console.error('获取统计数据失败:', error)
      }
    },
    initCharts() {
      // 如果图表实例已经存在，先销毁
      if (this.ageChart) {
        this.ageChart.dispose()
      }
      if (this.recoveryChart) {
        this.recoveryChart.dispose()
      }
      if (this.weightChart) {
        this.weightChart.dispose()
      }

      // 初始化新图表实例
      this.initAgeChart()
      this.initRecoveryChart()
      this.initWeightChart()
    },
    initAgeChart() {
      this.ageChart = echarts.init(this.$refs.ageChart)
      const options = {
        title: {
          text: '用户年龄分布',
          left: 'center'
        },
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        xAxis: {
          type: 'category',
          data: Object.keys(this.ageData),
          axisLabel: {
            rotate: 45
          }
        },
        yAxis: {
          type: 'value',
          name: '人数'
        },
        series: [
          {
            name: '人数',
            data: Object.values(this.ageData),
            type: 'bar',
            itemStyle: {
              color: '#3398DB',
              barBorderRadius: 5,
              shadowBlur: 5,
              shadowOffsetX: 2,
              shadowOffsetY: 2,
              shadowColor: 'rgba(0, 0, 0, 0.3)'
            }
          }
        ]
      }
      this.ageChart.setOption(options)

      // 窗口大小改变时重新调整图表大小
      window.addEventListener('resize', () => {
        this.ageChart.resize()
      })
    },
    initRecoveryChart() {
      this.recoveryChart = echarts.init(this.$refs.recoveryChart)
      const options = {
        title: {
          text: '康复状态统计',
          left: 'center'
        },
        tooltip: {
          trigger: 'item'
        },
        legend: {
          orient: 'vertical',
          left: 'left'
        },
        series: [
          {
            name: '康复状态',
            type: 'pie',
            radius: '50%',
            data: Object.entries(this.recoveryData).map(([key, value]) => ({
              name: key,
              value: value
            })),
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            },
            itemStyle: {
              borderRadius: 5,
              borderColor: '#fff',
              borderWidth: 2
            }
          }
        ]
      }
      this.recoveryChart.setOption(options)

      window.addEventListener('resize', () => {
        this.recoveryChart.resize()
      })
    },
    initWeightChart() {
      this.weightChart = echarts.init(this.$refs.weightChart)
      const options = {
        title: {
          text: '体重区间分布',
          left: 'center'
        },
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'cross',
            label: {
              backgroundColor: '#6a7985'
            }
          }
        },
        xAxis: {
          type: 'category',
          data: Object.keys(this.weightData),
          axisLabel: {
            rotate: 45
          }
        },
        yAxis: {
          type: 'value',
          name: '人数'
        },
        series: [
          {
            name: '人数',
            data: Object.values(this.weightData),
            type: 'line',
            smooth: true,
            lineStyle: {
              width: 3,
              color: '#00bfff'
            },
            symbol: 'circle',
            symbolSize: 8,
            itemStyle: {
              color: '#00bfff',
              borderColor: '#fff',
              borderWidth: 2
            },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                {
                  offset: 0,
                  color: 'rgba(0, 191, 255, 0.3)'
                },
                {
                  offset: 1,
                  color: 'rgba(0, 191, 255, 0.1)'
                }
              ])
            }
          }
        ]
      }
      this.weightChart.setOption(options)

      window.addEventListener('resize', () => {
        this.weightChart.resize()
      })
    }
  }
}
</script>

<style scoped>
.workbench-container h1{
  font-size: 30px;
  color: #20a0ff;
  margin-top:0;
  margin-bottom: 0;
}
.workbench-container {
  padding: 20px;
}
</style>
