<template>
  <div class="app-container forum-category">

    <el-card>
      <div slot="header" class="clearfix">
        <el-button
          type="primary"
          size="small"
          style="float: right;"
          @click="goCreate"
        >
          发布新帖
        </el-button>
        <h2>{{ category.name }}</h2>
        <p>{{ category.description }}</p>
      </div>

      <el-table :data="topics" style="width: 100%" v-loading="loading">
        <el-table-column prop="title" label="标题" width="400">
          <template slot-scope="scope">
            <router-link :to="`/front/forum/layout/topic/${scope.row.id}`">{{ scope.row.title }}</router-link>
          </template>
        </el-table-column>
        <el-table-column prop="nickname" label="作者" width="120" />
        <el-table-column prop="replyCount" label="回复/查看" width="120">
          <template slot-scope="scope">
            {{ scope.row.replyCount }} / {{ scope.row.viewCount }}
          </template>
        </el-table-column>
        <el-table-column prop="lastReplyTime" label="最后回复" width="180">
          <template slot-scope="scope">
            {{ formatTime(scope.row.lastReplyTime) }}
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
import { getCategories, getTopicsByCategory } from '@/api/forum'
import { formatTime } from '@/utils'

export default {
  data() {
    return {
      category: {
        id: this.$route.params.id,
        name: '',
        description: ''
      },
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
    this.fetchCategory()
    this.fetchTopics()
  },
  methods: {
    formatTime,
    fetchCategory() {
      getCategories().then(response => {
        const categories = response.data || []
        const found = categories.find(c => c.id == this.category.id)
        if (found) {
          this.category = found
        }
      }).catch(error => {
        console.error('获取板块信息失败:', error)
      })
    },
    fetchTopics() {
      this.loading = true
      getTopicsByCategory(this.category.id, {
        pageNum: this.page.pageNum,
        pageSize: this.page.pageSize
      }).then(response => {
        this.topics = response.data.records || []
        this.page.total = response.data.total || 0
      }).catch(error => {
        console.error('获取帖子列表失败:', error)
      }).finally(() => {
        this.loading = false
      })
    },
    goCreate() {
      this.$router.push('/front/forum/layout/create')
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
