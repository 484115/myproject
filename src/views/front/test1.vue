<template>
  <div class="expo-container">
    
    <div class="controls-panel glass-card">
      <div class="control-group">
        <span class="label"><i class="el-icon-view"></i> 观测模式：</span>
        <el-radio-group v-model="viewMode" size="small" @change="clearSelection">
          <el-radio-button label="grid"><i class="el-icon-menu"></i> 网格阵列</el-radio-button>
          <el-radio-button label="carousel"><i class="el-icon-picture-outline"></i> 幻影轮播</el-radio-button>
        </el-radio-group>
      </div>

      <div class="control-group" v-show="!selectedItem">
        <span class="label"><i class="el-icon-magic-stick"></i> 维度过滤：</span>
        <el-radio-group v-model="filterCategory" size="small">
          <el-radio-button label="全部">全维度</el-radio-button>
          <el-radio-button label="场景">场景</el-radio-button>
          <el-radio-button label="角色">角色</el-radio-button>
          <el-radio-button label="物品">圣遗物</el-radio-button>
        </el-radio-group>
      </div>

      <div class="control-group" v-show="!selectedItem">
        <span class="label"><i class="el-icon-sort"></i> 排序法则：</span>
        <el-select v-model="sortBy" size="small" style="width: 120px;">
          <el-option label="时间降序" value="dateDesc"></el-option>
          <el-option label="时间升序" value="dateAsc"></el-option>
          <el-option label="画质优先" value="resolution"></el-option>
        </el-select>
      </div>

      <div class="control-group" v-show="!selectedItem" style="margin-left: auto;">
         <el-button type="primary" icon="el-icon-upload" round @click="dialogVisible = true">注入新资源</el-button>
      </div>
    </div>

    <div class="display-area">
      <transition name="fade-transform" mode="out-in">
        
        <div v-if="selectedItem" key="detail" class="detail-view">
          <el-button class="back-btn glass-btn" @click="clearSelection" icon="el-icon-back" round>
            返回观测
          </el-button>
          <div class="detail-content">
            <div class="detail-image-box">
              <img :src="selectedItem.url" :alt="selectedItem.title" class="hero-image" />
              <div class="glow-effect"></div>
            </div>
            <div class="detail-info glass-card">
              <h2>{{ selectedItem.title }}</h2>
              <div class="tags">
                <el-tag effect="dark" :color="getCategoryColor(selectedItem.category)" style="border:none">
                  {{ selectedItem.category }}
                </el-tag>
                <el-tag effect="plain" type="warning"><i class="el-icon-monitor"></i> {{ selectedItem.resolution }}</el-tag>
                <el-tag effect="plain" type="info"><i class="el-icon-time"></i> {{ selectedItem.dateAdded }}</el-tag>
              </div>
              <p class="description">
                “检测到高浓度能量波动。该资产的视觉重构已完成，随时可以投影到主现实位面。”
                <br><br>
                系统备注：数据完整度 100%，无污染迹象。
              </p>
              <div class="action-buttons">
                <el-button type="primary" round icon="el-icon-download" @click="downloadImage(selectedItem)">提取资源</el-button>
                <el-button round icon="el-icon-star-off" @click="setDesktopBg(selectedItem)">设为桌面</el-button>
                <el-button type="danger" round icon="el-icon-delete" style="margin-left: auto;" @click="handleDelete(selectedItem)">执行销毁</el-button>
              </div>
            </div>
          </div>
        </div>

        <div v-else key="list" class="list-container">
          
          <transition-group 
            v-if="viewMode === 'grid'" 
            name="magic-list" 
            tag="div" 
            class="grid-view"
          >
            <div 
              v-for="item in processedList" 
              :key="item.id" 
              class="grid-card glass-card"
              @click="selectItem(item)"
            >
              <div class="image-wrapper">
                <img :src="item.url" loading="lazy" />
                <div class="overlay">
                  <i class="el-icon-zoom-in"></i>
                </div>
              </div>
              <div class="card-footer">
                <span class="title">{{ item.title }}</span>
                <span class="res">{{ item.resolution }}</span>
              </div>
            </div>
          </transition-group>

          <div v-else-if="viewMode === 'carousel'" class="carousel-view">
            <div class="carousel-track">
              <div 
                v-for="item in processedList" 
                :key="item.id" 
                class="carousel-item glass-card"
                @click="selectItem(item)"
              >
                <img :src="item.url" />
                <div class="carousel-info">
                  <h3>{{ item.title }}</h3>
                  <el-tag size="mini" effect="dark" :color="getCategoryColor(item.category)" style="border:none">
                    {{ item.category }}
                  </el-tag>
                </div>
              </div>
            </div>
          </div>

        </div>
      </transition>
    </div>

    <el-dialog
      title="✨ 注入新资源"
      :visible.sync="dialogVisible"
      width="500px"
      custom-class="glass-dialog"
    >
      <el-form ref="addForm" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="资源代号" prop="title">
          <el-input v-model="form.title" placeholder="如：次元之门：星尘港"></el-input>
        </el-form-item>
        
        <el-form-item label="维度分类" prop="category">
          <el-select v-model="form.category" placeholder="选择分类" style="width: 100%;">
            <el-option label="场景" value="场景"></el-option>
            <el-option label="角色" value="角色"></el-option>
            <el-option label="物品" value="物品"></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="解析度" prop="resolution">
          <el-select v-model="form.resolution" placeholder="选择画质" style="width: 100%;">
            <el-option label="1080p" value="1080p"></el-option>
            <el-option label="2K" value="2K"></el-option>
            <el-option label="4K" value="4K"></el-option>
          </el-select>
        </el-form-item>
        <!-- 本地改成action="http://localhost:8080/ossfile/upload"  -->
        <el-form-item label="资源文件" prop="url">
          <el-upload
            class="magic-uploader"
            
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
          >
            <img v-if="form.url" :src="form.url" class="uploaded-image">
            <div v-else class="upload-placeholder">
              <i class="el-icon-plus"></i>
              <span>点击建立传输通道</span>
            </div>
          </el-upload>
        </el-form-item>
      </el-form>
      
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false" round>取 消</el-button>
        <el-button type="primary" @click="submitAdd" round :loading="submitting">确认注入</el-button>
      </span>
    </el-dialog>

  </div>
</template>

<script>
// 引入 API 接口
import { getResourceList, addResource, deleteResource } from '@/api/resource'
// 引入获取 Token 的工具 (注意核对你项目的实际路径)
import { getToken } from '@/utils/auth' 

export default {
  name: "ResourceExpo",
  data() {
    return {
      uploadUrl: process.env.VUE_APP_BASE_API + '/ossfile/upload',
      viewMode: "grid",       
      filterCategory: "全部",  
      sortBy: "dateDesc",     
      selectedItem: null,     
      imagesData: [],

      // 表单相关
      dialogVisible: false,
      submitting: false,
      form: {
        title: '',
        category: '',
        resolution: '',
        url: '' // 上传成功后会存入阿里云 OSS 返回的链接
      },
      rules: {
        title: [{ required: true, message: '请输入资源代号', trigger: 'blur' }],
        category: [{ required: true, message: '请选择分类', trigger: 'change' }],
        resolution: [{ required: true, message: '请选择解析度', trigger: 'change' }],
        url: [{ required: true, message: '请先建立传输通道上传图片', trigger: 'change' }]
      },
      
      // 上传请求头，携带 Token 防止被后端拦截
      uploadHeaders: {
        Authorization: 'Bearer ' + getToken(),
        token: getToken() 
      }
    };
  },
  computed: {
    // 过滤与排序逻辑
    processedList() {
      let result = this.imagesData;

      if (this.filterCategory !== "全部") {
        result = result.filter(item => item.category === this.filterCategory);
      }

      result = result.slice().sort((a, b) => {
        if (this.sortBy === 'dateDesc') {
          return new Date(b.dateAdded) - new Date(a.dateAdded);
        } else if (this.sortBy === 'dateAsc') {
          return new Date(a.dateAdded) - new Date(b.dateAdded);
        } else if (this.sortBy === 'resolution') {
          const resWeight = { '4K': 3, '2K': 2, '1080p': 1 };
          return (resWeight[b.resolution] || 0) - (resWeight[a.resolution] || 0);
        }
      });

      return result;
    }
  },
  created() {
    this.fetchData();
  },
  methods: {
    // 拉取后端数据
    fetchData() {
      getResourceList().then(response => {
        this.imagesData = response.data;
      }).catch(error => {
        console.error(error);
        this.$message.error("异世界信号微弱，获取资源失败！");
      });
    },
    //设为桌面
    // 设为桌面
    setDesktopBg(item) {
      console.log('🚀 [资源库] 准备发射壁纸链接:', item.url);
      
      if (!item.url) {
        this.$message.error('这个资产没有图片链接，无法设置！');
        return;
      }

      // 1. 通过全局总线发送广播
      this.$bus.$emit('change-desktop-bg', item.url);
      
      // 2. 存入浏览器缓存
      localStorage.setItem('anime_desktop_bg', item.url);
      
      // 3. 弹出成功提示
      this.$message({
        message: `✨ 空间魔法生效！已将 [${item.title}] 设为主城背景！`,
        type: 'success'
      });
    },
    // --- 上传相关逻辑 ---
    handleUploadSuccess(res, file) {
      if (res.code === 20000) {
        this.form.url = res.data; // 接收 OSS 返回的绝对路径
        this.$message.success('传输通道建立，资源已就绪！');
      } else {
        this.$message.error(res.message || '传输失败！');
      }
    },
    beforeUpload(file) {
      const isImage = file.type === 'image/jpeg' || file.type === 'image/png' || file.type === 'image/gif';
      const isLt10M = file.size / 1024 / 1024 < 100;
      if (!isImage) {
        this.$message.error('异世界通道只能传输 JPG/PNG/GIF 格式的图像！');
      }
      if (!isLt10M) {
        this.$message.error('能量过载！上传资源大小不能超过 10MB！');
      }
      return isImage && isLt10M;
    },

    // 提交注入 (入库)
    submitAdd() {
      this.$refs.addForm.validate(valid => {
        if (valid) {
          this.submitting = true;
          addResource(this.form).then(() => {
            this.$message.success("✨ 资源注入成功！");
            this.dialogVisible = false;
            this.fetchData(); // 刷新列表
            this.form.url = ''; // 清空图片
            this.$refs.addForm.resetFields(); 
          }).catch(() => {
            this.$message.error("注入失败，空间震荡异常。");
          }).finally(() => {
            this.submitting = false;
          });
        }
      });
    },

    // 执行销毁 (删除)
    handleDelete(item) {
      this.$confirm(`警告：此操作将永久抹除资产 [${item.title}]，是否继续？`, '执行销毁协议', {
        confirmButtonText: '强制销毁',
        cancelButtonText: '取消',
        type: 'error',
        customClass: 'glass-confirm'
      }).then(() => {
        deleteResource(item.id).then(() => {
          this.$message.success("💥 资源已从当前位面抹除。");
          this.clearSelection(); 
          this.fetchData();      
        }).catch(() => {
          this.$message.error("抹除失败，目标具有高位防御机制。");
        });
      }).catch(() => {
        this.$message.info("已中止销毁协议。");
      });
    },

    // --- 界面辅助逻辑 ---
    selectItem(item) {
      this.selectedItem = item;
      // 通知 Front 面板：开启临时沉浸背景！
      this.$bus.$emit('preview-desktop-bg', item.url);
    },
    // 🌟 点击返回，退出详情（发送恢复信号）
    clearSelection() {
      this.selectedItem = null;
      // 通知 Front 面板：取消预览，恢复原本的主城背景！
      this.$bus.$emit('restore-desktop-bg');
    },
    
    getCategoryColor(category) {
      const colors = {
        '场景': '#409EFF', 
        '角色': '#F56C6C', 
        '物品': '#E6A23C'  
      };
      return colors[category] || '#909399';
    },
    downloadImage(item) {
      window.open(item.url, '_blank');
      this.$message.success("已请求提取，请在异位面接收。");
    }
  }
};
</script>

<style scoped>
/* ================= 基础容器 ================= */
.expo-container {
  padding: 20px;
  min-height: calc(100vh - 100px);
  color: #2c3e50;
  background: transparent !important;
}

/* 统一毛玻璃样式 */
.glass-card {
  background: rgba(255, 255, 255, 0.65);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1px solid rgba(255, 255, 255, 0.5);
  box-shadow: 0 8px 32px rgba(31, 38, 135, 0.05);
}

.glass-btn {
  background: rgba(255, 255, 255, 0.8);
  border: none;
  box-shadow: 0 4px 15px rgba(0,0,0,0.05);
  color: #409EFF;
  font-weight: bold;
}

/* ================= 1. 顶部控制台 ================= */
.controls-panel {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  padding: 15px 25px;
  border-radius: 20px;
  margin-bottom: 30px;
  align-items: center;
}
.control-group {
  display: flex;
  align-items: center;
  gap: 10px;
}
.label {
  font-size: 14px;
  font-weight: bold;
  color: #606266;
}

/* ================= 2. 网格阵列 (Grid View) ================= */
.grid-view {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 25px;
}

.grid-card {
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}
.grid-card:hover {
  transform: translateY(-8px) scale(1.02);
  box-shadow: 0 15px 40px rgba(64, 158, 255, 0.2);
  border-color: rgba(64, 158, 255, 0.3);
}

.image-wrapper {
  position: relative;
  height: 180px;
  overflow: hidden;
}
.image-wrapper img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}
.grid-card:hover .image-wrapper img {
  transform: scale(1.1); 
}
.overlay {
  position: absolute;
  inset: 0;
  background: rgba(0,0,0,0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
}
.grid-card:hover .overlay {
  opacity: 1;
}
.overlay i {
  color: white;
  font-size: 36px;
  transform: scale(0.5);
  transition: transform 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}
.grid-card:hover .overlay i {
  transform: scale(1);
}

.card-footer {
  padding: 15px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.card-footer .title {
  font-weight: 600;
  font-size: 15px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.card-footer .res {
  font-size: 12px;
  background: rgba(64, 158, 255, 0.1);
  color: #409EFF;
  padding: 2px 8px;
  border-radius: 10px;
}

/* ================= 3. 幻影轮播 (Carousel View) ================= */
.carousel-view {
  width: 100%;
  overflow-x: auto;
  padding: 20px 0;
  scrollbar-width: none; 
}
.carousel-view::-webkit-scrollbar { display: none; }

.carousel-track {
  display: flex;
  gap: 30px;
  padding: 0 20px;
}
.carousel-item {
  min-width: 350px;
  height: 250px;
  border-radius: 20px;
  overflow: hidden;
  position: relative;
  cursor: pointer;
  transition: all 0.5s;
}
.carousel-item:hover {
  transform: scale(1.05);
  box-shadow: 0 20px 40px rgba(0,0,0,0.15);
}
.carousel-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.carousel-info {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 40px 20px 20px;
  background: linear-gradient(to top, rgba(0,0,0,0.8), transparent);
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
}
.carousel-info h3 { margin: 0; font-size: 18px; }

/* ================= 4. 详情聚焦 (Detail View) ================= */
.detail-view {
  animation: scale-up 0.4s cubic-bezier(0.165, 0.84, 0.44, 1) forwards;
}
@keyframes scale-up {
  from { opacity: 0; transform: scale(0.95) translateY(20px); }
  to { opacity: 1; transform: scale(1) translateY(0); }
}

.back-btn { margin-bottom: 20px; }

.detail-content {
  display: flex;
  gap: 40px;
  align-items: flex-start;
}
.detail-image-box {
  flex: 2;
  position: relative;
}
.hero-image {
  width: 100%;
  border-radius: 24px;
  box-shadow: 0 20px 50px rgba(0,0,0,0.2);
  position: relative;
  z-index: 2;
}
.glow-effect {
  position: absolute;
  inset: 5%;
  background: inherit;
  filter: blur(40px);
  z-index: 1;
  opacity: 0.6;
}

.detail-info {
  flex: 1;
  padding: 30px;
  border-radius: 24px;
}
.detail-info h2 {
  margin: 0 0 20px 0;
  font-size: 28px;
  color: #303133;
}
.tags {
  display: flex;
  gap: 10px;
  margin-bottom: 25px;
}
.description {
  color: #606266;
  line-height: 1.8;
  margin-bottom: 30px;
}
.action-buttons {
  display: flex;
  gap: 15px;
}

/* ================= Vue 魔法动画 ================= */
.fade-transform-enter-active, .fade-transform-leave-active {
  transition: all 0.3s ease;
}
.fade-transform-enter, .fade-transform-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

.magic-list-move {
  transition: transform 0.6s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}
.magic-list-enter-active, .magic-list-leave-active {
  transition: all 0.4s ease;
}
.magic-list-enter, .magic-list-leave-to {
  opacity: 0;
  transform: scale(0.5) translateY(30px);
}
.magic-list-leave-active {
  position: absolute; 
}

/* ================= 针对弹窗的全局样式渗透 ================= */
::v-deep .glass-dialog {
  background: rgba(255, 255, 255, 0.85) !important;
  backdrop-filter: blur(20px);
  border-radius: 16px;
}

/* ================= 魔法上传框样式 ================= */
.magic-uploader ::v-deep .el-upload {
  border: 2px dashed rgba(64, 158, 255, 0.4);
  border-radius: 12px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 100%;
  height: 160px;
  background: rgba(255, 255, 255, 0.4);
  transition: all 0.3s;
}
.magic-uploader ::v-deep .el-upload:hover {
  border-color: #409EFF;
  background: rgba(64, 158, 255, 0.1);
  box-shadow: 0 0 15px rgba(64, 158, 255, 0.3);
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  height: 100%;
  color: #8c939d;
}
.upload-placeholder i {
  font-size: 32px;
  margin-bottom: 10px;
  color: #409EFF;
  transition: transform 0.3s;
}
.magic-uploader ::v-deep .el-upload:hover .upload-placeholder i {
  transform: scale(1.2);
}

.uploaded-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
</style>