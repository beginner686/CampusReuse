<template>
  <div
    class="floating-ai-button"
    :style="{ top: position.top + 'px', left: position.left + 'px' }"
    @mousedown="startDrag"
    @touchstart.passive="startDrag"
  >
    <!-- 悬浮球 -->
    <div class="ai-ball" @click.stop>
      <img :src="iconUrl" alt="AI助手" class="ai-icon" />
    </div>

    <!-- 弹出菜单 -->
    <transition name="menu-fade">
      <ul v-if="isOpen" class="ai-menu">
        <li
          v-for="item in menuItems"
          :key="item.key"
          class="menu-item"
          @click="handleMenuClick(item)"
        >
          <span class="menu-icon">{{ item.icon }}</span>
          <span class="menu-text">{{ item.label }}</span>
        </li>
      </ul>
    </transition>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'

const props = defineProps({
  isAdmin: {
    type: Boolean,
    default: false
  },
  iconUrl: {
    type: String,
    required: true
  }
})

const emit = defineEmits(['generate-copy', 'estimate-price', 'audit-batch'])

// 位置状态
const position = reactive({
  top: 0,
  left: 0
})

// 菜单显示状态
const isOpen = ref(false)

// 拖拽状态
const isDragging = ref(false)
const dragStart = reactive({ x: 0, y: 0 })
const positionStart = reactive({ top: 0, left: 0 })
const moveDistance = ref(0)

// 悬浮球尺寸
const ballSize = 60

// 菜单项计算属性 - 管理员额外显示AI批量审核
const menuItems = computed(() => {
  const items = [
    { key: 'generate', label: 'AI生成文案', icon: '✨', action: 'generate-copy' },
    { key: 'estimate', label: 'AI帮我估价', icon: '💰', action: 'estimate-price' }
  ]
  // 管理员可见：AI批量审核
  if (props.isAdmin) {
    items.push({ key: 'audit', label: 'AI批量审核', icon: '🤖', action: 'audit-batch' })
  }
  return items
})

// 初始化位置（屏幕右侧中部）
onMounted(() => {
  position.left = window.innerWidth - ballSize - 20
  position.top = (window.innerHeight - ballSize) / 2
  
  // 添加全局事件监听
  window.addEventListener('mousemove', onDrag)
  window.addEventListener('mouseup', endDrag)
  window.addEventListener('touchmove', onDrag, { passive: false })
  window.addEventListener('touchend', endDrag)
  
  // 点击其他区域关闭菜单
  document.addEventListener('click', closeMenu)
})

onUnmounted(() => {
  window.removeEventListener('mousemove', onDrag)
  window.removeEventListener('mouseup', endDrag)
  window.removeEventListener('touchmove', onDrag)
  window.removeEventListener('touchend', endDrag)
  document.removeEventListener('click', closeMenu)
})

// 关闭菜单
function closeMenu() {
  isOpen.value = false
}

// 开始拖拽
function startDrag(e) {
  e.preventDefault()
  
  const clientX = e.type === 'touchstart' ? e.touches[0].clientX : e.clientX
  const clientY = e.type === 'touchstart' ? e.touches[0].clientY : e.clientY
  
  isDragging.value = true
  dragStart.x = clientX
  dragStart.y = clientY
  positionStart.top = position.top
  positionStart.left = position.left
  moveDistance.value = 0
}

// 拖拽中
function onDrag(e) {
  if (!isDragging.value) return
  
  const clientX = e.type === 'touchmove' ? e.touches[0].clientX : e.clientX
  const clientY = e.type === 'touchmove' ? e.touches[0].clientY : e.clientY
  
  const deltaX = clientX - dragStart.x
  const deltaY = clientY - dragStart.y
  
  // 计算移动距离
  moveDistance.value = Math.sqrt(deltaX * deltaX + deltaY * deltaY)
  
  // 计算新位置
  let newLeft = positionStart.left + deltaX
  let newTop = positionStart.top + deltaY
  
  // 边界限制
  const maxLeft = window.innerWidth - ballSize
  const maxTop = window.innerHeight - ballSize
  
  newLeft = Math.max(0, Math.min(newLeft, maxLeft))
  newTop = Math.max(0, Math.min(newTop, maxTop))
  
  position.left = newLeft
  position.top = newTop
  
  // 阻止触摸滚动
  if (e.type === 'touchmove') {
    e.preventDefault()
  }
}

// 结束拖拽
function endDrag() {
  if (!isDragging.value) return
  
  isDragging.value = false
  
  // 位移小于 3px 视为点击
  if (moveDistance.value < 3) {
    isOpen.value = !isOpen.value
  }
}

// 菜单点击处理
function handleMenuClick(item) {
  isOpen.value = false
  emit(item.action)
}
</script>

<style scoped>
.floating-ai-button {
  position: fixed;
  z-index: 9999;
  user-select: none;
  touch-action: none;
}

.ai-ball {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4),
              0 2px 6px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.ai-ball:hover {
  transform: scale(1.05);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.5),
              0 3px 10px rgba(0, 0, 0, 0.15);
}

.ai-ball:active {
  transform: scale(0.95);
}

.ai-icon {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 50%;
}

/* 菜单样式 */
.ai-menu {
  position: absolute;
  right: 70px;
  top: 50%;
  transform: translateY(-50%);
  list-style: none;
  margin: 0;
  padding: 8px 0;
  background: rgba(255, 255, 255, 0.98);
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15),
              0 2px 8px rgba(0, 0, 0, 0.1);
  min-width: 160px;
  backdrop-filter: blur(10px);
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  cursor: pointer;
  transition: background-color 0.2s ease;
  white-space: nowrap;
}

.menu-item:hover {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
}

.menu-item:active {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.2) 0%, rgba(118, 75, 162, 0.2) 100%);
}

.menu-icon {
  font-size: 18px;
  margin-right: 10px;
}

.menu-text {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

/* 菜单动画 */
.menu-fade-enter-active,
.menu-fade-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.menu-fade-enter-from,
.menu-fade-leave-to {
  opacity: 0;
  transform: translateY(-50%) translateX(10px);
}

/* 深色模式支持 */
@media (prefers-color-scheme: dark) {
  .ai-menu {
    background: rgba(40, 40, 40, 0.98);
  }
  
  .menu-text {
    color: #fff;
  }
  
  .menu-item:hover {
    background: rgba(255, 255, 255, 0.1);
  }
}
</style>
