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

默认监听 `fabric`、`forge`、`neoforge`、`quilt`。版本目录使用 `<loader>-<version>` 格式。不要在加载器目录直接放 `backup/`、`tool/` 等非版本目录：Tool 1.5.x 会把除 `origin` 外的所有直接子目录视作目标，而插件按加载器名前缀筛选，二者范围可能不同。

新增版本时先通过项目已有模板或目标加载器官方模板创建有效子项目，核对映射、依赖、JDK、Wrapper 和 CI。ModMultiVersion 负责文件同步，不会自动生成加载器依赖或 Gradle 构建配置。不要把某一个 Minecraft 版本的 JDK 要求推广到所有子项目。

## 加载器与注释模式配置

以下为 `.idea/ModMultiLoaders.xml` 的完整最小示例，配置了 Fabric 和 Forge：

```xml
<project version="4">
  <component name="LoadersPluginState">
    <option name="loaders">
      <list>
        <option value="fabric" />
        <option value="forge" />
      </list>
    </option>
    <option name="commentBeforeCode" value="false" />
    <option name="commentWithOneSpace" value="false" />
  </component>
</project>
```

在已有文件中只修改需要的条目，保留其他加载器。添加 Bukkit 等自定义加载器时，可在 IDE 中右键根目录下的对应文件夹，选择“设置文件夹 … 为监听的加载器”；也可在上述 `list` 中增加同名条目，并使用 `bukkit/bukkit-<version>/` 等一致的目录结构。

两项注释配置都默认为 `false`：

- `commentBeforeCode=false`：注释放在行首，例如 `//    return value;`。
- `commentBeforeCode=true`：注释放在缩进之后，例如 `    //return value;`。
- 同时 `commentWithOneSpace=true`：注释符号和代码之间加一个空格，例如 `    // return value;`。

沿用项目当前模式，避免为单次适配重写所有模板缩进。IDE 内可在 ModMultiVersion 项目设置中调整。

## 别名配置

以下是 `.idea/ModAliasState.xml` 的结构示例；具体 Minecraft 类名仍应根据目标版本依赖和映射确认：

```xml
<project version="4">
  <component name="AliasState">
    <option name="alias">
      <map>
        <entry key="#Text#">
          <value>
            <map>
              <entry key="&gt;= fabric-1.20 &amp;&amp; &lt; fabric-1.22" value="net.minecraft.text.Text" />
              <entry key="&gt;= forge-1.19" value="net.minecraft.network.chat.Component" />
            </map>
          </value>
        </entry>
      </map>
    </option>
  </component>
</project>
```

外层键包含 `#`，内层键是条件表达式，值是替换文本。XML 属性必须转义 `&`、`<`、双引号等字符。IDE 的“视图 → 工具窗口 → Alias Tool”也可编辑此配置。新增目标版本时核对所有用到的别名均有匹配条件。

项目若忽略整个 `.idea/`，为团队共享保留这两个文件的精确例外，或在用户要求提交配置时仅添加这两个文件；不要去掉对整个 IDE 目录的忽略。

## 运行入口

在包含 `origin/` 和加载器目录的模组项目根目录执行，JAR 名称按实际调整：

```sh
java -jar tool/ModMultiVersionTool.jar
```

JAR 可以位于其他路径；决定目标项目的是当前工作目录。不要在 `tool/`、某个版本子项目或 ModMultiVersion 插件源码仓库中运行后期待同步另一个项目。

没有 JAR 时优先使用项目文档指定的制品或已检出的 ModMultiVersionTool 仓库。后者可用其 Wrapper 执行 `jar`（Windows 为 `./gradlew.bat jar`，其他系统为 `./gradlew jar`），输出位于 `build/libs/`；构建完成后回到模组项目根目录执行该 JAR。不要把插件 ZIP、sources JAR 或解释器 JAR 当成 CLI，也不要在未核实可用制品时猜测下载地址或版本。

CI 应先运行同步，再在各版本子项目中执行现有构建任务。把具体 JAR 版本与项目约定保持一致，避免 IDE 与 CI 使用不同规则。Tool 没有预览模式；想预览时用隔离的最小项目运行相同 JAR。

## 来源

- [项目结构规范](https://mod-multi-version.kituin.fun/api/struct.html)
- [自定义加载器](https://mod-multi-version.kituin.fun/api/custom-loader.html)
- [构建工具用法](https://github.com/kitUIN/ModMultiVersionTool#使用方法)
- 关键实现：Tool 的 `Main.kt`；插件的 `storage/LoadersPluginState.kt`、`storage/AliasState.kt`、`FileSaveListener.kt`。
