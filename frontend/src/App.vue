<template>
  <div class="app">
    <header class="header">
      <h1>游戏特征码管理系统</h1>
    </header>
    
    <div class="main-container">
      <aside class="sidebar">
        <div class="sidebar-section">
          <h3>游戏列表</h3>
          <div class="sidebar-actions">
            <button @click="showAddGameDialog = true" class="btn-add">+ 添加游戏</button>
          </div>
          <ul class="sidebar-list">
            <li 
              v-for="game in games" 
              :key="game.id"
              :class="{ active: selectedGame?.id === game.id && !selectedCategory }"
              :title="`${game.name}${game.platform ? ' - ' + game.platform : ''}`"
              @click="selectGame(game)"
            >
              <span class="game-name">{{ game.name }}</span>
              <span v-if="game.platform" class="game-platform">{{ game.platform }}</span>
            </li>
          </ul>
        </div>
        
        <div class="sidebar-section">
          <h3>分类列表</h3>
          <div class="sidebar-actions">
            <button @click="showAddCategoryDialog = true" class="btn-add">+ 添加分类</button>
          </div>
          <ul class="sidebar-list">
            <li 
              v-for="category in categories" 
              :key="category.id"
              :class="{ active: selectedCategory?.id === category.id }"
              @click="selectCategory(category)"
            >
              {{ category.name }}
            </li>
          </ul>
        </div>
        
        <div class="sidebar-section">
          <button @click="selectAllCodes" class="btn-view-all">查看所有特征码</button>
        </div>
      </aside>
      
      <main class="content">
        <div class="content-header">
          <h2>
            {{ selectedGame ? `游戏: ${selectedGame.name}` : selectedCategory ? `分类: ${selectedCategory.name}` : '所有特征码' }}
          </h2>
          <button 
            @click="showAddCodeDialog = true" 
            class="btn-add"
            :disabled="!selectedGame"
          >
            + 添加特征码
          </button>
        </div>
        
        <div class="codes-list" v-if="codes.length > 0">
          <div 
            v-for="code in codes" 
            :key="code.id" 
            class="code-item"
            @click="selectCode(code)"
          >
            <div class="code-header">
              <span class="code-value" :title="code.code">{{ code.code }}</span>
              <span class="code-status" :class="code.status.toLowerCase()">{{ code.status }}</span>
            </div>
            <div class="code-info">
              <p><strong>游戏:</strong> {{ code.game?.name }}</p>
              <p v-if="code.category"><strong>分类:</strong> {{ code.category?.name }}</p>
              <p v-if="code.description"><strong>描述:</strong> {{ code.description }}</p>
              <p v-if="code.effect"><strong>效果:</strong> {{ code.effect }}</p>
              <p v-if="code.note"><strong>备注:</strong> {{ code.note }}</p>
              <p v-if="code.imagePath"><strong>图片:</strong> 有附加图片</p>
            </div>
            <div class="code-actions">
              <button @click.stop="editCode(code)" class="btn-edit">编辑</button>
              <button @click.stop="deleteCode(code)" class="btn-delete">删除</button>
            </div>
          </div>
        </div>
        
        <div v-else class="empty-state">
          <p>暂无特征码</p>
          <p v-if="!selectedGame">请先选择一个游戏来添加特征码</p>
        </div>
      </main>
    </div>
    
    <!-- 添加游戏对话框 -->
    <div v-if="showAddGameDialog" class="dialog-overlay" @click.self="showAddGameDialog = false">
      <div class="dialog">
        <h3>添加游戏</h3>
        <div class="form-group">
          <label>游戏名称:</label>
          <input v-model="newGame.name" type="text" placeholder="请输入游戏名称" />
        </div>
        <div class="form-group">
          <label>平台:</label>
          <input v-model="newGame.platform" type="text" placeholder="请输入平台（如：PC, PS5, Xbox）" />
        </div>
        <div class="form-group">
          <label>描述:</label>
          <textarea v-model="newGame.description" placeholder="请输入游戏描述"></textarea>
        </div>
        <div class="dialog-actions">
          <button @click="showAddGameDialog = false" class="btn-cancel">取消</button>
          <button @click="addGame" class="btn-confirm">确认</button>
        </div>
      </div>
    </div>
    
    <!-- 添加分类对话框 -->
    <div v-if="showAddCategoryDialog" class="dialog-overlay" @click.self="showAddCategoryDialog = false">
      <div class="dialog">
        <h3>添加分类</h3>
        <div class="form-group">
          <label>分类名称:</label>
          <input v-model="newCategory.name" type="text" placeholder="请输入分类名称" />
        </div>
        <div class="form-group">
          <label>描述:</label>
          <textarea v-model="newCategory.description" placeholder="请输入分类描述"></textarea>
        </div>
        <div class="dialog-actions">
          <button @click="showAddCategoryDialog = false" class="btn-cancel">取消</button>
          <button @click="addCategory" class="btn-confirm">确认</button>
        </div>
      </div>
    </div>
    
    <!-- 添加/编辑特征码对话框 -->
    <div v-if="showAddCodeDialog" class="dialog-overlay" @click.self="showAddCodeDialog = false">
      <div class="dialog code-dialog">
        <h3>{{ editingCode ? '编辑特征码' : '添加特征码' }}</h3>
        <div class="form-group">
          <label>特征码:</label>
          <input v-model="codeForm.code" type="text" placeholder="请输入特征码" />
        </div>
        <div class="form-group">
          <label>游戏:</label>
          <select v-model="codeForm.gameId" :disabled="!!editingCode">
            <option :value="null">请选择游戏</option>
            <option v-for="game in games" :key="game.id" :value="game.id">{{ game.name }}</option>
          </select>
        </div>
        <div class="form-group">
          <label>分类:</label>
          <select v-model="codeForm.categoryId">
            <option :value="null">无分类</option>
            <option v-for="category in categories" :key="category.id" :value="category.id">{{ category.name }}</option>
          </select>
        </div>
        <div class="form-group">
          <label>描述:</label>
          <input v-model="codeForm.description" type="text" placeholder="请输入描述" />
        </div>
        <div class="form-group">
          <label>效果:</label>
          <input v-model="codeForm.effect" type="text" placeholder="请输入效果" />
        </div>
        <div class="form-group">
          <label>状态:</label>
          <select v-model="codeForm.status">
            <option value="VALID">有效</option>
            <option value="INVALID">无效</option>
            <option value="USED">已使用</option>
          </select>
        </div>
        <div class="form-group">
          <label>文字备注:</label>
          <textarea v-model="codeForm.note" placeholder="请输入文字备注"></textarea>
        </div>
        <div class="form-group">
          <label>图片备注:</label>
          <input type="file" accept="image/*" @change="handleImageUpload" />
          <div v-if="codeForm.imagePath" class="image-preview">
            <img :src="codeForm.imagePath" alt="预览" />
            <button @click="removeImage" class="btn-remove-image">删除</button>
          </div>
        </div>
        <div class="dialog-actions">
          <button @click="showAddCodeDialog = false" class="btn-cancel">取消</button>
          <button @click="saveCode" class="btn-confirm">确认</button>
        </div>
      </div>
    </div>
    
    <!-- 特征码详情对话框 -->
    <div v-if="selectedCode && showCodeDetail" class="dialog-overlay" @click.self="showCodeDetail = false">
      <div class="dialog detail-dialog">
        <h3>特征码详情</h3>
        <div class="detail-content">
          <p><strong>特征码:</strong> {{ selectedCode.code }}</p>
          <p><strong>游戏:</strong> {{ selectedCode.game?.name }}</p>
          <p v-if="selectedCode.category"><strong>分类:</strong> {{ selectedCode.category?.name }}</p>
          <p v-if="selectedCode.description"><strong>描述:</strong> {{ selectedCode.description }}</p>
          <p v-if="selectedCode.effect"><strong>效果:</strong> {{ selectedCode.effect }}</p>
          <p><strong>状态:</strong> {{ selectedCode.status }}</p>
          <p v-if="selectedCode.note"><strong>文字备注:</strong> {{ selectedCode.note }}</p>
          <div v-if="selectedCode.imagePath" class="detail-image">
            <strong>图片备注:</strong>
            <img :src="selectedCode.imagePath" alt="图片备注" />
          </div>
        </div>
        <div class="dialog-actions">
          <button @click="showCodeDetail = false" class="btn-cancel">关闭</button>
          <button @click="editCode(selectedCode); showCodeDetail = false" class="btn-confirm">编辑</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { gameApi, categoryApi, codeApi, uploadApi } from './api'

export default {
  name: 'App',
  data() {
    return {
      games: [],
      categories: [],
      codes: [],
      selectedGame: null,
      selectedCategory: null,
      selectedCode: null,
      showCodeDetail: false,
      showAddGameDialog: false,
      showAddCategoryDialog: false,
      showAddCodeDialog: false,
      editingCode: null,
      newGame: {
        name: '',
        platform: '',
        description: ''
      },
      newCategory: {
        name: '',
        description: ''
      },
      codeForm: {
        code: '',
        gameId: null,
        categoryId: null,
        description: '',
        effect: '',
        status: 'VALID',
        note: '',
        imagePath: ''
      }
    }
  },
  mounted() {
    this.loadGames()
    this.loadCategories()
  },
  methods: {
    async loadGames() {
      try {
        const response = await gameApi.list()
        this.games = response.data
      } catch (error) {
        console.error('加载游戏列表失败:', error)
      }
    },
    async loadCategories() {
      try {
        const response = await categoryApi.list()
        this.categories = response.data
      } catch (error) {
        console.error('加载分类列表失败:', error)
      }
    },
    async loadCodes(params = {}) {
      try {
        const response = await codeApi.list(params)
        this.codes = response.data
      } catch (error) {
        console.error('加载特征码列表失败:', error)
      }
    },
    selectGame(game) {
      this.selectedGame = game
      this.selectedCategory = null
      this.loadCodes({ gameId: game.id })
    },
    selectCategory(category) {
      this.selectedCategory = category
      this.selectedGame = null
      this.loadCodes({ categoryId: category.id })
    },
    selectAllCodes() {
      this.selectedGame = null
      this.selectedCategory = null
      this.loadCodes()
    },
    selectCode(code) {
      this.selectedCode = code
      this.showCodeDetail = true
    },
    async addGame() {
      if (!this.newGame.name) {
        alert('请输入游戏名称')
        return
      }
      try {
        await gameApi.create(this.newGame)
        this.showAddGameDialog = false
        this.newGame = { name: '', platform: '', description: '' }
        this.loadGames()
      } catch (error) {
        console.error('添加游戏失败:', error)
        alert('添加游戏失败')
      }
    },
    async addCategory() {
      if (!this.newCategory.name) {
        alert('请输入分类名称')
        return
      }
      try {
        await categoryApi.create(this.newCategory)
        this.showAddCategoryDialog = false
        this.newCategory = { name: '', description: '' }
        this.loadCategories()
      } catch (error) {
        console.error('添加分类失败:', error)
        alert('添加分类失败')
      }
    },
    editCode(code) {
      this.editingCode = code
      this.codeForm = {
        code: code.code,
        gameId: code.game?.id || null,
        categoryId: code.category?.id || null,
        description: code.description || '',
        effect: code.effect || '',
        status: code.status,
        note: code.note || '',
        imagePath: code.imagePath || ''
      }
      this.showAddCodeDialog = true
    },
    async saveCode() {
      if (!this.codeForm.code) {
        alert('请输入特征码')
        return
      }
      if (!this.codeForm.gameId) {
        alert('请选择游戏')
        return
      }
      
      const codeData = {
        code: this.codeForm.code,
        description: this.codeForm.description,
        effect: this.codeForm.effect,
        status: this.codeForm.status,
        note: this.codeForm.note,
        imagePath: this.codeForm.imagePath,
        game: { id: this.codeForm.gameId },
        category: this.codeForm.categoryId ? { id: this.codeForm.categoryId } : null
      }
      
      try {
        if (this.editingCode) {
          await codeApi.update(this.editingCode.id, codeData)
        } else {
          await codeApi.create(codeData)
        }
        
        this.showAddCodeDialog = false
        this.editingCode = null
        this.codeForm = {
          code: '',
          gameId: this.selectedGame?.id || null,
          categoryId: null,
          description: '',
          effect: '',
          status: 'VALID',
          note: '',
          imagePath: ''
        }
        
        // 重新加载特征码列表
        if (this.selectedGame) {
          this.loadCodes({ gameId: this.selectedGame.id })
        } else if (this.selectedCategory) {
          this.loadCodes({ categoryId: this.selectedCategory.id })
        } else {
          this.loadCodes()
        }
      } catch (error) {
        console.error('保存特征码失败:', error)
        alert('保存特征码失败')
      }
    },
    async deleteCode(code) {
      if (!confirm('确定要删除这个特征码吗？')) {
        return
      }
      try {
        await codeApi.remove(code.id)
        // 重新加载特征码列表
        if (this.selectedGame) {
          this.loadCodes({ gameId: this.selectedGame.id })
        } else if (this.selectedCategory) {
          this.loadCodes({ categoryId: this.selectedCategory.id })
        } else {
          this.loadCodes()
        }
      } catch (error) {
        console.error('删除特征码失败:', error)
        alert('删除特征码失败')
      }
    },
    async handleImageUpload(event) {
      const file = event.target.files[0]
      if (!file) return
      
      try {
        const response = await uploadApi.uploadImage(file)
        this.codeForm.imagePath = response.data.imagePath
      } catch (error) {
        console.error('上传图片失败:', error)
        alert('上传图片失败')
      }
    },
    removeImage() {
      this.codeForm.imagePath = ''
    }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  background-color: #f5f5f5;
}

.app {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background-color: #2c3e50;
  color: white;
  padding: 1rem 2rem;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.header h1 {
  font-size: 1.5rem;
  font-weight: 600;
}

.main-container {
  display: flex;
  flex: 1;
  overflow: hidden;
}

.sidebar {
  width: 300px;
  background-color: white;
  border-right: 1px solid #e0e0e0;
  overflow-y: auto;
  padding: 1rem;
}

.sidebar-section {
  margin-bottom: 2rem;
}

.sidebar-section h3 {
  font-size: 1rem;
  font-weight: 600;
  color: #333;
  margin-bottom: 0.75rem;
  padding-bottom: 0.5rem;
  border-bottom: 2px solid #3498db;
}

.sidebar-actions {
  margin-bottom: 0.75rem;
}

.sidebar-list {
  list-style: none;
}

.sidebar-list li {
  padding: 0.75rem;
  margin-bottom: 0.5rem;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s ease;
  background-color: #f8f9fa;
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.sidebar-list li:hover {
  background-color: #e9ecef;
}

.sidebar-list li.active {
  background-color: #3498db;
  color: white;
}

.game-name {
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.game-platform {
  font-size: 0.8rem;
  color: #666;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.sidebar-list li.active .game-platform {
  color: rgba(255,255,255,0.8);
}

.btn-add {
  background-color: #3498db;
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: background-color 0.2s ease;
}

.btn-add:hover {
  background-color: #2980b9;
}

.btn-add:disabled {
  background-color: #bdc3c7;
  cursor: not-allowed;
}

.btn-view-all {
  width: 100%;
  background-color: #95a5a6;
  color: white;
  border: none;
  padding: 0.75rem 1rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: background-color 0.2s ease;
}

.btn-view-all:hover {
  background-color: #7f8c8d;
}

.content {
  flex: 1;
  padding: 1.5rem;
  overflow-y: auto;
}

.content-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.content-header h2 {
  font-size: 1.25rem;
  color: #333;
}

.codes-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 1rem;
}

.code-item {
  background-color: white;
  border-radius: 8px;
  padding: 1rem;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  border: 1px solid #e0e0e0;
  cursor: pointer;
  transition: all 0.2s ease;
}

.code-item:hover {
  box-shadow: 0 4px 8px rgba(0,0,0,0.15);
  transform: translateY(-2px);
}

.code-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.75rem;
}

.code-value {
  font-family: monospace;
  font-size: 1.1rem;
  font-weight: 600;
  color: #2c3e50;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
  margin-right: 0.5rem;
}

.code-status {
  font-size: 0.8rem;
  padding: 0.25rem 0.5rem;
  border-radius: 12px;
  font-weight: 500;
}

.code-status.valid {
  background-color: #d4edda;
  color: #155724;
}

.code-status.invalid {
  background-color: #f8d7da;
  color: #721c24;
}

.code-status.used {
  background-color: #fff3cd;
  color: #856404;
}

.code-info {
  font-size: 0.9rem;
  color: #555;
  margin-bottom: 0.75rem;
}

.code-info p {
  margin-bottom: 0.25rem;
  line-height: 1.4;
}

.code-actions {
  display: flex;
  gap: 0.5rem;
}

.btn-edit {
  background-color: #f39c12;
  color: white;
  border: none;
  padding: 0.4rem 0.8rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.85rem;
  transition: background-color 0.2s ease;
}

.btn-edit:hover {
  background-color: #e67e22;
}

.btn-delete {
  background-color: #e74c3c;
  color: white;
  border: none;
  padding: 0.4rem 0.8rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.85rem;
  transition: background-color 0.2s ease;
}

.btn-delete:hover {
  background-color: #c0392b;
}

.empty-state {
  text-align: center;
  padding: 4rem 2rem;
  color: #7f8c8d;
}

.empty-state p {
  margin-bottom: 0.5rem;
}

.dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0,0,0,0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.dialog {
  background-color: white;
  border-radius: 8px;
  padding: 1.5rem;
  width: 90%;
  max-width: 500px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 4px 20px rgba(0,0,0,0.2);
}

.dialog h3 {
  font-size: 1.25rem;
  margin-bottom: 1.25rem;
  color: #333;
  border-bottom: 2px solid #3498db;
  padding-bottom: 0.5rem;
}

.form-group {
  margin-bottom: 1rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 500;
  color: #333;
}

.form-group input,
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 0.95rem;
  transition: border-color 0.2s ease;
}

.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #3498db;
}

.form-group textarea {
  resize: vertical;
  min-height: 80px;
}

.image-preview {
  margin-top: 0.75rem;
  display: flex;
  align-items: center;
  gap: 1rem;
}

.image-preview img {
  max-width: 150px;
  max-height: 150px;
  border-radius: 4px;
  object-fit: contain;
}

.btn-remove-image {
  background-color: #e74c3c;
  color: white;
  border: none;
  padding: 0.4rem 0.8rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.85rem;
}

.dialog-actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
  margin-top: 1.5rem;
}

.btn-cancel {
  background-color: #95a5a6;
  color: white;
  border: none;
  padding: 0.75rem 1.5rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.95rem;
  transition: background-color 0.2s ease;
}

.btn-cancel:hover {
  background-color: #7f8c8d;
}

.btn-confirm {
  background-color: #3498db;
  color: white;
  border: none;
  padding: 0.75rem 1.5rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.95rem;
  transition: background-color 0.2s ease;
}

.btn-confirm:hover {
  background-color: #2980b9;
}

.detail-content {
  font-size: 0.95rem;
  color: #333;
}

.detail-content p {
  margin-bottom: 0.75rem;
  line-height: 1.5;
}

.detail-image {
  margin-top: 1rem;
}

.detail-image img {
  max-width: 100%;
  max-height: 400px;
  border-radius: 4px;
  margin-top: 0.5rem;
  object-fit: contain;
}

.code-dialog {
  max-width: 600px;
}

.detail-dialog {
  max-width: 600px;
}
</style>
