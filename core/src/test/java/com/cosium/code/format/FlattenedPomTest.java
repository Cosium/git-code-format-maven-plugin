package com.cosium.code.format;

import static org.assertj.core.api.Assertions.assertThat;

import io.takari.maven.testing.executor.MavenRuntime;
import io.takari.maven.testing.executor.MavenVersions;
import io.takari.maven.testing.executor.junit.MavenPluginTest;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;

/**
 * flatten-maven-plugin swaps the project file for the flattened POM, and maven-source-plugin forks
 * the lifecycle, running the hooks installation again after that swap.
 *
 * @author Réda Housni Alaoui
 */
@MavenVersions({"3.5.0"})
public class FlattenedPomTest extends AbstractTest {

  public FlattenedPomTest(MavenRuntime.MavenRuntimeBuilder mavenBuilder) throws Exception {
    super(mavenBuilder, "flattened-pom");
  }

  @MavenPluginTest
  @DisplayName(
      "GIVEN a flattened POM set as project file WHEN a forked lifecycle installs the hooks THEN"
          + " the hook runs the original POM")
  public void test1() throws Exception {
    buildMavenExecution(projectRoot()).execute("package").assertErrorFreeLog();

    Path hook =
        jGit()
            .getRepository()
            .getDirectory()
            .toPath()
            .resolve("hooks")
            .resolve("flattened-pom.git-code-format.pre-commit.sh");
    assertThat(hook)
        .content(StandardCharsets.UTF_8)
        .contains("-f \"$(git rev-parse --show-toplevel)/pom.xml\"");
  }
}
