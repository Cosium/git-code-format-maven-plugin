package com.cosium.code.format;

import static org.assertj.core.api.Assertions.assertThat;

import io.takari.maven.testing.executor.MavenExecution;
import io.takari.maven.testing.executor.MavenRuntime;
import io.takari.maven.testing.executor.MavenVersions;
import io.takari.maven.testing.executor.junit.MavenPluginTest;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.DisplayName;

/**
 * @author Réda Housni Alaoui
 */
@NullMarked
@MavenVersions({"3.5.0"})
public class AdditionallyFormattedFilesTest extends AbstractTest {

  public AdditionallyFormattedFilesTest(MavenRuntime.MavenRuntimeBuilder mavenBuilder)
      throws Exception {
    super(mavenBuilder, "additionally-formatted-files");
  }

  @MavenPluginTest
  @DisplayName(
      "GIVEN bad formatted files outside the source roots WHEN format code THEN only the files"
          + " matching an additionally formatted file glob pattern should be formatted")
  public void test1() throws Exception {
    String otherFileChecksum = sha1("src/main/resources/other.json");

    mavenExecution()
        .withCliOptions(goalCliOption("validate-code-format"))
        .execute()
        .assertLogText("fr-FR.json is not correctly formatted");

    mavenExecution().withCliOptions(goalCliOption("format-code")).execute().assertErrorFreeLog();

    mavenExecution()
        .withCliOptions(goalCliOption("validate-code-format"))
        .execute()
        .assertErrorFreeLog();

    assertMatchExpected("src/main/resources/translations/fr-FR.json");
    assertThat(sha1("src/main/resources/other.json")).isEqualTo(otherFileChecksum);
  }

  @MavenPluginTest
  @DisplayName(
      "GIVEN bad formatted files outside the source roots WHEN adding and committing them THEN"
          + " only the files matching an additionally formatted file glob pattern should be"
          + " formatted")
  public void test2() throws Exception {
    mavenExecution().execute("initialize").assertErrorFreeLog();

    touch("src/main/resources/translations/fr-FR.json");
    touch("src/main/resources/other.json");
    String otherFileChecksum = sha1("src/main/resources/other.json");

    jGit().add().addFilepattern(".").call();
    jGit()
        .commit()
        .setCommitter(gitIdentity())
        .setAuthor(gitIdentity())
        .setMessage("Trying to commit badly formatted files")
        .call();

    assertMatchExpected("src/main/resources/translations/fr-FR.json");
    assertThat(sha1("src/main/resources/other.json")).isEqualTo(otherFileChecksum);
  }

  @MavenPluginTest
  @DisplayName(
      "GIVEN a bad formatted file matching an additionally formatted file glob pattern WHEN"
          + " format code with a glob pattern not matching it THEN it should be left untouched")
  public void test3() throws Exception {
    String translationChecksum = sha1("src/main/resources/translations/fr-FR.json");

    mavenExecution()
        .withCliOptions(goalCliOption("format-code"), "-Dgcf.globPattern=**/*.java")
        .execute()
        .assertErrorFreeLog();

    assertThat(sha1("src/main/resources/translations/fr-FR.json")).isEqualTo(translationChecksum);
  }

  @MavenPluginTest
  @DisplayName(
      "GIVEN comma separated glob patterns passed on the command line WHEN format code THEN the"
          + " files matching any of them should be formatted")
  public void test4() throws Exception {
    mavenExecution()
        .withCliOptions(
            goalCliOption("format-code"),
            "-Dgcf.additionallyFormattedFileGlobPatterns="
                + "src/main/resources/*.json,src/main/resources/translations/*.json")
        .execute()
        .assertErrorFreeLog();

    assertMatchExpected("src/main/resources/other.json");
    assertMatchExpected("src/main/resources/translations/fr-FR.json");
  }

  private MavenExecution mavenExecution() {
    return buildMavenExecution(projectRoot());
  }
}
