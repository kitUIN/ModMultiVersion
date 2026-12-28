<p align="center">
  <img src="https://raw.githubusercontent.com/kitUIN/ModMultiVersion/master/src/main/resources/META-INF/pluginIcon.svg" width="350" height="220" alt="ModMultiVersion"></a>
</p>
<div align="center">

# ModMultiVersion

✨ 多版本代码同步-Idea插件 ✨

</div>
<p align="center">
  <a>
    <img src="https://img.shields.io/badge/license-MIT-green" alt="license">
  </a>
  <a >
    <img  src="https://img.shields.io/github/v/release/kitUIN/ModMultiVersion" alt="release">
  </a>
</p>


## 使用该插件开发模组

- [功能列表](https://mod-multi-version.kituin.fun/api/)
- [简易教程](https://blog.kituin.fun/text/minecraft/multi/02/)
- QQ群帮助 220942914

## AI 开发助手 Skill

仓库提供 [modmultiversion skill](skills/modmultiversion/SKILL.md)，帮助 AI 开发助手正确选择 `origin` 源文件、编写条件注释、配置别名、运行命令行同步及排查多版本问题。

### 安装到 Codex

从 [GitHub Releases](https://github.com/kitUIN/ModMultiVersion/releases) 下载 `modmultiversion-skill.zip`。解压后保留完整的 `modmultiversion/` 文件夹，按需要选择安装位置。

- **仅当前项目**　放到项目根目录的 `.agents/skills/modmultiversion/`。
- **本机所有项目**　放到 `~/.codex/skills/modmultiversion/`。设置了 `CODEX_HOME` 时放到 `$CODEX_HOME/skills/modmultiversion/`。

从 0.20.6 起，插件 ZIP 的 `ModMultiVersion/skills/modmultiversion/` 也包含同一份技能。安装 IDEA 插件不会自动修改 Codex 配置。

如果已克隆本仓库，也可以在仓库根目录用以下命令安装到用户目录。

**Windows PowerShell**

```powershell
$skillBase = if ($env:CODEX_HOME) { Join-Path $env:CODEX_HOME 'skills' } else { Join-Path $env:USERPROFILE '.codex/skills' }
$skillTarget = Join-Path $skillBase 'modmultiversion'
if (Test-Path -LiteralPath $skillTarget) { throw "Skill 已存在，请先核对本地改动后再更新：$skillTarget" }
New-Item -ItemType Directory -Path $skillBase -Force | Out-Null
Copy-Item -LiteralPath './skills/modmultiversion' -Destination $skillTarget -Recurse
```

**macOS / Linux**

```sh
skill_base="${CODEX_HOME:-$HOME/.codex}/skills"
mkdir -p "$skill_base"
if [ -e "$skill_base/modmultiversion" ]; then
  echo "Skill 已存在，请先核对本地改动后再更新。"
else
  cp -R ./skills/modmultiversion "$skill_base/modmultiversion"
fi
```

在模组项目中可以这样调用技能。

```text
使用 $modmultiversion 为当前项目增加 Fabric 1.21.1 支持，复用现有 origin，并验证生成结果。

使用 $modmultiversion 将这个类在不同版本中的类型差异改为别名映射。

使用 $modmultiversion 排查为什么 forge/origin 中的修改没有同步到目标版本。
```

其他支持 `SKILL.md` 的 AI 助手，可将整个 `skills/modmultiversion/` 目录安装到其对应的 skill 目录，保留 `references/`。该 skill 提供工具使用指导，仍需项目实际安装 ModMultiVersion 插件或准备 ModMultiVersionTool JAR。

## 使用该插件开发的模组/插件

- [ChatImage](https://github.com/kitUIN/ChatImage)
- [QueQiao](https://github.com/17TheWord/QueQiao)


## 相关项目

- [ModMultiVersionTool](https://github.com/kitUIN/ModMultiVersionTool) ModMultiVersion-构建工具
- [ModMultiVersionInterpreter](https://github.com/kitUIN/ModMultiVersionInterpreter) ModMultiVersion自定义词法分析器,语法分析器,解释执行器
