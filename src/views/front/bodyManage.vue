<template>
  <div class="profile-panel-wrapper">
    <header class="profile-header glass-card">
      <div class="header-info">
        <h2><i class="el-icon-odometer"></i> 异世界终端：{{ profileData.name }}的个人面板</h2>
        <p class="subtitle">实时数据同步中... Aetheric Engineering Sanctuary ✧(≖ ◡ ≖✿)</p>
      </div>
      <div class="header-actions">
        <el-button round class="glass-btn">
          <i class="el-icon-lock"></i> 修改密码
        </el-button>
        <el-button round icon="el-icon-back" class="glass-btn" @click="$router.push('/front/index')">
          返回主城
        </el-button>
      </div>
    </header>

    <div class="profile-content">
      <aside class="profile-summary glass-card">
        <div class="avatar-section">
          <div class="avatar-glow"></div>
          <img :src="profileData.avatar" :alt="profileData.name" class="profile-avatar" />
        </div>
        <div class="info-section">
          <h1 class="user-name">{{ profileData.name }}</h1>
          <p class="user-title">{{ profileData.title }}</p>
          <div class="level-bar">
            <span>Level {{ profileData.level }}</span>
            <el-progress :percentage="profileData.levelExpPercent" :show-text="false" color="#fbc2eb"></el-progress>
          </div>
          
          <div class="sync-rate">
            <h3>Sync Rate (同步率)</h3>
            <div class="radial-gauge">
              <el-progress 
                type="circle" 
                :percentage="profileData.syncRate" 
                :stroke-width="10" 
                color="#a18cd1"
                class="magic-gauge"
              ></el-progress>
              <span class="sync-text">{{ profileData.syncRate }}%</span>
            </div>
          </div>
        </div>
        
        <div class="core-stats">
          <div v-for="stat in coreStats" :key="stat.label" class="stat-item">
            <span class="stat-label">{{ stat.label }}</span>
            <span class="stat-grade" :style="{ color: stat.color }">{{ stat.grade }}</span>
          </div>
        </div>
      </aside>

      <section class="skill-mastery glass-card">
        <h3 class="panel-title">技能矩阵 (Skill Matrix)</h3>
        <div class="skill-grid">
          <div v-for="(skill, index) in skillData" :key="skill.name" class="skill-card" :style="{ '--animation-order': index, '--skill-color': skill.color }">
            <div class="card-glow"></div>
            <div class="skill-icon-box">
              <i :class="skill.icon"></i>
            </div>
            <div class="skill-info">
              <h4>{{ skill.name }}</h4>
              <span class="skill-tier">{{ getMasteryTier(skill.progress) }}</span>
            </div>
            <div class="energy-track">
              <div class="energy-bar" :style="{ width: skill.progress + '%' }"></div>
            </div>
          </div>
        </div>
      </section>

      <aside class="activity-timeline">
        <div class="active-quests glass-card">
          <h3 class="panel-title">活动项目 (Active Quests)</h3>
          <el-timeline>
            <el-timeline-item
              v-for="(quest, index) in activityData.quests"
              :key="index"
              :icon="quest.icon"
              :type="quest.type"
              color="#a18cd1"
              :timestamp="quest.deadline"
              placement="top"
              class="magic-timeline-item"
            >
              <div class="quest-card">
                <h4>{{ quest.title }}</h4>
                <p>{{ quest.desc }}</p>
                <el-tag size="mini" effect="plain">{{ quest.reward }}</el-tag>
              </div>
            </el-timeline-item>
          </el-timeline>
        </div>

        <div class="milestones glass-card">
          <h3 class="panel-title">研究所修程 (Milestones)</h3>
          <div class="milestone-list">
            <div v-for="milestone in activityData.milestones" :key="milestone.title" class="milestone-card">
              <i :class="milestone.icon" class="milestone-icon"></i>
              <div class="milestone-info">
                <h4>{{ milestone.title }}</h4>
                <span><i class="el-icon-time"></i> {{ milestone.date }}</span>
              </div>
            </div>
          </div>
        </div>
      </aside>
    </div>

  </div>
</template>

<script>
export default {
  name: "UserProfile",
  data() {
    return {
      // 🌟 个人核心身份（保留头像与名字逻辑）
      profileData: {
        name: this.$store?.state?.user?.name || "未知研究员", // 增加安全回退
        title: "🌟研究生物计算但爱好开发🌟 ",
        avatar: this.$store?.state?.user?.avatar || "https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png",
        level: 25, // 对应 2025/2026 年级感 
        levelExpPercent: 78,
        syncRate: 94,
      },
      // 🌟 核心六维评价 
      coreStats: [
        { label: "Algorithms (算法强度)", grade: "S", color: "#a18cd1" },
        { label: "Engineering (工程化)", grade: "A+", color: "#fbc2eb" },
        { label: "Research (科研感知)", grade: "S-", color: "#66b1ff" },
      ],
      // 🌟 技能矩阵：编程技能 
      skillData: [
        { name: "Java / SpringBoot", icon: "el-icon-cpu", progress: 92, color: "#e6a23c" },
        { name: "Python / Flask", icon: "el-icon-magic-stick", progress: 88, color: "#42b883" },
        { name: "Vue3 / TS", icon: "el-icon-monitor", progress: 85, color: "#409eff" },
        { name: "MySQL / Redis", icon: "el-icon-coin", progress: 80, color: "#f56c6c" },
        { name: "Bio-Analysis", icon: "el-icon-reading", progress: 75, color: "#a18cd1" },
        { name: "Deep Learning", icon: "el-icon-connection", progress: 70, color: "#fbc2eb" },
      ],
      // 🌟 活动与任务：学习课程、项目、爱好 
      activityData: {
        quests: [
          { title: "主线任务：Master's Thesis", desc: "推进生物计算与转录组空间分析研究", deadline: "2026-06", icon: "el-icon-medal", type: "primary", reward: "Master Degree" },
          { title: "支线：Muse Dash Modding", desc: "进行次元口袋的代码重构与 Mod 适配", deadline: "Daily", icon: "el-icon-headset", type: "success", reward: "Music Spirit +99" },
          { title: "修炼：Stable Diffusion", desc: "炼金工坊 AI 绘图模型微调与参数优化", deadline: "Ongoing", icon: "el-icon-picture", type: "warning", reward: "Artistic Sense" },
        ],
        milestones: [
          { title: "iCAN 创新创业大赛 - 智慧医疗", date: "2025-09", icon: "el-icon-trophy" }, 
          { title: "全栈开发体系：Spring + Vue 闭环", date: "2025-12", icon: "el-icon-circle-check" }, 
          { title: "生物信息算法研究启动", date: "2025-09", icon: "el-icon-aim" }, 
        ]
      }
    };
  },
  methods: {
    // 🌟 将冰冷的数字转换为修真/魔法体系的境界评级
    getMasteryTier(progress) {
      if (progress >= 90) return "觉醒 (Awakened)";
      if (progress >= 85) return "精通 (Master)";
      if (progress >= 75) return "熟练 (Adept)";
      if (progress >= 60) return "启蒙 (Initiate)";
      return "未定 (Unknown)";
    }
  }
};
</script>

<style scoped>
/* ================= 基础布局与 Glassmorphism ================= */
.profile-panel-wrapper {
  padding: 20px;
  min-height: calc(100vh - 80px);
  display: flex;
  flex-direction: column;
  gap: 20px;
  color: #2c3e50;
  /* 🌟 使用一个 Neo-Tokyo 风格的背景图，配合毛玻璃效果 */
  background-image: url('https://w.wallhaven.cc/full/8o/wallhaven-8oxj8j.jpg'); 
  background-size: cover;
  background-position: center;
}

/* 统一毛玻璃样式 */
.glass-card {
  background: rgba(255, 255, 255, 0.45);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.5);
  border-radius: 20px;
  box-shadow: 0 8px 32px rgba(31, 38, 135, 0.06);
}

.panel-title {
  margin: 0 0 20px 0;
  font-size: 18px;
  color: #303133;
}

/* ================= 顶部状态栏 ================= */
.profile-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 30px;
}
.header-info h2 {
  margin: 0 0 5px 0;
  font-size: 20px;
  color: #303133;
}
.subtitle {
  margin: 0;
  font-size: 12px;
  color: #606266;
}
.header-actions {
  display: flex;
  gap: 10px;
}
.glass-btn {
  background: rgba(255, 255, 255, 0.8);
  border: none;
  color: #a18cd1;
  box-shadow: 0 4px 15px rgba(0,0,0,0.05);
}

/* ================= 主体内容布局 ================= */
.profile-content {
  display: flex;
  gap: 20px;
  flex: 1;
  overflow: hidden;
}

/* --- 左侧：总结与同步率 --- */
.profile-summary {
  width: 300px;
  padding: 30px;
  display: flex;
  flex-direction: column;
  align-items: center;
  animation: slide-up 0.5s ease backwards;
}

.avatar-section {
  position: relative;
  margin-bottom: 25px;
}
.avatar-glow {
  position: absolute;
  inset: -10px;
  background: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%);
  border-radius: 50%;
  filter: blur(15px);
  opacity: 0.6;
}
.profile-avatar {
  width: 140px;
  height: 140px;
  border-radius: 50%;
  position: relative;
  z-index: 1;
  border: 4px solid white;
  object-fit: cover;
}

.info-section {
  text-align: center;
  width: 100%;
  margin-bottom: 30px;
}
.user-name {
  margin: 0 0 5px 0;
  font-size: 24px;
  color: #303133;
}
.user-title {
  font-size: 13px;
  color: #909399;
  margin-bottom: 15px;
}
.level-bar {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
  color: #606266;
  width: 100%;
}

.sync-rate {
  margin-top: 30px;
  text-align: center;
}
.sync-rate h3 {
  font-size: 16px;
  color: #303133;
  margin-bottom: 15px;
}
.radial-gauge {
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
}
.sync-text {
  position: absolute;
  font-size: 24px;
  font-weight: bold;
  color: #a18cd1;
}

.core-stats {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: auto;
}
.stat-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 15px;
  background: rgba(255, 255, 255, 0.4);
  border-radius: 12px;
}
.stat-label {
  font-size: 13px;
  color: #606266;
}
.stat-grade {
  font-size: 18px;
  font-weight: bold;
}

/* --- 中间：全息技能矩阵 (Skill Matrix) --- */
.skill-mastery {
  flex: 1;
  padding: 30px;
  overflow-y: auto;
  scrollbar-width: none;
  animation: slide-up 0.5s ease backwards;
  animation-delay: 0.1s;
}
.skill-mastery::-webkit-scrollbar { display: none; }

.skill-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  gap: 20px;
}

.skill-card {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 25px 15px 20px;
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 16px;
  cursor: pointer;
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  animation: slide-up 0.4s ease backwards;
  animation-delay: calc(0.2s + var(--animation-order) * 0.05s);
}

/* 悬浮时的全息光效 */
.card-glow {
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, var(--skill-color) 0%, transparent 60%);
  opacity: 0;
  transition: opacity 0.4s;
  z-index: 0;
  pointer-events: none;
  mix-blend-mode: overlay;
}

.skill-card:hover {
  transform: translateY(-8px);
  background: rgba(255, 255, 255, 0.4);
  border-color: var(--skill-color);
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1), 0 0 15px var(--skill-color);
}
.skill-card:hover .card-glow {
  opacity: 0.15;
}

/* 图标容器 */
.skill-icon-box {
  position: relative;
  z-index: 1;
  width: 50px;
  height: 50px;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 32px;
  color: var(--skill-color);
  background: rgba(255, 255, 255, 0.5);
  border-radius: 12px;
  box-shadow: inset 0 0 10px rgba(255, 255, 255, 0.8);
  margin-bottom: 15px;
  transition: transform 0.3s;
}
.skill-card:hover .skill-icon-box {
  transform: scale(1.15) rotate(5deg);
}

/* 文字信息 */
.skill-info {
  position: relative;
  z-index: 1;
  text-align: center;
  width: 100%;
}
.skill-info h4 {
  margin: 0 0 5px 0;
  font-size: 15px;
  color: #303133;
  font-weight: 600;
}
.skill-tier {
  font-size: 12px;
  color: var(--skill-color);
  font-weight: bold;
  letter-spacing: 0.5px;
  text-transform: uppercase;
}

/* 底部霓虹能量条 */
.energy-track {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: rgba(0, 0, 0, 0.05);
}
.energy-bar {
  height: 100%;
  background: var(--skill-color);
  box-shadow: 0 0 8px var(--skill-color);
  transition: width 1s ease-in-out;
}

/* --- 右侧：活动与修程 --- */
.activity-timeline {
  width: 350px;
  display: flex;
  flex-direction: column;
  gap: 20px;
  overflow-y: auto;
  scrollbar-width: none;
}
.activity-timeline::-webkit-scrollbar { display: none; }

.active-quests {
  padding: 30px;
  animation: slide-up 0.5s ease backwards;
  animation-delay: 0.2s;
}
.magic-timeline-item ::v-deep .el-timeline-item__timestamp {
  font-size: 12px;
  color: #a18cd1;
}
.quest-card {
  padding: 10px 15px;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 12px;
}
.quest-card h4 { margin: 0 0 5px 0; font-size: 14px; color: #303133; }
.quest-card p { margin: 0 0 8px 0; font-size: 12px; color: #606266; }

.milestones {
  padding: 30px;
  animation: slide-up 0.5s ease backwards;
  animation-delay: 0.3s;
}
.milestone-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}
.milestone-card {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 12px;
}
.milestone-icon {
  font-size: 24px;
  color: #a18cd1;
}
.milestone-info h4 { margin: 0 0 5px 0; font-size: 14px; color: #303133; }
.milestone-info span { font-size: 12px; color: #909399; }

/* ================= 动画特效 ================= */
@keyframes slide-up {
  from { opacity: 0; transform: translateY(30px); }
  to { opacity: 1; transform: translateY(0); }
}

/* 全局样式渗透：使 el-progress 的百分比文字变色 */
::v-deep .el-progress-circle__text {
  color: currentColor;
}
</style>