# Mc Mod Dispatcher

[![Gradle Plugin Portal](https://img.shields.io/gradle-plugin-portal/v/io.github.aliaohaolong.mc-mod-dispatcher?style=flat-square&logo=gradle)](https://plugins.gradle.org/plugin/io.github.aliaohaolong.mc-mod-dispatcher)
[![License](https://img.shields.io/github/license/aliaohaolong/mc-mod-dispatcher?style=flat-square&logo=apache)](https://github.com/aliaohaolong/mc-mod-dispatcher/blob/master/LICENSE)
[![Last Commit](https://img.shields.io/github/last-commit/aliaohaolong/mc-mod-dispatcher?style=flat-square&logo=github)](https://github.com/aliaohaolong/mc-mod-dispatcher/commits/master)
[![Code Size](https://img.shields.io/github/languages/code-size/aliaohaolong/mc-mod-dispatcher?style=flat-square&logo=github)](https://github.com/aliaohaolong/mc-mod-dispatcher)

🌐 [English](README.md) | 中文

Mc Mod Dispatcher 是一个用于将 Minecraft 模组发布到 Modrinth 的 Gradle 插件。一次配置，即可发布到您所支持的每一个 Minecraft 版本 —— 无需模组开发工具链。

## ⭐ 支持的平台

- [Modrinth](https://modrinth.com)

> [!IMPORTANT]
> Mc Mod Dispatcher 需要一个具有以下权限范围的 Modrinth 个人访问令牌（personal access token）：
> 
> - `CREATE_VERSION`：用于发布任务
> - `PROJECT_WRITE`：用于文档同步
> 
> 您可以在[个人访问令牌页面](https://modrinth.com/settings/pats)生成令牌。
> 
> 如果您提供的令牌不具备所有必需的权限范围，将会收到如下错误：
> 
> ```text
> EndpointException(error=unauthorized, description=Authentication Error: Invalid Authentication Credentials)
> ```

## ⭐ 使用指南

### Groovy DSL

首先，您需要在 `settings.gradle` 中添加以下内容：

```groovy
pluginManagement {
	repositories {
		gradlePluginPortal()
		maven {
			url 'https://jitpack.io'
		}
	}
}
```

在 `build.gradle` 中应用插件：

```groovy
plugins {
    id 'io.github.aliaohaolong.mc-mod-dispatcher' version 'VERSION'
}
```

将 `VERSION` 替换为 [Gradle Plugin Portal](https://plugins.gradle.org/plugin/io.github.aliaohaolong.mc-mod-dispatcher) 上显示的版本号（不带 `v` 前缀）。

最后，在 `build.gradle` 中添加以下内容：

```groovy
mcmod {
    token = 'your_modrinth_api_token'
    projectId = 'your_modrinth_project_id'
    versionName = 'a_fancy_version_name'
    versionNumber = '1.0.0'
    changelog = 'A detailed changelog for this version.'
    dependencies {
        required 'fabric-api'
        optional 'some-optional-dependency'
        incompatible 'some-incompatible-dependency'
        embedded 'some-embedded-dependency'

        required 'fabric-api', '0.44.0+1.18'
        optional 'some-optional-dependency', '1.2.3'
        incompatible 'some-incompatible-dependency', '2.0.0'
        embedded 'some-embedded-dependency', '3.4.5'
    }
    gameVersionGroups {
        gameVersions '1.18', '1.18.1', '1.18.2'
        gameVersions '1.19', '1.19.1', '1.19.2'
    }
    versionType = 'release'
    loaders = [ 'fabric', 'forge' ]
    featured = false
    primaryFile = layout.projectDirectory.file('build/libs/your_mod.jar')
    additionalFiles {
        sourcesJar layout.projectDirectory.file('build/libs/your_mod-sources.jar')
        devJar layout.projectDirectory.file('build/libs/your_mod-dev.jar')
        javadocJar layout.projectDirectory.file('build/libs/your_mod-javadoc.jar')
        signature layout.projectDirectory.file('build/signatures/your_mod-signatures.zip')
        other layout.projectDirectory.file('build/other/your_mod-other.zip')
    }
    modrinthDoc = providers.fileContents(layout.projectDirectory.file("Modrinth.md")).asText
}
```

此配置会生成以下任务：

```text
validate-1.18
validate-1.19
validate-modrinthDoc
publish-1.18
publish-1.19
sync-modrinthDoc
```

每个 `gameVersions` 分组中的第一个版本决定任务名称。

## ⭐ 可用属性

| 属性 | 说明 | 默认值 |
|---|---|---|
| `token` | Modrinth 个人访问令牌。 | `MODRINTH_TOKEN` 环境变量 |
| `projectId` | Modrinth 项目的 ID。 | 必填 |
| `versionName` | 发布版本的显示名称。 | 版本任务必需 |
| `versionNumber` | 显示在 Modrinth 上的版本号。每个版本分组应使用不同的值。 | 版本任务必需 |
| `changelog` | 版本的 Markdown 更新日志。 | `""` |
| `dependencies` | 通过 `dependencies { }` DSL 声明的依赖项。 | 空 |
| `gameVersionGroups` | 用于生成任务的 Minecraft 版本分组。 | 空 |
| `versionType` | Modrinth 版本类型：`release`、`beta` 或 `alpha`。 | `release` |
| `loaders` | 版本支持的加载器，例如 `fabric`、`forge` 或 `quilt`。 | 空 |
| `featured` | 是否将该版本设为推荐（featured）。 | `false` |
| `primaryFile` | 要上传的主模组 JAR 文件。 | 版本任务必需 |
| `additionalFiles` | 随主 JAR 一起上传的附加文件。 | 空 |
| `modrinthDoc` | Modrinth 项目页面的 Markdown 正文。 | 文档任务必需 |

**动态的游戏版本**：在配置版本化的验证或发布任务时，`mcmod` 扩展会提供两个值：

- `mcmod.currentFirstVersion`：当前分组中的第一个 Minecraft 版本。
- `mcmod.currentGameVersions`：当前分组中的所有 Minecraft 版本。

必须通过 provider 访问它们，以便 Gradle 在生成对应任务时对它们求值。

这些值可用于 `versionName`、`versionNumber`、`changelog`、`versionType`、`loaders`、`featured`、`primaryFile` 和 `additionalFiles`。

以下示例仅展示了部分受支持的属性：

```groovy
mcmod {
    versionName = provider { "${project.mod_name} ${project.mod_version} for ${mcmod.currentFirstVersion}" }
    versionNumber = provider { "${project.mod_version}-mc${mcmod.currentFirstVersion}" }
    primaryFile = provider { layout.projectDirectory.file("${project.mod_id}-${project.mod_version}-mc${mcmod.currentFirstVersion}.jar") }
    additionalFiles {
        sourcesJar provider { layout.projectDirectory.file("${project.mod_id}-${project.mod_version}-mc${mcmod.currentFirstVersion}-sources.jar") }
    }
}
```

## ⭐ 可用任务

### 版本验证

对于以 `1.18` 开头的分组：

```bash
./gradlew validate-1.18
```

### 版本发布

```bash
./gradlew publish-1.18
```

发布任务依赖于对应的验证任务，因此直接运行发布任务也会先验证该版本。

### 文档验证

```bash
./gradlew validate-modrinthDoc
```

应用插件后就会注册文档任务。运行这些任务之前，请先配置 `modrinthDoc`。

### 文档同步

```bash
./gradlew sync-modrinthDoc
```

此任务依赖于 `validate-modrinthDoc`，并会用配置的 Markdown 替换 Modrinth 项目页面的正文。

> [!IMPORTANT]
> 打印请求的载荷：
>
> ```bash
> ./gradlew validate-1.18 --print-request
> ./gradlew validate-modrinthDoc --print-request
> ```
>
> `--print-request` 只在版本验证任务和文档验证任务中可用。

> [!TIP]
> 如果验证已经成功，并且您明确希望在发布或同步时跳过验证，可以排除验证任务：
>
> ```bash
> ./gradlew publish-1.18 publish-1.19 -x validate-1.18 -x validate-1.19
> ./gradlew sync-modrinthDoc -x validate-modrinthDoc
> ```
>
> `-x` 仅对当前调用生效，不会从构建配置中移除依赖关系。

## ⭐ 配置缓存和构建缓存

本插件支持 Gradle 的配置缓存（Configuration Cache）。缓存命中会复用已配置的任务图，并跳过构建脚本求值、插件应用和任务生成。

本插件不支持 Gradle 的隔离项目（Isolated Projects）。

## ⭐ 贡献者 ✨

<a href="https://github.com/aliaohaolong/mc-mod-dispatcher/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=aliaohaolong/mc-mod-dispatcher" alt="aliaohaolong"/>
</a>

## ⭐ 许可证

本项目基于 Apache License 2.0 授权，详情请参阅 [LICENSE](LICENSE) 文件。

## ⭐ 致谢

- [Minotaur](https://github.com/modrinth/minotaur)
- [Mod Publisher](https://github.com/firstdarkdev/modpublisher)
- [Modrinth4J](https://github.com/masecla22/Modrinth4J)
