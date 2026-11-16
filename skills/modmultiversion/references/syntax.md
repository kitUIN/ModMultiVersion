# 条件语法与别名

## 条件代码模板

关键字使用大写，指令单独占一行。Java/Kotlin 使用 `//`；其他文本可以使用 `//` 或 `#`，取决于该文件先检测到的注释前缀。不要使用 `/* ... */` 或 `<!-- ... -->` 包裹同步指令，也不要在条件后附加行尾说明。

下面的完整模板可放在 `origin/VersionLabel.java`；实际模组通常放在对应包路径下：

```java
public final class VersionLabel {
    public static String value() {
// IF < *-1.21
//        return "legacy";
// ELSE
//        return "modern";
// END IF
    }
}
```

生成到 `fabric-1.20.1` 时只有 `return "legacy";` 被取消注释；生成到 `fabric-1.21.1` 时只有 `return "modern";` 被取消注释。普通模式保留指令和其他分支，便于反向处理。**所有分支代码都应在源模板里加上注释**，否则未匹配分支的裸代码也可能保留并参与编译。条件块可以嵌套，用 `ELSE IF` 串联更多分支，每个 `IF` 都要有对应的 `END IF`。

## 表达式

| 写法 | 含义 |
| --- | --- |
| `fabric-1.20.1` | 简写，等同于 `$$ == fabric-1.20.1` |
| `>= forge-1.19` | 仅 Forge，版本至少为 1.19 |
| `>= *-1.20` | 任意加载器，版本至少为 1.20 |
| `(>= fabric-1.20 && < fabric-1.21) || forge-1.20.1` | Fabric 的版本区间，或指定 Forge 版本 |
| `!(forge-1.20.1)` | 对整个条件取反 |

支持 `==` / `=`、`!=`、`>`、`>=`、`<`、`<=`、`&&` / `&`、`||` / `|`、`!` 和括号。使用 `!(条件)` 表达否定。不要给版本名加引号。

解释器 1.4.2 的几个实际约束：

- 比较先匹配加载器前缀，再比较版本中的数字序列。`1.20` 不等于 `1.20.1`；不要把它当成完整的 SemVer 或普通字符串比较器。
- 右侧加载器前缀 `*` 表示任意加载器，例如 `*-1.20`；不要把 `fabric-*` 当成“所有 Fabric 版本”。
- 不同加载器前缀的比较直接返回 `false`，包括 `!=`。例如 Fabric 目标上的 `!= forge-1.20.1` 为 `false`；想排除某条件用 `!(forge-1.20.1)`。
- `&&` 与 `||` 在这一实现中处于同一解析层，按从左到右组合。混用时加括号明确分组，不套用 Java 的优先级。

## 文件指令

| 指令示例 | 位置 | 效果 |
| --- | --- | --- |
| `// ONLY >= fabric-1.20` | 文件前四个物理行内 | 只向符合条件的目标写入；删除其他目标中已有的对应文件 |
| `// EXCLUDE forge-1.20.1` | 前四行内 | 跳过匹配目标并删除其已有的对应文件 |
| `// ONEWAY` | 首行 | 单向输出，移除同步注释和未选分支；反向行为需注意排障参考中的版本限制 |
| `// RENAME $fileNameWithoutExtension.json` | 前四行内 | 更改输出文件名 |
| `// PRINT loader: $loader` | 注释指令行 | 将替换变量后的调试文字写入生成文件的注释中 |

文件头的空行、许可证行也计入前四行。通常用一个完整的 `ONLY` 或 `EXCLUDE` 表达式表达范围，避免多条指令的顺序造成意外删除。工具不会因源文件删除就自动清理所有旧输出；更改 `RENAME` 后也要核对旧文件是否仍存在。

`ONEWAY` 会丢弃按当前前缀识别的普通注释，不仅是控制指令。不要随意用于需要保留注释或反向编辑的文件。生成严格 JSON 等不允许注释的文件时，可以使用下述模板，文件名为 `origin/settings.template`：

```text
// ONEWAY
// RENAME $fileNameWithoutExtension.json
{
// IF < *-1.21
//  "mode": "legacy"
// ELSE
//  "mode": "modern"
// END IF
}
```

目标文件为 `settings.json`；必须实际解析生成 JSON，确认逗号、注释与分支组合正确。`ONEWAY` 不会自动修正 JSON 语法。

## 变量与别名的区别

工具上下文提供 `$$`（目标版本目录名）、`$loader`（加载器名）、`$folder`（目标文件父目录）、`$fileName`、`$fileNameWithoutExtension`。这些是指令求值/文本替换的上下文，不会自动插值到任意 Java 代码或 JSON 字段中；`$folder` 的相对/绝对形式受路径处理和平台影响，不要写死路径前缀。

条件优先使用版本简写或显式 `$$`。解释器 1.4.2 对 `$loader == fabric` 等其他变量表达式可能错误补齐左操作数；遇到此类需求先用项目 JAR 验证，或使用 `>= fabric-<最低目标版本>` 等版本范围。不要设计没有实现的 `DEFINE` 指令。

`#Text#` 则是配置文件中的文本别名，源模板可写 `private #Text# message;`。配置结构见 [项目配置与执行](project-setup.md)。每个别名采用首个匹配条件，替换是全文字符串替换，不是 Java AST 重构：

- 条件尽量互斥，不依赖重叠条件的序列化顺序；每个目标必须有适用的映射。
- 优先映射完整类名或足够明确的标识符，避免反向替换短词时误改其他文本。
- 没有匹配条件的占位符可能原样留下；错误条件也可能被忽略。同步后检查代码和资源内的 `#...#`。

## 来源

- [官方语法规范](https://mod-multi-version.kituin.fun/api/gramma.html)
- [别名替换](https://mod-multi-version.kituin.fun/api/sync/alias.html)
- [单向同步](https://mod-multi-version.kituin.fun/api/sync/oneway.html)
- 关键实现：Tool 的 `FileHelper.kt`、`LineHelper.kt`、`LineCtx.kt`；Interpreter 的 `Lexer.kt`、`Parser.kt`、`Interpreter.kt`。实现边界以对应项目的实际版本为准。
