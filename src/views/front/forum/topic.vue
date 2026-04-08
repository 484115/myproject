<template>
  <div class="app-container forum-topic">
    <el-card>
      <div slot="header">
        <h2>{{ topic.title }}</h2>
        <div class="topic-meta">
          <span>作者: {{ topic.nickname }}</span>
          <span style="margin-left: 20px;">发布于: {{ formatTime(topic.createTime) }}</span>
          <span style="margin-left: 20px;">浏览: {{ topic.viewCount }}</span>
        </div>
      </div>

      <div class="topic-content" v-html="topic.content"></div>

      <div class="topic-actions" style="margin-top: 20px;">
        <el-button type="primary" size="small" @click="goReply">回复</el-button>
<!--        <el-button size="small" v-if="isAuthor" @click="editTopic">编辑</el-button>-->
<!--        <el-button size="small" type="danger" v-if="isAuthor" @click="deleteTopic">删除</el-button>-->
      </div>
    </el-card>

    <el-card style="margin-top: 20px;">
      <div slot="header">
        <span>回复 ({{ replies.length }})</span>
      </div>

      <div v-for="reply in replies" :key="reply.id" class="reply-item">
        <div class="reply-header">
          <span class="reply-author">{{ reply.nickname }}</span>
          <span class="reply-time">{{ formatTime(reply.createTime) }}</span>
        </div>
        <div class="reply-content" v-html="reply.content"></div>
      </div>

      <div class="reply-form" style="margin-top: 30px;">
        <el-input
          type="textarea"
          :rows="4"
          placeholder="发表你的回复"
          v-model="replyContent">
        </el-input>
        <el-button
          type="primary"
          style="margin-top: 10px;"
          @click="submitReply"
          :loading="replying"
        >
          发表回复
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script>
import { getTopicDetail, getRepliesByTopic, createReply } from '@/api/forum'
import { formatTime } from '@/utils'

export default {
  data() {
    return {
      topic: {
        id: this.$route.params.id,
        title: '',
        content: '',
        viewCount: 0,
        replyCount: 0,
        createTime: '',
        nickname: '',
        userId: null
      },
      replies: [],
      replyContent: '',
      replying: false,
      loading: false
    }
  },
  computed: {
    isAuthor() {
      // 假设从store获取当前用户ID
      const currentUserId = this.$store.getters.userId
      return currentUserId && currentUserId === this.topic.userId
    }
  },
  created() {
    this.fetchTopic()
    this.fetchReplies()
  },
  methods: {
    formatTime,
    fetchTopic() {
      this.loading = true
      getTopicDetail(this.topic.id).then(response => {
        this.topic = response.data || this.topic
      }).catch(error => {
        console.error('获取帖子详情失败:', error)
        this.$message.error('获取帖子详情失败')
      }).finally(() => {
        this.loading = false
      })
    },
    fetchReplies() {
      getRepliesByTopic(this.topic.id, {
        pageNum: 1,
        pageSize: 100 // 一次性获取所有回复
      }).then(response => {
        this.replies = response.data.records || []
      }).catch(error => {
        console.error('获取回复列表失败:', error)
      })
    },
    goReply() {
      const replyBox = document.querySelector('.reply-form textarea')
      replyBox.focus()
    },
    submitReply() {
      if (!this.replyContent.trim()) {
        this.$message.warning('回复内容不能为空')
        return
      }

      this.replying = true
      createReply(this.topic.id, {
        content: this.replyContent
      }).then(response => {
        this.$message.success('回复成功')
        this.replyContent = ''
        this.fetchReplies()
        this.fetchTopic() // 更新回复数
      }).catch(error => {
        console.error('回复失败:', error)
        this.$message.error('回复失败')
      }).finally(() => {
        this.replying = false
      })
    },
    editTopic() {
      this.$router.push(`/front/forum/layout/topic/${this.topic.id}/edit`)
    },
    deleteTopic() {
      this.$confirm('确定删除这个帖子吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 调用删除API
        this.$message.success('帖子已删除')
        this.$router.push('/front/forum/layout/index')
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.forum-topic {
  padding: 20px;
}

.topic-meta {
  color: #999;
  font-size: 14px;
  margin-top: 10px;
}

.topic-content {
  line-height: 1.6;
  padding: 10px 0;
}

.reply-item {
  padding: 15px 0;
  border-bottom: 1px solid #eee;
}

.reply-header {
  margin-bottom: 10px;
}

.reply-author {
  font-weight: bold;
}

.reply-time {
  color: #999;
  font-size: 12px;
  margin-left: 10px;
}

.reply-content {
  line-height: 1.6;
}
</style>
