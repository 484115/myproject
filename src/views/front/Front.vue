<template><div :style="bgStyle">
  <!-- <div class="app-wrapper" :style="bgStyle"> -->
    <div class="app-wrapper">
    <!-- <div class="global-anime-bg"></div> -->
    
    <header class="app-header">
      <div class="header-container">
        
        <div class="header-logo" @click="$router.push('/front/index')">
  <div class="logo-icon"><i class="el-icon-magic-stick"></i></div>
  <span class="logo-text">异世界终端</span>
</div>

        <div class="header-nav">
         <el-menu :default-active="$route.path" class="clean-menu" mode="horizontal" router>
  <el-menu-item index="/front/index"><i class="el-icon-odometer"></i> 星海指挥部</el-menu-item>
  <el-menu-item index="/front/bodyManage"><i class="el-icon-user"></i> 个人面板</el-menu-item>
  <el-menu-item index="/front/plan"><i class="el-icon-document-checked"></i> 主线任务</el-menu-item>
  <el-menu-item index="/front/RehabProgress"><i class="el-icon-data-line"></i> 经验值</el-menu-item>
  <el-menu-item index="/front/test1"><i class="el-icon-folder-opened"></i> 次元口袋</el-menu-item>
  <el-menu-item index="/front/test2"><i class="el-icon-cpu"></i> 同步率检测</el-menu-item>
  <el-menu-item index="/front/test3"><i class="el-icon-reading"></i> 魔导书库</el-menu-item>
  <el-menu-item index="/front/train"><i class="el-icon-guide"></i> 修炼指南</el-menu-item>
  <el-menu-item index="/front/keshihua"><i class="el-icon-data-analysis"></i> 观测枢纽</el-menu-item>
  <el-menu-item index="/front/forum/layout"><i class="el-icon-chat-dot-round"></i> 摸鱼酒馆</el-menu-item>
  <el-menu-item index="/front/evaluation"><i class="el-icon-magic-stick"></i> 炼金工坊</el-menu-item>
  <el-menu-item index="/front/zixun"><i class="el-icon-message"></i> 通讯终端</el-menu-item>
</el-menu>
        </div>

        <div class="header-actions">
          <el-button round class="action-btn-ghost" @click="$router.push('/front/index')">
            <i class="el-icon-house"></i> 主页
          </el-button>

          <div class="theme-toggle" @click="toggleTheme" :title="isDarkMode ? '切换到亮色' : '切换到暗色'">
            <i v-if="!isDarkMode" class="el-icon-sunny sun-icon"></i>
            <i v-else class="el-icon-moon moon-icon"></i>
          </div>

          <div v-if="!user.username" class="auth-buttons">
            <el-button round class="btn-login" @click="$router.push('/login')">登录</el-button>
            <el-button round type="primary" class="btn-register" @click="$router.push('/register')">注册</el-button>
          </div>
          
         <div v-else class="user-profile">
            <el-dropdown trigger="hover" class="user-dropdown">
              <div class="avatar-wrapper">
                <img :src="user.avatarUrl || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" alt="avatar" class="avatar">
                <span class="user-nickname">{{ user.nickname || 'User' }}</span>
                <i class="el-icon-arrow-down arrow-icon"></i>
              </div>
              
              <el-dropdown-menu slot="dropdown" class="custom-dropdown">
                <el-dropdown-item v-if="user.role === 'admin'" icon="el-icon-s-tools" @click.native="$router.push('/')">
                  后台管理
                </el-dropdown-item>
                
                <el-dropdown-item icon="el-icon-lock" @click.native="$router.push('/change_Password')">
                  修改密码
                </el-dropdown-item>
                
                <el-dropdown-item icon="el-icon-user" @click.native="$router.push('/userInfo')">
                  个人信息
                </el-dropdown-item>
                
                <el-dropdown-item  icon="el-icon-switch-button" @click.native="logout">
                  <span style="color: #f56c6c;">退出登录</span>
                </el-dropdown-item>
              </el-dropdown-menu>
              
            </el-dropdown>
          </div>
        </div>

      </div>
    </header>

    <main class="app-main">
      <transition name="fade-transform" mode="out-in">
        <router-view />
      </transition>
    </main>
  </div></div>
</template>

<script>
import { logout } from '@/api/user' // 确保路径对应你存放接口的文件
export default {
  name: "Front",
  data() {
    let savedBg = localStorage.getItem('anime_desktop_bg');
    if (!savedBg || savedBg === 'undefined' || savedBg === 'null') {
      savedBg = require('../../assets/bg/1.jpg'); 
    }
    return {
      isDarkMode: false,
      user: {
        username: this.$store.state.user.name,
        nickname: this.$store.state.user.name,
        avatarUrl: this.$store.state.user.avatar,
        role: this.$store.state.user.roles,
       
      },
       // 初始化时，优先从缓存读取背景；如果没有缓存，则使用默认的壁纸
      // 这里的默认壁纸路径根据你自己的实际情况修改
        currentBg: localStorage.getItem('anime_desktop_bg') || require('../../assets/bg/1.jpg') ,
        tempBg: null // 🌟 新增：临时背景变量
    }
  },
  created() {
    const savedTheme = localStorage.getItem('theme');
    if (savedTheme === 'dark') {
      this.isDarkMode = true;
      document.documentElement.setAttribute('data-theme', 'dark');
    } else {
      document.documentElement.setAttribute('data-theme', 'light');
    }
  },
  methods: {
    toggleTheme() {
      this.isDarkMode = !this.isDarkMode;
      if (this.isDarkMode) {
        localStorage.setItem('theme', 'dark');
        document.documentElement.setAttribute('data-theme', 'dark');
      } else {
        localStorage.setItem('theme', 'light');
        document.documentElement.setAttribute('data-theme', 'light');
      }
    },
    async logout() {
      await this.$store.dispatch("user/logout");
      this.$router.push(`/login?redirect=${this.$route.fullPath}`);
      // 注销时删除所有tagview
      await this.$store.dispatch("tagsView/delAllViews");
      sessionStorage.removeItem("tabViews");
    }
  },computed: {
    // 动态计算背景样式
    bgStyle() {
      // 🌟 核心逻辑：如果有临时背景，就优先显示临时的；没有就显示持久化的
      const displayBg = this.tempBg || this.currentBg;
      return {
        backgroundImage: `url("${displayBg}")`,
        backgroundSize: 'cover',
        backgroundPosition: 'center',
        backgroundAttachment: 'fixed', // 保证页面滚动时，背景图如同焊死在屏幕上一样不动
        backgroundRepeat: 'no-repeat',
        transition: 'background-image 0.5s ease-in-out',
        minHeight: '100vh',
        width: '100%'
      };
    }
  },
  mounted() {
    // 组件挂载后，开启监听收音机，等待子组件发来的换壁纸广播
    this.$bus.$on('change-desktop-bg', (newUrl) => {
      this.currentBg = newUrl; // 一旦收到，立刻替换当前背景
      this.tempBg = null; // 🌟 设为永久壁纸时，清空临时背景
    });
    // 🌟 新增监听：开启临时预览
    this.$bus.$on('preview-desktop-bg', (previewUrl) => {
      this.tempBg = previewUrl; 
    });

    // 🌟 新增监听：关闭预览，恢复原样
    this.$bus.$on('restore-desktop-bg', () => {
      this.tempBg = null; 
    });
  },
  beforeDestroy() {
    // 离开该布局时，关闭收音机（养成防内存泄漏的好习惯）
    this.$bus.$off('change-desktop-bg');
    this.$bus.$off('preview-desktop-bg'); // 🌟 记得销毁监听
    this.$bus.$off('restore-desktop-bg'); // 🌟 记得销毁监听
  }
}
</script>

<style>
/* 全局 CSS 变量 */
:root {
  --bg-color: #F4F7FB;
  --header-bg: rgba(255, 255, 255, 0.85);
  --text-main: #2C3E50;
  --text-sub: #606266;
  --theme-blue: #409EFF;
  --theme-blue-hover: #66b1ff;
  --theme-blue-light: #ecf5ff;
  --border-color: #EBEEF5;
  --shadow-soft: 0 8px 24px rgba(149, 157, 165, 0.1);
  --shadow-hover: 0 12px 32px rgba(64, 158, 255, 0.2);
}

[data-theme='dark'] {
  --bg-color: #0d1117;
  --header-bg: rgba(22, 27, 34, 0.85);
  --text-main: #c9d1d9;
  --text-sub: #8b949e;
  --theme-blue: #58a6ff;
  --theme-blue-hover: #79b8ff;
  --theme-blue-light: rgba(88, 166, 255, 0.1);
  --border-color: #30363d;
  --shadow-soft: 0 8px 24px rgba(0, 0, 0, 0.4);
  --shadow-hover: 0 12px 32px rgba(88, 166, 255, 0.15);
}

body {
  margin: 0;
  /* background-color: var(--bg-color); */
  color: var(--text-main);
  transition: background-color 0.4s ease, color 0.4s ease;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
}
a { text-decoration: none; color: inherit; }
</style>

<style lang="scss" scoped>
.app-wrapper {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* ================== 头部导航 ================== */
.app-header {
  position: sticky;
  top: 0;
  z-index: 1000;
  background: var(--header-bg);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--border-color);
  box-shadow: var(--shadow-soft);
}

.header-container {
  max-width: 1600px; /* 加大最大宽度 */
  margin: 0 auto;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

/* Logo 区 - 阻止缩小 */
.header-logo {
  display: flex;
  align-items: center;
  cursor: pointer;
  gap: 10px;
  flex-shrink: 0; /* 保证 Logo 不被挤压 */
  margin-right: 15px;
  
  .logo-icon {
    width: 32px;
    height: 32px;
    background: linear-gradient(135deg, var(--theme-blue-hover), var(--theme-blue));
    color: white;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 18px;
  }
  
  .logo-text {
    font-size: 18px;
    font-weight: bold;
    color: var(--text-main);
    white-space: nowrap;
  }
}

/* ★★★ 修复核心区域：导航菜单 ★★★ */
.header-nav {
  flex: 1; /* 撑满剩余空间 */
  min-width: 0; /* 这是 flex 布局防止内容溢出的关键！ */
  display: flex;
  justify-content: flex-start;
  overflow: hidden; /* 防止溢出撑破父元素 */
}

.clean-menu {
  background: transparent !important;
  border-bottom: none !important;
  display: flex !important; /* 强制 flex 布局 */
  flex-wrap: nowrap !important; /* 绝对禁止换行 */
  overflow-x: auto; /* 如果屏幕太小，允许横向滚动 */
  scrollbar-width: none; /* Firefox 隐藏滚动条 */
  
  &::-webkit-scrollbar {
    display: none; /* Chrome 隐藏滚动条 */
  }

  ::v-deep .el-menu-item {
    height: 64px;
    line-height: 64px;
    font-size: 14px; /* 字体稍微缩小一点 */
    padding: 0 12px !important; /* 原本是 20px，缩小内边距以塞下更多菜单 */
    color: var(--text-sub) !important;
    background: transparent !important;
    border-bottom: 2px solid transparent !important;
    white-space: nowrap; /* 禁止文字换行 */
    transition: all 0.3s ease;

    &:hover {
      color: var(--theme-blue) !important;
      background-color: var(--theme-blue-light) !important;
    }

    &.is-active {
      color: var(--theme-blue) !important;
      font-weight: bold;
      border-bottom-color: var(--theme-blue) !important;
    }
  }
}

/* 操作区 - 阻止缩小 */
.header-actions {
  display: flex;
  align-items: center;
  gap: 15px;
  flex-shrink: 0; /* 保证按钮区不被挤压 */
  margin-left: 15px;
}

.action-btn-ghost {
  border: 1px solid var(--border-color);
  color: var(--text-sub);
  background: transparent;
  padding: 8px 15px;
  
  &:hover {
    color: var(--theme-blue);
    border-color: var(--theme-blue);
    background-color: var(--theme-blue-light);
  }
}
html, body, #app, .app-wrapper, .app-main {
  background: transparent !important;
  background-color: transparent !important;
}
.theme-toggle {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  cursor: pointer;
  color: var(--text-sub);
  border: 1px solid var(--border-color);
  
  &:hover {
    color: var(--theme-blue);
    border-color: var(--theme-blue);
  }
  .sun-icon { color: #E6A23C; }
  .moon-icon { color: var(--theme-blue); }
}

.user-profile {
  .avatar-wrapper {
    display: flex;
    align-items: center;
    cursor: pointer;
    padding: 4px;
    border-radius: 30px;
    border: 1px solid transparent;

    &:hover {
      background: var(--theme-blue-light);
      .user-nickname, .arrow-icon { color: var(--theme-blue); }
    }

    .avatar {
      width: 32px;
      height: 32px;
      border-radius: 50%;
      object-fit: cover;
    }

    .user-nickname {
      margin-left: 8px;
      font-size: 14px;
      color: var(--text-main);
    }
    
    .arrow-icon {
      margin-left: 4px;
      font-size: 12px;
      color: var(--text-sub);
    }
  }
}

/* ================== 主体内容区 ================== */
.app-main {
  flex: 1;
  width: 100%;
  max-width: 1440px;
  margin: 0 auto;
  padding: 1px 24px;
  box-sizing: border-box;
}

.fade-transform-leave-active,
.fade-transform-enter-active {
  transition: all 0.3s;
}
.fade-transform-enter { opacity: 0; transform: translateX(-10px); }
.fade-transform-leave-to { opacity: 0; transform: translateX(10px); }
/* 👇 新增：全局背景图样式 */
.global-anime-bg {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  /* 换成你喜欢的二次元壁纸 URL */
  //background-image: url('../../assets/bg/1.jpg');
  // background-image: url('../../assets/bg/1.jpg');
  background-size: cover;
  background-position: center;
  z-index: -1; 
  opacity: 0.85;
  transition: filter 0.4s ease; /* 切换暗黑模式时的丝滑过渡 */
}
</style>