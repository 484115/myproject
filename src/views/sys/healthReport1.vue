<template>
  <div class="app-container">
    <el-card>
      <div slot="header">
        <span>健康报告管理</span>
      </div>
      <!-- 页面内容 -->
      <el-table :data="reportList" style="width: 100%">
        <el-table-column prop="date" label="日期" width="180" />
        <el-table-column prop="name" label="姓名" width="180" />
        <el-table-column prop="content" label="报告内容" />
      </el-table>
    </el-card>
    <el-upload
      ref="img"
      action="http://localhost:9999/file/upload"
      list-type="picture-card"
      :limit="1"

      :on-success="handleImgUploadSuccess"
      :on-remove="handleImgRemove"
    >
      <i class="el-icon-plus"></i>
    </el-upload>

  </div>

</template>

<script>
export default {
  name: 'HealthReport',
  data() {
    return {
      reportList: [
        { date: '2023-01-01', name: '张三', content: '血压正常，心率良好' },
        { date: '2023-01-02', name: '李四', content: '血糖偏高，建议复查' }
      ]
    }
  },methods:{
    handleImgUploadSuccess(response) {
      this.form.img = response

      this.$message.success("图片上传成功");
    },
    handleImgRemove(file, fileList) {
      // 只有当用户手动移除图片时才清空
      if (fileList.length === 0) {
        this.form.img = "";
      }
    }
  }
}
</script>

<style scoped>
/* 可以添加页面特定样式 */
</style>
