<template>
  <div class="app-container">
    <header class="app-header">
      <h1>社区团购系统</h1>
      <nav class="nav-tabs">
        <button 
          v-for="tab in tabs" 
          :key="tab.id"
          :class="['tab-btn', { active: activeTab === tab.id }]"
          @click="activeTab = tab.id"
        >
          {{ tab.name }}
        </button>
      </nav>
    </header>
    
    <main class="app-main">
      <CustomerView v-if="activeTab === 'customer'" />
      <LeaderView v-if="activeTab === 'leader'" />
      <AdminView v-if="activeTab === 'admin'" />
    </main>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import CustomerView from './components/CustomerView.vue'
import LeaderView from './components/LeaderView.vue'
import AdminView from './components/AdminView..vue'

const activeTab = ref('customer')

const tabs = [
  { id: 'customer', name: '用户' },
  { id: 'leader', name: '自提点' },
  { id: 'admin', name: '管理员' }
]
</script>

<style scoped>
.app-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.app-header {
  background-color: #409EFF;
  color: white;
  padding: 16px 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.app-header h1 {
  font-size: 24px;
  margin-bottom: 16px;
}

.nav-tabs {
  display: flex;
  gap: 8px;
}

.tab-btn {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  background-color: rgba(255, 255, 255, 0.2);
  color: white;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.tab-btn:hover {
  background-color: rgba(255, 255, 255, 0.3);
}

.tab-btn.active {
  background-color: white;
  color: #409EFF;
}

.app-main {
  padding: 24px;
}
</style>
