[![Maven Central Latest](https://img.shields.io/maven-central/v/com.cosium.code/git-code-format-maven-plugin.svg)](https://central.sonatype.com/artifact/com.cosium.code/git-code-format-maven-plugin)
[![Build Status](https://github.com/Cosium/git-code-format-maven-plugin/actions/workflows/ci.yml/badge.svg)](https://github.com/Cosium/git-code-format-maven-plugin/actions/workflows/ci.yml)

# Git Code Format Maven Plugin

A maven plugin that automatically deploys code formatters as `pre-commit` git hook.
On commit, the hook will automatically format staged files.

# Prerequisites

* Maven must run on JDK 21+

# Automatic code format and validation activation

Add this to your maven project **root** pom.xml :

```xml
<build>
  <plugins>
    <plugin>
      <groupId>com.cosium.code</groupId>
      <artifactId>git-code-format-maven-plugin</artifactId>
      <version>${git-code-format-maven-plugin.version}</version>
      <executions>
        <!-- On commit, format the modified files -->
        <execution>
          <id>install-formatter-hook</id>
          <goals>
            <goal>install-hooks</goal>
          </goals>
        </execution>
        <!-- On Maven verify phase, fail if any file
        (including unmodified) is badly formatted -->
        <execution>
          <id>validate-code-format</id>
          <goals>
            <goal>validate-code-format</goal>
          </goals>
        </execution>
      </executions>
      <dependencies>
        <!-- Enable https://github.com/google/google-java-format -->
        <dependency>
          <groupId>com.cosium.code</groupId>
          <artifactId>google-java-format</artifactId>
          <version>${git-code-format-maven-plugin.version}</version>
        </dependency>
      </dependencies>
    </plugin>
  </plugins>
</build>
```

Add this to `.mvn/jvm.config`:
```
--add-exports jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED --add-exports jdk.compiler/com.sun.tools.javac.file=ALL-UNNAMED --add-exports jdk.compiler/com.sun.tools.javac.parser=ALL-UNNAMED --add-exports jdk.compiler/com.sun.tools.javac.tree=ALL-UNNAMED --add-exports jdk.compiler/com.sun.tools.javac.util=ALL-UNNAMED
```

# Manual code formatting

```console
mvn git-code-format:format-code -Dgcf.globPattern=**/*
```

# Manual code format validation

```console
mvn git-code-format:validate-code-format -Dgcf.globPattern=**/*
```

# Files formatted outside the source roots

By default, only the files of the compile and test source roots (e.g. `src/main/java`) are
formatted. To format other files as well, list glob patterns in the root pom.xml:

```xml
      <configuration>
        <additionallyFormattedFileGlobPatterns>
          <additionallyFormattedFileGlobPattern>backend/src/main/resources/i18n/*.json</additionallyFormattedFileGlobPattern>
          <additionallyFormattedFileGlobPattern>frontend/src/app/i18n/*.json</additionallyFormattedFileGlobPattern>
        </additionallyFormattedFileGlobPatterns>
      </configuration>
```

In a project made of a `backend` and a `frontend` module:

```mermaid
flowchart LR
  project["project/
  pom.xml, declaring the patterns"]
  backend["backend/
  module"]
  frontend["frontend/
  module"]
  greeter["src/main/java/Greeter.java
  formatted by the backend module:
  in a source root"]
  backendFr["src/main/resources/i18n/fr-FR.json
  formatted by the root module:
  matches backend/src/main/resources/i18n/*.json"]
  application["src/main/resources/application.json
  left alone"]
  frontendFr["src/app/i18n/fr-FR.json
  formatted by the root module:
  matches frontend/src/app/i18n/*.json"]
  packageJson["package.json
  left alone"]
  nodeModules["node_modules/
  never walked"]

  project --> backend
  project --> frontend
  backend --> greeter
  backend --> backendFr
  backend --> application
  frontend --> frontendFr
  frontend --> packageJson
  frontend --> nodeModules

  classDef formatted fill:#d4edda,stroke:#28a745,color:#155724
  classDef leftAlone fill:#f8f9fa,stroke:#adb5bd,color:#6c757d
  class greeter,backendFr,frontendFr formatted
  class application,packageJson,nodeModules leftAlone
```

- Every module inherits the patterns and resolves them against its own directory. Only the root
  module finds the files above; in `backend` and `frontend`, the patterns name directories that do
  not exist. When `includedModules` or `excludedModules` is set, the root module is skipped: write
  each pattern relative to the module holding its files instead.
- The matching files go through the pre-commit hook, `format-code` and `validate-code-format`,
  like those of the source roots. `gcf.globPattern` still narrows the manual goals.
- The manual goals only walk the leading directories of a pattern that hold no glob special
  character, e.g. `backend/src/main/resources/i18n`. Start a pattern with such a directory: a
  pattern like `**/*.json` makes the root module walk the whole project, `node_modules` included.
- The patterns can also be passed as a comma separated property, which the pom.xml configuration
  overrides. Maven splits on every comma, so write `docs/*.json,docs/*.yaml` rather than
  `docs/*.{json,yaml}`:
  ```console
  mvn git-code-format:format-code -Dgcf.additionallyFormattedFileGlobPatterns=docs/*.json,docs/*.yaml
  ```

# Google Java Format

## Google Java Format options

The plugin allows you to tweak Google Java Format options :

```xml
<build>
  <plugins>
    <plugin>
      <groupId>com.cosium.code</groupId>
      <artifactId>git-code-format-maven-plugin</artifactId>
      <version>${git-code-format-maven-plugin.version}</version>
      <executions>
        <!-- ... -->
      </executions>
      <dependencies>
        <!-- ... -->
      </dependencies>        
      <configuration>
        <formatterOptions>
          <!-- Use AOSP style instead of Google Style (4-space indentation). -->
          <googleJavaFormat.aosp>false</googleJavaFormat.aosp>
          <!-- Set the maximum line length, between 1 and 999 (google-java-format 2.0.0 or
               later). Leave unset to keep the style default of 100 columns. -->
          <!-- <googleJavaFormat.maxLineLength>120</googleJavaFormat.maxLineLength> -->
          <!-- Format the javadoc -->
          <googleJavaFormat.formatJavadoc>true</googleJavaFormat.formatJavadoc>
          <!-- Fix import order and remove any unused imports, but do no other formatting. -->
          <googleJavaFormat.fixImportsOnly>false</googleJavaFormat.fixImportsOnly>
          <!-- Do not fix the import order. Unused imports will still be removed. -->
          <googleJavaFormat.skipSortingImports>false</googleJavaFormat.skipSortingImports>
          <!-- Do not remove unused imports. Imports will still be sorted. -->
          <googleJavaFormat.skipRemovingUnusedImports>false</googleJavaFormat.skipRemovingUnusedImports>
        </formatterOptions>
      </configuration>
    </plugin>
  </plugins>
</build>
```

# JSON

To format `*.json` files, declare the `json-format` dependency next to (or instead of) `google-java-format`:

```xml
<build>
  <plugins>
    <plugin>
      <groupId>com.cosium.code</groupId>
      <artifactId>git-code-format-maven-plugin</artifactId>
      <version>${git-code-format-maven-plugin.version}</version>
      <executions>
        <!-- ... -->
      </executions>
      <dependencies>
        <dependency>
          <groupId>com.cosium.code</groupId>
          <artifactId>json-format</artifactId>
          <version>${git-code-format-maven-plugin.version}</version>
        </dependency>
      </dependencies>
      <configuration>
        <formatterOptions>
          <!-- Number of spaces per nesting level. -->
          <json.indentSize>2</json.indentSize>
        </formatterOptions>
      </configuration>
    </plugin>
  </plugins>
</build>
```

Before:
```json
{"greeting":"Bonjour", "price" : 1.50,"tags":["a","b"],
"empty":{ },"none":[ ],"summer":"\u00e9t\u00e9"}
```

After:
```json
{
  "greeting": "Bonjour",
  "price": 1.50,
  "tags": [
    "a",
    "b"
  ],
  "empty": {},
  "none": [],
  "summer": "été"
}
```

JSON files often live outside the source roots: declare them as
[files formatted outside the source roots](#files-formatted-outside-the-source-roots).

# Custom code formatter

Thanks to its code formatter SPI, this plugin can execute any code formatter.

## How to

Note that you can take inspiration from the `google-java-format` module of this project.

1. Implement `com.cosium.code.format_spi.CodeFormatterFactory`. This interface is provided by `com.cosium.code:git-code-format-maven-plugin-spi`.
2. Add your `com.cosium.code.format_spi.CodeFormatterFactory` implementation canonical name in `META-INF/services/com.cosium.code.format_spi.CodeFormatterFactory`.
3. Pack this in a jar that you declare as a dependency in this plugin declaration.

## Example of usage

Suppose: 
- the chosen `configurationId` (declared by `com.cosium.code.format_spi.CodeFormatterFactory#configurationId()`) is `aqme`
- the formatter dependency is `com.aqme.formatter:formatter:1.0`

A plugin declaration making use of this custom code formatter would look like this:

```xml
<build>
  <plugins>
    <plugin>
      <groupId>com.cosium.code</groupId>
      <artifactId>git-code-format-maven-plugin</artifactId>
      <version>${git-code-format-maven-plugin.version}</version>
      <executions>
        <!-- ... -->
      </executions>
      <dependencies>
        <dependency>
          <groupId>com.aqme.formatter</groupId>
          <artifactId>formatter</artifactId>
          <version>1.0</version>
        </dependency>
      </dependencies>
      <configuration>
        <formatterOptions>
          <aqme.option1>false</aqme.option1>
          <aqme.option2>foo</aqme.option2>
        </formatterOptions>
      </configuration>
    </plugin>
  </plugins>
</build>
```

# Frequently asked questions

## If I have a multi-module project, do I need to install anything in the sub-projects?
You only need to put the plugin in your *root* project pom.xml. By default all submodules will be handled.

## Do I need to run mvn initialize or is that a stage that happens automatically when I run mvn compile or mvn test?
`initialize` is the first phase of the Maven lifecycle. Any goal that you perform (e.g. `compile` or `test`) will automatically trigger `initialize` and thus trigger the git pre-commit hook installation.

## I'm not noticing anything happening.
If after setting up the plugin in your pom, you just executed a maven goal, the only expected output is a pre-commit hook installed in your `.git/hooks` directory. To trigger the automatic formatting, you have to perform a commit of a modified file.
You can also manually [format](#manual-code-formatting) or [validate](#manual-code-format-validation) any file.

## The plugin created an empty commit
When the formatting reverts everything you staged, nothing is left to commit, yet git still records
a commit holding no change. Git checks that a commit holds something before it runs the pre-commit
hook and never performs that check again, so it cannot notice what the hook did. See
[issue 96](https://github.com/Cosium/git-code-format-maven-plugin/issues/96).

Failing the commit is the only thing a hook can do about it, so it is opt-in:
```xml
      <configuration>
        <failOnEmptyCommit>true</failOnEmptyCommit>
      </configuration>
```
The commit then fails whenever the formatting reverts all the staged changes. Note that
`git commit --allow-empty` fails as well: a pre-commit hook receives no argument, and the
environment git gives it is the same whether or not the option was passed.

## I'd like to skip code formatting in a child project 
I inherit an enterprise parent pom, which I cannot modify, with formatting plugin specified, and I need to turn off formatting for my group's project.
Either use add a ```<skip>true</skip>``` configuration in the inheriting project or set the ```gcf.skip``` property to true.

# How the hook works

On the `initialize` maven phase, `git-code-format:install-hooks` installs a git `pre-commit` hook that looks like this :
```bash
#!/bin/bash
"$(git rev-parse --git-common-dir)/hooks/${project.artifactId}.git-code-format.pre-commit.sh"
```
and `.git/hooks/${project.artifactId}.git-code-format.pre-commit.sh` has the following content:
```bash
#!/bin/bash
set -e
"${env.M2_HOME}/bin/mvn" -f "$(git rev-parse --show-toplevel)/<pom.xml path relative to the repository root>" git-code-format:on-pre-commit
```

On `pre-commit` git phase, the hook triggers the `git-code-format:on-pre-commit` which formats the code of the modified files.

The hooks live in the directory shared by all the [linked worktrees](https://git-scm.com/docs/git-worktree)
of the repository, and the paths inside the repository are resolved against the worktree being
committed. A commit from a linked worktree therefore formats the staged files of that worktree,
with the pom and the maven wrapper of that worktree.

# Maven wrapper

When the repository holds a [maven wrapper](https://maven.apache.org/wrapper/), the hook runs that
wrapper rather than the maven installation which installed the hook. A commit is then formatted by
the very maven version the repository pins. The wrapper is looked up in the project base directory,
then in each parent directory up to the git repository root.

Set `preferMavenWrapper` to false to run the maven installation first, leaving the wrapper as the
last resort:
```xml
      <configuration>
        <preferMavenWrapper>false</preferMavenWrapper>
      </configuration>
```

The maven installation is also used when no wrapper is found, and when the `gcf.debug` property is
enabled since the wrapper holds no debug flavour.

# Advanced pre-commit pipeline hook
If you wish to modify the output of the pre-commit hook, you can set the `preCommitHookPipeline` configuration.

To completely ignore the hook output, you could use the following configuration:
```xml
      <configuration>
        <preCommitHookPipeline>&gt;/dev/null</preCommitHookPipeline>
      </configuration>
```

To display error lines from the maven output and fail build with any errors, you could use the following configuration:
```xml
      <configuration>
        <preCommitHookPipeline>| grep -F '[ERROR]' || exit 0 &amp;&amp; exit 1</preCommitHookPipeline>
      </configuration>
```
