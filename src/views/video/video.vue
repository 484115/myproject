<script>
export default {
  data() {
    return {
      detailInfo: {}, // 初始化为空对象
    };
  },
  mounted() {
    // 从路由参数中获取 detailInfo
    const detailInfo = this.$route.query;
    this.detailInfo = detailInfo;
    // console.log(detailInfo); // 可用于调试
  },
  methods: {
    // 格式化时间戳为可读日期
    formatDate(timestamp) {
      if (!timestamp) return "无数据"; // 处理空值情况
      const date = new Date(parseInt(timestamp, 10)); // 确保 timestamp 为数字
      return date.toLocaleDateString() + " " + date.toLocaleTimeString();
    },
  },
};
</script>

<template>
  <div class="video-display">
    <!-- 顶部信息 -->
    <header class="header">
      <h1 class="main-title">训练详情页面</h1>
      <p class="subtitle">为您提供详细的训练课程与视频展示</p>
    </header>

    <!-- 主体内容 -->
    <div class="content-container">
      <!-- 左侧: 视频部分 -->
      <div class="video-container">
        <video
          class="video-player"
          :src="detailInfo.video"
          controls
          autoplay
          loop
        ></video>
        <p class="video-caption">点击播放查看训练视频</p>
      </div>

      <!-- 右侧: 信息部分 -->
      <div class="info-container">
        <h2>课程信息</h2>
        <p><strong>训练内容：</strong>{{ detailInfo.trainingContent || "无数据" }}</p>
        <p><strong>训练日期：</strong>{{ formatDate(detailInfo.trainingDate) }}</p>
        <p><strong>医生姓名：</strong>{{ detailInfo.doctorName || "无数据" }}</p>
        <p v-if="detailInfo.completed">
          <strong>完成状态：</strong>已完成
        </p>
        <p v-else>
          <strong>完成状态：</strong>未完成
        </p>
        <p v-if="detailInfo.completed">
          <strong>完成时间：</strong>{{ formatDate(detailInfo.completeTime) }}
        </p>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* 页面整体样式 */
.video-display {
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  color: #333;
  background: linear-gradient(to bottom, #ffffff, #f0f4f7);
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
}

/* 顶部信息 */
.header {
  text-align: center;
  padding: 20px;
  background-color: #4caf50;
  color: white;
  width: 100%;
  height: 100px;
  box-shadow: 0px 4px 6px rgba(0, 0, 0, 0.1);
}

.main-title {
  font-family: 'Playfair Display',serif;
  font-size: 36px;
  font-weight: bold;
  margin: 0;
}

.subtitle {
  font-family: 'Roboto', sans-serif;
  font-size: 20px;
  margin-top: 5px;
  color: #f0f8ff;
}

/* 主体内容布局 */
.content-container {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 40px;
  max-width: 1600px;
  width: 100%;
  padding: 20px;
  box-sizing: border-box;
}

/* 视频部分 */
.video-container {
  flex: 3; /* 更大比例分配给视频部分 */
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.video-player {
  width: 100%;
  max-width: 1400px; /* 增加视频最大宽度 */
  max-height: 900px; /* 增加视频最大高度 */
  border-radius: 10px;
  box-shadow: 0px 6px 12px rgba(0, 0, 0, 0.2);
}

.video-caption {
  margin-top: 10px;
  font-size: 16px;
  color: #666;
}

/* 信息部分 */
.info-container {
  flex: 1; /* 较小比例分配给信息部分 */
  padding: 20px;
  background: white;
  border-radius: 10px;
  box-shadow: 0px 6px 12px rgba(0, 0, 0, 0.1);
}

.info-container h2 {
  font-size: 26px;
  color: #4caf50;
  margin-bottom: 15px;
}

.info-container p {
  font-size: 18px;
  line-height: 1.8;
  margin-bottom: 12px;
}

.info-container p strong {
  color: #333;
  font-weight: bold;
}
</style>
