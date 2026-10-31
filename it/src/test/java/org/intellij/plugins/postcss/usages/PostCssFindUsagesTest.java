package org.intellij.plugins.postcss.usages;

import consulo.it.CodeInsightTestFixture;
import consulo.it.HeadlessProjectExtension;
import org.intellij.plugins.postcss.PostCssTestUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Port of JetBrains' PostCssFindUsagesTest.
 */
@ExtendWith(HeadlessProjectExtension.class)
public class PostCssFindUsagesTest {
    @Test
    public void testCustomSelectors(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "customSelectors", 2);
    }

    @Test
    public void testCustomSelectorsDifferentCases(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "customSelectorsDifferentCases", 1);
    }

    @Test
    public void testCustomMedia(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "customMedia", 2);
    }

    @Test
    public void testCustomMediaDifferentCases(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "customMediaDifferentCases", 1);
    }

    private static void doTest(CodeInsightTestFixture fixture, String name, int count) throws Exception {
        fixture.configureByText(name + ".pcss", PostCssTestUtils.loadText("usages/" + name + ".pcss"));
        assertEquals(count, PostCssTestUtils.findUsages(fixture.getProject(), PostCssTestUtils.findTargetElement(fixture)).size());
    }
}
