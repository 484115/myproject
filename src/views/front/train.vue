<template>
  <div style="width: 1500px">

    <el-card>

      <el-table :data="trainingList" stripe style="width: 100%">
        <el-table-column prop="id" label="指导ID" width="100"></el-table-column>
        <el-table-column prop="trainingContent" label="训练内容"></el-table-column>
        <el-table-column prop="doctorName" label="指导医师"></el-table-column>
        <el-table-column prop="trainingDate" label="训练日期" width="120">
          <template slot-scope="scope">
            {{ formatDate(scope.row.trainingDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="completeTime" label="训练完成日期" width="120">
          <template slot-scope="scope">
  <span v-if="scope.row.completeTime">
    {{ formatDate(scope.row.completeTime) }}
  </span>
            <span v-else>
    进行中
  </span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template slot-scope="scope">
            <el-tag :type="scope.row.completed ? 'success' : 'warning'">
              {{ scope.row.completed ? '已完成' : '未完成' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template slot-scope="scope">
            <el-button @click="openEditUi(scope.row)">查看示例视频</el-button>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template slot-scope="scope">
            <el-button
              v-if="!scope.row.completed"
              @click="completeTraining(scope.row.id)"
              type="primary"
              size="small"
            >
              完成训练
            </el-button>
            <el-button
              v-else
              disabled
              type="info"
              size="small"
            >
              已完成
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 分页功能 -->
    <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="searchModel.pageNo"
      :page-sizes="[5, 10, 20, 30]"
      :page-size="searchModel.pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
    >
    </el-pagination>
  </div>
</template>

<script>
import rehabilitationApi from "@/api/rehabilitationApi";
import { mapState } from 'vuex';

export default {
  data() {
    return {
      trainingList: [],
      total: 0,
      searchModel: {
        pageNo: 1,
        pageSize: 10
      }
    };
  },

  computed: {
    ...mapState({
      id: state => state.user.userId

    })
    // 从user模块获取id
  },

  methods: {
    openEditUi(row) {
      this.$router.push({
        path: '/video',
        query:row
      });
    },
    formatDate(date) {
      if (!date) return '';
      const d = new Date(date);
      const year = d.getFullYear();
      const month = String(d.getMonth() + 1).padStart(2, '0');
      const day = String(d.getDate()).padStart(2, '0');
      return `${year}-${month}-${day}`;
    },

    handleSizeChange(pageSize) {
      this.searchModel.pageSize = pageSize;
      this.getTrainingList();
    },

    handleCurrentChange(pageNo) {
      this.searchModel.pageNo = pageNo;
      this.getTrainingList();
    },

    getTrainingList() {
      if (!this.id) {
        this.$message.error('用户ID获取失败，请重新登录');
        return;
      }

      rehabilitationApi
        .getUserTrainingList(
          this.searchModel.pageNo,
          this.searchModel.pageSize,
          this.id
        )
        .then((response) => {
          this.trainingList = response.data.records;
          this.total = response.data.total;
        })
        .catch(error => {
          console.error('获取训练列表失败:', error);
          this.$message.error('获取训练列表失败');
        });
    },

    completeTraining(trainingId) {
      this.$confirm('确认已完成该训练计划吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        rehabilitationApi.completeTraining(trainingId).then(() => {
          // Find the row in the list and set completed to 1 (or true)
          const training = this.trainingList.find(item => item.id === trainingId);
          if (training) {
            training.completed = 1; // Set 'completed' to 1
          }

          this.$message({
            type: 'success',
            message: '训练已完成!'
          });
        }).catch(error => {
          console.error('完成训练失败:', error);
          this.$message.error('完成训练失败');
        });
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消'
        });
      });
    }
  },

  created() {
    this.getTrainingList();
  }
};
</script>

<style scoped>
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
.el-table {
  margin-top: 20px;
}
.el-pagination {
  margin-top: 20px;
  text-align: center;
}
</style>
