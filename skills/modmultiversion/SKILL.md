---
name: modmultiversion
description: 在 Minecraft 模组或服务端插件项目中接入和使用 ModMultiVersion。用户提到 ModMultiVersion、ModMultiVersionTool，或项目已有分层 origin 模板、ModMultiLoaders.xml、ModAliasState.xml 时，用于新增版本或加载器、编写条件注释和别名、同步代码及排查生成差异。仅有多版本 Gradle 模块时先确认项目采用的方案。
---

# 使用 ModMultiVersion

把多版本差异写进模板，编译和测试生成后的版本工程。模板可以含未展开的别名和整段注释代码，不要把 `origin/` 直接加入编译源集。使用者只需要自己的模组工程和同步工具。以下行为按 IDEA 插件 0.20.6、Tool 1.5.8、Interpreter 1.4.2 核对。目标项目固定了其他版本时，沿用项目版本并实测有差异的功能。

## 确认要改哪个文件

从包含加载器目录的项目根开始，检查 `origin/`、各加载器的 `origin/`、`.idea/ModMultiLoaders.xml`、`.idea/ModAliasState.xml`、初始化脚本与 CI。留意被 Git 忽略的生成文件。默认监听 `fabric`、`forge`、`neoforge`、`quilt`。

```text
项目根/
├── origin/src/main/java/demo/ApiChoice.java
├── fabric/
│   ├── origin/src/main/resources/compat.json5
│   ├── fabric-1.20.1/
│   └── fabric-1.21.1/
└── forge/
    └── forge-1.20.1/
```

对 `fabric/fabric-1.21.1/<相对路径>`，依次查找 `fabric/origin/<相对路径>`、`origin/<相对路径>`。前者存在时整份覆盖公共模板，即使其 `ONLY` 条件不匹配也不会回退。找不到时再检查 `RENAME` 和其他生成脚本。确属版本独有的文件可直接在版本工程维护。

- **首次接入**　在 IDEA 的插件市场安装 [ModMultiVersion](https://plugins.jetbrains.com/plugin/24872-modmultiversion)，打开包含上述目录的项目根。先选一个共享文件试同步。比较各版本原有实现，把差异保留为条件分支。保留各版本的构建配置、依赖和独有文件，无需给模组添加插件运行时依赖。
- **新增版本**　按项目约定准备 `<loader>/<loader>-<版本>/` 及该版本的构建配置。同步只向已有版本目录分发文件。检查项目的版本清单、构建矩阵、别名和条件边界是否也需调整。
- **选择修改范围**　跨加载器共享放根 `origin/`，仅某个加载器共享放 `<loader>/origin/`。少量差异用条件块，反复出现的类名差异用别名。给已有公共文件新增加载器级覆盖会隔离后续公共修改，先确认确实需要整份独立维护。

## 编写模板

下例保存为 `origin/src/main/java/demo/ApiChoice.java`。默认顶格注释模式下，**每个分支的代码行都要加 `//`**。命中的分支会去掉一层注释，未命中行保持原样。裸写的代码可能在所有版本生效。

```java
package demo;

public class ApiChoice {
    public static String variant() {
// IF >= fabric-1.21
//        return "fabric-new";
// ELSE IF >= fabric-1.20
//        return "fabric-old";
// ELSE
//        return "fallback";
// END IF
    }
}
```

生成后，Fabric 1.20.1 返回 `fabric-old`，Fabric 1.21.1 返回 `fabric-new`，Forge 1.20.1 返回 `fallback`。默认双向模式保留指令和未命中分支的注释。

- 写版本范围、跨加载器判断、文件过滤、单向 JSON 模板或调试变量时，读 [条件表达式与文件指令](references/syntax.md)。
- 调整自定义加载器、注释缩进、`#别名#` 或团队共享配置时，读 [IDEA 与 XML 配置](references/project-setup.md)。

## 同步和验证

先核对写入范围，保留尚未回写的改动。`ONLY`、`EXCLUDE` 可能删除现有目标。Tool 1.5.8 会遍历加载器下除 `origin` 外的所有直接子目录，IDEA 只向名称以加载器名开头的目录正向同步。若目录混用或可能覆盖独有改动，先将所需模板和已有的插件 XML 按原路径复制到临时目录，创建同名的空版本目录试跑。

- **IDEA 内开发**　实际修改并保存模板（Ctrl+S）。编辑版本文件可能回写已有模板，再传播到其他版本。避免同时编辑两端。**只改 `ONEWAY` 模板，别改其产物**。插件 0.20.6 已保护单向模板，修改产物不会回写，后续正向同步会覆盖产物。右键“同名文件”跳转对照。磁盘已更新而编辑器仍显示旧内容时，确认无未保存修改后从磁盘重新加载。
- **终端或 CI**　[命令行工具](https://github.com/kitUIN/ModMultiVersionTool)只做正向同步，工作目录决定项目根。先检查脚本有无额外的清理、下载、发布步骤，优先使用项目已有的 `init.ps1`、`init.sh` 或构建任务。也可在项目根运行 `java -jar tool/ModMultiVersionTool-1.5.8.jar`，按实际文件名替换。可从 [Tool 发布页](https://github.com/kitUIN/ModMultiVersionTool/releases) 或插件 ZIP 的 `ModMultiVersion/lib/` 获取对应工具 JAR。CI 在编译前执行同步。

遇到异常先阅读[同步排障](references/troubleshooting.md)，避免反复覆盖文件。不要根据编辑器保存状态或 `copied` 日志判断成功。对比条件边界两侧以及受影响的其他加载器，检查有效代码、应缺失的文件、残留的 `#别名#` 和重命名后的资源。删除或移动模板后检查旧产物，别假定会自动清理。用各版本子项目的 JDK、Gradle Wrapper 或 CI 命令编译目标版本。按项目既有规则处理生成文件，报告修改的模板、已验证的版本和未能验证的部分。
