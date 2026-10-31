package org.intellij.plugins.postcss.inspections;

import consulo.it.CodeInsightTestFixture;
import consulo.it.HeadlessProjectExtension;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Port of JetBrains' PostCssNestingQuickFixTest.
 */
@ExtendWith(HeadlessProjectExtension.class)
public class PostCssNestingQuickFixTest {

    @Test
    public void testDeleteAmpersand(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "deleteAmpersand", "Delete '&'");
    }

    @Test
    public void testDeleteAmpersandFromClass(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "deleteAmpersandFromClass", "Delete '&'");
    }

    @Test
    public void testDeleteAmpersandFromId(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "deleteAmpersandFromId", "Delete '&'");
    }

    @Test
    public void testDeleteAmpersandFromSimpleSelector(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "deleteAmpersandFromSimpleSelector", "Delete '&'");
    }

    @Test
    public void testDeleteAmpersandFromPseudoClass(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "deleteAmpersandFromPseudoClass", "Delete '&'");
    }

    @Test
    public void testDeleteAmpersandFromPseudoFunction(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "deleteAmpersandFromPseudoFunction", "Delete '&'");
    }

    @Test
    @Disabled("JetBrains reformats the changed PSI after the fix (PostprocessReformattingAspect); consulo-it has no CodeStyleInternalHelper, so it is not reformatted")
    public void testDeleteAmpersandFromAttribute(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "deleteAmpersandFromAttribute", "Delete '&'");
    }

    @Test
    @Disabled("JetBrains reformats the changed PSI after the fix (PostprocessReformattingAspect); consulo-it has no CodeStyleInternalHelper, so it is not reformatted")
    public void testDeleteNest(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "deleteNest", "Delete '@nest'");
    }

    @Test
    @Disabled("JetBrains reformats the changed PSI after the fix (PostprocessReformattingAspect); consulo-it has no CodeStyleInternalHelper, so it is not reformatted")
    public void testAddAmpersand(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "addAmpersand", "Add '&' to selector");
    }

    @Test
    @Disabled("JetBrains reformats the changed PSI after the fix (PostprocessReformattingAspect); consulo-it has no CodeStyleInternalHelper, so it is not reformatted")
    public void testAddNest(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "addNest", "Add '@nest' to selector");
    }

    private static void doTest(CodeInsightTestFixture fixture, String name, String message) throws Exception {
        PostCssQuickFixTestUtil.doTest(fixture, PostCssNestingInspection.class, "inspections/nesting/", name, message);
    }
}
