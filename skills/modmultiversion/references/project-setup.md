# 项目配置与执行

## 目录与覆盖顺序

```text
mod-project/
├── .idea/
│   ├── ModMultiLoaders.xml
│   └── ModAliasState.xml
├── origin/                         # 所有加载器共用的源模板
│   └── src/main/java/example/Shared.java
├── fabric/
│   ├── origin/                     # 仅 Fabric，优先于全局同路径文件
│   ├── fabric-1.20.1/              # 独立版本子项目
│   └── fabric-1.21.1/
├── forge/
│   ├── origin/
│   └── forge-1.20.1/
└── tool/
    └── ModMultiVersionTool.jar     # 示例名称，以项目实际文件为准
```

`origin` 下的相对路径会原样映射到版本目录。例如全局 `origin/src/main/java/example/Shared.java` 对应 `fabric/fabric-1.20.1/src/main/java/example/Shared.java`。若存在 `fabric/origin/src/main/java/example/Shared.java`，Fabric 使用这一整份文件，其他加载器仍可使用全局文件。

默认监听 `fabric`、`forge`、`neoforge`、`quilt`。版本目录使用 `<loader>-<version>` 格式。不要在加载器目录直接放 `backup/`、`tool/` 等非版本目录。Tool 1.5.x 会把除 `origin` 外的所有直接子目录视作目标，而插件按加载器名前缀筛选，二者范围可能不同。

新增版本时先通过项目已有模板或目标加载器官方模板创建有效子项目，核对映射、依赖、JDK、Wrapper 和 CI。ModMultiVersion 负责文件同步，不会自动生成加载器依赖或 Gradle 构建配置。不要把某一个 Minecraft 版本的 JDK 要求推广到所有子项目。

## IDEA 与 XML 配置

插件和命令行工具共用项目根下的两份配置。默认加载器、默认注释模式且未用别名时，无需创建 XML。已有配置按需合并，保留其他条目。团队或 CI 需要复现时，检查相关文件是否被 `.gitignore` 忽略，只共享实际需要的配置，避免提交整个 `.idea/`。

## 监听加载器与注释格式

例如新增 `spigot/spigot-1.20.1/`，在 IDEA 项目视图中右键顶层 `spigot` 文件夹，选择“设置文件夹 … 为监听的加载器”。若显示“取消”，说明已在监听。选加载器目录，不选版本目录或 `origin`。目录名称大小写应一致，避免不同加载器名称互为前缀。

也可编辑 `.idea/ModMultiLoaders.xml`。下面的示例保留四个默认加载器，再加入 `spigot`。显式列表会取代默认列表。

```xml
<project version="4">
  <component name="LoadersPluginState">
    <option name="loaders">
      <list>
        <option value="fabric" />
        <option value="forge" />
        <option value="neoforge" />
        <option value="quilt" />
        <option value="spigot" />
      </list>
    </option>
    <option name="commentBeforeCode" value="false" />
    <option name="commentWithOneSpace" value="false" />
  </component>
</project>
```

在 IDEA 设置中搜索 `ModMultiVersion`。默认把 `//` 放在行首，缩进写在 `//` 后面。`commentBeforeCode=true` 时将缩进放在 `//` 前面，`commentWithOneSpace=true` 时再在 `//` 与代码之间留一个空格。保持与已有模板一致，避免反向同步时出现大量缩进变更。

## 按版本替换别名

在“视图 → 工具窗口 → Alias Tool”中右键 `root` 新增 `ChatText`，界面自动补成 `#ChatText#`。右键该节点新增条件和替换值。模板里可以写 `private #ChatText# label;`。只在所有目标都有对应规则的代码中使用这个占位符。

以下 `.idea/ModAliasState.xml` 假设项目的 Fabric 1.20.1 和 1.21.1 使用 Yarn，Forge 1.20.1 使用 Mojang 映射。实际类名以目标工程的映射和依赖为准。

```xml
<project version="4">
  <component name="AliasState">
    <option name="alias">
      <map>
        <entry key="#ChatText#">
          <value>
            <map>
              <entry key="fabric-1.20.1 || fabric-1.21.1" value="net.minecraft.text.Text" />
              <entry key="forge-1.20.1" value="net.minecraft.network.chat.Component" />
            </map>
          </value>
        </entry>
      </map>
    </option>
  </component>
</project>
```

- 条件使用[版本表达式](syntax.md)。XML 属性中的 `<` 写成 `&lt;`，`&&` 写成 `&amp;&amp;`。在 Alias Tool 输入原始表达式。
- 同一别名采用遍历时首个命中的规则。让规则互斥，避免依赖 XML 顺序。若产物里仍有占位符，检查 XML 所在项目根、条件语法和版本覆盖范围。无效条件可能被静默跳过。
- 正向同步对全文做字符串替换，IDEA 反向同步时也会全文把替换值换回占位符。优先用唯一的全限定类名，避免空值、短词和多个别名共用同一替换值。检查字符串、注释和其他标识符是否被误改。

## 运行入口

在包含 `origin/` 和加载器目录的模组项目根目录执行，JAR 名称按实际调整。

```sh
java -jar tool/ModMultiVersionTool.jar
```

JAR 可以位于其他路径。决定目标项目的是当前工作目录。不要在 `tool/`、某个版本子项目或 ModMultiVersion 插件源码仓库中运行后期待同步另一个项目。

没有 JAR 时优先使用项目文档指定的制品或已检出的 ModMultiVersionTool 仓库。后者可用其 Wrapper 执行 `jar`（Windows 为 `./gradlew.bat jar`，其他系统为 `./gradlew jar`），输出位于 `build/libs/`。构建完成后回到模组项目根目录执行该 JAR。不要把插件 ZIP、sources JAR 或解释器 JAR 当成 CLI，也不要在未核实可用制品时猜测下载地址或版本。

CI 应先运行同步，再在各版本子项目中执行现有构建任务。把具体 JAR 版本与项目约定保持一致，避免 IDE 与 CI 使用不同规则。Tool 1.5.8 未提供 `--dry-run`、`--root` 或版本筛选参数。想预览时用隔离的最小项目运行相同 JAR。

## 来源

- [项目结构规范](https://mod-multi-version.kituin.fun/api/struct.html)
- [自定义加载器](https://mod-multi-version.kituin.fun/api/custom-loader.html)
- [别名替换](https://mod-multi-version.kituin.fun/api/sync/alias.html)
- [构建工具用法](https://github.com/kitUIN/ModMultiVersionTool#使用方法)
- 相关实现包括 Tool 的 `Main.kt` 和插件的 `storage/LoadersPluginState.kt`、`storage/AliasState.kt`、`FileSaveListener.kt`。
