<template>
  <div class="ai-assistant">
    <!-- 浮动按钮 -->
    <div class="ai-toggle" @click="toggleAssistant">
      <span v-if="!isVisible" class="ai-icon">🤖</span>
      <span v-else class="close-icon">✕</span>
    </div>
    
    <!-- AI客服对话框 -->
    <div v-if="isVisible" class="ai-dialog">
      <div class="ai-header">
        <h3>AI助手</h3>
        <button class="minimize-btn" @click="toggleAssistant">_</button>
      </div>
      <div class="ai-messages" ref="messagesContainer">
        <div 
          v-for="message in messages" 
          :key="message.id" 
          :class="['message', message.sender]"
        >
          <div class="avatar" v-if="message.sender === 'ai'">
            <span>🤖</span>
          </div>
          <div class="message-content">
            <div class="message-text">{{ message.text }}</div>
            <div class="message-time">{{ formatTime(message.timestamp) }}</div>
          </div>
          <div class="avatar" v-if="message.sender === 'user'">
            <span>👤</span>
          </div>
        </div>
      </div>
      <div class="ai-input">
        <input 
          v-model="userInput" 
          @keyup.enter="sendMessage" 
          placeholder="询问系统功能或和我聊天..." 
          :disabled="isProcessing"
        />
        <button @click="sendMessage" :disabled="isProcessing || !userInput.trim()">
          {{ isProcessing ? '处理中...' : '发送' }}
        </button>
      </div>
      <div class="ai-suggestions">
        <div class="suggestions-title">您可以问：</div>
        <div class="suggestion-chips">
          <span 
            v-for="suggestion in suggestions" 
            :key="suggestion"
            @click="selectSuggestion(suggestion)"
            class="suggestion-chip"
          >
            {{ suggestion }}
          </span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useStore } from 'vuex'
import api from '../api/index.js'

const store = useStore()
const isVisible = ref(false)
const userInput = ref('')
const messages = ref([
  {
    id: 1,
    sender: 'ai',
    text: '您好！我是AI助手，可以回答系统功能相关问题，也可以和您聊天。请问有什么可以帮助您的吗？',
    timestamp: new Date()
  }
])
const isProcessing = ref(false)
const messagesContainer = ref(null)

const suggestions = [
  "系统有哪些功能？",
  "今天天气怎么样？",
  "帮我写一段代码",
  "解释一下人工智能",
  "推荐一些学习资源"
]

const toggleAssistant = () => {
  isVisible.value = !isVisible.value
}

const formatTime = (timestamp) => {
  return timestamp.toLocaleTimeString('zh-CN', { 
    hour: '2-digit', 
    minute: '2-digit' 
  })
}

const scrollToBottom = async () => {
  await nextTick()
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

const selectSuggestion = (suggestion) => {
  userInput.value = suggestion
  sendMessage()
}

const sendMessage = async () => {
  if (!userInput.value.trim() || isProcessing.value) return
  
  // 添加用户消息
  const userMessage = {
    id: Date.now(),
    sender: 'user',
    text: userInput.value,
    timestamp: new Date()
  }
  messages.value.push(userMessage)
  
  // 清空输入
  const query = userInput.value
  userInput.value = ''
  isProcessing.value = true
  
  // 滚动到底部
  await scrollToBottom()
  
  try {
    // 调用后端AI API
    const response = await api.chat(query)
    const aiResponse = response.data.response || '抱歉，我没有理解您的问题。'
    
    const aiMessage = {
      id: Date.now() + 1,
      sender: 'ai',
      text: aiResponse,
      timestamp: new Date()
    }
    messages.value.push(aiMessage)
  } catch (error) {
    console.error('AI请求失败:', error)
    const aiMessage = {
      id: Date.now() + 1,
      sender: 'ai',
      text: '抱歉，AI服务暂时不可用，请稍后再试。',
      timestamp: new Date()
    }
    messages.value.push(aiMessage)
  } finally {
    isProcessing.value = false
    // 滚动到底部
    scrollToBottom()
  }
}

onMounted(() => {
  scrollToBottom()
})
</script>

<style scoped>
.ai-assistant {
  position: fixed;
  bottom: 20px;
  right: 20px;
  z-index: 1000;
}

.ai-toggle {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: linear-gradient(135deg, #ffb6c1, #ff6b9a);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 15px rgba(0,0,0,0.2);
  font-size: 24px;
  transition: all 0.3s ease;
}

.ai-toggle:hover {
  transform: scale(1.1);
  box-shadow: 0 6px 20px rgba(0,0,0,0.25);
}

.ai-dialog {
  position: absolute;
  bottom: 80px;
  right: 0;
  width: 400px;
  height: 600px;
  background: white;
  border-radius: 15px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.2);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  animation: slideUp 0.3s ease;
}

@keyframes slideUp {
  from {
    transform: translateY(20px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

.ai-header {
  padding: 15px 20px;
  border-bottom: 1px solid #eee;
  background: linear-gradient(135deg, #ffb6c1, #ff6b9a);
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.ai-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 500;
}

.minimize-btn {
  background: rgba(255,255,255,0.2);
  border: none;
  color: white;
  width: 30px;
  height: 30px;
  border-radius: 50%;
  cursor: pointer;
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.minimize-btn:hover {
  background: rgba(255,255,255,0.3);
}

.ai-messages {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  background: #f9f9f9;
}

.message {
  display: flex;
  margin-bottom: 20px;
  max-width: 90%;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message.ai {
  align-self: flex-start;
}

.message.user {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 10px;
  font-size: 16px;
}

.message-content {
  display: flex;
  flex-direction: column;
}

.message.ai .message-content {
  align-items: flex-start;
}

.message.user .message-content {
  align-items: flex-end;
}

.message-text {
  padding: 12px 16px;
  border-radius: 18px;
  font-size: 14px;
  line-height: 1.4;
  white-space: pre-wrap;
  max-width: 300px;
}

.message.ai .message-text {
  background: white;
  border: 1px solid #eee;
  border-bottom-left-radius: 5px;
  color: #333;
}

.message.user .message-text {
  background: linear-gradient(135deg, #ffb6c1, #ff6b9a);
  color: white;
  border-bottom-right-radius: 5px;
}

.message-time {
  font-size: 11px;
  color: #999;
  margin-top: 5px;
}

.message.ai .message-time {
  align-self: flex-start;
}

.message.user .message-time {
  align-self: flex-end;
}

.ai-input {
  display: flex;
  padding: 15px;
  border-top: 1px solid #eee;
  background: white;
}

.ai-input input {
  flex: 1;
  padding: 12px 15px;
  border: 1px solid #ddd;
  border-radius: 25px;
  outline: none;
  font-size: 14px;
  transition: border-color 0.3s;
}

.ai-input input:focus {
  border-color: #ffb6c1;
  box-shadow: 0 0 0 3px rgba(255, 182, 193, 0.2);
}

.ai-input input:disabled {
  background: #f5f5f5;
}

.ai-input button {
  margin-left: 10px;
  padding: 12px 20px;
  background: linear-gradient(135deg, #ffb6c1, #ff6b9a);
  color: white;
  border: none;
  border-radius: 25px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
  white-space: nowrap;
}

.ai-input button:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 10px rgba(255, 182, 193, 0.3);
}

.ai-input button:disabled {
  background: #ccc;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.ai-suggestions {
  padding: 10px 15px 15px;
  border-top: 1px solid #eee;
  background: white;
}

.suggestions-title {
  font-size: 12px;
  color: #999;
  margin-bottom: 8px;
}

.suggestion-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.suggestion-chip {
  padding: 6px 12px;
  background: #f0f0f0;
  border-radius: 15px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.suggestion-chip:hover {
  background: #e0e0e0;
  transform: translateY(-2px);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .ai-dialog {
    width: calc(100vw - 40px);
    height: 70vh;
  }
}
</style>