<template>
  <div class="app-container">
    <el-card>
      <div slot="header">
        <span>康复进度跟踪</span>
        <el-button style="float: right; padding: 3px 0" type="text" @click="showAddDialog">新增进度</el-button>
      </div>

      <el-table :data="progressList" border style="width: 100%">
        <el-table-column prop="trackDate" label="跟踪日期" width="180">
          <template slot-scope="scope">
            {{ formatDate(scope.row.trackDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="进度描述" />
        <el-table-column label="操作" width="180">
          <template slot-scope="scope">
            <el-button size="mini" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="mini" type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 新增/编辑对话框 -->
      <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="50%">
        <el-form :model="progressForm" label-width="100px">
          <el-form-item label="跟踪日期">
            <el-date-picker
              v-model="progressForm.trackDate"
              type="date"
              placeholder="选择日期"
              value-format="yyyy-MM-dd"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="进度状态">
            <el-select v-model="progressForm.status" placeholder="请选择状态" style="width: 100%">
              <el-option label="未开始" value="未开始" />
              <el-option label="进行中" value="进行中" />
              <el-option label="已完成" value="已完成" />
            </el-select>
          </el-form-item>
          <el-form-item label="进度描述">
            <el-input v-model="progressForm.description" type="textarea" :rows="4" />
          </el-form-item>
        </el-form>
        <span slot="footer" class="dialog-footer">
          <el-button @click="dialogVisible = false">取 消</el-button>
          <el-button type="primary" @click="submitForm">确 定</el-button>
        </span>
      </el-dialog>
    </el-card>
  </div>
</template>

<script>
import {
  getProgressByUser,
  addProgress,
  updateProgress,
  deleteProgress
} from '@/api/rehabProgress'

export default {
  data() {
    return {
      userId: this.$store.getters.userId, // 假设从store获取当前用户ID
      progressList: [],
      dialogVisible: false,
      dialogTitle: '新增康复进度',
      progressForm: {
        id: null,
        userId: null,
        trackDate: '',
        status: '',
        description: ''
      },
      isEdit: false
    }
  },
  created() {
    this.fetchProgress()
  },
  methods: {
    async fetchProgress() {
      try {
        const response = await getProgressByUser()

        this.progressList = response.data


      } catch (error) {
        console.error('获取康复进度失败:', error)
      }
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')}`
    },
    getStatusType(status) {
      switch (status) {
        case '未开始': return 'info'
        case '进行中': return 'warning'
        case '已完成': return 'success'
        default: return ''
      }
    },
    showAddDialog() {
      this.dialogTitle = '新增康复进度'
      this.isEdit = false
      this.resetForm()
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.dialogTitle = '编辑康复进度'
      this.isEdit = true
      this.progressForm = {
        id: row.id,
        userId: row.userId,
        trackDate: this.formatDate(row.trackDate),
        status: row.status,
        description: row.description
      }
      this.dialogVisible = true
    },
    resetForm() {
      this.progressForm = {
        id: null,
        userId: this.userId,
        trackDate: '',
        status: '',
        description: ''
      }
    },
    async submitForm() {
      try {
        if (this.isEdit) {
          await updateProgress(this.progressForm)
          this.$message.success('更新康复进度成功')
        } else {
          await addProgress(this.progressForm)
          this.$message.success('新增康复进度成功')
        }
        this.dialogVisible = false
        this.fetchProgress()
      } catch (error) {
        console.error('提交康复进度失败:', error)
        this.$message.error('操作失败')
      }
    },
    handleDelete(id) {
      this.$confirm('确认删除该康复进度记录吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await deleteProgress(id)
          this.$message.success('删除成功')
          this.fetchProgress()
        } catch (error) {
          console.error('删除康复进度失败:', error)
          this.$message.error('删除失败')
        }
      }).catch(() => {
        this.$message.info('已取消删除')
      })
    }
  }
}
</script>

<style scoped>
.app-container {
  padding: 20px;
}
/* 很美观的CSS卡片 */
.el-card {
  width: 80%;
  margin: 20px auto;
  border-radius: 20px;
  box-shadow: 0 0 10px rgba(0, 0, 0, 0.3);
  overflow: hidden;
}

/* 很美观的CSS表格 */
.el-table {
  width: 100%;
  border-collapse: collapse;
}
</style>
