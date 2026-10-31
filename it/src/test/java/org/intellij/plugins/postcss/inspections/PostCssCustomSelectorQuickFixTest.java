package org.intellij.plugins.postcss.inspections;

import consulo.it.CodeInsightTestFixture;
import consulo.it.HeadlessProjectExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Port of JetBrains' PostCssCustomSelectorQuickFixTest.
 */
@ExtendWith(HeadlessProjectExtension.class)
public class PostCssCustomSelectorQuickFixTest {

    @Test
    public void testAddCustomSelectorPrefixEmpty(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "addCustomSelectorPrefixEmpty", "Add ':--' to custom selector");
    }

    @Test
    public void testAddCustomSelectorPrefixColon(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "addCustomSelectorPrefixColon", "Add ':--' to custom selector");
    }

    @Test
    public void testAddCustomSelectorPrefixColonDash(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "addCustomSelectorPrefixColonDash", "Add ':--' to custom selector");
    }

    private static void doTest(CodeInsightTestFixture fixture, String name, String message) throws Exception {
        PostCssQuickFixTestUtil.doTest(fixture, PostCssCustomSelectorInspection.class, "inspections/customSelectors/", name, message);
    }
}
