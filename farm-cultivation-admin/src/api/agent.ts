import request from '@/utils/request'

/** 会话列表 */
export function listSessions() {
  return request({
    url: 'agent/session/list',
    method: 'get'
  })
}

/** 获取会话消息历史 */
export function getMessages(sessionId: number) {
  return request({
    url: `agent/session/${sessionId}/messages`,
    method: 'get'
  })
}

/** 删除会话 */
export function deleteSession(sessionId: number) {
  return request({
    url: `agent/session/${sessionId}`,
    method: 'delete'
  })
}

/** 非流式对话 */
export function chat(data: { sessionId?: number; message: string; planId?: number; anomalyId?: number }) {
  return request({
    url: 'agent/chat',
    method: 'post',
    data
  })
}

/**
 * SSE 流式对话 — 返回一个 fetch Promise，调用方自行读取 ReadableStream
 * 因为需要逐 token 实时推送，axios 不支持，所以直接用 fetch
 */
export function chatStream(
  data: { sessionId?: number; message: string; planId?: number; anomalyId?: number },
  onToken: (token: string) => void,
  onToolCall: (toolName: string) => void,
  onDone: (sessionId: number, messageId: number) => void,
  onError: (error: string) => void,
  signal?: AbortSignal
): Promise<void> {
  const token = localStorage.getItem('token') || ''
  const baseUrl = import.meta.env.VITE_APP_BASE_API || '/api'

  return fetch(`${baseUrl}agent/chat/stream`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify(data),
    signal
  }).then(async (response) => {
    if (!response.ok) {
      const text = await response.text()
      onError(`HTTP ${response.status}: ${text}`)
      return
    }
    const reader = response.body?.getReader()
    if (!reader) {
      onError('浏览器不支持流式读取')
      return
    }

    const decoder = new TextDecoder()
    let buffer = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break

      buffer += decoder.decode(value, { stream: true })
      const lines = buffer.split('\n')
      // 保留最后一个可能不完整的行
      buffer = lines.pop() || ''

      let currentEvent = ''
      for (const line of lines) {
        if (line.startsWith('event:')) {
          currentEvent = line.slice(6).trim()
        } else if (line.startsWith('data:')) {
          const dataStr = line.slice(5).trim()
          if (!dataStr) continue
          try {
            const payload = JSON.parse(dataStr)
            switch (currentEvent || payload.type) {
              case 'token':
                if (payload.content) onToken(payload.content)
                break
              case 'tool_call':
                if (payload.tool) onToolCall(payload.tool)
                break
              case 'done':
                onDone(payload.sessionId, payload.messageId)
                break
              case 'error':
                onError(payload.msg || '未知错误')
                break
            }
          } catch {
            // 非 JSON 文本直接当 token 处理
            onToken(dataStr)
          }
        }
      }
    }
  })
}
