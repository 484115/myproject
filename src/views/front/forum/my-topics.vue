<template>

  <div class="app-container forum-my-topics">

    <el-card>
      <div slot="header" class="clearfix">
        <span>我的帖子</span>
      </div>

      <el-table :data="topics" style="width: 100%" v-loading="loading">
        <el-table-column prop="title" label="标题">
          <template slot-scope="scope">
            <router-link :to="`/front/forum/layout/topic/${scope.row.id}`">{{ scope.row.title }}</router-link>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="板块" width="120" />
        <el-table-column prop="replyCount" label="回复" width="80" />
        <el-table-column prop="viewCount" label="浏览" width="80" />
        <el-table-column prop="createTime" label="发布时间" width="180">
          <template slot-scope="scope">
            {{ formatTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template slot-scope="scope">

            <el-button size="mini" type="danger" @click="deleteTopic(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        style="margin-top: 20px;"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="page.pageNum"
        :page-sizes="[10, 20, 30, 50]"
        :page-size="page.pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="page.total">
      </el-pagination>
    </el-card>
  </div>
</template>

<script>
import { getLatestTopics,deleteTopics } from '@/api/forum'
import { formatTime } from '@/utils'

export default {
  data() {
    return {
      topics: [],
      loading: false,
      page: {
        pageNum: 1,
        pageSize: 10,
        total: 0
      }
    }
  },
  created() {
    this.fetchTopics()
  },
  methods: {
    formatTime,
    fetchTopics() {
      this.loading = true
      // 假设API支持按用户ID筛选
      //const currentUserId = this.$store.getters.userId
      const currentUserId =1
      console.log('当前用户ID:', currentUserId)
      getLatestTopics({
        pageNum: this.page.pageNum,
        pageSize: this.page.pageSize,
        userId: currentUserId
      }).then(response => {
        console.log('API返回数据:', response)  // 检查数据结构
        this.topics = response.data.records || []
        this.page.total = response.data.total || 0
      }).catch(error => {
        console.error('获取我的帖子失败:', error)
      }).finally(() => {
        this.loading = false
      })
    },

    deleteTopic(topic) {
      this.$confirm(`确定删除帖子 "${topic.title}"?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await deleteTopics(topic.id)
          this.$message.success('删除成功')
          this.fetchTopics() // 刷新帖子列表
        } catch (error) {
          this.$message.error('删除失败: ' + (error.response?.data?.message || error.message))
        }
      }).catch(() => {
        // 用户点击取消
      })
    },
    handleSizeChange(val) {
      this.page.pageSize = val
      this.fetchTopics()
    },
    handleCurrentChange(val) {
      this.page.pageNum = val
      this.fetchTopics()
    }
  }
}
</script>

<style scoped>
.forum-my-topics {
  padding: 20px;
}
</style>
