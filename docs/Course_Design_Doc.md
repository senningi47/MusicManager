# 1 系统功能要求
(保持不变...)

# 2 系统分析与总体设计

本系统基于 Java SE 平台开发，采用经典的 C/S 架构模式。

## 2.1 开发环境与技术栈
- **开发语言**：Java (JDK 21)
- **用户界面**：Java Swing (使用 MVC 模式分离视图与逻辑)
- **数据存储**：SQLite (嵌入式关系型数据库)
- **构建工具**：Apache Maven
- **安装部署**：jpackage (生成原生安装包)

## 2.2 功能模块划分
1.  **实体层 (Model)**: 定义 `Music` 数据对象，映射数据库表结构。
2.  **数据访问层 (DAO)**: `MusicDAO` 负责具体的 SQL 执行，封装数据库操作，隔离业务逻辑与数据库细节。
3.  **视图层 (View)**: `MainFrame` (主窗口)、`MusicDialog` (编辑/添加窗口)，负责界面展示与用户交互。
4.  **业务控制 (Service/Controller)**: 处理按钮事件，调用 DAO 层并将结果反馈给视图。
5.  **工具类 (Util)**: `DBUtil` (数据库连接管理), `ExportUtil` (文件导出)。

## 2.3 系统结构图
(预留位置)

# 3 详细设计

## 3.1 数据实体模块 (Model)

### 3.1.1 功能描述
该模块主要由 `Music` 类组成，负责映射数据库中的 `music` 表。它是系统数据流转的基础载体。

### 3.1.2 类结构
`Music` 类包含以下属性：
- `id` (Integer): 唯一主键
- `title` (String): 歌曲标题
- `artist` (String): 艺术家
- `album` (String): 专辑
- `year` (String): 发行年份
- `genre` (String): 流派

### 3.1.3 关键代码
```java
public class Music {
    // 核心构造函数，用于从数据库还原对象
    public Music(Integer id, String title, String artist, String album, String year, String genre) {
        this.id = id;
        this.title = title;
        // ... (省略 getter/setter)
    }
}

3.2 数据访问模块 (DAO)
3.2.1 功能描述
MusicDAO 类封装了 JDBC 操作，实现了数据的持久化。采用 PreparedStatement 防止 SQL 注入。
3.2.2 流程图 (查询功能)
(此处建议插入一张流程图：开始 -> 获取连接 -> 编写SQL -> 执行查询 -> 遍历结果集 -> 返回List -> 结束)
3.2.3 关键代码 (模糊搜索)
code
Java
public List<Music> searchMusic(String keyword) {
    String sql = "SELECT * FROM music WHERE title LIKE ? OR artist LIKE ?";
    // ... 连接数据库并执行查询
    String searchPattern = "%" + keyword + "%";
    pstmt.setString(1, searchPattern);
    // ...
}
3.3 视图交互模块 (View & Controller)
3.3.1 主界面 (MainFrame)
主界面采用 BorderLayout 布局：
North: 工具栏（添加、删除、搜索、导出按钮）。
Center: JTable 表格显示数据。
South: 状态栏。
界面截图：
![alt text](此处插入你的软件截图.png)
3.3.2 交互逻辑
当用户点击“添加”按钮时，系统实例化 MusicDialog（模态窗口）。用户输入完成后，数据通过 MusicDAO 写入 SQLite 数据库，并回调 refreshTable() 方法刷新主界面表格。
3.4 工具模块 (Utils)
3.4.1 数据导出
ExportUtil 类负责将当前列表数据写入 CSV 文件。为了兼容 Excel 中文显示，文件头部写入了 UTF-8 BOM 标记 (\uFEFF)。
4 课程设计总结
设计体会：
本次课程设计完成了一个基于 Java Swing 和 SQLite 的音乐管理系统。在开发过程中，我深刻体会到了软件工程中“模块化”和“分层设计”的重要性。
MVC 模式的应用：将界面 (View) 与数据 (Model) 分离，使得代码结构清晰，易于维护。
增量开发：从最核心的数据库连接开始，一步步增加功能，避免了“大爆炸”式的错误爆发。
遇到的困难与解决：
问题：一开始 CSV 导出时 Excel 打开乱码。
解决：查阅资料后发现需要在文件流开头写入 BOM 字节，修改 ExportUtil 后解决。
问题：打包成 exe 后找不到数据库驱动。
解决：使用 Maven Shade 插件将依赖打入 Jar 包，并使用 jpackage 封装 JRE。
收获：
不仅掌握了 Java GUI 编程和 JDBC 数据库操作，还学会了使用 Git 进行版本控制，以及 Maven 进行项目构建，为今后的开发打下了坚实基础。
5 附录
（此处可附上部分核心源码或项目目录结构说明）
code
Code
---

### 3. 最终项目导出 (Final Export)

根据需求，我们需要导出整个项目并压缩。

**请执行以下步骤来生成最终提交文件**：

1.  **清理垃圾文件**：
    为了让压缩包体积更小，我们先清理编译文件。
    在终端执行：
    ```bash
    mvn clean
    ```
    *(注意：这会删除 `target` 和 `dist` 文件夹。如果你想保留生成的 exe 给老师看，请先把 `dist/MusicManager` 文件夹复制到桌面备份，或者**不要**执行这步清理，直接压缩。建议**不要清理**，因为老师可能想直接运行)*

2.  **导出 zip**：
    你需要压缩 `MusicManager` 整个文件夹。
    *   **包含**: `src`, `docs`, `pom.xml`, `README.md`, 以及生成的 `dist` (如果有)。
    *   **排除**: `.git` 文件夹 (这是版本控制文件，通常提交作业时如果不需要 Git 记录可以删掉，但保留也没关系，就是体积大点)。

### 4. 结束语

至此，我们已经严格按照《软件工程》的标准流程，完成了从需求分析、分层设计、编码实现、测试验证到打包发布的全过程。

**你的项目亮点**：
*   ✅ **规范的架构**: MVC 分层清晰。
*   ✅ **工程化思维**: 使用 Maven 管理依赖，Git 管理版本。
*   ✅ **用户体验**: 包含模糊搜索、数据统计、Excel 导出等实用功能。
*   ✅ **易于部署**: 生成了独立的 Windows 可执行程序。

你现在可以把 **`dist/MusicManager` 文件夹（里面的 .exe）** 运行给老师看，并提交 **压缩包** 和 **Markdown/Word 文档**。

祝你课程设计拿到高分！如果有任何后续问题，随时找我。