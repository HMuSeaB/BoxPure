# BoxPure

> 🚀 A cleaner, mobile-focused take on TVBox: refined visuals, faster navigation, zero bloat.

BoxPure 是 [takagen99/Box](https://github.com/takagen99/Box) 的个人定制版本，专注于**移动端体验优化**与**现代化 UI 设计**。

---

## ✨ 主要改动

### 🎨 视觉升级
- **AuthKit 风格导航**: 首页分类按钮采用现代化胶囊设计，柔和边框 + 淡入淡出动画 + 微缩放反馈
- **历史记录对话框**: 重新设计为圆角白色卡片样式，告别 TV 风格的黑色粗边框
- **按钮交互优化**: 移除丑陋的弹性缩放，改用优雅的 StateListAnimator 微缩放（0.95x）

### 📱 移动端适配
- **设置页精简**: 采用两级结构，一级菜单极简，二级弹窗详细配置
- **导航栏稳定**: 禁用分类切换时的自动收缩逻辑，保持导航常驻
- **布局修复**: 解决按钮被剪裁、底部内容被遮挡等问题

### 🧹 代码精简
- 移除 Python/Chaquopy 相关配置
- 移除冗余的预设功能按钮
- 专注于 `mobile` flavor 构建

---

## 🔧 构建

```bash
# 克隆仓库
git clone https://github.com/HMuSeaB/BoxPure.git
cd BoxPure

# 构建 Mobile Debug APK
./gradlew :app:assembleArm64GenericNormalMobileDebug
```

APK 输出路径: `app/build/outputs/apk/arm64GenericNormalMobile/debug/`

---

## 🙏 致谢

- [takagen99/Box](https://github.com/takagen99/Box) - 上游项目
- [CatVod/TVBox](https://github.com/CatVodTVOfficial/TVBoxOSC) - 原始项目
- 所有原项目贡献者

---

## 📄 License

本项目遵循上游项目的开源协议 (AGPL-3.0)。