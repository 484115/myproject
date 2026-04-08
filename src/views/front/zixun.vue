<template>
  <div class="chat-container">
    <h1>AI 咨询顾问</h1>
    <div class="chat-window" ref="chatWindow">
      <div v-for="message in messages" :key="message.id" class="message-wrapper">
        <div class="message" :class="message.sender">
          <p>{{ message.text }}</p>
        </div>
      </div>
      <div v-if="isLoading" class="message-wrapper">
        <div class="message ai">
          <p class="loading-dots"><span>.</span><span>.</span><span>.</span></p>
        </div>
      </div>
    </div>
    <div class="input-area">
      <input
        v-model="userInput"
        @keyup.enter="sendMessage"
        placeholder="请输入您的问题..."
        :disabled="isLoading"
      />
      <button @click="sendMessage" :disabled="isLoading">发送</button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'AiConsultation',
  data() {
    return {
      // 1. 所有响应式状态都定义在这里
      userInput: '',
      messages: [
        { id: Date.now(), text: '您好！我是您的 AI 咨询顾问，有什么可以帮助您的吗？', sender: 'ai' }
      ],
      isLoading: false,
    };
  },
  methods: {
    // 2. 所有方法都定义在这里
    async scrollToBottom() {
      // 5. 使用 this.$nextTick 等待 DOM 更新
      await this.$nextTick();
      // 4. 使用 this.$refs 访问模板引用
      if (this.$refs.chatWindow) {
        this.$refs.chatWindow.scrollTop = this.$refs.chatWindow.scrollHeight;
      }
    },

    async sendMessage() {
      // 3. 使用 this 访问 data 中的属性
      const text = this.userInput.trim();
      if (!text || this.isLoading) return;

      // 将用户消息添加到聊天记录
      this.messages.push({
        id: Date.now(),
        text: text,
        sender: 'user',
      });
      this.userInput = '';
      this.scrollToBottom(); // 使用 this 调用组件内的其他方法

      // 设置加载状态
      this.isLoading = true;

      try {
        // 发送请求到 Flask 后端 (这部分逻辑不变)
        const response = await fetch('http://127.0.0.1:5000/api/chat', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
          },
          body: JSON.stringify({ message: text }),
        });

        if (!response.ok) {
          throw new Error('网络请求失败');
        }

        const data = await response.json();
        const aiReply = data.reply;

        // 将 AI 的回复添加到聊天记录
        this.messages.push({
          id: Date.now() + 1, // 确保 key 唯一
          text: aiReply,
          sender: 'ai',
        });

      } catch (error) {
        console.error('与 AI 服务通信失败:', error);
        this.messages.push({
          id: Date.now() + 1,
          text: '抱歉，服务暂时出现问题，请稍后再试。',
          sender: 'ai',
        });
      } finally {
        // 取消加载状态并滚动到底部
        this.isLoading = false;
        this.scrollToBottom();
      }
    }
  }
};
</script>

<style scoped>
/* 样式部分完全不需要修改，可以直接复用 */
.chat-container {
  max-width: 600px;
  margin: 40px auto;
  border: 1px solid #ccc;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  height: 80vh;
  font-family: Arial, sans-serif;
  box-shadow: 0 4px 10px rgba(0,0,0,0.1);
}

h1 {
  text-align: center;
  padding: 15px;
  margin: 0;
  background-color: #42b983;
  color: white;
  border-top-left-radius: 8px;
  border-top-right-radius: 8px;
  font-size: 1.2em;
}

.chat-window {
  flex-grow: 1;
  overflow-y: auto;
  padding: 20px;
  background-color: #f9f9f9;
}

.message-wrapper {
  display: flex;
  margin-bottom: 15px;
}

.message {
  max-width: 70%;
  padding: 10px 15px;
  border-radius: 18px;
  line-height: 1.5;
}

.message.user {
  background-color: #007bff;
  color: white;
  margin-left: auto;
  border-bottom-right-radius: 4px;
}

.message.ai {
  background-color: #e9e9eb;
  color: #333;
  margin-right: auto;
  border-bottom-left-radius: 4px;
}

.input-area {
  display: flex;
  padding: 15px;
  border-top: 1px solid #ccc;
  background-color: #fff;
}

input {
  flex-grow: 1;
  padding: 10px;
  border: 1px solid #ccc;
  border-radius: 20px;
  margin-right: 10px;
  font-size: 1em;
}

input:disabled {
  background-color: #f0f0f0;
}

button {
  padding: 10px 20px;
  border: none;
  background-color: #42b983;
  color: white;
  border-radius: 20px;
  cursor: pointer;
  font-size: 1em;
  transition: background-color 0.3s;
}

button:hover {
  background-color: #36a473;
}

button:disabled {
  background-color: #a5d6c1;
  cursor: not-allowed;
}

.loading-dots span {
    animation-name: blink;
    animation-duration: 1.4s;
    animation-iteration-count: infinite;
    animation-fill-mode: both;
    font-size: 1.5em;
    font-weight: bold;
}
.loading-dots span:nth-child(2) {
    animation-delay: .2s;
}
.loading-dots span:nth-child(3) {
    animation-delay: .4s;
}
@keyframes blink {
    0% { opacity: .2; }
    20% { opacity: 1; }
    100% { opacity: .2; }
}
</style>