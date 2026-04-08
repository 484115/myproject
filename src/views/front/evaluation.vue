<script>
import {
  getRehabilitationEvaluationsByUser,
} from "@/api/rehabilitationEvaluation";

export default {
  name: "evaluation",
  data() {
    return {
      UserId: this.$store.getters.userId,
      evaluationList: []
    }
  },
  created() {
    this.getEvaluationList();
  },
  methods: {
    formatDate(date) {
      if (!date) return '';
      // 如果已经是 YYYY-MM-DD 格式字符串就直接返回
      if (typeof date === 'string' && /^\d{4}-\d{2}-\d{2}$/.test(date)) {
        return date;
      }
      const d = new Date(date);
      // 添加日期有效性检查
      if (isNaN(d.getTime())) return '无效日期';
      const year = d.getFullYear();
      const month = String(d.getMonth() + 1).padStart(2, '0');
      const day = String(d.getDate()).padStart(2, '0');
      return `${year}-${month}-${day}`;
    },
    getEvaluationList() {
      getRehabilitationEvaluationsByUser(this.UserId).then(response => {
        // 确保 evaluationList 始终是数组
        this.evaluationList = Array.isArray(response.data) ? response.data : [response.data || {}];
      }).catch(error => {
        console.error("获取评估列表失败:", error);
        this.evaluationList = []; // 出错时设为空数组
      });
    }
  }
}
</script>

<template>
  <el-card>
    <div slot="header">
      <span>康复评估</span>
    </div>

    <el-table :data="evaluationList" border style="width: 100%">
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="doctorName" label="评估医生" width="80"></el-table-column>

      <el-table-column prop="evaluationDate" label="评估日期" width="120">
        <template slot-scope="scope">
          {{ formatDate(scope.row.evaluationDate) }}
        </template>
      </el-table-column>
      <el-table-column prop="description" label="评估内容"></el-table-column>
    </el-table>
  </el-card>
</template>

<style scoped>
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
</style>
