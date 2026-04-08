<template>
  <div class="anime-home-wrapper">
    <div class="dashboard-container">
      <header class="hero-glass-card">
        <div class="avatar-box">
          <img :src="user.avatar" alt="Avatar" class="cute-avatar">
          <div class="status-dot"></div>
        </div>
        <div class="hero-text">
          <h1 class="greeting">欢迎回来，<span>{{ user.nickname }}</span> ( ﾟ▽ﾟ)/</h1>
          <p class="motto">「 既然目标是星辰大海，那就不要在新手村挂机啦！✨ 」</p>
        </div>
        <div class="weather-widget">
  <i :class="weatherIcon"></i>
  
  <span>
    {{ weatherInfo.text }} {{ weatherInfo.temp }}°C | 
    今日宜：{{ weatherInfo.text.includes('雨') ? '室内Debug' : '敲代码、看番' }}
  </span>
</div>
      </header>

      <main class="bento-grid">
        
        <section class="bento-card tool-station">
          <div class="card-header">
            <h3><span class="emoji">🛠️</span> 个人开发与业务</h3>
            <el-button type="text" class="more-btn">管理 <i class="el-icon-right"></i></el-button>
          </div>
          <div class="tool-list">
            <div class="tool-item" v-for="tool in tools" :key="tool.id" @click="navigateTo(tool.path, tool.name)">
              <div class="tool-icon" :style="{ background: tool.color }">
                <i :class="tool.icon"></i>
              </div>
              <div class="tool-info">
                <h4>{{ tool.name }}</h4>
                <p>{{ tool.desc }}</p>
              </div>
            </div>
          </div>
        </section>

        <section class="bento-card collection-station">
          <div class="card-header">
            <h3><span class="emoji">🌟</span> 精神食粮收藏</h3>
          </div>
          <div class="collection-grid">
            <div class="collection-box" v-for="item in collections" :key="item.id" :style="{ backgroundImage: 'url(' + item.bg + ')' }" @click="navigateTo(item.path, item.name)">
              <div class="box-mask">
                <i :class="item.icon"></i>
                <span>{{ item.name }}</span>
              </div>
            </div>
          </div>
        </section>

        <section class="bento-card learning-station">
          <div class="card-header">
            <h3><span class="emoji">📚</span> 学习与成长</h3>
          </div>
          <div class="learning-tags">
            <a href="#" class="learn-tag" v-for="learn in learningList" :key="learn.id" @click.prevent="navigateTo(learn.path, learn.name)">
              <span class="tag-dot" :style="{ backgroundColor: learn.color }"></span>
              {{ learn.name }}
            </a>
          </div>
          <div class="progress-box">
            <div class="progress-text">
              <span>本周学习目标</span>
              <span>80%</span>
            </div>
            <el-progress :percentage="80" :color="customColors" :show-text="false" :stroke-width="10"></el-progress>
          </div>
        </section>

       <section class="bento-card monitor-station">
    <div class="card-header">
      <h3><span class="emoji">🖥️</span> 服务器资源详情</h3>
      <span :class="['live-badge', isConnected ? 'online' : 'offline']">
        <i class="el-icon-video-play"></i> 
        {{ isConnected ? 'Running' : 'Connecting...' }}
      </span>
    </div>

    <div class="monitor-grid">
      <div class="monitor-item">
        <el-progress type="dashboard" :percentage="cpuData" color="#409EFF" :width="90" :stroke-width="8"></el-progress>
        <span class="monitor-label">CPU 占用</span>
      </div>
      <div class="monitor-item">
        <el-progress type="dashboard" :percentage="memData" color="#E6A23C" :width="90" :stroke-width="8"></el-progress>
        <span class="monitor-label">内存使用</span>
      </div>
      <div class="monitor-item">
        <el-progress type="dashboard" :percentage="storageData" color="#F56C6C" :width="90" :stroke-width="8"></el-progress>
        <span class="monitor-label">存储空间</span>
      </div>
    </div>
  </section>

        <section class="bento-card link-station">
          <div class="card-header">
            <h3><span class="emoji">🚀</span> 快捷传送门</h3>
          </div>
          <div class="quick-links-container">
            <a href="https://github.com" target="_blank" class="link-pill github"><i class="el-icon-position"></i> GitHub</a>
            <a href="https://www.bilibili.com" target="_blank" class="link-pill bilibili"><i class="el-icon-video-camera"></i> Bilibili</a>
            <a href="https://www.pixiv.net" target="_blank" class="link-pill pixiv"><i class="el-icon-picture"></i> Pixiv</a>
            <a href="https://v2ex.com" target="_blank" class="link-pill v2ex"><i class="el-icon-chat-dot-square"></i> V2EX</a>
            <a href="#" class="link-pill blog" @click.prevent="navigateTo('/front/forum/layout', '摸鱼酒馆')"><i class="el-icon-reading"></i> 我的博客</a>
            <a href="https://zh.moegirl.org.cn" target="_blank" class="link-pill tools"><i class="el-icon-magic-stick"></i> 萌娘百科</a>
          </div>
        </section>

      </main>
    </div>
  </div>
</template>

<script>


import {getWeather} from '@/api/utils';

export default {
  name: "Index",

  data() {
    return {
      text: '', // 初始值为空字符串
      temp: null,
      weatherInfo: {text: ''},
      user: {
        nickname: this.$store.state.user.name || "Master",
        avatar: this.$store.state.user.avatar || "https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png"
      },
      cpuData: 0,
      memData: 0,
      storageData: 0,
      isConnected: false,
      ws: null, // ws 变量存放原生 WebSocket 实例
      customColors: [
        {color: '#f56c6c', percentage: 20},
        {color: '#e6a23c', percentage: 40},
        {color: '#5cb87a', percentage: 60},
        {color: '#1989fa', percentage: 80},
        {color: '#a18cd1', percentage: 100}
      ],
      // 增加 path 属性，对应你的路由地址
      tools: [
        { id: 1, name: "Pixiv 图片爬虫", desc: "自动抓取每日排行榜高画质插画", icon: "el-icon-picture-outline", color: "linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%)", path: '/front/test1' },
        { id: 2, name: "B站动态监控", desc: "监控指定UP主更新及抽奖动态", icon: "el-icon-video-camera", color: "linear-gradient(135deg, #84fab0 0%, #8fd3f4 100%)", path: '/front/test2' },
        { id: 3, name: "API 接口测试", desc: "本地开发的接口快速调试工具", icon: "el-icon-connection", color: "linear-gradient(135deg, #ff9a9e 0%, #fecfef 99%, #fecfef 100%)", path: '/front/evaluation' },
        { id: 4, name: "自动化脚本库", desc: "服务器定时任务与签到脚本", icon: "el-icon-cpu", color: "linear-gradient(135deg, #fccb90 0%, #d57eeb 100%)", path: '/front/plan' }
      ],
      collections: [
        { id: 1, name: "4K 壁纸库", icon: "el-icon-picture", bg: "https://images.unsplash.com/photo-1578632767115-351597cf2477?ixlib=rb-1.2.1&auto=format&fit=crop&w=400&q=80", path: '/front/test1' },
        { id: 2, name: "追番列表", icon: "el-icon-video-play", bg: "https://images.unsplash.com/photo-1541562232579-512a21360020?ixlib=rb-1.2.1&auto=format&fit=crop&w=400&q=80", path: '/front/test3' },
        { id: 3, name: "音乐 / AMV", icon: "el-icon-headset", bg: "https://images.unsplash.com/photo-1493225457124-a1a2a5956093?ixlib=rb-1.2.1&auto=format&fit=crop&w=400&q=80", path: '/front/keshihua' }
      ],
      learningList: [
        { id: 1, name: "Vue3 + TypeScript 进阶", color: "#41b883", path: '/front/plan' },
        { id: 2, name: "Python 异步爬虫实战", color: "#3776ab", path: '/front/plan' },
        { id: 3, name: "Spring Boot 微服务架构", color: "#6db33f", path: '/front/plan' },
        { id: 4, name: "Linux 服务器运维", color: "#f5a623", path: '/front/plan' },
        { id: 5, name: "算法与数据结构", color: "#ff4d4f", path: '/front/plan' }
      ],
      // 建立映射表：百度天气现象 -> Element UI 图标类名
      weatherMap: {
        '晴': 'el-icon-sunny',
        '多云': 'el-icon-cloudy',
        '阴': 'el-icon-partly-cloudy',
        '阵雨': 'el-icon-light-rain',
        '小雨': 'el-icon-light-rain',
        '大雨': 'el-icon-heavy-rain',
        '雷阵雨': 'el-icon-lightning',
        '雪': 'el-icon-cloudy-and-sunny', // 没对应图标时可用相近的替代
        // 可以继续补充...
      }
    };
  },
  methods: {
    // 统一的路由跳转方法
    navigateTo(path, name) {
      if (!path) {
        this.$message.warning(`[${name}] 模块还在异世界建设中哦~ 🚧`);
        return;
      }
      // 防止重复点击报错
      if (this.$route.path !== path) {
        this.$router.push(path);
        // 如果想要切换时有提示，可以解开下面的注释
        // this.$message.success(`正在连接至：${name}`);
      }
    },
    async fetchWeather() {
      try {
        const res = await getWeather();
        console.log(res)
        // 假设你后端返回的是 result.now 的 JSONObject
        this.weatherInfo = res.data; 
        console.log(this.weatherInfo)
      } catch (error) {
        console.error("获取天气失败", error);
      }
    }
  },
  computed: {
    // 计算属性：根据后端返回的 text 动态匹配图标
    weatherIcon() {
      // 如果映射表里没有，给个默认图标 el-icon-cloudy
      return this.weatherMap[this.weatherInfo?.text] || 'el-icon-cloudy';
    }
  },
  mounted() {
    const wsBaseUrl = process.env.VUE_APP_WS_API;
    console.log(wsBaseUrl)
    // 使用浏览器原生 WebSocket，替换为你 Java 后端的真实 IP 和端口
    //this.ws = new WebSocket('ws://localhost:8080/ws/monitor');
    this.ws = new WebSocket(`${wsBaseUrl}/ws/monitor`);

    // 监听连接成功
    this.ws.onopen = () => {
      this.isConnected = true;
    };

    // 监听接收到后端消息
    this.ws.onmessage = (event) => {
      // 解析 Java 后端发来的 JSON 字符串
      const data = JSON.parse(event.data);
      this.cpuData = data.cpu;
      this.memData = data.memory;
      this.storageData = data.storage;
    };

    // 监听连接断开
    this.ws.onclose = () => {
      this.isConnected = false;
    };

    // 监听报错
    this.ws.onerror = (error) => {
      console.error('WebSocket 连接发生错误:', error);
      this.isConnected = false;
    };
    this.fetchWeather();
  },
  beforeDestroy() {
    // 组件销毁前断开连接
    if (this.ws) {
      this.ws.close();
    }
  }
  
  
};
</script>

<style scoped>
/* 全局容器与背景 */
.anime-home-wrapper {
  position: relative;
  min-height: calc(100vh - 64px);
  padding: 30px 20px 60px;
  overflow: hidden;
  background: transparent !important;
}
/* 补充一点状态标签的样式区分 */
.live-badge.online { color: #67C23A; }
.live-badge.offline { color: #909399; }
.dashboard-container {
  max-width: 1200px;
  margin: 0 auto;
  position: relative;
  z-index: 1;
}

/* ================= 1. 欢迎区 ================= */
.hero-glass-card {
  background: rgba(255, 255, 255, 0.45);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.6);
  border-radius: 24px;
  padding: 30px 40px;
  display: flex;
  align-items: center;
  gap: 25px;
  margin-bottom: 30px;
  box-shadow: 0 8px 32px rgba(31, 38, 135, 0.08);
  transition: transform 0.3s;
}
.hero-glass-card:hover {
  transform: translateY(-2px);
}

.avatar-box {
  position: relative;
}
.cute-avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  border: 4px solid rgba(255, 255, 255, 0.9);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}
.status-dot {
  position: absolute;
  bottom: 5px;
  right: 5px;
  width: 16px;
  height: 16px;
  background-color: #67C23A;
  border: 3px solid #fff;
  border-radius: 50%;
  animation: pulse 2s infinite; 
}

@keyframes pulse {
  0% { box-shadow: 0 0 0 0 rgba(103, 194, 58, 0.7); }
  70% { box-shadow: 0 0 0 10px rgba(103, 194, 58, 0); }
  100% { box-shadow: 0 0 0 0 rgba(103, 194, 58, 0); }
}

.hero-text {
  flex: 1;
}
.greeting {
  font-size: 26px;
  font-weight: 800;
  color: #2c3e50;
  margin: 0 0 10px 0;
}
.greeting span {
  color: #ff758c; 
}
.motto {
  font-size: 14px;
  color: #5c6b77;
  margin: 0;
  background: rgba(255,255,255,0.7);
  display: inline-block;
  padding: 6px 14px;
  border-radius: 12px;
}

.weather-widget {
  background: rgba(255, 255, 255, 0.8);
  padding: 12px 20px;
  border-radius: 16px;
  color: #e6a23c;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  box-shadow: 0 4px 15px rgba(0,0,0,0.05);
}

/* ================= 2. 便当盒网格布局 ================= */
.bento-grid {
  display: grid;
  grid-template-columns: 1.2fr 1fr; 
  grid-auto-rows: min-content;
  gap: 25px;
}

.bento-card {
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(16px);
  border: 1px solid rgba(255, 255, 255, 0.8);
  border-radius: 24px;
  padding: 25px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.04);
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}
.bento-card:hover {
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.08);
  transform: translateY(-4px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.card-header h3 {
  margin: 0;
  font-size: 18px;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 700;
}
.emoji {
  font-size: 22px;
}

/* 工具箱 */
.tool-station {
  grid-row: span 2; 
}
.tool-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}
.tool-item {
  display: flex;
  align-items: center;
  gap: 15px;
  background: rgba(255, 255, 255, 0.9);
  padding: 15px;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s;
}
.tool-item:hover {
  background: #ffffff;
  transform: scale(1.02);
  box-shadow: 0 8px 20px rgba(0,0,0,0.06);
}
.tool-icon {
  width: 50px;
  height: 50px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
  box-shadow: 0 4px 10px rgba(0,0,0,0.1);
}
.tool-info h4 {
  margin: 0 0 5px 0;
  color: #303133;
  font-size: 16px;
}
.tool-info p {
  margin: 0;
  color: #909399;
  font-size: 13px;
}

/* 收藏馆 */
.collection-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
}
.collection-box {
  height: 120px;
  border-radius: 16px;
  background-size: cover;
  background-position: center;
  position: relative;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.3s;
}
.collection-box:hover {
  transform: scale(1.05);
}
.box-mask {
  position: absolute;
  inset: 0;
  background: linear-gradient(to top, rgba(0,0,0,0.7) 0%, rgba(0,0,0,0.1) 100%);
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  align-items: center;
  padding-bottom: 15px;
  color: white;
  font-weight: bold;
  font-size: 14px;
  gap: 5px;
  opacity: 0.9;
  transition: opacity 0.3s;
}
.collection-box:hover .box-mask {
  opacity: 1;
}

/* 学习站 */
.learning-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 25px;
}
.learn-tag {
  background: rgba(255,255,255,0.9);
  padding: 8px 15px;
  border-radius: 20px;
  font-size: 13px;
  color: #606266;
  text-decoration: none;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0,0,0,0.03);
}
.learn-tag:hover {
  background: #fff;
  color: #409EFF;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
}
.tag-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}
.progress-box {
  background: rgba(255,255,255,0.6);
  padding: 15px;
  border-radius: 16px;
}
.progress-text {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  font-weight: bold;
  color: #606266;
  margin-bottom: 10px;
}

/* 服务器监控 */
.live-badge {
  background: rgba(103, 194, 58, 0.15);
  color: #67C23A;
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 4px;
}
.monitor-grid {
  display: flex;
  justify-content: space-around;
  align-items: center;
  padding: 10px 0;
}
.monitor-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}
.monitor-label {
  font-size: 13px;
  color: #606266;
  font-weight: 600;
}

/* 快捷传送门 */
.quick-links-container {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}
.link-pill {
  padding: 10px 18px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: bold;
  text-decoration: none;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.3s;
  box-shadow: 0 4px 10px rgba(0,0,0,0.05);
}
.link-pill:hover {
  transform: translateY(-3px);
  color: white;
}

.link-pill.github { background: #fff; color: #333; }
.link-pill.github:hover { background: #333; }
.link-pill.bilibili { background: #fff; color: #fb7299; }
.link-pill.bilibili:hover { background: #fb7299; box-shadow: 0 4px 15px rgba(251, 114, 153, 0.4); }
.link-pill.pixiv { background: #fff; color: #0096fa; }
.link-pill.pixiv:hover { background: #0096fa; box-shadow: 0 4px 15px rgba(0, 150, 250, 0.4); }
.link-pill.v2ex { background: #fff; color: #333;}
.link-pill.v2ex:hover { background: #333; color: #fff; }
.link-pill.blog { background: #fff; color: #409EFF; }
.link-pill.blog:hover { background: #409EFF; box-shadow: 0 4px 15px rgba(64, 158, 255, 0.4); }
.link-pill.tools { background: #fff; color: #67C23A; }
.link-pill.tools:hover { background: #67C23A; box-shadow: 0 4px 15px rgba(103, 194, 58, 0.4); }

@media (max-width: 900px) {
  .bento-grid {
    grid-template-columns: 1fr; 
  }
  .tool-station {
    grid-row: auto;
  }
}
</style>