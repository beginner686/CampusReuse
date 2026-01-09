<template>
  <div :class="classObj" class="app-wrapper" :style="{ '--current-color': theme }">
    <div v-if="device === 'mobile' && sidebar.opened" class="drawer-bg" @click="handleClickOutside"/>
    <sidebar v-if="!sidebar.hide" class="sidebar-container" />
    <div :class="{ hasTagsView: needTagsView, sidebarHide: sidebar.hide }" class="main-container">
      <div :class="{ 'fixed-header': fixedHeader }">
        <navbar @setLayout="setLayout" />
        <tags-view v-if="needTagsView" />
      </div>
      <app-main />
      <settings ref="settingRef" />
    </div>
    
    <!-- AI 悬浮球 -->
    <FloatingAIButton 
      v-if="showFloatingAI"
      :icon-url="aiIconUrl"
      :is-admin="isAdmin"
      @generate-copy="handleAIGenerate"
      @estimate-price="handleAIEstimate"
      @audit-batch="handleAIAudit"
    />
  </div>
</template>

<script setup>
import { useWindowSize } from '@vueuse/core'
import Sidebar from './components/Sidebar/index.vue'
import { AppMain, Navbar, Settings, TagsView } from './components'
import FloatingAIButton from '@/components/FloatingAIButton/index.vue'
import useAppStore from '@/store/modules/app'
import useSettingsStore from '@/store/modules/settings'
import useUserStore from '@/store/modules/user'
import eventBus from '@/utils/eventBus'

const route = useRoute()
const { proxy } = getCurrentInstance()

// AI 悬浮球图标 - 使用静态资源路径
const aiIconUrl = '/src/assets/images/ai-robot.png'

const settingsStore = useSettingsStore()
const userStore = useUserStore()
const theme = computed(() => settingsStore.theme)
const sideTheme = computed(() => settingsStore.sideTheme)
const sidebar = computed(() => useAppStore().sidebar)
const device = computed(() => useAppStore().device)
const needTagsView = computed(() => settingsStore.tagsView)
const fixedHeader = computed(() => settingsStore.fixedHeader)

// 判断是否为管理员
const isAdmin = computed(() => {
  const roles = userStore.roles || []
  return roles.includes('admin')
})

// 需要显示悬浮球的路由路径
const aiRoutes = [
  '/market/goods',
  '/market/order',
  '/market/comment',
  '/market/want',
  '/market/notice',
  '/market/category',
  '/market/demandManage',
  '/mall/goods',
  '/mall/want',
  '/demand/demand-list'
]

// 是否显示悬浮球
const showFloatingAI = computed(() => {
  const currentPath = route.path
  return aiRoutes.some(path => currentPath.startsWith(path))
})

// AI 功能处理 - 通过事件总线通知页面组件
function handleAIGenerate() {
  eventBus.emit('ai-generate')
}

function handleAIEstimate() {
  eventBus.emit('ai-estimate')
}

function handleAIAudit() {
  eventBus.emit('ai-audit')
}

const classObj = computed(() => ({
  hideSidebar: !sidebar.value.opened,
  openSidebar: sidebar.value.opened,
  withoutAnimation: sidebar.value.withoutAnimation,
  mobile: device.value === 'mobile'
}))

const { width, height } = useWindowSize()
const WIDTH = 992 // refer to Bootstrap's responsive design

watch(() => device.value, () => {
  if (device.value === 'mobile' && sidebar.value.opened) {
    useAppStore().closeSideBar({ withoutAnimation: false })
  }
})

watchEffect(() => {
  if (width.value - 1 < WIDTH) {
    useAppStore().toggleDevice('mobile')
    useAppStore().closeSideBar({ withoutAnimation: true })
  } else {
    useAppStore().toggleDevice('desktop')
  }
})

function handleClickOutside() {
  useAppStore().closeSideBar({ withoutAnimation: false })
}

const settingRef = ref(null)
function setLayout() {
  settingRef.value.openSetting()
}
</script>

<style lang="scss" scoped>
@use "@/assets/styles/mixin.scss" as mix;
@use "@/assets/styles/variables.module.scss" as vars;

.app-wrapper {
  @include mix.clearfix;
  position: relative;
  height: 100%;
  width: 100%;

  &.mobile.openSidebar {
    position: fixed;
    top: 0;
  }
}

.drawer-bg {
  background: #000;
  opacity: 0.3;
  width: 100%;
  top: 0;
  height: 100%;
  position: absolute;
  z-index: 999;
}

.fixed-header {
  position: fixed;
  top: 0;
  right: 0;
  z-index: 9;
  width: calc(100% - #{vars.$base-sidebar-width});
  transition: width 0.28s;
}

.hideSidebar .fixed-header {
  width: calc(100% - 54px);
}

.sidebarHide .fixed-header {
  width: 100%;
}

.mobile .fixed-header {
  width: 100%;
}
</style>