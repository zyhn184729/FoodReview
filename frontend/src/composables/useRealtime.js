import { onBeforeUnmount, onMounted, ref } from 'vue'

export function useRealtime(onEvent) {
  const online = ref(0)
  const connected = ref(false)
  let socket = null
  let reconnectTimer = null
  let pingTimer = null
  let manuallyClosed = false

  function connect() {
    if (socket && (socket.readyState === WebSocket.OPEN || socket.readyState === WebSocket.CONNECTING)) {
      return
    }
    const protocol = location.protocol === 'https:' ? 'wss:' : 'ws:'
    socket = new WebSocket(`${protocol}//${location.host}/ws`)

    socket.onopen = () => {
      connected.value = true
      if (pingTimer) clearInterval(pingTimer)
      pingTimer = setInterval(() => {
        if (socket?.readyState === WebSocket.OPEN) socket.send('ping')
      }, 25000)
    }

    socket.onmessage = (event) => {
      try {
        const message = JSON.parse(event.data)
        if (message.type === 'ONLINE_COUNT') {
          online.value = message.data || 0
        }
        onEvent?.(message)
      } catch {
        // ignore malformed frames
      }
    }

    socket.onclose = () => {
      connected.value = false
      if (pingTimer) clearInterval(pingTimer)
      if (!manuallyClosed) {
        reconnectTimer = setTimeout(connect, 3000)
      }
    }

    socket.onerror = () => {
      socket?.close()
    }
  }

  onMounted(connect)
  onBeforeUnmount(() => {
    manuallyClosed = true
    if (reconnectTimer) clearTimeout(reconnectTimer)
    if (pingTimer) clearInterval(pingTimer)
    socket?.close()
  })

  return { online, connected }
}
