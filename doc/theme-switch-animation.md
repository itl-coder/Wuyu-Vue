# 主题切换动画 — 完整实现指南

> **目标读者**: 后端开发工程师（Java/Spring Boot 背景）  
> **前置知识**: 了解 HTML/CSS 基础，无需深入前端经验  
> **最终效果**: 点击按钮 → 从点击位置圆形扩散 → 整个页面切换亮/暗主题  
> **参考**: Element Plus 官网、Shadcn/ui、VitePress、Chrome DevRel

---

## 目录

1. [核心概念速览](#1-核心概念速览)
2. [架构总览](#2-架构总览)
3. [文件清单与依赖关系](#3-文件清单与依赖关系)
4. [第1层：CSS Variables 主题定义](#4-第1层css-variables-主题定义)
5. [第2层：View Transition API 动画引擎](#5-第2层view-transition-api-动画引擎)
6. [第3层：降级兼容方案](#6-第3层降级兼容方案)
7. [第4层：Vue 可组合函数封装](#7-第4层vue-可组合函数封装)
8. [第5层：主题切换按钮组件](#8-第5层主题切换按钮组件)
9. [第6层：Pinia 状态管理集成](#9-第6层pinia-状态管理集成)
10. [第7层：全局样式入口](#10-第7层全局样式入口)
11. [完整调用链路](#11-完整调用链路)
12. [复现步骤](#12-复现步骤)
13. [常见问题排查](#13-常见问题排查)

---

## 1. 核心概念速览

### 1.1 CSS Variables（CSS 自定义属性）

```css
/* 定义变量 */
:root {
  --my-bg-color: #ffffff;  /* 白色背景 */
}

/* 使用变量 */
.card {
  background: var(--my-bg-color);  /* 解析为 #ffffff */
}

/* 暗黑模式下覆盖变量 */
html.dark {
  --my-bg-color: #111111;  /* 黑色背景 */
}
```

**核心思想**: 只改一处变量定义，所有引用该变量的元素自动变色。类似 Java 中的常量：

```java
// 类比 Java
public static final String LIGHT_BG = "#ffffff";
public static final String DARK_BG = "#111111";

// 切换主题 = 切换常量引用
String currentBg = isDark ? DARK_BG : LIGHT_BG;
```

### 1.2 View Transition API

浏览器原生 API，`Chrome 111+` 支持。作用：在两个页面状态之间播放过渡动画。

```javascript
// 最简用法
document.startViewTransition(() => {
  // 修改 DOM / CSS 的代码放这里
  document.documentElement.classList.toggle('dark');
});
// 浏览器自动：拍快照 → 执行回调 → 拍新快照 → 过渡动画
```

**类比 Java**: 类似 AOP 环绕通知：

```java
// 伪代码
@Around("themeChange()")
void transition(ProceedingJoinPoint joinPoint) {
    // 1. before(): 截图当前页面 ← 浏览器自动
    byte[] oldSnapshot = captureScreen();
    
    joinPoint.proceed(); // 2. 执行业务逻辑
    
    // 3. after(): 截图新页面，播放过渡 ← 浏览器自动
    byte[] newSnapshot = captureScreen();
    playAnimation(oldSnapshot, newSnapshot);
}
```

### 1.3 clip-path: circle()

CSS 属性，把元素裁剪成圆形。动画化的 clip-path 可以实现"从一点扩散到全屏"的效果。

```css
/* 半径为 0 的圆 → 不可见 */
clip-path: circle(0px at 100px 200px);

/* 半径 1000px → 覆盖整个屏幕 */
clip-path: circle(1000px at 100px 200px);
/*
   参数说明:
   - 第一个参数: 圆的半径
   - at X Y: 圆心坐标（相对于元素左上角）
*/
```

---

## 2. 架构总览

```
┌─────────────────────────────────────────────────────────┐
│                    用户点击按钮                           │
│                    event: MouseEvent                     │
│                    (clientX, clientY)                    │
└────────────────────────┬────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────┐
│  ThemeSwitch.vue                                         │
│  太阳/月亮 图标旋转切换按钮                               │
│  @click → useThemeTransition().toggleTheme(event)       │
└────────────────────────┬────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────┐
│  useThemeTransition.ts    ← 核心动画引擎                 │
│                                                          │
│  toggleTheme(event) {                                    │
│    if (浏览器支持 View Transition API) {                  │
│      viewTransitionReveal()    ← 圆形扩散 500ms          │
│    } else {                                              │
│      fallbackTransition()     ← 全局渐隐 350ms          │
│    }                                                     │
│  }                                                       │
└────────────────────────┬────────────────────────────────┘
                         │
          ┌──────────────┴──────────────┐
          ▼                              ▼
┌──────────────────┐          ┌──────────────────┐
│ startViewTransition│          │ html + .theme-   │
│ + clip-path动画   │          │ transiting 全局  │
│ (GPU 加速 60fps) │          │ transition       │
└────────┬─────────┘          └────────┬─────────┘
         │                             │
         └──────────┬──────────────────┘
                    ▼
┌─────────────────────────────────────────────────────────┐
│  applyDOM(mode)                                          │
│    html.setAttribute('data-theme', mode)                 │
│    html.classList.toggle('dark', mode === 'dark')       │
└────────────────────────┬────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────┐
│  CSS Variables 切换                                      │
│                                                          │
│  :root {                    [data-theme='dark'] {        │
│    --bg: #fff;       →        --bg: #0F172A;            │
│    --text: #1d2129;   →        --text: #F8FAFC;         │
│  }                           }                           │
│                                                          │
│  所有引用 var(--bg) 的元素自动变色                        │
└─────────────────────────────────────────────────────────┘
```

**设计原则**: 分层解耦。每一层只做一件事，层与层之间通过明确的接口通信。

---

## 3. 文件清单与依赖关系

```
项目根目录/wuyu-ui/src/
│
├─ assets/styles/
│  ├─ variables.css          ← 第1层：亮色 CSS Variables
│  ├─ dark.css               ← 第1层：暗色 CSS Variables 覆盖
│  └─ view-transition.css    ← 第2层+第3层：VT 伪元素 + 降级过渡样式
│
├─ composables/
│  └─ useThemeTransition.ts  ← 第4层：核心动画逻辑（纯 JS/TS，无 Vue 依赖）
│
├─ components/
│  └─ ThemeSwitch.vue        ← 第5层：按钮 UI 组件
│
├─ stores/modules/
│  └─ app.ts                 ← 第6层：Pinia 状态管理
│
├─ layout/components/
│  └─ Navbar.vue             ← 集成点：导航栏中使用 ThemeSwitch
│
└─ main.ts                   ← 第7层：全局 CSS 入口
```

**依赖方向**: 底层 ← 上层（底层不依赖上层）

```
variables.css  ←  dark.css  ←  view-transition.css
     ↑                             ↑
     │                             │
     └── useThemeTransition.ts ────┘
              ↑
              │
     ThemeSwitch.vue
              ↑
              │
         app.ts (Pinia Store)
              ↑
              │
         Navbar.vue
```

---

## 4. 第1层：CSS Variables 主题定义

### 4.1 `variables.css` — 亮色默认值

```css
/**
 * 舞宇框架 — CSS Custom Properties
 * 
 * 什么是 :root？
 * :root 指向 <html> 元素，优先级高于 html 选择器。
 * 这里定义的是“亮色模式”的默认值。
 * 
 * 所有组件/页面通过 var(--xxx) 引用这些变量，
 * 而不是直接写 #ffffff / #1d2129 这样的硬编码颜色。
 */
:root {
  /* ===== 背景色系 ===== */
  --color-bg-base: #ffffff;        /* 页面底色：纯白 */
  --color-bg-elevated: #ffffff;    /* 卡片/弹窗：纯白（与底色同层）*/
  --color-bg-subtle: #f8fafc;      /* 微妙灰：表头/悬停背景 */
  --color-bg-muted: #f1f5f9;       /* 静默灰：禁用态背景 */

  /* ===== 边框色系 ===== */
  --color-border-light: #e2e8f0;   /* 淡边框：卡片/表格分割线 */
  --color-border: #cbd5e1;         /* 常规边框：输入框边框 */

  /* ===== 文字色系 ===== */
  --color-text-primary: #0f172a;   /* 主文字：标题/正文，最深 */
  --color-text-secondary: #475569; /* 次文字：辅助说明 */
  --color-text-tertiary: #94a3b8;  /* 三级文字：占位符/禁用 */
  --color-text-inverse: #ffffff;   /* 反色文字：深色背景上的白字 */

  /* ===== 主色（蓝色系，10级梯度） ===== */
  --color-primary-50: #eff6ff;
  --color-primary-100: #dbeafe;
  /* ... 200-800 ... */
  --color-primary-500: #3b82f6;    /* 基准蓝 */
  --color-primary-900: #1e3a8a;

  /* ===== 语义色 ===== */
  --color-success: #10b981;        /* 成功：绿色 */
  --color-warning: #f59e0b;        /* 警告：橙色 */
  --color-danger: #ef4444;         /* 危险：红色 */
  --color-info: #3b82f6;           /* 信息：蓝色 */

  /* ===== 阴影 ===== */
  --shadow-sm: 0 1px 3px 0 rgba(0,0,0,0.04);

  /* ===== 间距（4px 步进） ===== */
  --space-4: 16px;
  --space-6: 24px;

  /* ===== 过渡时间 ===== */
  --transition-fast: 150ms cubic-bezier(0.4, 0, 0.2, 1);
  --transition-base: 200ms cubic-bezier(0.4, 0, 0.2, 1);
  /* 
    cubic-bezier(0.4, 0, 0.2, 1) = Material Design 标准缓动
    曲线特点: 开始快 → 中间加速 → 结束减速
    类比: Android 原生动画 interpolator
  */
}
```

### 4.2 `dark.css` — 暗色覆盖值

```css
/**
 * 暗黑主题 CSS Variables
 * 
 * 关键: 使用属性选择器 [data-theme='dark']
 * 当 <html data-theme="dark"> 时，这些变量覆盖 :root 中的同名变量。
 * 
 * 为什么用 data-theme 属性而不是 .dark 类？
 * - 属性语义更明确 (data-theme 就是主题)
 * - 与 Element Plus 的暗黑模式兼容
 * - 可以扩展更多主题 (data-theme="blue", data-theme="green")
 * 
 * 注意: 这里只覆盖颜色变量，间距/字体/圆角等不变。
 */
@import './variables.css';  /* 先引入亮色默认值 */

[data-theme='dark'] {
  /* 背景色系：从浅灰白 → 深蓝灰 */
  --color-bg-base: #0f172a;        /* Slate 900 */
  --color-bg-elevated: #1e293b;    /* Slate 800 */
  --color-bg-subtle: #1e293b;
  --color-bg-muted: #334155;       /* Slate 700 */

  /* 边框色系：颜色反转，暗色下边框更亮 */
  --color-border-light: #334155;
  --color-border: #475569;

  /* 文字色系：从深色 → 浅色 */
  --color-text-primary: #f1f5f9;   /* Slate 100 */
  --color-text-secondary: #94a3b8; /* Slate 400 */
  --color-text-tertiary: #64748b;  /* Slate 500 */
  --color-text-inverse: #0f172a;

  /* 阴影：暗色下阴影更深（因为背景暗） */
  --shadow-sm: 0 1px 3px 0 rgba(0,0,0,0.3);
  --shadow-md: 0 4px 6px -1px rgba(0,0,0,0.4);
  /* 
    为什么暗色阴影用 rgba(0,0,0,0.4) 而不是浅色？
    - 亮色背景: 阴影淡 → 才有"浮起"感觉
    - 暗色背景: 阴影深 → 因为背景已经暗了，浅阴影看不出
  */
}
```

### 4.3 组件级主题变量（菜单管理页面示例）

```css
/**
 * 除了全局 --color-* 变量，复杂组件可以定义自己的主题变量。
 * 以下来自 MenuManageView.vue 的 unscoped <style> 块。
 * 
 * 为什么用 unscoped？
 * - scoped 会给选择器加 [data-v-xxx] 属性，无法匹配 html 元素
 * - 这些变量需要被 scoped 子样式通过 var() 引用
 * - CSS 自定义属性自动穿透 scoped 边界（继承机制）
 */

/* 亮色默认值 */
:root {
  --m-bg-card:          #ffffff;   /* 卡片背景 */
  --m-bg-row-odd:       #ffffff;   /* 表格奇数行 */
  --m-bg-row-even:      #fafbfc;   /* 表格偶数行（斑马纹） */
  --m-bg-hover:         #f2f3f5;   /* 鼠标悬停 */
  --m-text-primary:     #1d2129;   /* 主文字 */
  --m-text-tertiary:    #86909c;   /* 辅助文字 */
  /* ... 更多变量 */
}

/* 暗色覆盖 */
html.dark,
[data-theme='dark'] {
  --m-bg-card:          #1E293B;
  --m-bg-row-odd:       #111827;
  --m-bg-row-even:      #1F2937;
  --m-bg-hover:         #243244;
  --m-text-primary:     #F8FAFC;
  --m-text-tertiary:    #94A3B8;
  /* ... */
}
```

**复用方式**: scoped 样式中通过 `var(--m-bg-card)` 引用，自动适配主题。

---

## 5. 第2层：View Transition API 动画引擎

### 5.1 浏览器兼容性检测

```typescript
/**
 * document.startViewTransition 是否存在？
 * - 存在 → Chrome 111+, Edge 111+ → 使用圆形扩散
 * - 不存在 → Firefox, Safari → 降级为全局 transition
 */
if (document.startViewTransition && event) {
  viewTransitionReveal(newMode, event.clientX, event.clientY);
} else {
  fallbackTransition(newMode);
}
```

### 5.2 核心动画逻辑

```typescript
/**
 * View Transition 圆形扩散动画
 * 
 * 参数:
 *   mode: 'light' | 'dark'  — 目标主题
 *   x: number               — 扩散圆心 X 坐标（来自鼠标点击的 clientX）
 *   y: number               — 扩散圆心 Y 坐标（来自鼠标点击的 clientY）
 */
function viewTransitionReveal(mode: Theme, x: number, y: number): void {
  // ===== 第1步: 计算扩散半径 =====
  // 需要覆盖整个屏幕，所以取点击点到屏幕四个角的最大距离
  const endRadius = calcRadius(x, y);
  
  // ===== 第2步: 生成唯一动画名（避免多次点击冲突） =====
  const id = `vt-${Date.now()}`;  // 如 "vt-1719000000000"

  // ===== 第3步: 启动 View Transition =====
  // startViewTransition(callback) 做了三件事:
  //   a. 拍快照（当前亮色页面）
  //   b. 执行 callback（切换 CSS 变量为暗色）
  //   c. 拍快照（新暗色页面）
  //   d. 创建 ::view-transition-old(root) 和 ::view-transition-new(root) 伪元素
  const transition = document.startViewTransition(() => {
    applyDOM(mode);  // 切换 html 属性，触发 CSS 变量变化
  });

  // ===== 第4步: 在伪元素创建后注入裁剪动画 =====
  // transition.ready 是一个 Promise，在伪元素创建完毕时 resolve
  transition.ready.then(() => {
    // 动态创建 <style> 标签注入 CSS 动画
    // 为什么动态注入？因为 x, y, endRadius 是运行时才能确定的
    const remove = injectStyle(id, `
      /* 
        关键动画:
        ::view-transition-new(root) 代表"新页面"（目标主题）
        初始状态: circle(0px) → 一个半径为0的圆，完全不可见
        结束状态: circle(最大半径) → 覆盖整个屏幕
      */
      ::view-transition-new(root) {
        clip-path: circle(0px at ${x}px ${y}px);
        animation: ${id} ${TRANSITION_DURATION}ms cubic-bezier(0.4, 0, 0.2, 1) forwards;
      }
      
      /* 关键帧: 从 0 扩散到最大半径 */
      @keyframes ${id} {
        to {
          clip-path: circle(${endRadius}px at ${x}px ${y}px);
        }
      }
    `);

    // ===== 第5步: 动画结束后清理 =====
    // transition.finished 在动画播放完毕时 resolve
    // 必须清理，否则 <head> 中会堆积大量 <style> 标签
    transition.finished.then(() => remove());
  });
}
```

### 5.3 扩散半径计算

```typescript
/**
 * 计算从圆心 (x, y) 扩散到覆盖整个矩形屏幕所需的最小半径
 * 
 * 几何原理:
 *   矩形的一个角到圆心距离最大，需要覆盖这个最远角。
 *   但哪个角最远取决于圆心位置。
 *   最远角 = max(x, 屏幕宽-x) 与 max(y, 屏幕高-y) 构成的顶点
 * 
 * 示例:
 *   屏幕 1920×1080, 点击位置 (100, 200)
 *   maxX = max(100, 1820) = 1820
 *   maxY = max(200, 880)  = 880
 *   半径 = √(1820² + 880²) ≈ 2020px
 */
function calcRadius(x: number, y: number): number {
  return Math.hypot(           // Math.hypot(a,b) = √(a² + b²) 勾股定理
    Math.max(x, window.innerWidth - x),   // X 方向最大距离
    Math.max(y, window.innerHeight - y),  // Y 方向最大距离
  );
}
```

### 5.4 伪元素样式（view-transition.css）

```css
/**
 * View Transition API 基础样式
 * 
 * 浏览器在 startViewTransition 时会自动创建两个伪元素:
 * 
 * ::view-transition-old(root)  → 旧页面快照（切换前的亮色）
 * ::view-transition-new(root)  → 新页面快照（切换后的暗色）
 * 
 * 旧快照天然在上层，新快照在下层。
 * 浏览器默认动画: old 淡出 + new 淡入（cross-fade）
 * 
 * 我们要替换为: old 静止不动，new 从点击位置圆形扩散覆盖 old
 */

/* 步骤1: 禁用默认的 cross-fade 动画 */
::view-transition-old(root),
::view-transition-new(root) {
  animation: none;            /* 不播放浏览器默认动画 */
  mix-blend-mode: normal;    /* 不混合颜色 */
}

/* 步骤2: 旧快照在下层，保持静止（被新快照覆盖） */
::view-transition-old(root) {
  z-index: 1;
}

/* 步骤3: 新快照在上层 */
::view-transition-new(root) {
  z-index: 2;
  /* clip-path 和 animation 由 JavaScript 动态注入（因为坐标是动态的） */
}
```

**为什么 clip-path 动画是 GPU 加速的？**

```
clip-path 会触发 Composite（合成）层：
  1. Layout（布局）   — 跳过 ✓
  2. Paint（绘制）    — 跳过 ✓  
  3. Composite（合成）— 仅此层，GPU 处理 ✓
  
→ 60fps 流畅动画
```

---

## 6. 第3层：降级兼容方案

```css
/**
 * 当浏览器不支持 View Transition API 时的备选方案
 * 
 * 原理: 
 *   给 html 加一个临时 class（.theme-transiting）
 *   该 class 给所有元素添加 transition 属性
 *   切换 CSS 变量后，所有颜色变化都会在 350ms 内平滑过渡
 *   350ms 后自动移除该 class，避免持续性能消耗
 * 
 * 为什么移除？
 *   - 如果永久保留 transition，每个 hover、click 都有动画
 *   - 页面首次渲染也会播放动画（闪烁）
 */

html.theme-transiting *,
html.theme-transiting *::before,
html.theme-transiting *::after {
  transition:
    background-color 0.35s cubic-bezier(0.4, 0, 0.2, 1),
    border-color     0.35s cubic-bezier(0.4, 0, 0.2, 1),
    color            0.25s cubic-bezier(0.4, 0, 0.2, 1),  /* 文字稍快 */
    box-shadow       0.35s cubic-bezier(0.4, 0, 0.2, 1),
    fill             0.35s cubic-bezier(0.4, 0, 0.2, 1),  /* SVG 填充色 */
    stroke           0.35s cubic-bezier(0.4, 0, 0.2, 1)   /* SVG 描边色 */
    !important;  /* 覆盖 Element Plus 等第三方库的 transition: none */
}

/* 对应的 TypeScript 逻辑（见 useThemeTransition.ts） */
function fallbackTransition(mode: Theme): void {
  const html = document.documentElement;
  
  // 1. 开启全局过渡
  html.classList.add('theme-transiting');
  
  // 2. 切换主题（CSS 变量变化，所有元素颜色开始过渡）
  applyDOM(mode);
  
  // 3. 350ms 后移除过渡（此时动画已播放完毕）
  setTimeout(() => {
    html.classList.remove('theme-transiting');
  }, 350 + 50);  // +50ms 缓冲，确保动画完全结束
}
```

---

## 7. 第4层：Vue 可组合函数封装

### 7.1 `useThemeTransition.ts` 完整源码

```typescript
/**
 * useThemeTransition — View Transition API 驱动的主题切换动画
 *
 * 设计决策:
 * - 不使用 Vue 响应式（ref/reactive），因为主题状态与 DOM 属性绑定
 * - 纯函数 + DOM 操作，可以在任何 JS 环境中使用
 * - 导出为 Vue Composable 命名约定（useXxx），方便在 setup 中调用
 * - 也兼容 Pinia Store 中直接调用（因为不依赖组件生命周期）
 *
 * 参考文献:
 * - Chrome DevRel: https://developer.chrome.com/docs/web-platform/view-transitions/
 * - Element Plus 官网源码: https://github.com/element-plus/element-plus/blob/dev/docs/.vitepress/theme/composables/use-dark.ts
 */

// ===== 常量定义 =====

/** localStorage 键名，持久化用户主题偏好 */
const THEME_KEY = 'wuyu-theme';

/** View Transition 动画持续时间 (ms) */
const TRANSITION_DURATION = 500;

/** 降级方案过渡时间 (ms) */
const FALLBACK_DURATION = 350;

/** 主题类型 */
type Theme = 'light' | 'dark';

// ===== 工具函数 =====

/**
 * 向 <head> 动态注入 <style> 标签，返回清理函数
 * 
 * 为什么动态注入而不是写死 CSS？
 * - 扩散原点的 X/Y 坐标是运行时才知道的（取决于用户点击位置）
 * - 扩散半径取决于屏幕尺寸和点击位置
 * - CSS 变量可以传参，但 keyframes 不能用 CSS 变量（浏览器限制）
 * 
 * @param id    - 唯一标识，避免重复注入
 * @param css   - CSS 文本
 * @returns     清理函数，调用后从 DOM 移除该 <style>
 */
function injectStyle(id: string, css: string): () => void {
  // 先移除已存在的同名样式（防止多次点击堆积）
  const existing = document.head.querySelector(`style[data-vt="${id}"]`);
  if (existing) existing.remove();

  // 创建新 <style> 标签
  const style = document.createElement('style');
  style.setAttribute('data-vt', id);  // 用于后续查找和清理
  style.textContent = css;
  document.head.appendChild(style);

  // 返回清理函数（函数式编程: 资源申请返回释放函数）
  return () => style.remove();
}

/**
 * 同步主题到 DOM
 * 
 * 两个操作缺一不可:
 * 1. data-theme 属性 → 触发项目自定义 CSS Variables（dark.css 中定义）
 * 2. dark class     → 触发 Element Plus 内置暗黑模式
 * 
 * @param mode - 目标主题
 */
function applyDOM(mode: Theme): void {
  const html = document.documentElement;  // <html> 元素

  // 方式1: 设置 data-theme 属性 → 匹配 CSS [data-theme='dark'] 选择器
  html.setAttribute('data-theme', mode);

  // 方式2: 切换 dark class → Element Plus 使用 html.dark 选择器
  html.classList.toggle('dark', mode === 'dark');
  // toggle 第二个参数为 true → 添加 class; false → 移除 class
}

/**
 * 计算从 (x, y) 扩散到覆盖整个屏幕的最小半径
 * 
 * 几何推导:
 *   视口矩形四个角: (0,0), (W,0), (0,H), (W,H)
 *   圆心: (x, y)
 *   到四个角的距离:
 *     d1 = √(x² + y²)
 *     d2 = √((W-x)² + y²)
 *     d3 = √(x² + (H-y)²)
 *     d4 = √((W-x)² + (H-y)²)
 *   
 *   最大距离 = √(max(x, W-x)² + max(y, H-y)²)
 *            = Math.hypot(max(x, W-x), max(y, H-y))
 *
 * @param x - 圆心 X 坐标（来自 event.clientX）
 * @param y - 圆心 Y 坐标（来自 event.clientY）
 * @returns  覆盖整个屏幕所需的最小圆半径
 */
function calcRadius(x: number, y: number): number {
  return Math.hypot(
    Math.max(x, window.innerWidth - x),
    Math.max(y, window.innerHeight - y),
  );
}

/**
 * View Transition 圆形扩散动画（Chrome 111+ / Edge 111+）
 *
 * 动画流程:
 *   0ms    → startViewTransition 拍旧快照
 *   0ms    → 执行回调: 切换 CSS 变量
 *   0ms    → 拍新快照
 *   ~1ms   → ready: 创建伪元素，注入 clip-path 动画
 *   1-500ms → circle(0) 扩散到 circle(maxRadius)，60fps
 *   501ms  → finished: 清理注入的 <style>
 *
 * @param mode - 目标主题
 * @param x    - 扩散原点 X
 * @param y    - 扩散原点 Y
 */
function viewTransitionReveal(mode: Theme, x: number, y: number): void {
  const endRadius = calcRadius(x, y);
  const id = `vt-${Date.now()}`;  // 唯一动画名

  // 启动 View Transition
  const transition = document.startViewTransition(() => {
    applyDOM(mode);
  });

  // 伪元素就绪后注入动画
  transition.ready.then(() => {
    const remove = injectStyle(id, `
      ::view-transition-new(root) {
        clip-path: circle(0px at ${x}px ${y}px);
        animation: ${id} ${TRANSITION_DURATION}ms cubic-bezier(0.4, 0, 0.2, 1) forwards;
      }
      @keyframes ${id} {
        to {
          clip-path: circle(${endRadius}px at ${x}px ${y}px);
        }
      }
    `);

    // 动画结束后清理
    transition.finished.then(() => remove());
  });
}

/**
 * 降级方案：全局 transition 渐隐（Firefox / Safari）
 *
 * 原理:
 *   1. 给 html 加临时 class → 全局 * 获得 transition
 *   2. 切换主题 → 所有颜色在 350ms 内平滑过渡
 *   3. 移除临时 class → 恢复性能
 *
 * @param mode - 目标主题
 */
function fallbackTransition(mode: Theme): void {
  const html = document.documentElement;
  html.classList.add('theme-transiting');
  applyDOM(mode);
  setTimeout(() => {
    html.classList.remove('theme-transiting');
  }, FALLBACK_DURATION + 50);  // +50ms 缓冲
}

// ===== 公开 API =====

/**
 * useThemeTransition — Vue Composable
 * 
 * 返回值是四个函数（无响应式状态），类似 Java 的 Service 类:
 * - getTheme()     → 读取当前主题
 * - setTheme(mode) → 设置主题（无动画）
 * - initTheme()    → 初始化（页面加载时调用）
 * - toggleTheme(e) → 切换主题（带动画）
 */
export function useThemeTransition() {

  /** 读取 localStorage 中的主题偏好 */
  function getTheme(): Theme {
    return (localStorage.getItem(THEME_KEY) as Theme) || 'light';
  }

  /** 设置主题，无动画。用于: 系统启动、外部强制设置 */
  function setTheme(mode: Theme): void {
    localStorage.setItem(THEME_KEY, mode);
    applyDOM(mode);
  }

  /**
   * 初始化主题（应用启动时调用一次）
   * 
   * 为什么不用 toggleTheme？
   * - 页面加载不需要动画（用户没点击）
   * - 直接设置属性，避免首屏闪烁
   */
  function initTheme(): Theme {
    const mode = getTheme();
    applyDOM(mode);  // 直接设置属性，不走动画
    return mode;
  }

  /**
   * 切换主题（用户点击按钮时调用）
   * 
   * @param event - 鼠标点击事件（可选）
   *                提供则使用圆形扩散（起点 = 点击位置）
   *                不提供则降级为全局渐隐
   * @returns 切换后的主题
   */
  function toggleTheme(event?: MouseEvent): Theme {
    const newMode: Theme = getTheme() === 'light' ? 'dark' : 'light';

    // 持久化到 localStorage
    localStorage.setItem(THEME_KEY, newMode);

    // 选择动画方案
    if (document.startViewTransition && event) {
      // Chrome 111+: 圆形扩散
      viewTransitionReveal(newMode, event.clientX, event.clientY);
    } else {
      // Firefox / Safari: 全局渐隐
      fallbackTransition(newMode);
    }

    return newMode;
  }

  // 返回四个公开方法
  return { getTheme, setTheme, initTheme, toggleTheme };
}
```

---

## 8. 第5层：主题切换按钮组件

### 8.1 `ThemeSwitch.vue` 完整源码

```vue
<script setup lang="ts">
/**
 * ThemeSwitch — 主题切换按钮
 * 
 * 功能:
 * - 圆形按钮，内嵌太阳/月亮图标
 * - 点击时图标旋转切换（太阳 → 旋转缩小消失，月亮 → 旋转放大出现）
 * - 将鼠标事件传递给 useThemeTransition 用于确定扩散原点
 * 
 * 使用:
 *   <ThemeSwitch />
 * 
 * 为什么不做成 el-button？
 * - el-button 的默认样式太重
 * - 自定义 button 更轻量，动画控制更精细
 */
import { ref, onMounted } from 'vue';
import { Sunny, Moon } from '@element-plus/icons-vue';
import { useThemeTransition } from '@/composables/useThemeTransition';

// 获取主题管理方法
const { getTheme, initTheme, toggleTheme } = useThemeTransition();

// 当前主题状态（用于控制图标和样式）
const current = ref(getTheme());

// 组件挂载时初始化主题（读 localStorage → 设置 DOM 属性，无动画）
onMounted(() => {
  current.value = initTheme();
});

/**
 * 点击处理
 * 
 * @param event - 原生 MouseEvent
 *   event.clientX → 鼠标在视口中的 X 坐标（用于动画原点）
 *   event.clientY → 鼠标在视口中的 Y 坐标（用于动画原点）
 */
function handleClick(event: MouseEvent): void {
  // toggleTheme 会:
  // 1. 计算新主题
  // 2. 如果需要动画: 从 (event.clientX, event.clientY) 开始圆形扩散
  // 3. 返回新主题
  current.value = toggleTheme(event);
}
</script>

<template>
  <!-- el-tooltip: Element Plus 的悬浮提示组件 -->
  <el-tooltip
    :content="current === 'light' ? '暗黑模式' : '明亮模式'"
    placement="bottom"
  >
    <!-- 使用原生 <button> 而非 el-button，更轻量 -->
    <button
      class="theme-switch"
      :class="{ dark: current === 'dark' }"
      :aria-label="current === 'light' ? '切换到暗黑模式' : '切换到明亮模式'"
      @click="handleClick"
    >
      <!--
        太阳和月亮图标始终同时在 DOM 中
        通过 CSS opacity + transform 控制显隐和旋转
        这样切换时才有流畅的过渡动画
      -->
      <span class="switch-icon">
        <el-icon :size="18" class="icon-sun"><Sunny /></el-icon>
        <el-icon :size="18" class="icon-moon"><Moon /></el-icon>
      </span>
    </button>
  </el-tooltip>
</template>

<style scoped>
/* ==================== 按钮容器 ==================== */
.theme-switch {
  /* 尺寸和形状 */
  width: 38px;
  height: 38px;
  border-radius: 50%;      /* 正圆 */
  border: 1.5px solid var(--color-border-light);

  /* 背景和交互 */
  background: var(--color-bg-subtle);
  cursor: pointer;

  /* 布局：居中图标 */
  display: flex;
  align-items: center;
  justify-content: center;

  /* 自身 hover 过渡 */
  transition:
    border-color 0.2s,
    box-shadow 0.2s,
    background 0.2s;

  /* 防止内容溢出 */
  overflow: hidden;
  padding: 0;
  outline: none;  /* 去掉浏览器默认的 focus 轮廓线 */
}

/* hover: 蓝色光晕 */
.theme-switch:hover {
  border-color: var(--color-primary-400);
  box-shadow: 0 0 0 3px rgba(59,130,246,0.12);
}

/* focus: 键盘导航可见 */
.theme-switch:focus-visible {
  box-shadow: 0 0 0 3px var(--color-primary-300);
}

/* ==================== 暗黑模式下的按钮 ==================== */
/* 在暗色模式下，按钮边框和背景带微弱金色调 */
.theme-switch.dark {
  border-color: rgba(251,191,36,0.25);
  background: rgba(251,191,36,0.08);
}
.theme-switch.dark:hover {
  border-color: rgba(251,191,36,0.4);
  box-shadow: 0 0 0 3px rgba(251,191,36,0.12);
}

/* ==================== 图标容器 ==================== */
.switch-icon {
  /* 相对定位，为内部绝对定位的图标提供参照 */
  position: relative;
  width: 18px;
  height: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* ==================== 太阳/月亮切换动画 ==================== */
.icon-sun,
.icon-moon {
  /* 两个图标都绝对定位，重叠在同一个位置 */
  position: absolute;

  /* 过渡动画:
     opacity:   0.3s 淡入淡出
     transform: 0.4s 旋转+缩放（弹性缓动 cubic-bezier(0.34,1.56,0.64,1) 有回弹效果）
  */
  transition:
    opacity   0.3s cubic-bezier(0.4, 0, 0.2, 1),
    transform 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);

  color: var(--color-text-secondary);
}

/* ===== 亮色模式: 太阳可见 ===== */
.icon-sun {
  opacity: 1;                    /* 完全可见 */
  transform: rotate(0deg) scale(1);  /* 正常角度和大小 */
}

/* 暗色模式下太阳的变化 */
.theme-switch.dark .icon-sun {
  opacity: 0;                       /* 完全透明 */
  transform: rotate(90deg) scale(0.5);  /* 顺时针旋转90° + 缩小一半 */
}

/* ===== 暗色模式: 月亮可见 ===== */
.icon-moon {
  opacity: 0;                         /* 默认不可见 */
  transform: rotate(-90deg) scale(0.5);  /* 逆时针旋转90° + 缩小一半 */
  color: #fbbf24;                     /* 月亮用金色固定色（不随主题变） */
}

/* 暗色模式下月亮的变化 */
.theme-switch.dark .icon-moon {
  opacity: 1;                    /* 完全可见 */
  transform: rotate(0deg) scale(1);  /* 旋转归位 + 恢复大小 */
}
</style>
```

---

## 9. 第6层：Pinia 状态管理集成

### 9.1 `app.ts` Store

```typescript
/**
 * Pinia Store — 全局状态管理
 * 
 * 主题管理委托给 useThemeTransition，
 * Store 只负责:
 * 1. 维护 theme 响应式状态（供其他组件读取）
 * 2. 将方法暴露给组件调用
 * 
 * 为什么 Store 不直接处理动画？
 * - 关注点分离: Store = 状态管理, Composable = 动画逻辑
 * - 可测试性: 可以单独测试 useThemeTransition
 * - 可复用: useThemeTransition 可以在任何地方调用
 */
import { defineStore } from 'pinia';
import { ref } from 'vue';
import { useThemeTransition } from '@/composables/useThemeTransition';

export const useAppStore = defineStore('app', () => {
  // ===== 侧边栏状态 =====
  const sidebarCollapsed = ref(false);
  const device = ref<'desktop' | 'mobile'>('desktop');

  // ===== 主题管理 =====
  // 实例化动画引擎（单例，因为 defineStore 只执行一次）
  const themeManager = useThemeTransition();

  // 初始化主题（从 localStorage 读取，设置 DOM 属性，无动画）
  const theme = ref<'light' | 'dark'>(themeManager.initTheme());

  // ===== 方法 =====

  function toggleSidebar(): void {
    sidebarCollapsed.value = !sidebarCollapsed.value;
  }

  /** 设置主题（无动画），用于系统初始化、外部调用 */
  function setTheme(mode: 'light' | 'dark'): void {
    theme.value = mode;
    themeManager.setTheme(mode);
  }

  /**
   * 切换主题（带动画）
   * 
   * @param event - 可选的鼠标事件，传入时使用圆形扩散，不传时降级
   * 
   * 调用示例:
   *   appStore.toggleTheme()        // 无动画
   *   appStore.toggleTheme($event)  // 从点击位置扩散
   */
  function toggleTheme(event?: MouseEvent): void {
    theme.value = themeManager.toggleTheme(event);
  }

  return {
    sidebarCollapsed,
    theme,
    device,
    toggleSidebar,
    setTheme,
    toggleTheme,
  };
});
```

---

## 10. 第7层：全局样式入口

### 10.1 `main.ts` 中的 CSS 导入顺序

```typescript
/**
 * main.ts — 应用入口
 * 
 * CSS 导入顺序很重要！
 * 后面导入的会覆盖前面的同名规则。
 */

// 1. CSS Reset: 消除浏览器默认样式差异
import './assets/styles/reset.css';

// 2. CSS Variables: 定义所有 --color-* 等变量（亮色默认值）
import './assets/styles/variables.css';

// 3. 暗黑覆盖: 定义 [data-theme='dark'] 时的变量值
import './assets/styles/dark.css';

// 4. View Transition 样式: ::view-transition-* 伪元素 + 降级过渡
import './assets/styles/view-transition.css';

// 5. Vue 过渡动画: .fade-enter-active 等
import './assets/styles/transition.css';

/*
 * 加载顺序示意:
 *
 * reset.css
 *   ↓
 * variables.css     ← 定义 :root { --bg: #fff }
 *   ↓
 * dark.css          ← 定义 [data-theme='dark'] { --bg: #0F172A }
 *   ↓                    (优先级高于 :root，所以暗色会覆盖亮色)
 * view-transition.css ← 定义 ::view-transition-* 伪元素样式
 *   ↓
 * transition.css
 *
 * 最终效果:
 * - html 无 data-theme → var(--bg) = #fff (亮色)
 * - html[data-theme='dark'] → var(--bg) = #0F172A (暗色)
 */
```

### 10.2 Navbar 集成

```vue
<script setup lang="ts">
import ThemeSwitch from '@/components/ThemeSwitch.vue';

// 不再需要手写 el-button + @click="appStore.toggleTheme()"
// ThemeSwitch 组件内部已封装完整交互逻辑
</script>

<template>
  <header class="navbar">
    <div class="navbar-left">...</div>

    <div class="navbar-right">
      <!-- 使用 ThemeSwitch 替换原来的 el-button -->
      <ThemeSwitch />

      <!-- 原来的写法（已废弃）:
      <el-button
        :icon="appStore.theme === 'light' ? 'Moon' : 'Sunny'"
        text circle
        @click="appStore.toggleTheme()"
      />
      问题: appStore.toggleTheme() 没有传递 event 参数
           → 无法获取鼠标坐标 → 无法圆形扩散 → 只能用降级方案
      -->
    </div>
  </header>
</template>
```

---

## 11. 完整调用链路

以用户点击主题按钮为例：

```
时间轴 (ms)  |  发生了什么
─────────────┼─────────────────────────────────────────────────
             │
用户在亮色    │  event = { clientX: 1850, clientY: 42 }
模式下点击    │
按钮          │
             │
    0ms      │  ThemeSwitch.handleClick(event)
             │    → useThemeTransition.toggleTheme(event)
             │
             │  ★ 检查 document.startViewTransition
             │    → 存在 ✓ (Chrome 111+)
             │    → 调用 viewTransitionReveal('dark', 1850, 42)
             │
    0ms      │  ★ calcRadius(1850, 42)
             │    屏幕 1920×1080
             │    maxX = max(1850, 70) = 1850
             │    maxY = max(42, 1038) = 1038
             │    radius = √(1850² + 1038²) ≈ 2121px
             │
    0ms      │  ★ document.startViewTransition(() => {
             │      applyDOM('dark')
             │    })
             │
             │    浏览器内部:
             │    a. 截取当前页面快照 → ::view-transition-old(root)
             │    b. 执行 applyDOM:
             │       - html.setAttribute('data-theme', 'dark')
             │       - html.classList.add('dark')
             │       → CSS 变量切换: --bg: #fff → #0F172A
             │       → 页面重新渲染（用户看不到，因为在上层快照下面）
             │    c. 截取新页面快照 → ::view-transition-new(root)
             │
   ~1ms      │  ★ transition.ready 触发
             │    → 动态创建 <style data-vt="vt-17190...">
             │    → CSS:
             │       ::view-transition-new(root) {
             │         clip-path: circle(0px at 1850px 42px);
             │         animation: vt-17190... 500ms ... forwards;
             │       }
             │       @keyframes vt-17190... {
             │         to { clip-path: circle(2121px at 1850px 42px); }
             │       }
             │
  1-501ms    │  ★ 动画播放中
             │    新快照从右上角的 0px 小圆开始，逐帧扩散
             │    GPU 合成层处理 clip-path，保持 60fps
             │    用户看到: 暗色从点击位置向四周"覆盖"亮色
             │
  501ms      │  ★ transition.finished 触发
             │    → 清理 <style data-vt="vt-17190...">
             │    → 页面处于暗色模式，无残留样式
             │
  完成        │  用户看到完整的暗黑模式页面
```

---

## 12. 复现步骤

### 第1步: 创建目录结构

```bash
cd wuyu-ui/src

# 创建 composables 目录（如果不存在）
mkdir -p composables

# 创建 components 目录（已有则跳过）
mkdir -p components

# 确认 styles 目录存在
ls assets/styles/
# 应看到: variables.css dark.css transition.css reset.css
```

### 第2步: 创建文件

按以下顺序创建/修改：

| 顺序 | 操作 | 文件 |
|------|------|------|
| 1 | 新建 | `assets/styles/view-transition.css` |
| 2 | 修改 | `assets/styles/dark.css` (移除旧过渡) |
| 3 | 新建 | `composables/useThemeTransition.ts` |
| 4 | 新建 | `components/ThemeSwitch.vue` |
| 5 | 修改 | `stores/modules/app.ts` |
| 6 | 修改 | `main.ts` (导入 view-transition.css) |
| 7 | 修改 | `layout/components/Navbar.vue` |

### 第3步: 验证

```bash
npm run dev
```

用 Chrome 打开，点击右上角主题按钮：
- **Chrome/Edge**: 应看到从点击位置开始的圆形扩散动画（500ms）
- **Firefox/Safari**: 应看到全局渐隐过渡（350ms）

### 第4步: 调试

在 Chrome DevTools Console 中测试：

```javascript
// 检查 View Transition API 是否可用
console.log(typeof document.startViewTransition);
// "function" → 支持; "undefined" → 不支持

// 检查当前主题
console.log(document.documentElement.getAttribute('data-theme'));
// "light" 或 "dark"

// 手动触发切换（从页面中心扩散）
const event = { clientX: window.innerWidth/2, clientY: window.innerHeight/2 };
// 需要在 Pinia Store 上下文中调用
```

---

## 13. 常见问题排查

### Q1: 动画没出现，只看到瞬间切换

**原因**: `toggleTheme` 没有收到 `MouseEvent`。

**排查**:
```html
<!-- 错误写法: 没有传 $event -->
<ThemeSwitch @click="appStore.toggleTheme()" />

<!-- 正确写法: ThemeSwitch 内部已处理 event -->
<ThemeSwitch />
```

### Q2: 首次加载有白屏/黑屏闪烁

**原因**: `initTheme()` 被跳过了，或者 CSS 加载顺序不对。

**排查**:
1. 确认 `main.ts` 中 `import './assets/styles/dark.css'` 在 `variables.css` 之后
2. 确认 `app.ts` 中调用了 `themeManager.initTheme()`
3. 确认 `initTheme()` 直接调用了 `applyDOM()`，没有经过动画

### Q3: 暗色模式下 Element Plus 组件还是亮色

**原因**: `html.classList.toggle('dark')` 没有正确执行。

**排查**:
```javascript
// Console 中检查
document.documentElement.classList.contains('dark');  // 应为 true
document.documentElement.getAttribute('data-theme');  // 应为 'dark'
```

### Q4: 圆形扩散动画卡顿

**原因**: `clip-path` 没有触发 GPU 合成层。

**排查**:
1. Chrome DevTools → Rendering → Paint Flashing（检查重绘区域）
2. 确保 `::view-transition-new(root)` 上没有其他会触发 Layout 的属性
3. 确保动画只用了 `clip-path`（composite-only 属性）

### Q5: 多次快速点击后页面异常

**原因**: 多个 View Transition 同时进行。

**排查**:
`startViewTransition` 会自动跳过（如果前一个还未结束），这是浏览器内置的保护机制。如果确实出问题，可以加防抖：

```typescript
let isTransitioning = false;

function toggleTheme(event?: MouseEvent): Theme {
  if (isTransitioning) return getTheme();
  isTransitioning = true;
  
  // ... 切换逻辑 ...
  
  setTimeout(() => { isTransitioning = false; }, TRANSITION_DURATION + 100);
}
```

---

## 附录: 技术术语对照表

| 前端术语 | Java/后端类比 |
|---------|-------------|
| CSS Variables (`--xxx`) | 常量 `static final String` |
| `var(--xxx)` | 引用常量 |
| `:root { }` | 全局默认配置 |
| `[data-theme='dark'] { }` | profile/环境切换（如 `application-dark.yml`）|
| View Transition API | AOP 环绕通知 + 截图对比 |
| `startViewTransition(cb)` | `@Around` 切面 |
| `transition.ready` | 切面 `@Before` 回调 |
| `transition.finished` | 切面 `@After` 回调 |
| `clip-path` | Canvas 裁剪路径 |
| `cubic-bezier()` | 自定义缓动函数（类似 Android Interpolator）|
| Composables (`useXxx`) | Service 类（无状态工具函数集合）|
| Pinia Store | Spring Bean（单例状态管理）|
| `scoped` CSS | 包级私有（`package-private`）|
| `:deep()` | 反射访问私有字段（穿透组件边界）|
| GPU Composite | 硬件加速渲染（类似 GPU 解码）|
