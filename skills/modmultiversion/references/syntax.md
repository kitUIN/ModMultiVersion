# 条件表达式与文件指令

## 按版本选择代码

关键字全大写，指令单独占一行，不要使用块注释或在条件末尾附加说明。Java 条件模板见[技能首页](../SKILL.md)。Java 和 Kotlin 用 `//`。其他文本按首次识别到的 `//` 或 `#` 选择行注释符，文件内保持一致。分支写成 `IF` → 可选的 `ELSE IF`、`ELSE` → `END IF`。可以嵌套，每层单独闭合。命中分支里要保留的普通注释再多写一层注释符。

`$$` 是版本目录名，如 `fabric-1.20.1`。省略比较左侧时用 `$$`，再省略比较符时用 `==`。条件块、`ONLY`、`EXCLUDE` 和别名条件共用这套表达式。

| 意图 | 表达式 |
| --- | --- |
| 精确匹配 Fabric 1.20.1 | `fabric-1.20.1` 或 `$$ == fabric-1.20.1` |
| Fabric 1.20 系列 | `>= fabric-1.20 && < fabric-1.21` |
| 任意加载器的 1.20.1 | `*-1.20.1` |
| 任意加载器的 1.21 及以上 | `>= *-1.21` |
| 所有目标中排除 Forge 1.20.1 | `!(forge-1.20.1)` |

注意 Interpreter 1.4.2 的比较方式。

- 先匹配加载器前缀，再按数字段依次比较版本。`1.20` 和 `1.20.0` 长度不同。`*` 放在右侧加载器位置，别写 `1.20.x`。只需限定整个加载器时优先使用其 `origin/`，需要条件时可用 `>= fabric-0` 匹配常规数字版本。`$loader == fabric` 在此版本会解析失败。
- 前缀不同，连 `!=` 也会返回假。`!= forge-1.20.1` 只会选出其他 Forge 版本。跨加载器取反用 `!(...)`。
- `&&` 和 `||` 同级、从左向右计算。混用时显式加括号，例如 `(>= fabric-1.21 && < fabric-1.22) || forge-1.20.1`。兼容简写 `&`、`|`、`=`，新增条件优先用双字符形式。

## 按文件选择输出

把头部指令放在文件前四个物理行，空行和版权声明也占行。需要单向同步时把 `// ONEWAY` 或 `# ONEWAY` 放在**第一行**。

插件 0.20.6 随附的 Tool 1.5.8 在正反两个方向均检查前四行。为兼容旧版，仍建议将 `ONEWAY` 放在首行。使用 Tool 1.5.6 或 1.5.7 的插件有反向覆盖风险，详见[同步排障](troubleshooting.md)。

- `// ONLY >= fabric-1.20.5` 只保留命中的目标文件。
- `// EXCLUDE forge-1.20.1` 排除命中的目标文件。
- 两种筛选都可能删除原有的目标文件。新加筛选前，检查版本目录中该路径有无独立实现。多个备选版本写在同一条 `ONLY` 中用 `||` 连接。
- `// RENAME $fileNameWithoutExtension.json` 改变目标文件名。只在同一目录输出，检查是否有其他模板写入同名文件。按相对路径回写无法可靠地找到改名前的模板，适合配合 `ONEWAY` 使用。

## 生成严格 JSON

把下面的模板放在 `fabric/origin/src/main/resources/compat.json5`。使用 `ONEWAY` 可去掉指令行、未选分支和普通整行注释。生成器不会替你修正尾逗号、行尾注释或其他 JSON5 语法。

```jsonc
// ONEWAY
// RENAME $fileNameWithoutExtension.json
{
// IF >= fabric-1.21
//  "api": "modern"
// ELSE
//  "api": "legacy"
// END IF
}
```

用 JSON 解析器读取两个 Fabric 版本的 `src/main/resources/compat.json`，确认 1.20.1 得到 `legacy`、1.21.1 得到 `modern`。切回双向同步时先从模板重新生成，再编辑版本文件，防止缺少指令的旧产物回写。

## 检查变量

在允许注释的测试模板里临时加 `// PRINT $$ $loader $folder $fileName $fileNameWithoutExtension`。查看生成文件中的这行注释，依次核对版本目录名、加载器、目标父目录、原文件名和去掉最后一个扩展名的文件名。`$folder` 的相对或绝对形式与平台和路径处理有关。`PRINT` 可能保留在单向输出中，验证后移除。普通代码里的同名文本不会因此自动插值，工具未实现 `DEFINE`。需要按条件替换文本时使用[别名](project-setup.md)。

进一步查阅官方[语法规范](https://mod-multi-version.kituin.fun/api/gramma.html)和[单向同步说明](https://mod-multi-version.kituin.fun/api/sync/oneway.html)。
