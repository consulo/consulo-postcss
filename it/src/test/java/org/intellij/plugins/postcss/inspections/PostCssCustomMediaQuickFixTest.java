package org.intellij.plugins.postcss.inspections;

import consulo.it.CodeInsightTestFixture;
import consulo.it.HeadlessProjectExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Port of JetBrains' PostCssCustomMediaQuickFixTest.
 */
@ExtendWith(HeadlessProjectExtension.class)
public class PostCssCustomMediaQuickFixTest {

    @Test
    public void testAddCustomMediaPrefixEmpty(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "addCustomMediaPrefixEmpty", "Add '--' to custom media");
    }

    @Test
    public void testAddCustomMediaPrefixDash(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "addCustomMediaPrefixDash", "Add '--' to custom media");
    }

    private static void doTest(CodeInsightTestFixture fixture, String name, String message) throws Exception {
        PostCssQuickFixTestUtil.doTest(fixture, PostCssCustomMediaInspection.class, "inspections/customMedia/", name, message);
    }
}
