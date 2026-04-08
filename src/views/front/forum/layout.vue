<template>
  <div class="forum-layout">
    <!-- 左侧菜单 -->
    <el-menu
      :default-active="activeMenu"
      class="el-menu-vertical-demo"
      @select="handleMenuSelect"
      :collapse="isCollapse"
    >
      <el-menu-item index="/front/forum/layout/index">
        <i class="el-icon-house"></i>
        <span slot="title">论坛首页</span>
      </el-menu-item>
      <el-menu-item index="/front/forum/layout/create">
        <i class="el-icon-edit"></i>
        <span slot="title">发布新贴</span>
      </el-menu-item>
      <el-menu-item index="/front/forum/layout/my-topics">
        <i class="el-icon-document"></i>
        <span slot="title">我的帖子</span>
      </el-menu-item>

    </el-menu>

    <!-- 右侧内容 -->
    <div class="forum-content">
      <!-- 子路由出口 -->
      <router-view />
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      isCollapse: false, // 默认菜单展开
      activeMenu: "/front/forum/layout/index", // 默认激活菜单项
    };
  },
  methods: {
    handleMenuSelect(index) {
      this.activeMenu = index; // 更新激活菜单项
      this.$router.push(index); // 路由跳转
    },
  },
};
</script>

<style scoped>
/* 整体布局 */
.forum-layout {
  display: flex;
  height: 100vh;
  background-color: #f5f5f5;
}

/* 左侧菜单 */
.el-menu-vertical-demo {
  width: 240px; /* 固定菜单宽度 */
  min-height: 100%; /* 菜单高度填充整个页面 */
  background-color: #ffffff;
  box-shadow: 2px 0 6px rgba(0, 0, 0, 0.1); /* 添加阴影效果 */
}

.el-menu--collapse {
  width: 64px; /* 折叠菜单时的宽度 */
}

/* 右侧内容区域 */
.forum-content {
  flex: 1; /* 内容区域自适应填充剩余空间 */
  padding: 20px;
  background-color: #ffffff; /* 内容区域背景色 */
  box-shadow: inset 0 0 10px rgba(0, 0, 0, 0.05); /* 内部阴影效果 */
  overflow-y: auto; /* 启用滚动条 */
}

/* 图标与文字间距 */
.el-menu-item i {
  margin-right: 10px;
}
</style>
