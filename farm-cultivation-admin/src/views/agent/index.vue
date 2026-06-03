<template>
  <div class="chat-container">
    <!-- 左侧: 会话列表 -->
    <div class="chat-sidebar">
      <div class="sidebar-header">
        <el-button type="primary" :icon="Plus" @click="newChat" :disabled="loading">
          新对话
        </el-button>
      </div>
      <div class="session-list" v-loading="loadingSessions">
        <div
          v-for="session in sessions"
          :key="session.sessionId"
          class="session-item"
          :class="{ active: currentSessionId === session.sessionId }"
          @click="switchSession(session.sessionId)"
        >
          <div class="session-info">
            <span class="session-title">{{ session.title || '新对话' }}</span>
            <span class="session-time">{{ formatTime(session.updateTime || session.createTime) }}</span>
          </div>
          <el-popconfirm title="确定删除该对话?" @confirm="handleDeleteSession(session.sessionId, $event)">
            <template #reference>
              <el-button
                class="session-delete-btn"
                :icon="Delete"
                circle
                size="small"
                text
                @click.stop
              />
            </template>
          </el-popconfirm>
        </div>
        <el-empty v-if="!loadingSessions && sessions.length === 0" description="暂无对话" :image-size="60" />
      </div>
    </div>

    <!-- 右侧: 对话区域 -->
    <div class="chat-main">
      <!-- 顶部提示 -->
      <div class="chat-header">
        <span class="chat-header-title">{{ currentTitle }}</span>
        <el-tag v-if="streaming" type="warning" size="small">思考中...</el-tag>
      </div>

      <!-- 消息列表 -->
      <div class="chat-messages" ref="messageContainer">
        <div v-if="messages.length === 0 && !streaming" class="chat-welcome">
          <div class="welcome-icon">🌾</div>
          <h2>你好，我是农小智</h2>
          <p>你的智慧农业AI助手，可以帮你：</p>
          <div class="quick-actions">
            <el-button
              v-for="action in quickActions"
              :key="action.label"
              @click="sendQuickAction(action.message, action.params)"
              :icon="action.icon"
              plain
              size="default"
            >
              {{ action.label }}
            </el-button>
          </div>
          <div class="quick-actions">
            <el-tag
              v-for="plan in recentPlans"
              :key="plan.planId"
              class="context-tag"
              closable
              @click="setContextPlan(plan)"
              @close="clearContextPlan"
              size="large"
            >
              📋 {{ plan.planName || '种植计划#' + plan.planId }}
            </el-tag>
          </div>
        </div>

        <div
          v-for="msg in messages"
          :key="msg.messageId || msg._localId"
          class="message-wrapper"
          :class="msg.role"
        >
          <div class="message-avatar">
            <el-avatar v-if="msg.role === 'user'" :size="36">
              <el-icon><UserFilled /></el-icon>
            </el-avatar>
            <el-avatar v-else :size="36" style="background: #67c23a;">
              🌾
            </el-avatar>
          </div>
          <div class="message-body">
            <div class="message-content" v-html="renderContent(msg.content)"></div>
            <div v-if="msg.toolCalls" class="message-tools">
              <el-tag
                v-for="tool in msg.toolCalls"
                :key="tool"
                size="small"
                type="info"
                effect="plain"
              >
                🔧 {{ tool }}
              </el-tag>
            </div>
          </div>
        </div>

        <!-- 流式输出中的临时消息 -->
        <div v-if="streaming && streamingContent" class="message-wrapper assistant">
          <div class="message-avatar">
            <el-avatar :size="36" style="background: #67c23a;">🌾</el-avatar>
          </div>
          <div class="message-body">
            <div class="message-content" v-html="renderContent(streamingContent)"></div>
            <div v-if="toolCalls.length > 0" class="message-tools">
              <el-tag
                v-for="tool in toolCalls"
                :key="tool"
                size="small"
                type="info"
                effect="plain"
              >
                🔧 已调用：{{ tool }}
              </el-tag>
            </div>
            <span class="cursor-blink">|</span>
          </div>
        </div>

        <div v-if="streaming && !streamingContent" class="message-wrapper assistant">
          <div class="message-avatar">
            <el-avatar :size="36" style="background: #67c23a;">🌾</el-avatar>
          </div>
          <div class="message-body">
            <div class="typing-indicator">
              <span></span><span></span><span></span>
            </div>
          </div>
        </div>
      </div>

      <!-- 底部输入区 -->
      <div class="chat-input-area">
        <div class="context-bar" v-if="currentPlanId || currentAnomalyId">
          <el-tag v-if="currentPlanId" closable @close="currentPlanId = null" type="success">
            📋 种植计划 #{{ currentPlanId }}
          </el-tag>
          <el-tag v-if="currentAnomalyId" closable @close="currentAnomalyId = null" type="danger">
            ⚠️ 异常报告 #{{ currentAnomalyId }}
          </el-tag>
        </div>
        <div class="input-row">
          <el-input
            v-model="inputMessage"
            type="textarea"
            :rows="2"
            placeholder="输入你的问题，例如：帮我为玉米种植计划生成农事任务..."
            :disabled="streaming"
            @keydown.enter.exact.prevent="sendMessage"
          />
          <el-button
            v-if="!streaming"
            type="primary"
            :icon="Promotion"
            :disabled="!inputMessage.trim()"
            @click="sendMessage"
          >
            发送
          </el-button>
          <el-button
            v-else
            type="danger"
            :icon="Close"
            @click="stopStreaming"
          >
            停止
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick, watch } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Plus, Delete, Promotion, Close, UserFilled
} from '@element-plus/icons-vue'
import { listSessions, getMessages, deleteSession, chatStream } from '@/api/agent'
import { listPlan } from '@/api/plant'

// ---- 状态 ----
const loading = ref(false)
const loadingSessions = ref(false)
const streaming = ref(false)
let abortController: AbortController | null = null

const sessions = ref<any[]>([])
const currentSessionId = ref<number | null>(null)
const messages = ref<any[]>([])
const inputMessage = ref('')
const streamingContent = ref('')
const toolCalls = ref<string[]>([])
const messageContainer = ref<HTMLElement | null>(null)

const currentPlanId = ref<number | null>(null)
const currentAnomalyId = ref<number | null>(null)
const recentPlans = ref<any[]>([])

// ---- 计算属性 ----
const currentTitle = ref('农小智 · AI助手')

const quickActions = [
  { label: '🪴 生成农事任务', message: '请帮我分析最近的种植计划，生成完整的农事任务序列', icon: 'Edit', params: {} },
  { label: '🔍 检查库存补货', message: '请检查当前所有库存状态，给出补货建议', icon: 'Search', params: {} },
  { label: '🩺 诊断病虫害', message: '请帮我分析最近的异常报告，诊断可能的病虫害', icon: 'Warning', params: {} }
]

// ---- 方法 ----
function newChat() {
  currentSessionId.value = null
  messages.value = []
  streamingContent.value = ''
  toolCalls.value = []
  currentPlanId.value = null
  currentAnomalyId.value = null
  currentTitle.value = '农小智 · AI助手'
  inputMessage.value = ''
}

function formatTime(dateStr: string) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  const now = new Date()
  const diff = now.getTime() - d.getTime()
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
  return d.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' })
}

async function loadSessions() {
  loadingSessions.value = true
  try {
    const res: any = await listSessions()
    sessions.value = (res.data || res || []).filter((s: any) => s.delFlag === '0' || !s.delFlag)
  } catch (e) {
    console.error('加载会话列表失败', e)
  } finally {
    loadingSessions.value = false
  }
}

async function loadRecentPlans() {
  try {
    const res: any = await listPlan({ pageNum: 1, pageSize: 5 })
    const data = res?.data?.rows || res?.data?.records || res?.data || res || []
    const arr = Array.isArray(data) ? data : (data.rows || data.records || [])
    recentPlans.value = arr.slice(0, 5)
  } catch {
    // 静默失败
  }
}

function setContextPlan(plan: any) {
  currentPlanId.value = plan.planId
  currentTitle.value = `📋 ${plan.planName || '种植计划#' + plan.planId}`
}

function clearContextPlan() {
  currentPlanId.value = null
}

async function switchSession(sessionId: number) {
  currentSessionId.value = sessionId
  streamingContent.value = ''
  toolCalls.value = []
  const session = sessions.value.find(s => s.sessionId === sessionId)
  if (session) {
    currentTitle.value = session.title || '对话'
  }
  try {
    const res: any = await getMessages(sessionId)
    messages.value = (res.data || res || []).map((m: any) => {
      // 解析 tool calls
      let parsedToolCalls: string[] = []
      if (m.toolCallsJson) {
        try { parsedToolCalls = JSON.parse(m.toolCallsJson) } catch {}
      }
      return {
        ...m,
        _localId: m.messageId || Math.random(),
        toolCalls: m.toolName ? [m.toolName] : parsedToolCalls
      }
    })
  } catch {
    messages.value = []
  }
  await nextTick()
  scrollToBottom()
}

async function handleDeleteSession(sessionId: number, event: Event) {
  event.stopPropagation?.()
  try {
    await deleteSession(sessionId)
    sessions.value = sessions.value.filter(s => s.sessionId !== sessionId)
    if (currentSessionId.value === sessionId) {
      newChat()
    }
    ElMessage.success('已删除')
  } catch {
    ElMessage.error('删除失败')
  }
}

function sendQuickAction(message: string, _params: any) {
  inputMessage.value = message
  sendMessage()
}

async function sendMessage() {
  const text = inputMessage.value.trim()
  if (!text || streaming.value) return

  // 添加用户消息
  const userMsg: any = {
    _localId: 'user_' + Date.now(),
    role: 'user',
    content: text,
    createTime: new Date().toISOString()
  }
  messages.value.push(userMsg)
  inputMessage.value = ''
  await nextTick()
  scrollToBottom()

  // 开始流式请求
  streaming.value = true
  streamingContent.value = ''
  toolCalls.value = []

  abortController = new AbortController()

  try {
    await chatStream(
      {
        sessionId: currentSessionId.value || undefined,
        message: text,
        planId: currentPlanId.value || undefined,
        anomalyId: currentAnomalyId.value || undefined
      },
      // onToken
      (token: string) => {
        streamingContent.value += token
        nextTick(() => scrollToBottom())
      },
      // onToolCall
      (toolName: string) => {
        toolCalls.value.push(toolName)
      },
      // onDone
      async (sessionId: number, _messageId: number) => {
        // 保存 AI 回复
        const assistantMsg: any = {
          _localId: 'assistant_' + Date.now(),
          role: 'assistant',
          content: streamingContent.value,
          toolCalls: [...toolCalls.value],
          createTime: new Date().toISOString()
        }
        messages.value.push(assistantMsg)
        streamingContent.value = ''
        toolCalls.value = []

        // 如果是新会话，刷新会话列表
        if (!currentSessionId.value) {
          currentSessionId.value = sessionId
          await loadSessions()
        }
        streaming.value = false
        await nextTick()
        scrollToBottom()
      },
      // onError
      (error: string) => {
        ElMessage.error('对话出错: ' + error)
        if (streamingContent.value) {
          messages.value.push({
            _localId: 'error_' + Date.now(),
            role: 'assistant',
            content: streamingContent.value + '\n\n*[回复中断: ' + error + ']*',
            toolCalls: [...toolCalls.value],
            createTime: new Date().toISOString()
          })
        }
        streamingContent.value = ''
        toolCalls.value = []
        streaming.value = false
      },
      abortController.signal
    )
  } catch (e: any) {
    if (e.name !== 'AbortError') {
      ElMessage.error('请求失败: ' + (e.message || '网络错误'))
    }
    streaming.value = false
  }
}

function stopStreaming() {
  if (abortController) {
    abortController.abort()
    abortController = null
  }
  // 保留已流式输出的内容
  if (streamingContent.value) {
    messages.value.push({
      _localId: 'assistant_' + Date.now(),
      role: 'assistant',
      content: streamingContent.value + '\n\n*[已停止生成]*',
      toolCalls: [...toolCalls.value],
      createTime: new Date().toISOString()
    })
  }
  streamingContent.value = ''
  toolCalls.value = []
  streaming.value = false
}

function scrollToBottom() {
  const el = messageContainer.value
  if (el) {
    el.scrollTop = el.scrollHeight
  }
}

/** 简易 Markdown 渲染：代码块、加粗、换行 */
function renderContent(text: string) {
  if (!text) return ''
  return text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    // 代码块
    .replace(/```(\w*)\n([\s\S]*?)```/g, '<pre class="code-block"><code>$2</code></pre>')
    // 行内代码
    .replace(/`([^`]+)`/g, '<code class="inline-code">$1</code>')
    // 加粗
    .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
    // 换行
    .replace(/\n/g, '<br>')
    // 列表项
    .replace(/^(\d+\.\s+.+)$/gm, '<div class="list-item">$1</div>')
    .replace(/^[-•]\s+(.+)$/gm, '<div class="list-item">· $1</div>')
}

watch(() => messages.value.length, () => {
  nextTick(() => scrollToBottom())
})

onMounted(() => {
  loadSessions()
  loadRecentPlans()
})
</script>

<style scoped lang="scss">
.chat-container {
  display: flex;
  height: calc(100vh - 110px);
  background: #f5f7fa;
  border-radius: 8px;
  overflow: hidden;
}

// ---- 左侧会话列表 ----
.chat-sidebar {
  width: 280px;
  min-width: 280px;
  background: #fff;
  border-right: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;

  .sidebar-header {
    padding: 16px;
    border-bottom: 1px solid #e4e7ed;
    .el-button {
      width: 100%;
    }
  }

  .session-list {
    flex: 1;
    overflow-y: auto;
    padding: 8px;
  }

  .session-item {
    display: flex;
    align-items: center;
    padding: 12px;
    border-radius: 8px;
    cursor: pointer;
    transition: background 0.2s;
    margin-bottom: 4px;

    &:hover {
      background: #f0f2f5;
      .session-delete-btn {
        opacity: 1;
      }
    }
    &.active {
      background: #ecf5ff;
    }

    .session-info {
      flex: 1;
      min-width: 0;
      .session-title {
        display: block;
        font-size: 14px;
        color: #303133;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }
      .session-time {
        font-size: 12px;
        color: #909399;
        margin-top: 4px;
      }
    }

    .session-delete-btn {
      opacity: 0;
      transition: opacity 0.2s;
    }
  }
}

// ---- 右侧对话区 ----
.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #fff;
  min-width: 0;
}

.chat-header {
  padding: 12px 20px;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fafafa;

  .chat-header-title {
    font-size: 15px;
    color: #303133;
    font-weight: 500;
  }
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #fafbfc;
}

.chat-welcome {
  text-align: center;
  padding: 60px 20px;

  .welcome-icon {
    font-size: 64px;
    margin-bottom: 16px;
  }
  h2 {
    font-size: 22px;
    color: #303133;
    margin-bottom: 8px;
  }
  p {
    color: #909399;
    margin-bottom: 24px;
  }
  .quick-actions {
    display: flex;
    gap: 12px;
    justify-content: center;
    flex-wrap: wrap;
    margin-bottom: 12px;
  }
  .context-tag {
    cursor: pointer;
  }
}

// ---- 消息气泡 ----
.message-wrapper {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;

  &.user {
    flex-direction: row-reverse;
    .message-body {
      align-items: flex-end;
    }
    .message-content {
      background: #409eff;
      color: #fff;
    }
  }
  &.assistant {
    .message-content {
      background: #fff;
      border: 1px solid #e4e7ed;
    }
  }

  .message-avatar {
    flex-shrink: 0;
  }

  .message-body {
    display: flex;
    flex-direction: column;
    max-width: 75%;
  }

  .message-content {
    padding: 12px 16px;
    border-radius: 12px;
    font-size: 14px;
    line-height: 1.7;
    word-break: break-word;

    :deep(.code-block) {
      background: #1e1e1e;
      color: #d4d4d4;
      padding: 12px;
      border-radius: 6px;
      margin: 8px 0;
      overflow-x: auto;
      font-size: 13px;
      white-space: pre-wrap;
    }
    :deep(.inline-code) {
      background: rgba(0,0,0,0.08);
      padding: 2px 6px;
      border-radius: 4px;
      font-size: 13px;
    }
    :deep(.list-item) {
      margin: 4px 0;
    }
  }

  .message-tools {
    margin-top: 6px;
    display: flex;
    gap: 6px;
    flex-wrap: wrap;
  }

  .cursor-blink {
    animation: blink 1s infinite;
    color: #67c23a;
    font-weight: bold;
  }
}

@keyframes blink {
  0%, 50% { opacity: 1; }
  51%, 100% { opacity: 0; }
}

// ---- 打字指示器 ----
.typing-indicator {
  display: flex;
  gap: 4px;
  padding: 12px 16px;
  span {
    width: 8px;
    height: 8px;
    background: #909399;
    border-radius: 50%;
    animation: typing 1.4s infinite ease-in-out both;
    &:nth-child(1) { animation-delay: 0s; }
    &:nth-child(2) { animation-delay: 0.2s; }
    &:nth-child(3) { animation-delay: 0.4s; }
  }
}

@keyframes typing {
  0%, 80%, 100% { transform: scale(0.6); opacity: 0.4; }
  40% { transform: scale(1); opacity: 1; }
}

// ---- 输入区 ----
.chat-input-area {
  padding: 16px 20px;
  border-top: 1px solid #e4e7ed;
  background: #fff;

  .context-bar {
    display: flex;
    gap: 8px;
    margin-bottom: 8px;
  }

  .input-row {
    display: flex;
    gap: 12px;
    align-items: flex-end;

    .el-textarea {
      flex: 1;
    }
  }
}
</style>
