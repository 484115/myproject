<template>
  <div class="app-container forum-container">
    <el-card>
      <div slot="header" class="clearfix">
        <span>论坛板块</span>
      </div>

      <el-row :gutter="20">
        <el-col
          v-for="category in categories"
          :key="category.id"
          :span="8"
          style="margin-bottom: 20px;"
        >
          <el-card shadow="hover" @click.native="goCategory(category.id)">
            <div slot="header">
              <span>{{ category.name }}</span>
              <el-tag size="mini" style="float: right;">{{ category.topicCount || 0 }} 主题</el-tag>
            </div>
            <div>{{ category.description }}</div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <el-card style="margin-top: 20px;">
      <div slot="header" class="clearfix">
        <span>最新帖子</span>
      </div>
      <el-table :data="latestTopics" style="width: 100%" v-loading="loading">
        <el-table-column prop="title" label="标题">
          <template slot-scope="scope">
            <router-link :to="`/front/forum/layout/topic/${scope.row.id}`">{{ scope.row.title }}</router-link>
          </template>
        </el-table-column>
        <el-table-column prop="nickname" label="作者" width="120" />
        <el-table-column prop="replyCount" label="回复" width="80" />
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
import { getCategories, getLatestTopics ,getMyTopics} from '@/api/forum'
import { formatTime } from '@/utils'

export default {
  data() {
    return {
      categories: [],
      latestTopics: [],
      loading: false,
      page: {
        pageNum: 1,
        pageSize: 10,
        total: 0
      }
    }
  },
  created() {
    this.fetchCategories()
    this.fetchLatestTopics()
  },
  methods: {
    formatTime,
    fetchCategories() {
      getCategories().then(response => {
        this.categories = response.data || []
      }).catch(error => {
        console.error('获取板块失败:', error)
      })
    },
    fetchLatestTopics() {
      this.loading = true
      getMyTopics({
        pageNum: this.page.pageNum,
        pageSize: this.page.pageSize
      }).then(response => {
        this.latestTopics = response.data.records || []
        this.page.total = response.data.total || 0
      }).catch(error => {
        console.error('获取最新帖子失败:', error)
      }).finally(() => {
        this.loading = false
      })
    },
    goCategory(id) {
      console.log("Navigating to category with ID:", id);
      this.$router.push(`/front/forum/layout/category/${id}`)
    },
    handleSizeChange(val) {
      this.page.pageSize = val
      this.fetchLatestTopics()
    },
    handleCurrentChange(val) {
      this.page.pageNum = val
      this.fetchLatestTopics()
    }
  }
}
</script>

<style scoped>
.forum-container {
  padding: 20px;
}
</style>
