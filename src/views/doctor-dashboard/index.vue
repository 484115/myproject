<template>
  <div class="container">
    <div class="header">
      <h1>欢迎来到居家康复系统 👏</h1>
      <p>我们致力于为您提供专业的远程康复指导与健康管理服务。</p>
    </div>
    <div class="cards">
      <div class="card" v-for="(item, index) in cardItems" :key="index">
        <img :src="require(`@/assets/404_images/${item.image}`)" :alt="item.title" />
        <h3>{{ item.title }}</h3>
        <button @click="navigateTo(item.link)">{{ item.buttonText }}</button>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      cardItems: [
        {
          title: "康复计划管理",
          buttonText: "立即查看",
          link: "/sys/plan",
          image: "list.png",
        },
        {
          title: "我的病人",
          buttonText: "点击查看",
          link: "/sys/healthReport",
          image: "analytic.png",
        },
        {
          title: "康复训练指导",
          buttonText: "训练指导",
          link: "/sys/train",
          image: "Online-Doctor2.png",
        },
        {
          title: "个人信息",
          buttonText: "修改信息",
          link: "/userInfo",
          image: "profile.png",
        },
      ],
    };
  },
  methods: {
    navigateTo(link) {
      this.$router.push(link);
    },
  },
};
</script>

<style scoped>
.container {
  width: 1681px;
  text-align: center;
  padding: 20px;
}

.header {
  margin-bottom: 120px;

}

.header h1 {
  color: #20a0ff;
  margin: 0;
  font-size: 28px; /* 标题字体更大 */
}

.header p {
  color: #555;
  font-size: 16px; /* 副标题字体略大 */
}

.cards {
  display: flex;
  justify-content: center;
  gap: 40px; /* 卡片之间的间距更大 */
  flex-wrap: wrap;
}

.card {
  width: 350px; /* 卡片宽度增大 */
  height: 400px; /* 卡片高度增大 */
  border: 1px solid #ddd;
  border-radius: 16px; /* 卡片圆角更大 */
  padding: 30px; /* 内边距更大 */
  box-shadow: 0 6px 12px rgba(0, 0, 0, 0.15); /* 阴影更明显 */
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: space-between; /* 内容均匀分布 */
}

.card img {
  width: 150px; /* 图片宽度增大 */
  height: 150px; /* 图片高度增大 */
  margin-bottom: 20px; /* 图片与标题间距更大 */
}

.card h3 {
  font-size: 22px; /* 标题字体更大 */
  margin: 15px 0;
}

.card button {
  background-color: #4CAF50;
  color: white;
  border: none;
  padding: 14px 24px; /* 按钮更大 */
  border-radius: 8px; /* 按钮圆角更大 */
  cursor: pointer;
  font-size: 18px; /* 按钮字体更大 */
}

.card button:hover {
  background-color: #45a049;
}
</style>
