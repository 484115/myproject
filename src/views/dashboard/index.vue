<template>
  <div class="welcome-container">

    <div class="content">
      <h1 class="welcome-title">欢迎登录居家康复管理系统</h1>
      <el-button class="start-button" @click="startUsing">点击开始使用</el-button>
    </div>
  </div>
</template>

<script>
export default {
  name: "WelcomePage",
  data() {
    return {
      role: this.$store.state.user.roles[0],
    };
  },
  methods: {
    startUsing() {
      // 根据角色判断跳转的路由
      if (this.role === "admin") {
        this.$router.push("/admin/dashboard");
      } else if (this.role === "normal") {
        this.$router.push("/front/index");
      }
      else if (this.role === "doctor") {
        this.$router.push("/doctor/dashboard");
      }
      else {
        this.$message.error("未知角色，无法跳转");
      }
    },
  },
};
</script>

<style scoped>
/* 容器样式 */
.welcome-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 90vh; /* 占满整个屏幕高度 */
  background: linear-gradient(to bottom, #e3f2fd, #f9fbe7);
}

.content {
  text-align: center;
}

/* 标题样式 */
.welcome-title {
  font-size: 36px;
  font-weight: bold;
  color: #1976d2;
  margin-bottom: 20px;
}

/* 按钮样式 */
.start-button {
  font-size: 18px;
  font-weight: bold;
  color: white;
  background-color: #1976d2;
  padding: 10px 20px;
  border-radius: 25px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.start-button:hover {
  background-color: #1565c0;
  transform: scale(1.1);
  box-shadow: 0 6px 12px rgba(0, 0, 0, 0.3);
}
</style>
