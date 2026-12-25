# 校园失物招领助手（CampusLostFound）

《移动应用开发技术》课程设计 · 选题 4：校园失物 / 招领助手（★★）

- **GitHub**：https://github.com/dafen5/campus-lost-found
- **开发者**：________
- **学号**：________
- **班级**：________
- **版本**：v1.0
- **包名**：`com.example.campuslostfound`

> 本项目为个人独立完成的课程设计，选题 4 的最低要求为：≥4 个页面、≥2 张 SQLite 表、完整“查看—新增—修改—删除—查询”闭环，并体现 Android 广播、SharedPreferences、Intent 等知识点。本项目实际实现 5 个页面、2 张表（user、item，含外键），并额外实现浏览记录、匹配确认、系统拨号等。

## 一、功能清单

| 编号 | 功能 | 说明 |
|---|---|---|
| 1 | 信息列表 | RecyclerView 卡片展示，按发布时间倒序 |
| 2 | 关键词搜索 | 标题 / 描述 / 联系方式模糊查询，输入即筛选 |
| 3 | 类型筛选 | 全部 / 寻物 / 招领 |
| 4 | 类别筛选 | 证件 / 书籍 / 电子产品 / 生活用品 / 其他 |
| 5 | 发布信息 | 新增页面，类型、类别、名称、描述、联系方式必填 |
| 6 | 编辑信息 | 从详情页进入，回显原数据，保存后返回详情并刷新列表 |
| 7 | 删除信息 | 详情页删除，AlertDialog 二次确认 |
| 8 | 匹配确认 | 详情页“标记为已匹配”，带确认对话框 |
| 9 | 浏览记录 | SharedPreferences 保存最近 20 条，单独页面可清空 |
| 10 | 设置 | 昵称、手机号、数据变化提示开关、数据统计 |
| 11 | 广播自动刷新 | 增删改/匹配后发送 `ACTION_ITEM_CHANGED`，主界面收到后刷新并 Toast |
| 12 | 联系发布者 | 手机号用隐式 Intent `ACTION_DIAL` 拉起拨号盘；非号码复制到剪贴板 |

## 二、开发与运行环境

| 项目 | 配置 |
|---|---|
| 操作系统 | Windows 11 |
| 开发工具 | Android Studio 2026.1.3 |
| JDK | JetBrains Runtime 25（源码/目标 Java 17） |
| Gradle / AGP | Gradle 9.5 / Android Gradle Plugin 9.3.3 |
| compileSdk / targetSdk / minSdk | 34 / 34 / 24 |
| 运行设备 | Android Studio AVD：`CampusLostFound_API34`（Pixel 6，Android 14 / API 34，1080×2400） |
| 数据库 | SQLite `lost_found.db`（user、item 两张表，外键开启） |

> 说明：指导书建议 API 34，因此项目 `compileSdk` 与 `targetSdk` 均为 34。Android Studio 2026.1.3 自带的新版本 AGP/Gradle 与本机 SDK 匹配。若教师机 Gradle 版本不同，Android Studio 会按 `gradle/wrapper/gradle-wrapper.properties` 自动使用 Gradle 9.5。

## 三、编译与运行

1. 安装 Android SDK Platform 34（API 34）和 Android Studio 的 Android 14 系统镜像。
2. Android Studio 打开本目录，等待 Gradle Sync。
3. 在 Device Manager 中新建或使用已有 API 34 AVD（建议 Pixel 6，1080×2400）。
4. 选择 AVD，点击 Run。
5. 命令行编译：

```bash
gradlew.bat :app:assembleDebug
```

APK 输出：`app/build/outputs/apk/debug/app-debug.apk`。

> 工程路径含中文时，`gradle.properties` 已配置 `android.overridePathCheck=true`。如果教师机路径为英文可删除该配置。

## 四、目录结构

```
CampusLostFound/
├── app/src/main/
│   ├── java/com/example/campuslostfound/
│   │   ├── MainActivity.java          主列表、搜索、筛选、广播接收
│   │   ├── ItemEditActivity.java       新增 / 编辑
│   │   ├── ItemDetailActivity.java     详情、匹配、删除、编辑入口
│   │   ├── SettingsActivity.java       个人资料与设置
│   │   ├── HistoryActivity.java        浏览记录
│   │   ├── adapter/ItemAdapter.java    RecyclerView 适配器
│   │   ├── db/LostFoundDBHelper.java   建库建表与种子数据
│   │   ├── db/ItemDao.java             所有 SQL 封装
│   │   ├── model/Item.java / User.java 实体
│   │   └── util/Constants.java / UserPrefs.java / HistoryStore.java
│   ├── res/layout/                     5 个页面布局 + 列表项
│   └── AndroidManifest.xml             5 个 Activity
├── docs/                               课程设计报告、图表、截图
├── screenshots/                        运行截图（按序号命名）
├── release/                            安装包
├── build.gradle.kts / settings.gradle.kts / gradle/
└── README.md
```

## 五、数据库设计

```sql
CREATE TABLE user (
    _id INTEGER PRIMARY KEY AUTOINCREMENT,
    nickname TEXT NOT NULL,
    phone TEXT
);

CREATE TABLE item (
    _id INTEGER PRIMARY KEY AUTOINCREMENT,
    type TEXT NOT NULL,
    category TEXT NOT NULL,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    publish_time TEXT NOT NULL,
    contact TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT '未匹配',
    user_id INTEGER NOT NULL,
    FOREIGN KEY(user_id) REFERENCES user(_id) ON DELETE CASCADE
);
```

- `user` 与 `item` 为 1:N 关系；`item.user_id` 为外键。
- `LostFoundDBHelper.onConfigure()` 调用 `setForeignKeyConstraintsEnabled(true)` 真正启用外键。
- 首次建库写入 1 个本地用户和 6 条演示数据；版本升级采用 `onUpgrade()` 重建表。
- 浏览记录不单独建表，放在 SharedPreferences 中（最多 20 条 item id），减少一张只读历史表。

## 六、知识点与选题对应

| 章节 | 落点 |
|---|---|
| 第 1 章 | Gradle 工程、Manifest、Logcat 调试 |
| 第 2 章 | LinearLayout / FrameLayout / ScrollView / CardView |
| 第 3 章 | RecyclerView、EditText、Spinner、RadioGroup、AlertDialog |
| 第 4 章 | 5 个 Activity 跳转，`EXTRA_ITEM_ID` 传参，`startActivityForResult` / `setResult` 回传 |
| 第 5 章 | SQLite（SQLiteOpenHelper / DAO）、SharedPreferences（个人资料、开关、浏览记录） |
| 第 6 章（未使用） | 选题 4 不要求 ContentProvider；商品/信息只在本应用内使用，因此没有实现跨应用 Provider |
| 第 7 章 | 动态注册 `ACTION_ITEM_CHANGED` 广播，数据变化后主界面自动刷新（`RECEIVER_NOT_EXPORTED`） |
| 第 8 章（未使用） | 本选题没有定时提醒需求，使用广播完成刷新，无需 Service |
| 第 9 章（未使用） | 应用定位为离线校园工具，不申请 INTERNET，不访问网络 |

**用户角色**：本地用户（失主 / 拾到者 / 浏览者），无需注册登录；设置页的昵称和手机号会保存到 SharedPreferences 并同步到 `user` 表。

## 七、权限清单

本应用**不申请任何危险权限**：

- 拨打电话使用 `Intent.ACTION_DIAL`，只打开系统拨号盘，不直接拨号，因此不需要 `CALL_PHONE`。
- 没有联网、读取通讯录、短信、定位等需求，因此不申请对应权限。
- 动态广播使用 `RECEIVER_NOT_EXPORTED`，仅接收本应用广播。

## 八、Git 提交说明

仓库按开发阶段提交，提交历史保留在 GitHub：

- `chore: 创建工程骨架与基础资源`
- `feat: 完成 SQLite 数据层与实体模型`
- `feat: 完成失物招领页面与交互`
- `docs: 补充 README、报告与运行截图`

浏览器访问：https://github.com/dafen5/campus-lost-found

## 九、交付物

- 课程设计报告：`docs/校园失物招领助手_课程设计报告.docx`
- 运行截图：`screenshots/`
- 安装包：`release/CampusLostFound.apk`
- 源码压缩包：`release/CampusLostFound_工程源码.zip`

## 十、使用说明

1. 首次启动：显示 6 条种子数据，可按关键词、类型、类别筛选。
2. 点击右下角“+”发布信息；必填项为空时输入框下方会提示错误。
3. 点击列表项进入详情；详情页可编辑、删除、标记已匹配、联系发布者。
4. 顶部“浏览记录”查看最近浏览；“设置”修改昵称/手机号及提示开关。
5. 删除和匹配均有二次确认；返回主界面后列表自动刷新。

## 十一、已知说明

- 本项目为本地单用户应用，未实现登录注册、云端同步、图片上传。
- 种子数据中的联系方式为演示号码 `13800000000`。
- 应用首次安装会写入演示数据；重装应用或清除数据会重置。
- 课程设计报告作者、学号、班级在封面留空，提交前请填写并按“学号_姓名_文件名”重命名。
