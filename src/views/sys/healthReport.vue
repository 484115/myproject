<template>
  <div class="app-container">
    <el-card>
      <div slot="header">
        <span>病人信息</span>
      </div>

      <!-- 页面内容 -->
      <el-table :data="userList" style="width: 100%" stripe border>
        <!-- 序号列 -->
        <el-table-column type="index" label="序号" width="60" />

        <!-- 姓名列 -->
        <el-table-column prop="name" label="姓名" width="180" />

        <!-- 电话列 -->
        <el-table-column prop="phone" label="联系电话" width="200" />

        <!-- 疾病信息 -->
        <el-table-column
          prop="diseaseName"
          label="疾病信息"
          width="200"
          v-if="!!userList.length && userList.some(user => user.diseaseName)"
        >
          <template slot-scope="scope">
            {{ scope.row.diseaseName || "无" }}
          </template>
        </el-table-column>

<!--        &lt;!&ndash; 报告创建时间 &ndash;&gt;-->
<!--        <el-table-column-->
<!--          prop="createdAt"-->
<!--          label="报告创建时间"-->
<!--          width="240"-->
<!--          :formatter="formatDate"-->
<!--        />-->

        <!-- 操作列 -->
<!--        <el-table-column label="操作" width="120">-->
<!--          <template slot-scope="scope">-->
<!--            <el-button-->
<!--              type="primary"-->
<!--              size="mini"-->
<!--              @click="viewReport(scope.row)"-->
<!--            >查看</el-button-->
<!--            >-->
<!--          </template>-->
<!--        </el-table-column>-->
      </el-table>
    </el-card>
  </div>
</template>

<script>
import {getUserByDoctorId} from "@/api/user";
import userApi from "@/api/userManage";

export default {
  name: "HealthReport",
  data() {
    return {
      UserId: this.$store.state.user.userId,
      userList: [], // 默认值设置为数组，避免渲染错误
      doctorId: null, // 初始化 doctorId
    };
  },
  created() {
    this.getDoctorId(); // 初始化时调用获取医生 ID 的方法
  },
  methods: {
    // 获取医生 ID
    async getDoctorId() {
      try {
        this.doctorId = this.UserId;
        await this.fetchAllUsers(); // 确保 doctorId 获取后调用
      } catch (error) {
        console.error("获取 doctorId 失败:", error);
      }
    },
    // 获取所有用户
    async fetchAllUsers() {
      try {
        if (!this.doctorId) {
          console.error("doctorId 未获取，无法获取用户列表");
          return;
        }
        console.log("正在获取 doctorId 为", this.doctorId, "的用户列表");
        const response = await getUserByDoctorId(this.doctorId);
        this.userList = Array.isArray(response.data) ? response.data : []; // 确保 userList 是数组
      } catch (error) {
        console.error("获取用户列表失败:", error);
      }
    },
    // 格式化日期
    formatDate(row, column, cellValue) {
      if (!cellValue) return "-";
      const date = new Date(cellValue);
      return date.toLocaleString("zh-CN", {
        year: "numeric",
        month: "2-digit",
        day: "2-digit",
        hour: "2-digit",
        minute: "2-digit",
        second: "2-digit",
      });
    },
    // 查看报告详情
    viewReport(user) {
      console.log("查看报告详情:", user);
      this.$message.info(`查看${user.name}的健康报告`);
    },
  },
};
</script>

<style scoped>
/* 表格行悬停高亮 */
.el-table .el-table__row:hover {
  background-color: #f5f7fa;
}

/* 表头样式 */
.el-table th {
  background-color: #f3f3f3;
  font-weight: bold;
}

/* 表格边距 */
.app-container {
  padding: 20px;
}
</style>
