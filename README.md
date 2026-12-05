# Mc Mod Dispatcher

[![Gradle Plugin Portal](https://img.shields.io/gradle-plugin-portal/v/io.github.aliaohaolong.mc-mod-dispatcher?style=flat-square&logo=gradle)](https://plugins.gradle.org/plugin/io.github.aliaohaolong.mc-mod-dispatcher)
[![License](https://img.shields.io/github/license/aliaohaolong/mc-mod-dispatcher?style=flat-square&logo=apache)](https://github.com/aliaohaolong/mc-mod-dispatcher/blob/master/LICENSE)
[![Last Commit](https://img.shields.io/github/last-commit/aliaohaolong/mc-mod-dispatcher?style=flat-square&logo=github)](https://github.com/aliaohaolong/mc-mod-dispatcher/commits/master)
[![Code Size](https://img.shields.io/github/languages/code-size/aliaohaolong/mc-mod-dispatcher?style=flat-square&logo=github)](https://github.com/aliaohaolong/mc-mod-dispatcher)

🌐 English | [中文](README.zh-CN.md)

A Gradle plugin for publishing Minecraft mods to Modrinth. Configure once, publish to every Minecraft version you support — no mod dev toolchain required.

## ⭐ Supported Platforms

- [Modrinth](https://modrinth.com)

> [!IMPORTANT]
> Mc Mod Dispatcher requires a Modrinth personal access token with the following scopes:
> 
> - `CREATE_VERSION` for publication tasks
> - `PROJECT_WRITE` for documentation synchronization
> 
> You can generate a token on [the personal access tokens page](https://modrinth.com/settings/pats).
> 
> If your provided token does not have all required scopes, you will get an error saying Invalid Authentication Credentials.
> 
> ```text
> EndpointException(error=unauthorized, description=Authentication Error: Invalid Authentication Credentials)
> ```

## ⭐ Usage Guide

### Groovy DSL

To use this plugin, first you have to add the following to your `settings.gradle`:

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

Apply the plugin in `build.gradle`:

```groovy
plugins {
    id 'io.github.aliaohaolong.mc-mod-dispatcher' version 'VERSION'
}
```

Replace `VERSION` with the version shown on the [Gradle Plugin Portal](https://plugins.gradle.org/plugin/io.github.aliaohaolong.mc-mod-dispatcher), without the `v` prefix.

Finally, add the following to `build.gradle` file:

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

This configuration generates:

```text
validate-1.18
validate-1.19
validate-modrinthDoc
publish-1.18
publish-1.19
sync-modrinthDoc
```

The first version in each `gameVersions` group determines the task name.

## ⭐ Available Properties

| Property | Description | Default |
|---|---|---|
| `token` | Modrinth personal access token. | `MODRINTH_TOKEN` environment variable |
| `projectId` | ID of the Modrinth project. | Required |
| `versionName` | Display name of the published version. | Required for version tasks |
| `versionNumber` | Version number shown on Modrinth. Use a different value for each version group. | Required for version tasks |
| `changelog` | Markdown changelog for the version. | `""` |
| `dependencies` | Dependencies declared through the `dependencies { }` DSL. | Empty |
| `gameVersionGroups` | Minecraft version groups used to generate tasks. | Empty |
| `versionType` | Modrinth version type: `release`, `beta`, or `alpha`. | `release` |
| `loaders` | Loaders supported by the version, such as `fabric`, `forge`, or `quilt`. | Empty |
| `featured` | Whether the version is featured. | `false` |
| `primaryFile` | Primary mod JAR to upload. | Required for version tasks |
| `additionalFiles` | Additional files uploaded with the primary JAR. | Empty |
| `modrinthDoc` | Markdown body of the Modrinth project page. | Required for documentation tasks |

**Dynamic Game Versions**: The `mcmod` extension exposes two values while a versioned validation or publication task is being configured:

- `mcmod.currentFirstVersion`: the first Minecraft version in the current group.
- `mcmod.currentGameVersions`: all Minecraft versions in the current group.

They must be accessed through a provider so Gradle evaluates them while generating the corresponding task. 

These values can be used by `versionName`, `versionNumber`, `changelog`, `versionType`, `loaders`, `featured`, `primaryFile`, and `additionalFiles`.

The following example shows only some of the supported properties:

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

## ⭐ Available Tasks

### Version Validation

For a group beginning with `1.18`:

```bash
./gradlew validate-1.18
```

### Version Publication

```bash
./gradlew publish-1.18
```

The publication task depends on the matching validation task, so running it directly also validates that version first.

### Documentation Validation

```bash
./gradlew validate-modrinthDoc
```

The documentation tasks are registered whenever the plugin is applied. Configure `modrinthDoc` before running them.

### Documentation Synchronization

```bash
./gradlew sync-modrinthDoc
```

This task depends on `validate-modrinthDoc` and replaces the Modrinth project page body with the configured Markdown.

> [!IMPORTANT]
> To print the request payload:
> 
> ```bash
> ./gradlew validate-1.18 --print-request
> ./gradlew validate-modrinthDoc --print-request
> ```
> 
> `--print-request` is available only on version validation tasks and documentation validation tasks.

> [!TIP]
> If validation has already succeeded, and you explicitly want to skip it during publication or synchronization, exclude the validation tasks:
>
> ```bash
> ./gradlew publish-1.18 publish-1.19 -x validate-1.18 -x validate-1.19
> ./gradlew sync-modrinthDoc -x validate-modrinthDoc
> ```
>
> `-x` applies only to the current invocation and does not remove the dependency from your build configuration.

## ⭐ Configuration Cache and Isolated Projects

The plugin supports Gradle's Configuration Cache. A cache hit reuses the configured Task Graph and skips build script evaluation, plugin application, and task generation.

Isolated Projects is not supported.

## ⭐ Contributors ✨

<a href="https://github.com/aliaohaolong/mc-mod-dispatcher/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=aliaohaolong/mc-mod-dispatcher" alt="aliaohaolong"/>
</a>

## ⭐ License

This project is licensed under the Apache License 2.0. See the [LICENSE](LICENSE) file for details.

## ⭐ Acknowledgments

- [Minotaur](https://github.com/modrinth/minotaur)
- [Mod Publisher](https://github.com/firstdarkdev/modpublisher)
- [Modrinth4J](https://github.com/masecla22/Modrinth4J)
