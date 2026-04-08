<template>
  <div class="app-container forum-create">
    <el-card>
      <div slot="header">
        <h2>发布新帖</h2>
      </div>

      <el-form :model="form" :rules="rules" ref="form">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题"></el-input>
        </el-form-item>

        <el-form-item label="板块" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择板块">
            <el-option
              v-for="item in categories"
              :key="item.id"
              :label="item.name"
              :value="item.id">
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="内容" prop="content">
          <el-input
            type="textarea"
            :rows="8"
            v-model="form.content"
            placeholder="请输入帖子内容"
            resize="none"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="submitForm" :loading="submitting">发布</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { getCategories, createTopic } from '@/api/forum'

export default {
  name: 'ForumCreate',
  data() {
    return {
      form: {
        title: '',
        categoryId: '',
        content: ''
      },
      categories: [],
      submitting: false,
      rules: {
        title: [
          { required: true, message: '请输入标题', trigger: 'blur' },
          { min: 5, max: 100, message: '长度在 5 到 100 个字符', trigger: 'blur' }
        ],
        categoryId: [
          { required: true, message: '请选择板块', trigger: 'change' }
        ],
        content: [
          { required: true, message: '请输入内容', trigger: 'blur' },
          { min: 10, message: '内容长度至少10个字符', trigger: 'blur' }
        ]
      }
    }
  },
  created() {
    this.fetchCategories()
  },
  methods: {
    fetchCategories() {
      getCategories().then(response => {
        this.categories = response.data || []
      }).catch(error => {
        console.error('获取板块列表失败:', error)
      })
    },
    submitForm() {
      this.$refs.form.validate(valid => {
        if (valid) {
          this.submitting = true
          createTopic(this.form).then(response => {
            console.log('发布成功:', response.data)
            this.$message.success('帖子发布成功')
            this.$router.push(`/front/forum/layout/topic/${response.data}`)
            // this.$router.push(`/forum/topic/${1}`)
          }).catch(error => {
            console.error('发布帖子失败:', error)
            this.$message.error('发布失败')
          }).finally(() => {
            this.submitting = false
          })
        }
      })
    },
    resetForm() {
      this.$refs.form.resetFields()
    }
  }
}
</script>

<style scoped>
.forum-create {
  padding: 20px;
}

.el-textarea /deep/ .el-textarea__inner {
  min-height: 200px !important;
  font-family: inherit;
  line-height: 1.5;
}
</style>
