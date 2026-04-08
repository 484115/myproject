<template>
  <div class="app-container">
    <el-card>
      <div slot="header">
        <span>康复进度管理</span>
      </div>

      <!-- 用户信息卡片列表 -->
      <el-row :gutter="40" justify="center">
        <el-col :span="24" v-for="user in userList" :key="user.id">
          <el-card shadow="hover" class="user-card">
            <div slot="header" class="card-header">
              <span>{{ user.name || '未设置' }}</span>
              <el-button
                style="float: right; padding: 3px 0"
                type="text"
                @click="toggleProgressView(user.id)"
              >
                {{ showProgress[user.id] ? '隐藏康复进度' : '查看康复进度' }}
              </el-button>
            </div>
            <div class="user-info">
              <el-row :gutter="20">
                <el-col :span="12">
                  <div class="info-item">
                    <span class="label">姓名：</span>
                    <span class="value">{{ user.name || '未设置' }}</span>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-item">
                    <span class="label">手机号：</span>
                    <span class="value">{{ user.phone || '未设置' }}</span>
                  </div>
                </el-col>
<!--                <el-col :span="24">-->
<!--                  <div class="info-item">-->
<!--                    <span class="label">患病ID：</span>-->
<!--                    <span class="value">{{ user.diseasedId || '未设置' }}</span>-->
<!--                  </div>-->
<!--                </el-col>-->
              </el-row>
            </div>
          </el-card>

          <!-- 康复进度部分 -->
          <el-collapse-transition>
            <div v-show="showProgress[user.id]">
              <el-card shadow="never" class="progress-card">
                <div slot="header">
                  <span>康复进度跟踪</span>
                  <el-button
                    style="float: right; padding: 3px 0"
                    type="text"
                    @click="showAddDialog(user.id)"
                  >
                    新增进度
                  </el-button>
                </div>

                <el-table :data="progressList[user.id] || []" border style="width: 100%">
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
                      <el-button size="mini" @click="handleEdit(scope.row, user.id)">编辑</el-button>
                      <el-button size="mini" type="danger" @click="handleDelete(scope.row.id, user.id)">删除</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </el-card>
            </div>
          </el-collapse-transition>
        </el-col>
      </el-row>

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
  getProgressByUserId,
  getProgressByUser,
  addProgress,
  updateProgress,
  deleteProgress,
} from '@/api/rehabProgress'
import userManage from '@/api/userManage'
import userApi from "@/api/userManage";
import {getPatientsByDoctorId,getTrainByDoctorId,getProcessByDoctorId,getUserByDoctorId} from "@/api/user"
import rehabilitationApi from "@/api/rehabilitationApi";
export default {
  data() {
    return {
      UserId:this.$store.state.user.userId,
      doctorId:null,
      userList: [],
      showProgress: {},
      progressList: {},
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
    this.getDoctorId();

  },
  methods: {
    async getDoctorId() {
      try {
        const response = await userApi.getUserById(this.UserId);
        this.doctorId = response.data.doctorId;
        console.log("dddddddddddd", response.data);
        console.log(this.doctorId);
        await this.fetchAllUsers();
      } catch (error) {
        console.error("Error fetching doctorId:", error);
      }
    },
    // async fetchAllUsers() {
    //   try {
    //     const response = await userManage.getUserList({pageNo: 1, pageSize: 10})
    //     this.userList = response.data.rows || []
    //   } catch (error) {
    //     console.error('获取用户列表失败:', error)
    //   }
    // },
    async fetchAllUsers() {
      try {
        console.log("doctorId", this.doctorId);
        if (this.doctorId == null) {
          const response = await getUserByDoctorId(this.UserId);
          this.userList = response.data;
          this.total = 10;
        } else {
          const response = await userManage.getUserList({pageNo: 1, pageSize: 30})
              this.userList = response.data.rows || []
        }
      } catch (error) {

      }
    },
    async fetchProgress(userId) {
      try {
        const response = await getProgressByUserId(userId)
        this.$set(this.progressList, userId, response.data)
      } catch (error) {
        console.error('获取康复进度失败:', error)
      }
    },
    toggleProgressView(userId) {
      this.$set(this.showProgress, userId, !this.showProgress[userId])
      if (this.showProgress[userId] && !this.progressList[userId]) {
        this.fetchProgress(userId)
      }
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')}`
    },
    getStatusType(status) {
      switch (status) {
        case '未开始':
          return 'info'
        case '进行中':
          return 'warning'
        case '已完成':
          return 'success'
        default:
          return ''
      }
    },
    showAddDialog(userId) {
      this.dialogTitle = '新增康复进度'
      this.isEdit = false
      this.progressForm = {
        id: null,
        userId,
        trackDate: '',
        status: '',
        description: ''
      }
      this.dialogVisible = true
    },
    handleEdit(row, userId) {
      this.dialogTitle = '编辑康复进度'
      this.isEdit = true
      this.progressForm = {
        id: row.id,
        userId,
        trackDate: this.formatDate(row.trackDate),
        status: row.status,
        description: row.description
      }
      this.dialogVisible = true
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
        this.fetchProgress(this.progressForm.userId)
      } catch (error) {
        console.error('提交康复进度失败:', error)
        this.$message.error('操作失败')
      }
    },
    handleDelete(id, userId) {
      this.$confirm('确认删除该康复进度记录吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await deleteProgress(id)
          this.$message.success('删除成功')
          this.fetchProgress(userId)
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

.user-card {
  margin: 40px auto;
  margin-bottom: 20px !important;
  min-height: 150px;
  width: 100%;
  max-width: 1080px;
  margin: 0 auto;
  border-radius: 8px;
  overflow: hidden;
}

.card-header {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}

.user-info {
  margin-top: 10px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 4px;
}

.info-item {
  margin-bottom: 10px;
}

.label {
  font-weight: bold;
  color: #606266;
}

.value {
  color: #303133;
}

.progress-card {
  margin-top: 20px;
}
</style>
