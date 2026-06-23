# 动态菜单 — 从后端权限到前端渲染全链路详解

> **版本**: v1.0 | **技术栈**: Spring Boot 3.3.7 + Spring Security 6.3.6 + Vue3 + Element Plus  
> **核心架构**: JWT 认证 + Redis 会话 + 动态路由注入

---

## 1. 架构总览

```
                    ┌─────────────────────────────────────┐
                    │           数据库 (MySQL 8.0)          │
                    │  sys_menu / sys_role_menu /          │
                    │  sys_user_role / sys_user            │
                    └──────────────┬──────────────────────┘
                                   │ MyBatis-Plus 查询
                    ┌──────────────▼──────────────────────┐
                    │         Spring Security 认证链        │
                    │                                      │
                    │  AuthController.login()              │
                    │    → AuthenticationManager            │
                    │      → UserDetailsLoaderImpl          │
                    │        → 查用户 + 角色 + 权限          │
                    │    → TokenService.createToken()       │
                    │      → Redis 缓存 LoginUser           │
                    │      → 签发最小 JWT                   │
                    │    → 返回 JWT + 有效期                 │
                    └──────────────┬──────────────────────┘
                                   │ JWT 返回前端
                    ┌──────────────▼──────────────────────┐
                    │            Vue3 前端应用              │
                    │                                      │
                    │  ① login() → save token              │
                    │  ② 路由守卫 → loadUserInfo()          │
                    │     → GET /auth/info 获取角色权限      │
                    │  ③ generateRoutes()                  │
                    │     → GET /auth/routers 获取菜单树     │
                    │     → walk 递归 → 匹配组件 → addRoute  │
                    │  ④ Sidebar 渲染菜单树                  │
                    │  ⑤ v-permission 指令控制按钮显隐       │
                    └──────────────────────────────────────┘
```

---

## 2. 数据库层

### 2.1 核心表

| 表 | 说明 |
|---|---|
| `sys_user` | 用户表，含 BCrypt 加密密码 |
| `sys_role` | 角色表（admin / user） |
| `sys_user_role` | 用户→角色 N:N |
| `sys_menu` | 菜单表，M(目录)/C(菜单)/F(按钮) |
| `sys_role_menu` | 角色→菜单 N:N |

### 2.2 菜单类型

```
menu_type 三种类型：
┌──────────────────────────────────────────────┐
│ M (Directory) 目录                            │
│   侧边栏分组，无实际页面                        │
│   有 icon / path，无 component / permission    │
│   例：系统管理(/system)                         │
├──────────────────────────────────────────────┤
│ C (Menu) 菜单                                 │
│   对应一个 Vue 页面路由                         │
│   有 icon / path / component / permission     │
│   例：用户管理(/system/user, system:user:list) │
├──────────────────────────────────────────────┤
│ F (Button) 按钮                               │
│   对应一个权限字符串，控制按钮显隐               │
│   有 permission，无 path / component           │
│   例：新增用户(system:user:add)                │
└──────────────────────────────────────────────┘
```

### 2.3 种子数据菜单树

```
系统管理 (M, id=1)
├── 用户管理 (C, id=2, system:user:list)
│   ├── 新增用户 (F, id=3, system:user:add)
│   ├── 编辑用户 (F, id=4, system:user:edit)
│   ├── 删除用户 (F, id=5, system:user:delete)
│   └── 导出用户 (F, id=6, system:user:export)
├── 角色管理 (C, id=7, system:role:list)
│   ├── 新增角色 (F, id=8, system:role:add)
│   ├── 编辑角色 (F, id=9, system:role:edit)
│   └── 删除角色 (F, id=10, system:role:delete)
└── 菜单管理 (C, id=11, system:menu:list)
    ├── 新增菜单 (F, id=12, system:menu:add)
    ├── 编辑菜单 (F, id=13, system:menu:edit)
    └── 删除菜单 (F, id=14, system:menu:delete)

系统工具 (M, id=20)
├── 系统配置 (C, id=21, system:config:list)
│   ├── 新增配置 (F, id=22, system:config:add)
│   ├── 编辑配置 (F, id=23, system:config:edit)
│   └── 删除配置 (F, id=24, system:config:delete)
└── 字典管理 (C, id=25, system:dict:list)
    ├── 新增字典 (F, id=26, system:dict:add)
    ├── 编辑字典 (F, id=27, system:dict:edit)
    └── 删除字典 (F, id=28, system:dict:delete)
```

### 2.4 角色-菜单分配

| 角色 | 分配的菜单 |
|---|---|
| admin | 所有 M/C 和所有 F（ID: 1-14, 20-28） |
| user | 仅 M/C（ID: 1, 2, 7, 11, 20, 21, 25），无按钮权限 |

---

## 3. 后端认证链路

### 3.1 登录流程 (POST /api/auth/login)

```
LoginView.vue login()
  → POST /api/auth/login { username, password }
  → AuthController.login()
    ① AuthenticationManager.authenticate(token)
       → UserDetailsServiceImpl.loadUserByUsername("admin")
         → UserDetailsLoaderImpl.loadByUsername("admin")
            ├─ SysUserMapper.selectByUsername("admin")        → SysUser 实体
            ├─ SysUserMapper.selectRoleKeysByUserId(1)        → ["admin"]
            ├─ SysUserMapper.selectPermissionsByUserId(1)      → 所有权限字符串
            ├─ hasAllMenus(1) → true → 追加 * / *:*:* 通配符
            └─ 返回 LoginUser(userId=1, roles=["admin"], permissions=[*, system:user:list, ...])
    ② TokenService.createToken(loginUser)
       ├─ 生成 loginUserKey = UUID (如 "abc123...")
       ├─ Redis: SET login_tokens:abc123... = LoginUser(JSON), EX=86400
       ├─ Redis: SADD login_users:1 = "abc123..."
       ├─ JWT: { userId: 1, loginUserKey: "abc123..." }, 签名
       └─ 返回 JWT Token String
    ③ 返回 LoginResponse { token, expiresIn: 86400 }
```

### 3.2 JWT 结构

```json
// JWT Payload (最小化设计)
{
  "userId": 1,
  "loginUserKey": "abc123def456..."
}
```

**设计原则**: JWT 只存 userId + loginUserKey（会话标识）。完整 LoginUser（角色、权限）在 Redis 中按 loginUserKey 存储。JWT 过期时间 = Redis TTL。

### 3.3 每次请求认证 (JwtAuthenticationFilter)

```
请求 → JwtAuthenticationFilter
  ① 从 Header 取 Authorization: Bearer <token>
  ② 解析 JWT → 获取 userId + loginUserKey
  ③ Redis GET login_tokens:<loginUserKey> → 获取完整 LoginUser (JSON反序列化)
  ④ 构建 UsernamePasswordAuthenticationToken(LoginUser, null, authorities)
  ⑤ 设置到 SecurityContextHolder
  ⑥ Spring Security @PreAuthorize 注解鉴权
```

### 3.4 获取用户信息 (GET /api/auth/info)

```
路由守卫 → loadUserInfo() → GET /api/auth/info
  → AuthController.getUserInfo()
    ① SecurityUtils.getLoginUser() → 从 SecurityContextHolder 拿 LoginUser
    ② userService.getUserById(1) → SysUser 详情
    ③ 返回 { user: SysUser, roles: ["admin"], permissions: ["*", "system:user:list", ...] }
```

### 3.5 获取动态路由 (GET /api/auth/routers)

```
路由守卫 → generateRoutes() → GET /api/auth/routers
  → AuthController.getRouters()
    → menuService.getUserMenuTree(userId=1)
      ① selectMenusByUserId(1) → 通过 sys_role_menu 查询所有菜单
      ② 过滤: 仅 M(目录) + C(菜单)，排除 F(按钮)
      ③ 过滤: visible = 1 可见菜单
      ④ buildTree() → 平铺列表转树结构
      ⑤ 返回 List<MenuTreeNode> (JSON)
```

### 3.6 权限控制关键 SQL

```sql
-- 1. 查询用户拥有的所有菜单（通过角色关联）— 用于侧边栏和权限
SELECT DISTINCT m.*
FROM sys_menu m
INNER JOIN sys_role_menu rm ON m.id = rm.menu_id
INNER JOIN sys_user_role ur ON rm.role_id = ur.role_id
WHERE ur.user_id = #{userId}
  AND m.status = 1
  AND m.is_deleted = 0
ORDER BY m.parent_id ASC, m.order_num ASC;

-- 2. 查询用户的所有权限字符串 — 用于 @PreAuthorize
SELECT DISTINCT m.permission
FROM sys_menu m
INNER JOIN sys_role_menu rm ON m.id = rm.menu_id
INNER JOIN sys_user_role ur ON rm.role_id = ur.role_id
WHERE ur.user_id = #{userId}
  AND m.permission IS NOT NULL
  AND m.permission != ''
  AND m.status = 1
  AND m.is_deleted = 0;
```

**历史修正**: 早期版本第2个SQL多了 `AND m.menu_type = 'F'`，导致C型菜单的权限字符串（如 `system:user:list`）不加载，admin 无任何权限。

---

## 4. 前端认证链路

### 4.1 完整调用时序

```
页面加载 → 路由守卫 router.beforeEach()

  ① 检查Token
    getToken() → localStorage 读 "wuyu-token"
    null → redirect /login

  ② 加载用户信息
    userStore.loadUserInfo()
    → GET /api/auth/info
    → user = SysUser, roles = ["admin"], permissions = ["*", ...]

  ③ 生成动态路由
    permissionStore.generateRoutes()
    → GET /api/auth/routers
    → menuTree = [MenuTreeNode, ...]
    → walk(tree) 递归遍历
      ├─ 叶子节点 (有 component) → 创建 RouteRecordRaw
      │   path: "/system/user"
      │   component: import('@/views/system/user/UserListView.vue')
      │   meta: { title, icon }
      └─ 非叶子节点 (M型目录) → 跳过，继续递归子节点

  ④ 注入路由
    router.removeRoute('AdminLayout')
    router.addRoute({
      path: '/',
      component: AdminLayout,
      children: [
        { path: 'dashboard', component: DashboardView },
        ...dynamicRoutes  // 动态路由平铺为 AdminLayout 的子路由
      ]
    })

  ⑤ 重试导航
    next({ ...to, replace: true })
```

### 4.2 路由扁平化设计

```
为什么动态路由是平铺的（非嵌套）？

后端菜单树:
  系统管理(M) → 用户管理(C, path=/system/user)
                    角色管理(C, path=/system/role)

前端路由:
  AdminLayout (path: '/')
  ├── dashboard
  ├── /system/user    ← 绝对路径，直接作为子路由
  └── /system/role

不按目录结构嵌套理由:
  - M型目录只是侧边栏视觉分组，不创建嵌套路由
  - 避免无 component 的父路由导致 <router-view> 渲染断裂
  - 所有 C 型菜单路径已使用绝对路径 (如 /system/user)
```

### 4.3 组件映射

```typescript
// stores/modules/permission.ts

// import.meta.glob 扫描所有 .vue 文件
const modules = import.meta.glob('@/views/**/*.vue')

// 构建 "路径 → 懒加载组件" 映射
const routeComponents: Record<string, any> = {}
for (const path in modules) {
  const key = path
    .replace('/src/views/', '')     // 去掉前缀
    .replace('.vue', '')            // 去掉后缀
  routeComponents[key] = modules[path]
}

// 结果:
// { "system/user/UserListView": () => import(...), ... }
```

后端菜单的 `component` 字段（如 `system/user/UserListView`）必须匹配这个映射表的 key。

---

## 5. 前端权限控制

### 5.1 v-permission 指令（按钮级）

```vue
<!-- 模板中使用 -->
<el-button v-permission="'system:user:add'">新增用户</el-button>
```

```typescript
// directive/permission.ts
// 实现: 读取用户权限列表 → 不包含所需权限 → DOM.removeChild()
export const vPermission: Directive = {
  mounted(el, binding) {
    const required = binding.value
    const permissions = useUserStore().permissions  // ["*", "system:user:list", ...]
    
    if (permissions.includes('*') || permissions.includes('*:*:*')) return  // 通配符跳过
    if (!permissions.includes(required)) {
      el.parentNode?.removeChild(el)  // 无权限 → 从DOM删除按钮
    }
  },
}
```

### 5.2 通配符机制

```
超级管理员通配符: * 或 *:*:*
  → hasPermission(['*'], 'any_permission') → true
  → v-permission 指令: 通配符直接跳过删除

授予条件:
  hasAllMenus(userId):
    用户通过角色分配的菜单数量 >= 数据库中所有菜单数量
    → 授予 * / *:*:* 通配符
```

---

## 6. 侧边栏渲染

### 6.1 菜单树数据流

```
permissionStore.menuTree  (MenuTreeNode[])
  ↓
Sidebar.vue
  ↓ 递归渲染
  ├─ el-menu-item  ← C型菜单 (有path) → router-link
  └─ el-sub-menu   ← M型目录 (有children) → 分组折叠

每个节点的 meta.title 作为菜单文本
每个节点的 icon 作为菜单图标
```

### 6.2 MenuTreeNode 数据结构

```typescript
interface MenuTreeNode {
  id: number
  parentId: number
  name: string            // 菜单名称
  path: string            // 路由路径
  component: string       // 组件路径
  icon: string            // 图标
  visible: number         // 0=隐藏, 1=可见
  meta: {
    title: string          // 显示文本
    icon: string           // 图标
    noCache: boolean       // 是否缓存
    affix: boolean         // 是否固定
  }
  children: MenuTreeNode[]  // 子节点
}
```

---

## 7. 权限刷新机制

### 7.1 角色权限变更时的处理

```
管理员修改角色菜单 → assignRoleMenus(roleId, menuIds)
  SysRoleService.assignMenus():
    ① DELETE FROM sys_role_menu WHERE role_id = ?
    ② INSERT INTO sys_role_menu (role_id, menu_id) VALUES ...
    ③ 查询持有该角色的所有用户
    ④ Redis: 删除这些用户的会话 (deleteUserSessions)
    ⑤ 用户下次请求 → JWT有效但Redis为空 → 强制重新登录

管理员删除角色 → deleteRoles([roleId])
    同上 → 删除角色关联 + 清理用户Redis会话
```

### 7.2 用户视角

```
① 管理员改了角色菜单权限
② 用户的下次请求 → JwtAuthenticationFilter
   → Redis GET login_tokens:<key>
   → null (被管理员清除了)
   → 返回 401 错误
③ 前端拦截器: code=401 → removeToken() → redirect /login
④ 用户重新登录 → 重新从数据库加载权限 → 新权限生效
```

---

## 8. 文件清单

| 层级 | 文件 | 职责 |
|------|------|------|
| 数据库 | `sql/wuyu-schema.sql` | 建表 DDL |
| 数据库 | `sql/wuyu-seed.sql` | 种子数据（菜单/角色/权限） |
| 后端实体 | `SysMenu.java` | 菜单 ORM 实体 |
| 后端实体 | `SysRole.java` | 角色 ORM 实体 |
| 后端实体 | `LoginUser.java` | Redis 缓存的用户主体 |
| 后端 Mapper | `SysMenuMapper.java` | 菜单查询接口 |
| 后端 Mapper | `SysMenuMapper.xml` | 权限 SQL 定义 |
| 后端 Mapper | `SysUserMapper.java` | 用户查询接口 |
| 后端 Mapper | `SysRoleMenuMapper.java` | 角色-菜单关联 |
| 后端 Service | `SysMenuService.java` | 菜单树构建 + 权限查询 |
| 后端 Service | `SysRoleService.java` | 角色权限分配 + 会话清理 |
| 后端 Service | `UserDetailsLoaderImpl.java` | 认证时加载用户+角色+权限 |
| 后端 Controller | `AuthController.java` | 登录/登出/路由/信息 |
| 后端 Controller | `MenuController.java` | 菜单 CRUD |
| 后端 Controller | `RoleController.java` | 角色 CRUD + 权限分配 |
| 后端 Security | `SecurityConfig.java` | 权限拦截配置 |
| 后端 Security | `JwtAuthenticationFilter.java` | JWT 校验过滤器 |
| 后端 Security | `TokenService.java` | JWT 签发 / Redis 缓存 |
| 后端 Redis | `RedisCache.java` | Redis 操作封装 |
| 后端 Redis | `RedisConfig.java` | Redis 序列化配置 |
| 前端 Store | `stores/modules/user.ts` | Token / 角色 / 权限状态 |
| 前端 Store | `stores/modules/permission.ts` | 菜单树 / 动态路由 |
| 前端 Router | `router/index.ts` | 路由守卫 + 动态注入 |
| 前端 Router | `router/routes.ts` | 静态路由定义 |
| 前端 Directive | `directive/permission.ts` | v-permission 按钮级权限 |
| 前端 Util | `utils/permission.ts` | hasPermission 纯函数 |
| 前端 Util | `utils/request.ts` | Axios + Token 拦截器 |
| 前端 Util | `utils/auth.ts` | localStorage Token 管理 |
| 前端 API | `api/auth.ts` | 认证接口封装 |
| 前端 API | `api/menu.ts` | 菜单接口封装 |
| 前端 API | `api/role.ts` | 角色接口封装 |
| 前端 View | `layout/AdminLayout.vue` | 管理布局（侧边栏+导航+内容） |
| 前端 View | `login/LoginView.vue` | 登录页（多套设计） |
| 前端 View | `system/role/RoleListView.vue` | 角色管理 + 菜单分配弹窗 |

---

## 9. 常见问题排查

### Q1: 管理员看不到某些菜单
- 检查 `sys_role_menu` 中 admin 角色是否分配了该菜单
- 检查菜单 `status = 1` 且 `is_deleted = 0`
- 检查 `getUserMenuTree` 过滤逻辑：只返回 M+C 型 + visible=1

### Q2: 按钮不显示
- 检查用户是否被分配了该按钮的 `permission` 字符串
- 检查模板中 `v-permission` 的值是否与数据库一致
- 检查通配符是否生效（超级管理员应看到所有按钮）

### Q3: 权限修改后不生效
- 机制：角色权限变更 → Redis 会话被清除 → 用户需重新登录
- 检查 Redis 中 login_tokens 是否被正确清除
- 用户刷新页面可能触发 401 → 自动跳转登录

### Q4: 角色分配弹窗勾选状态不对
- el-tree 使用 `check-strictly` 模式（父子独立勾选）
- `setCheckedKeys(ids)` 精确设置，无级联
- `@check` 事件只取 `checkedKeys`（无 `halfCheckedKeys`）
