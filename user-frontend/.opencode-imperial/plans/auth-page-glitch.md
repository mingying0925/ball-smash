# 物理拉绳认证页面重构计划

## 任务概述
将登录与注册页面合并为单一认证页面，采用「物理拉绳开关 + Glitch故障风转场」的创意交互。

## 核心需求
1. 物理拉绳交互 - 屏幕顶部垂下拉绳，拽动切换 `isSystemOnline` 状态
2. Glitch故障特效 - 开/关灯时的RGB色差、位移撕裂、透明度抖动
3. 环境光联动 - 未开灯时全黑，开灯时出现锥形光效

## 实现方案

### 1. 文件结构
- 创建 `src/views/AuthPage.vue` - 统一认证页面
- 修改 `src/router/index.js` - 让 /login 和 /register 都指向 AuthPage
- 保持 `Login.vue` 和 `Register.vue` 作为备份（可选删除）

### 2. AuthPage.vue 结构
```
├── PullSwitch (拉绳组件)
│   ├── 顶部固定基座
│   ├── 链条/绳子 (可拖拽)
│   └── 开关状态指示灯
│
├── AuthForm (认证表单容器)
│   ├── 环境光背景层
│   ├── 登录表单 (v-if 切换)
│   └── 注册表单 (v-if 切换)
│
└── 环境光层 (锥形渐变)
```

### 3. 动画技术
- GSAP: 拉绳弹性动画 (`elastic.out`)
- CSS @keyframes: Glitch-in / Glitch-out
  - `clip-path: polygon()` 随机切割
  - `text-shadow` RGB分离
  - `opacity` 抖动

## 实施步骤

### Step 1: 创建 AuthPage.vue
- 实现拉绳组件
- 实现Glitch CSS动画
- 实现环境光效果
- 实现登录/注册表单切换

### Step 2: 修改路由
- /login → AuthPage (mode: login)
- /register → AuthPage (mode: register)

### Step 3: 测试验证
- 拉绳拖拽动画
- Glitch转场效果
- 表单功能正常

## 验收标准
- [ ] 拉绳可点击/拖拽，有弹性反馈
- [ ] 开灯时Glitch-in动画 (0.4-0.6s)
- [ ] 关灯时Glitch-out动画
- [ ] 登录/注册表单可正常切换
- [ ] 环境光效果正确
- [ ] 原路由正常工作