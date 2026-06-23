# 菜单管理设计规范

> **版本**: v1.0 | **技术栈**: Spring Boot 3.3 + Vue3 + Element Plus + TypeScript  
> **参考**: RuoYi-Vue-Plus / Ant Design Pro / Arco Design Pro  
> **核心方案**: Element Plus el-table tree-props 树形表格

---

## 1. 架构总览

```
前端 Vue3                         后端 SpringBoot
────────────                      ────────────────
MenuManageView.vue                MenuController.java
  ├─ el-table (tree-props)           GET  /api/system/menus  →  SysMenuService.listAllMenusAsTree()
  ├─ 工具栏 (搜索/展开/折叠/刷新)      POST /api/system/menus  →  SysMenuService.addMenu()
  ├─ 表单弹窗 (新增/编辑)             PUT  /api/system/menus/{id}  →  SysMenuService.updateMenu()
  └─ 操作按钮 (新增子级/编辑/删除)     DELETE /api/system/menus/{id}  →  SysMenuService.deleteMenu()
```

**数据流向**: 数据库平铺列表 → `buildEntityTree()` 构建嵌套树 → JSON `children` → 前端 `el-table` 树形渲染

---

## 2. 后端设计

### 2.1 数据库表 `sys_menu`

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键自增 |
| parent_id | BIGINT | 父菜单ID，0=根节点 |
| menu_name | VARCHAR(50) | 菜单名称 |
| menu_type | CHAR(1) | M=目录 C=菜单 F=按钮 |
| path | VARCHAR(200) | 路由路径（绝对路径，如 /system/user） |
| component | VARCHAR(255) | 组件路径（如 system/user/UserListView） |
| icon | VARCHAR(100) | Element Plus 图标名 |
| permission | VARCHAR(100) | 权限标识（如 system:user:add） |
| order_num | INT | 排序号 |
| visible | TINYINT | 0=隐藏 1=可见 |
| status | TINYINT | 0=停用 1=正常 |
| create_time | DATETIME | 创建时间 |
| remark | VARCHAR(500) | 备注 |

### 2.2 实体 `SysMenu.java`

```java
@TableName("sys_menu")
public class SysMenu extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long parentId;
    private String menuName;
    private String menuType;   // M=目录, C=菜单, F=按钮
    private String path;
    private String component;
    private String icon;
    private String permission;
    private Integer orderNum;
    private Integer visible;
    private Integer status;
    private String remark;

    // 关键：非数据库字段，仅用于树形展示
    @TableField(exist = false)
    private List<SysMenu> children;
}
```

### 2.3 树构建算法 `SysMenuService.buildEntityTree()`

```
输入: List<SysMenu> (平铺列表，所有节点)
输出: List<SysMenu> (树结构，仅根节点)

算法:
  第一遍 — 建立 Map<id, SysMenu> 索引
  第二遍 — 遍历所有节点:
    if parentId == 0 → 加入 roots 列表
    else → 找到 parent, 若 parent.children == null 则初始化 new ArrayList<>()
            将当前节点加入 parent.children
  第三遍 — sortEntityTree(roots) 递归按 orderNum 排序
```

**关键细节**:
- `children` 延迟初始化：叶子节点的 `children` 保持 `null`（非空数组），避免 Element Plus 对无子节点的行也渲染展开箭头
- 排序递归：每个节点的 children 列表都按 `orderNum` 升序排列

### 2.4 API 端点

```java
@RestController
@RequestMapping("/api/system/menus")
public class MenuController {

    // 查询菜单树（管理页面用，返回 SysMenu 实体树，含 children）
    @PreAuthorize("hasAuthority('system:menu:list')")
    @GetMapping
    public R<List<SysMenu>> list()

    // 新增菜单
    @PreAuthorize("hasAuthority('system:menu:add')")
    @PostMapping
    public R<Void> add(@RequestBody SysMenu menu)

    // 更新菜单
    @PreAuthorize("hasAuthority('system:menu:edit')")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody SysMenu menu)

    // 删除菜单（检查子菜单 + 清理角色关联）
    @PreAuthorize("hasAuthority('system:menu:delete')")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id)
}
```

---

## 3. 前端 TypeScript 类型

```typescript
// types/menu.d.ts
export interface MenuInfo {
  id: number
  parentId: number
  menuName: string
  menuType: 'M' | 'C' | 'F'
  path: string
  component: string
  icon: string
  permission: string
  orderNum: number
  visible: number
  status: number
  remark: string
  createTime: string
  children?: MenuInfo[]  // 树形展示，非数据库字段
}
```

---

## 4. 前端组件设计

### 4.1 组件结构

```
MenuManageView.vue
├─ 工具栏 (.toolbar)
│  ├─ 左侧: [新增菜单] 按钮 (v-permission="system:menu:add")
│  └─ 右侧: [搜索框] [展开全部] [折叠全部] [刷新]
├─ 表格卡片 (.table-card)
│  └─ el-table
│     ├─ 树配置: row-key="id" :tree-props="{children:'children'}" :indent="28"
│     ├─ 列1: 菜单名称 (min-width=280)
│     ├─ 列2: 菜单类型 (width=100, el-tag)
│     ├─ 列3: 路由地址 (width=180, code)
│     ├─ 列4: 组件路径 (width=200, code)
│     ├─ 列5: 权限标识 (width=180, code)
│     ├─ 列6: 排序 (width=70)
│     ├─ 列7: 状态 (width=80, el-tag)
│     ├─ 列8: 创建时间 (width=170)
│     └─ 列9: 操作 (width=150, fixed="right")
└─ 表单弹窗 (el-dialog)
   └─ el-form
      ├─ 菜单类型 (el-radio-group)
      ├─ 上级菜单 (el-tree-select)
      ├─ 菜单名称 (el-input, required)
      ├─ 条件字段 (v-if 按 menuType 显隐)
      └─ 排序号 + 可见状态
```

### 4.2 表格核心配置

```html
<el-table
  :key="tableKey"
  :data="filteredList"
  row-key="id"
  :tree-props="{ children: 'children' }"
  :default-expand-all="expandAll"
  :indent="28"
  stripe
  :header-cell-style="headerCellStyle"
>
```

| 属性 | 值 | 说明 |
|------|-----|------|
| `row-key` | `"id"` | 树形表格必须，唯一标识行 |
| `tree-props` | `{ children: 'children' }` | 指定 children 字段名 |
| `default-expand-all` | 响应式变量 `expandAll` | 配合 `:key` 实现展开/折叠全部 |
| `indent` | `28` | 每层级缩进 28px |
| `stripe` | `true` | 斑马纹 |
| `header-cell-style` | 响应式对象 | 表头样式 |

### 4.3 展开/折叠全部机制

```typescript
const tableKey = ref(0)
const expandAll = ref(true)

function handleExpandAll() {
  expandAll.value = true
  tableKey.value++   // 强制重建表格
}

function handleCollapseAll() {
  expandAll.value = false
  tableKey.value++
}
```

**原理**: Element Plus 的 `default-expand-all` 只在表格初始化时生效。通过改变 `:key` 强制 Vue 销毁并重建表格组件，使新的 `default-expand-all` 值生效。

### 4.4 前端搜索过滤

```typescript
const filteredList = computed(() => {
  const kw = searchKeyword.value.trim().toLowerCase()
  if (!kw) return list.value

  function filterTree(nodes: MenuInfo[]): MenuInfo[] {
    const result: MenuInfo[] = []
    for (const node of nodes) {
      const match = node.menuName.includes(kw) || node.path?.includes(kw) 
                 || node.permission?.includes(kw) || node.component?.includes(kw)
      const filteredChildren = node.children ? filterTree(node.children) : []
      if (match || filteredChildren.length > 0) {
        result.push({ ...node, children: filteredChildren.length > 0 ? filteredChildren : node.children })
      }
    }
    return result
  }
  return filterTree(list.value)
})
```

**设计要点**: 递归过滤 + 保留父节点（子节点匹配时父节点也保留，确保树结构完整）

---

## 5. 菜单名称列设计

### 5.1 渲染模板

```html
<el-table-column label="菜单名称" min-width="280" show-overflow-tooltip>
  <template #default="{ row }">
    <div class="name-cell">
      <el-icon :size="16" class="name-type-icon" :class="'icon-' + row.menuType.toLowerCase()">
        <component :is="typeConfig[row.menuType]?.icon" />
      </el-icon>
      <span class="name-text">{{ row.menuName }}</span>
    </div>
  </template>
</el-table-column>
```

### 5.2 类型图标与颜色

| menuType | 图标 | 颜色 | 色值 |
|----------|------|------|------|
| M (目录) | `Folder` | 蓝色 | `#165dff` |
| C (菜单) | `Document` | 绿色 | `#00b42a` |
| F (按钮) | `Operation` | 橙色 | `#ff7d00` |

### 5.3 禁止事项

- ❌ 不使用蓝色/绿色/橙色圆点 (`.type-dot`)
- ❌ 不显示副标题 (`.name-sub`)
- ❌ 不使用 `Setting` 图标表示目录
- ❌ 菜单名称不换行，单行显示

---

## 6. 颜色系统

### 6.1 表格颜色

| 元素 | 色值 | 说明 |
|------|------|------|
| 表头背景 | `#fafbfc` | 浅灰 |
| 表头文字 | `#1d2129` | 深灰黑 |
| 行背景(默认) | `#fff` | 白色 |
| 斑马纹 | `#fafbfc` | 浅灰 |
| Hover 高亮 | `#f2f3f5` | 中灰 |
| 边框 | `#e5e6eb` | 淡灰 |

### 6.2 代码字段颜色

| 字段 | 背景 | 文字 |
|------|------|------|
| 路由地址 (field-code) | `#f2f3f5` | `#1d2129` |
| 组件路径 (field-code--comp) | `#e8f3ff` | `#165dff` |
| 权限标识 (field-code--perm) | `#fff7e6` | `#e07800` |

### 6.3 展开图标

| 状态 | 颜色 |
|------|------|
| 收起 (默认) | `#4e5969` |
| 展开 (expanded) | `#165dff` |

---

## 7. 表格密度规范

| 属性 | 值 |
|------|-----|
| 表头高度 | `48px` |
| 行高 | `56px` |
| 单元格水平内边距 | `12px` |
| 树层级缩进 | `28px` |
| 展开图标尺寸 | `24×24px` |
| 展开图标字号 | `14px` |
| 菜单名称字号 | `14px` |
| 代码字号 | `12px` |
| 等宽字体 | `SF Mono / Menlo / Consolas / monospace` |

---

## 8. 菜单类型 Tag 规范

```html
<el-tag
  :type="typeConfig[row.menuType]?.tagType"
  :effect="row.menuType === 'M' ? 'dark' : 'light'"
  size="small"
>
  {{ typeConfig[row.menuType]?.label }}
</el-tag>
```

| menuType | 标签文字 | Tag type | Tag effect |
|----------|---------|----------|------------|
| M | 目录 | 默认 (primary) | `dark` |
| C | 菜单 | `success` | `light` |
| F | 按钮 | `warning` | `light` |

---

## 9. 表单弹窗规范

### 9.1 菜单类型选择

```html
<el-radio-group v-model="form.menuType">
  <el-radio-button value="M">目录</el-radio-button>
  <el-radio-button value="C">菜单</el-radio-button>
  <el-radio-button value="F">按钮</el-radio-button>
</el-radio-group>
```

使用 `el-radio-button`（而非卡片式），参考 RuoYi 风格。

### 9.2 上级菜单选择

```html
<el-tree-select
  v-model="form.parentId"
  :data="parentTreeData"
  :props="{ label: 'menuName', children: 'children', disabled: ... }"
  node-key="id"
  check-strictly
  :render-after-expand="false"
  placeholder="根目录（不选则为顶级菜单）"
  clearable
/>
```

**关键配置**:
- `check-strictly`: 严格模式，可选任意层级节点
- `:render-after-expand="false"`: 懒加载关闭，一次性渲染
- `parentTreeData`: computed 过滤，仅 M/C 类型，排除自身节点

### 9.3 条件字段显隐

```html
<!-- 菜单/目录专属 -->
<template v-if="form.menuType !== 'F'">
  路由路径、组件路径(仅C)、图标
</template>

<!-- 按钮专属 -->
<el-form-item v-if="form.menuType === 'F'" label="权限标识" required>
```

### 9.4 弹窗配置

| 属性 | 值 |
|------|-----|
| 宽度 | `580px` |
| `destroy-on-close` | true (关闭销毁，避免残留状态) |
| title | 新增 → "新增菜单"，编辑 → "编辑菜单" |
| label-width | `80px` |

---

## 10. 操作按钮组规范

```html
<div class="action-group">
  <el-tooltip content="新增子菜单">
    <el-button link size="small" @click="handleAdd(row.id)">
      <el-icon :size="16"><CirclePlus /></el-icon>
    </el-button>
  </el-tooltip>
  <el-divider direction="vertical" />
  <el-tooltip content="编辑">
    <el-button link size="small" @click="handleEdit(row)">
      <el-icon :size="16"><Edit /></el-icon>
    </el-button>
  </el-tooltip>
  <el-divider direction="vertical" />
  <el-tooltip content="删除">
    <el-button danger link size="small" @click="handleDelete(row.id)">
      <el-icon :size="16"><Delete /></el-icon>
    </el-button>
  </el-tooltip>
</div>
```

**细节**:
- 图标尺寸统一 `16px`
- 按钮间用 `el-divider direction="vertical"` 分隔（高 14px，间距 2px）
- 按钮 hover 背景 `#f2f3f5`
- 按钮类型 F 不显示"新增子菜单"
- 所有按钮附带 `el-tooltip` 文字提示

---

## 11. 关键 CSS

```css
/* 树层级 —— 展开箭头紧贴内容 */
.menu-table :deep(.el-table__tree-node) {
  display: inline-flex !important;
  align-items: center;
  gap: 0;
  flex-wrap: nowrap;
}
.menu-table :deep(.el-table__placeholder) {
  display: none;
}

/* 菜单名称 —— 单行内联弹性布局 */
.name-cell {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  margin-left: 0;
}

/* 等宽代码字体 */
.field-code {
  font-family: 'SF Mono', 'Menlo', 'Consolas', monospace;
  font-size: 12px;
  padding: 3px 8px;
  border-radius: 4px;
  white-space: nowrap;
}
```

---

## 12. 复现 Prompt

以下 prompt 可用于在新项目中复现此设计：

```
请实现企业级菜单管理页面，使用 Element Plus el-table 树形表格。

【技术方案】
- 保持 Tree Table 方案（不是 Tree + Form 布局）
- 参考 RuoYi-Vue-Plus / Ant Design Pro / Arco Design Pro

【菜单名称列】
- 目录: Folder 图标 (#165dff 蓝色)
- 菜单: Document 图标 (#00b42a 绿色)
- 按钮: Operation 图标 (#ff7d00 橙色)
- 不显示圆点、不显示副标题、单行显示

【树形结构】
- 展开箭头 24px，展开态蓝色 #165dff
- 缩进 28px
- 展开箭头紧贴菜单名称（gap:0）
- el-table__placeholder display:none

【表格列】
菜单名称(280) | 菜单类型(100,el-tag) | 路由地址(180,code) | 组件路径(200,code) | 权限标识(180,code) | 排序(70) | 状态(80,el-tag) | 创建时间(170) | 操作(150)

【表格密度】
- 行高 56px，表头高 48px
- 斑马纹 + Hover 高亮
- 白色卡片包裹 (border:1px #e5e6eb, radius:8px)

【工具栏】
- 新增菜单 | 关键字搜索 | 展开全部 | 折叠全部 | 刷新

【表单弹窗】
- 菜单类型: el-radio-button
- 上级菜单: el-tree-select (check-strictly)
- 条件字段按类型显隐
- 宽度 580px

【后端】
- Entity: children 字段 @TableField(exist=false)
- Service: buildEntityTree 三遍算法(索引→挂载→排序)
- 延迟初始化 children: 叶子节点保持 null
```

---

## 13. 文件清单

| 层 | 文件 | 职责 |
|----|------|------|
| 后端实体 | `wuyu-system/.../entity/SysMenu.java` | 数据库映射 + children 树字段 |
| 后端服务 | `wuyu-system/.../service/SysMenuService.java` | buildEntityTree / sortEntityTree |
| 后端控制器 | `wuyu-system/.../controller/MenuController.java` | REST API |
| 前端类型 | `wuyu-ui/types/menu.d.ts` | MenuInfo 接口 |
| 前端 API | `wuyu-ui/src/api/menu.ts` | HTTP 请求封装 |
| 前端页面 | `wuyu-ui/src/views/system/menu/MenuManageView.vue` | 完整组件 |
| 图标注册 | `wuyu-ui/src/utils/iconRegistry.ts` | 75 图标注册表 |
| 图标选择器 | `wuyu-ui/src/components/IconPicker.vue` | 5×5 图标选择器组件 |

---

## 14. 双主题设计规范 (Light / Dark)

> 参考: Ant Design Pro / Arco Design Pro / Vben Admin / Naive Admin

### 14.1 架构：CSS 自定义属性穿透

```
html (无 class)          html.dark
    │                        │
    ▼                        ▼
  :root { ... }          html.dark { ... }
    │                        │
    └────────┬───────────────┘
             ▼
    var(--m-bg-card)  ← scoped 组件通过 CSS 变量引用，自动适配主题
```

- `:root` 定义亮色默认值
- `html.dark` 覆盖为暗色值
- 组件 scoped CSS 通过 `var(--m-*)` 引用，与 `html.dark` 切换联动
- 切换方式：`document.documentElement.classList.toggle('dark')`

### 14.2 亮色色板 (Light)

| Token | 色值 | 用途 |
|-------|------|------|
| `--m-bg-page` | `#f5f6f8` | 页面背景 |
| `--m-bg-card` | `#ffffff` | 卡片/弹窗 |
| `--m-bg-header` | `#fafbfc` | 表头 |
| `--m-bg-row-odd` | `#ffffff` | 奇数行 |
| `--m-bg-row-even` | `#fafbfc` | 偶数行 |
| `--m-bg-hover` | `#f2f3f5` | 悬停 |
| `--m-bg-input` | `#ffffff` | 输入框 |
| `--m-border-default` | `#e5e6eb` | 边框 |
| `--m-text-primary` | `#1d2129` | 主文字 |
| `--m-text-secondary` | `#4e5969` | 次文字 |
| `--m-text-tertiary` | `#86909c` | 辅助文字 |
| `--m-text-disabled` | `#c9cdd4` | 禁用文字 |

### 14.3 暗色色板 (Dark)

| Token | 色值 | 用途 |
|-------|------|------|
| `--m-bg-page` | `#0F172A` | 页面背景 |
| `--m-bg-card` | `#1E293B` | 卡片/弹窗 |
| `--m-bg-header` | `#1E293B` | 表头 |
| `--m-bg-row-odd` | `#111827` | 奇数行 |
| `--m-bg-row-even` | `#1F2937` | 偶数行 |
| `--m-bg-hover` | `#243244` | 悬停 |
| `--m-bg-input` | `#111827` | 输入框 |
| `--m-border-default` | `#334155` | 边框 |
| `--m-text-primary` | `#F8FAFC` | 主文字 |
| `--m-text-secondary` | `#CBD5E1` | 次文字 |
| `--m-text-tertiary` | `#94A3B8` | 辅助文字 |
| `--m-text-disabled` | `#64748B` | 禁用文字 |

### 14.4 Tag 双模式色板

| 类型 | 亮色背景 | 亮色文字 | 暗色背景 | 暗色文字 |
|------|---------|---------|---------|---------|
| 目录 | `rgba(22,93,255,.1)` | `#165dff` | `rgba(99,102,241,.18)` | `#A5B4FC` |
| 菜单 | `rgba(0,180,42,.1)` | `#00b42a` | `rgba(34,197,94,.15)` | `#6EE7B7` |
| 按钮 | `rgba(255,125,0,.1)` | `#e07800` | `rgba(245,158,11,.15)` | `#FCD34D` |
| 正常 | `rgba(0,180,42,.1)` | `#00b42a` | `rgba(34,197,94,.12)` | `#4ADE80` |
| 停用 | `rgba(245,63,63,.1)` | `#f53f3f` | `rgba(239,68,68,.12)` | `#F87171` |

### 14.5 图标双模式色板

| 类型 | 亮色 | 暗色 |
|------|------|------|
| 目录 (Folder) | `#165dff` | `#818CF8` |
| 菜单 (Document) | `#00b42a` | `#6EE7B7` |
| 按钮 (Operation) | `#ff7d00` | `#FBBF24` |

### 14.6 暗黑模式原则

1. **禁止纯黑/纯白**: 最暗 `#0F172A`，最亮 `#F8FAFC`
2. **层次代替边框**: 用背景色差 + 阴影区分层级
3. **去饱和**: Tag/图标暗色模式降低饱和度
4. **半透明叠加**: Tag 背景 `rgba()` 融入背景
5. **卡片浮起**: `box-shadow` 代替 `border` 区分层次
6. **阴影更深**: 暗色阴影比亮色更重
