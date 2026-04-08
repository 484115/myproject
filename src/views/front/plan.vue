<template>
  <div class="learning-plan-wrapper">
    <header class="plan-header glass-card">
      <div class="header-info">
        <h2><i class="el-icon-reading"></i> 魔法导书：知识轨迹</h2>
        <p class="subtitle">记录每一次灵光乍现与代码凝结 ✧(≖ ◡ ≖✿)</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" round icon="el-icon-edit" class="magic-btn" @click="dialogVisible = true">
          镌刻新知识
        </el-button>
        <el-button round icon="el-icon-back" class="glass-btn" @click="$router.push('/front/index')">
          返回主城
        </el-button>
      </div>
    </header>

    <div class="plan-content">
      <aside class="timeline-sidebar glass-card">
        <div class="sidebar-header">
          <h3 class="sidebar-title">修炼日志</h3>
          <el-input
            v-model="searchKeyword"
            placeholder="搜索奥义名称或派系..."
            prefix-icon="el-icon-search"
            clearable
            size="small"
            class="magic-search"
          ></el-input>
        </div>

        <div class="timeline-container">
          <div 
            v-for="(note, index) in filteredNotes" 
            :key="note.id"
            class="timeline-node"
            :class="{ 'active': selectedNote && selectedNote.id === note.id }"
            @click="selectNote(note)"
            :style="{ '--animation-order': index }"
          >
            <div class="node-dot" :style="{ backgroundColor: note.tagColor }"></div>
            <div class="node-content">
              <span class="node-date">{{ note.date }}</span>
              <h4 class="node-title">{{ note.title }}</h4>
              <el-tag size="mini" effect="plain" :color="note.tagColor + '20'" :style="{ color: note.tagColor, borderColor: note.tagColor + '50' }">
                {{ note.tag }}
              </el-tag>
            </div>
          </div>
          
          <div v-if="filteredNotes.length === 0" class="no-result">
            <i class="el-icon-document-delete"></i>
            <p>未找到相关知识记录...</p>
          </div>
        </div>
      </aside>

      <main class="reading-panel">
        <transition name="fade-slide" mode="out-in">
          <div v-if="selectedNote" :key="selectedNote.id" class="note-detail glass-card">
            <div class="detail-header">
              <div class="title-row">
                <h1>{{ selectedNote.title }}</h1>
                <el-button type="primary" size="small" plain icon="el-icon-edit" class="edit-btn" @click="handleEdit(selectedNote)">
      重铸符文
    </el-button>
                <el-button type="danger" size="small" plain icon="el-icon-delete" class="delete-btn" @click="handleDelete(selectedNote)">
                  抹除记录
                </el-button>
              </div>
              <div class="meta-info">
                <span><i class="el-icon-time"></i> {{ selectedNote.date }}</span>
                <span class="tag-dot" :style="{ backgroundColor: selectedNote.tagColor }"></span>
                <span>{{ selectedNote.tag }}</span>
              </div>
            </div>
            
            <div class="detail-body custom-html-render" v-html="selectedNote.content"></div>
          </div>

          <div v-else key="empty" class="empty-state glass-card">
            <i class="el-icon-magic-stick empty-icon"></i>
            <p>翻开左侧的魔导书，重温你的修炼历程吧...</p>
          </div>
        </transition>
      </main>
    </div>
    
   <el-dialog
  :title="isEdit ? ' 🌟  重铸知识符文' : ' ✨  镌刻新的知识符文'"
  :visible.sync="dialogVisible"
  width="600px"
  custom-class="glass-dialog"
  @close="resetForm" 
>
    
      <el-form :model="newNote" label-width="80px">
        <el-form-item label="奥义名称">
          <el-input v-model="newNote.title" placeholder="例如：Vue3 组合式 API 探究"></el-input>
        </el-form-item>
        <el-form-item label="所属派系">
          <el-select v-model="newNote.tag" placeholder="选择标签" style="width: 100%;">
            <el-option label="前端开发" value="前端开发"></el-option>
            <el-option label="后端架构" value="后端架构"></el-option>
            <el-option label="服务器运维" value="服务器运维"></el-option>
            <el-option label="脚本与爬虫" value="脚本与爬虫"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="符文代码">
          <el-input 
            type="textarea" 
            :rows="8" 
            v-model="newNote.content" 
            placeholder="如有代码用``` ``` 引起来 `  
        比如：
            这是一个测试文字：
            ```java
            public class Test {}
            ```
            代码下面还能继续写总结文字哦！">
          </el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false" round>放 弃</el-button>
        <el-button type="primary" @click="saveNote" round>凝 结</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
// 假设你的 api 放在 @/api/notes 中，根据实际情况修改路径
// 为了避免和 methods 里的 saveNote 重名，将引入的 saveNote 重命名为 apiSaveNote
import { fetchNotes, saveNote as apiSaveNote, deleteNote ,updateNote} from '@/api/learning'; 

export default {
  name: "LearningPlan",
  data() {
    return {
      dialogVisible: false,
      selectedNote: null,
      searchKeyword: "", // 搜索关键词
      // === 新增：编辑状态标识 ===
      isEdit: false,
      editId: null,
      newNote: {
        title: '',
        tag: '',
        content: ''
      },
      notesData: [], // 🌟 清空模拟数据，初始化为空数组
      
      // 提取颜色配置，方便在请求到数据后映射颜色
      tagColors: {
        "前端开发": "#42b883",
        "后端架构": "#6db33f",
        "服务器运维": "#f5a623",
        "脚本与爬虫": "#3776ab",
      }
    };
  },
  computed: {
    // 核心搜索过滤逻辑（这里保留了前端过滤体验，如果你想用后端的 keyword 搜索，可以改写 watch）
    filteredNotes() {
      if (!this.searchKeyword) return this.notesData;

      const keyword = this.searchKeyword.toLowerCase();
      return this.notesData.filter(note =>
        note.title.toLowerCase().includes(keyword) ||
        note.tag.toLowerCase().includes(keyword)
      );
    }
  },
  watch: {
    searchKeyword() {
      if (this.filteredNotes.length > 0) {
        this.selectedNote = this.filteredNotes[0];
      } else {
        this.selectedNote = null;
      }
    }
  },
  mounted() {
    // 🌟 组件挂载时，发起真实数据请求
    this.getNotesList();
  },
  methods: {
    // === 点击编辑按钮触发 ===
    handleEdit(note) {
      this.isEdit = true;
      this.editId = note.id;
      
      // 核心：优先使用后端存储的原始文本(rawContent)
      // 如果后端没存，则尝试把简单的 HTML 还原成文本（应急处理）
      let recoverContent = note.rawContent;
      if (!recoverContent) {
        recoverContent = note.content
          .replace(/<br>/g, '\n')
          .replace(/<\/p><pre><code class=".*?">/g, '\n```\n')
          .replace(/<\/code><\/pre><p>/g, '\n```\n')
          .replace(/<pre><code class=".*?">/g, '```\n')
          .replace(/<\/code><\/pre>/g, '\n```')
          .replace(/<p>/g, '')
          .replace(/<\/p>/g, '\n');
      }

      // 将数据回显到表单
      this.newNote = {
        title: note.title,
        tag: note.tag,
        content: recoverContent
      };
      
      this.dialogVisible = true;
    },
    // === 新增：重置表单方法（在 Dialog 关闭时触发） ===
    resetForm() {
      this.isEdit = false;
      this.editId = null;
      this.newNote = { title: '', tag: '', content: '' };
    },
    
    // --- 新增：获取记录列表 ---
    async getNotesList() {
      try {
        // 请求接口获取数据
        const res = await fetchNotes();
        console.log("🌟 后端返回的完整数据结构:", res);
        // 根据你的后端返回结构调整，假设返回的是 { code: 200, data: [...] }，或者直接是数组
        let list = res.data || res || []; 
        
        // 如果后端没有存 tagColor，我们在这里前端动态映射一下颜色
        this.notesData = list.map(item => {
          return {
            ...item,
            tagColor: item.tagColor || this.tagColors[item.tag] || '#909399'
          }
        });

        // 默认选中第一条
        if (this.notesData.length > 0 && !this.selectedNote) {
          this.selectedNote = this.notesData[0];
        }
      } catch (error) {
        console.error("加载魔导书失败:", error);
        this.$message.error("魔导书数据读取失败，请检查网络共鸣！");
      }
    },

    selectNote(note) {
      this.selectedNote = note;
    },

    // --- 改造：删除记录逻辑 ---
    handleDelete(note) {
      this.$confirm(`此操作将从你的魔导书中永久抹除奥义【${note.title}】，是否继续？`, '执行抹除协议', {
        confirmButtonText: '强制抹除',
        cancelButtonText: '取消',
        type: 'error',
        customClass: 'glass-confirm'
      }).then(async () => {
        try {
          // 🌟 调用删除 API
          await deleteNote(note.id);
          this.$message.success(" 💥  记录已被成功抹除！");
          
          // 重新拉取最新数据
          await this.getNotesList();
          
          // 处理选中状态
          if (this.filteredNotes.length > 0) {
            this.selectedNote = this.filteredNotes[0];
          } else {
            this.selectedNote = null;
          }
        } catch (error) {
          this.$message.error("抹除失败，魔力受到干扰！");
        }
      }).catch(() => {
        this.$message.info("已中止抹除协议。");
      });
    },

    // --- 改造：保存新增逻辑 ---
    async saveNote() {
      if (!this.newNote.title || !this.newNote.content) {
        this.$message.warning("请补全奥义的名称和内容！");
        return;
      }
      
      // 1. 转义安全字符
      let safeContent = this.newNote.content
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;");
      let finalHtml = "";
      
      // 🌟 绝招一：专业 Markdown 解析
      if (safeContent.includes("```")) {
        finalHtml = safeContent.replace(/```([a-zA-Z]*)\n([\s\S]*?)```/g, (match, lang, code) => {
          const languageClass = lang ? `language-${lang}` : 'language-java';
          return `</p><pre><code class="${languageClass}">${code}</code></pre><p>`;
        });
        finalHtml = `<p>${finalHtml.replace(/\n/g, '<br>')}</p>`;
        finalHtml = finalHtml.replace(/<p>(?:\s*|<br>)<\/p>/g, '');
      }
      // 🌟 绝招二：自动智能切割
      else {
        const codeMarkers = ["package ", "import ", "public class ", "@Data", "function ", "const ", "&lt;template&gt;"];
        let codeStartIndex = -1;
        for (let marker of codeMarkers) {
          let index = safeContent.indexOf(marker);
          if (index !== -1 && (codeStartIndex === -1 || index < codeStartIndex)) {
            codeStartIndex = index;
          }
        }
        if (codeStartIndex > 0) {
          let introText = safeContent.substring(0, codeStartIndex).trim();
          let codeText = safeContent.substring(codeStartIndex);
          finalHtml = `<p>${introText.replace(/\n/g, '<br>')}</p>`;
          finalHtml += `<pre><code class="language-java">${codeText}</code></pre>`;
        } else if (codeStartIndex === 0) {
          finalHtml = `<pre><code class="language-java">${safeContent}</code></pre>`;
        } else {
          finalHtml = `<p>${safeContent.replace(/\n/g, '<br>')}</p>`;
        }
      }

      // 🌟 组装数据并调用 API
      try {
        const payload = {
          title: this.newNote.title,
          tag: this.newNote.tag || '未分类',
          content: finalHtml,
          rawContent: this.newNote.content, // 【极度推荐】把原始未转义的文本也传给后端，方便下次编辑完美回显
          date: new Date().toISOString().split('T')[0],
          tagColor: this.tagColors[this.newNote.tag] || '#909399'
        };

        // 区分是更新还是新增
        if (this.isEdit) {
          payload.id = this.editId; // 加上当前编辑的 ID
          await updateNote(payload);
          this.$message.success(" ✨ 符文重铸成功！");
        } else {
          await apiSaveNote(payload);
          this.$message.success(" ✨ 新知识已永久凝结在魔导书中！");
        }
        this.dialogVisible = false;
        
        // 重置表单
        this.newNote = { title: '', tag: '', content: '' };
        this.searchKeyword = ""; 
        
        // 重新拉取列表，保证数据最新
        await this.getNotesList();
        
        // 将焦点切回刚操作的数据
        if (this.isEdit) {
           this.selectedNote = this.notesData.find(item => item.id === this.editId) || this.notesData[0];
        } else {
           this.selectedNote = this.notesData[0];
        }

      } catch (error) {
        this.$message.error("知识凝结失败，请检查魔力流动（网络状态）！");
      }
    }
  }
};
</script>

<style scoped>
/* ================= 基础布局 ================= */
.learning-plan-wrapper {
  padding: 20px;
  min-height: calc(100vh - 80px);
  display: flex;
  flex-direction: column;
  gap: 20px;
  color: #2c3e50;
  background: transparent !important;
}

/* 统一毛玻璃样式 */
.glass-card {
  background: rgba(255, 255, 255, 0.55);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.7);
  border-radius: 24px;
  box-shadow: 0 8px 32px rgba(31, 38, 135, 0.06);
}

/* ================= 顶部状态栏 ================= */
.plan-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 35px;
}
.header-info h2 {
  margin: 0 0 5px 0;
  font-size: 22px;
  color: #303133;
}
.subtitle {
  margin: 0;
  font-size: 13px;
  color: #606266;
}
.header-actions {
  display: flex;
  gap: 15px;
}
.magic-btn {
  background: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%);
  border: none;
  box-shadow: 0 4px 15px rgba(161, 140, 209, 0.4);
  color: white;
  font-weight: bold;
  transition: transform 0.2s;
}
.magic-btn:hover {
  transform: translateY(-2px);
}
.glass-btn {
  background: rgba(255, 255, 255, 0.8);
  border: none;
  color: #606266;
}

/* ================= 主体内容区 (左右分栏) ================= */
.plan-content {
  display: flex;
  gap: 25px;
  flex: 1;
  overflow: hidden;
}

/* --- 左侧时光轴与搜索框 --- */
.timeline-sidebar {
  width: 320px;
  display: flex;
  flex-direction: column;
}
.sidebar-header {
  padding: 25px 15px 15px;
  border-bottom: 1px solid rgba(255,255,255,0.4);
}
.sidebar-title {
  margin: 0 0 15px 10px;
  font-size: 18px;
  color: #303133;
}
.magic-search ::v-deep .el-input__inner {
  background: rgba(255, 255, 255, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.8);
  border-radius: 12px;
  color: #303133;
  transition: all 0.3s;
}
.magic-search ::v-deep .el-input__inner:focus {
  background: rgba(255, 255, 255, 0.9);
  border-color: #a18cd1;
  box-shadow: 0 0 10px rgba(161, 140, 209, 0.2);
}

.timeline-container {
  flex: 1;
  padding: 15px 15px 25px 35px;
  overflow-y: auto;
  position: relative;
  scrollbar-width: none;
}
.timeline-container::-webkit-scrollbar { display: none; }
.timeline-container::before {
  content: '';
  position: absolute;
  left: 25px;
  top: 20px;
  bottom: 20px;
  width: 2px;
  background: rgba(64, 158, 255, 0.2);
}

.timeline-node {
  position: relative;
  padding: 15px;
  margin-bottom: 15px;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  border: 1px solid transparent;
  animation: slide-in-left 0.5s ease backwards;
  animation-delay: calc(var(--animation-order) * 0.1s);
}
@keyframes slide-in-left {
  from { opacity: 0; transform: translateX(-20px); }
  to { opacity: 1; transform: translateX(0); }
}

.timeline-node:hover {
  background: rgba(255, 255, 255, 0.6);
  transform: translateX(5px);
}
.timeline-node.active {
  background: rgba(255, 255, 255, 0.9);
  border-color: rgba(64, 158, 255, 0.3);
  box-shadow: 0 4px 15px rgba(0,0,0,0.05);
}

.node-dot {
  position: absolute;
  left: -16px;
  top: 20px;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  border: 2px solid #fff;
  box-shadow: 0 0 0 2px rgba(255,255,255,0.5);
  transition: all 0.3s;
}
.timeline-node.active .node-dot {
  transform: scale(1.3);
  box-shadow: 0 0 10px currentColor;
}

.node-content {
  margin-left: 5px;
}
.node-date {
  font-size: 12px;
  color: #909399;
}
.node-title {
  margin: 5px 0 10px 0;
  font-size: 15px;
  color: #303133;
  line-height: 1.4;
}

.no-result {
  text-align: center;
  color: #909399;
  padding-top: 40px;
  font-size: 14px;
}
.no-result i {
  font-size: 36px;
  margin-bottom: 10px;
  color: #c0c4cc;
}

/* --- 右侧阅读面板 --- */
.reading-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.note-detail {
  padding: 40px;
  flex: 1;
  overflow-y: auto;
}
.empty-state {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
}
.empty-icon {
  font-size: 60px;
  margin-bottom: 20px;
  color: #c0c4cc;
}

.detail-header {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px dashed rgba(0,0,0,0.1);
}
.title-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
}
.title-row h1 {
  margin: 0;
  font-size: 28px;
  color: #2c3e50;
  flex: 1;
}
.delete-btn {
  margin-left: 20px;
  border-radius: 12px;
  background: rgba(245, 108, 108, 0.1);
  border-color: rgba(245, 108, 108, 0.3);
}
.delete-btn:hover {
  background: #f56c6c;
  color: white;
}

.meta-info {
  display: flex;
  align-items: center;
  gap: 15px;
  font-size: 14px;
  color: #606266;
}
.tag-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

/* --- 🌟 核心视觉：炫酷代码块显示 --- */
.custom-html-render {
  font-size: 15px;
  line-height: 1.8;
  color: #303133;
}
.custom-html-render ::v-deep p {
  margin-bottom: 15px;
}
.custom-html-render ::v-deep code:not(pre code) {
  background: rgba(64, 158, 255, 0.1);
  color: #409EFF;
  padding: 2px 6px;
  border-radius: 6px;
  font-family: Consolas, Monaco, monospace;
}
.custom-html-render ::v-deep pre {
  background: rgba(30, 32, 34, 0.85);
  backdrop-filter: blur(10px);
  padding: 20px;
  border-radius: 16px;
  overflow-x: auto;
  margin: 20px 0;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
  border: 1px solid rgba(255,255,255,0.1);
  position: relative;
}
.custom-html-render ::v-deep pre::before {
  content: '';
  display: block;
  margin-bottom: 15px;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #fc625d;
  box-shadow: 20px 0 0 #fdbc40, 40px 0 0 #35cd4b;
}
.custom-html-render ::v-deep pre code {
  color: #e6e8eb;
  font-family: 'Fira Code', Consolas, Monaco, monospace;
  font-size: 14px;
  line-height: 1.5;
  text-shadow: 0 1px 2px rgba(0,0,0,0.3); 
}

/* ================= 动画特效 ================= */
.fade-slide-enter-active, .fade-slide-leave-active {
  transition: all 0.4s cubic-bezier(0.25, 0.8, 0.25, 1);
}
.fade-slide-enter {
  opacity: 0;
  transform: translateY(20px) scale(0.98);
}
.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-20px) scale(0.98);
}

::v-deep .glass-dialog {
  background: rgba(255, 255, 255, 0.85) !important;
  backdrop-filter: blur(20px);
  border-radius: 20px;
}
</style>

