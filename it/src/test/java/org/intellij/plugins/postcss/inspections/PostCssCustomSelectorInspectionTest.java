package org.intellij.plugins.postcss.inspections;

import consulo.it.CodeInsightTestFixture;
import consulo.it.HeadlessProjectExtension;
import org.intellij.plugins.postcss.PostCssTestUtils;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Port of JetBrains' PostCssCustomSelectorInspectionTest.
 */
@ExtendWith(HeadlessProjectExtension.class)
public class PostCssCustomSelectorInspectionTest {

    @Test
    public void testIncorrectCustomSelectorName(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "incorrectCustomSelectorName");
    }

    @Test
    public void testEmptyCustomSelectorName(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "emptyCustomSelectorName");
    }

    @Test
    public void testEmptySelectorList(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "emptySelectorList");
    }

    @Test
    public void testEmptySelectorListTwoInLine(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "emptySelectorListTwoInLine");
    }

    @Test
    public void testEmptyCustomSelector(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "emptyCustomSelector");
    }

    @Test
    @Disabled("expects JetBrains' closed CssInvalidPseudoSelectorInspection (pseudo selector descriptors), which consulo-css doesn't have")
    public void testCustomSelectorWithoutDashes(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "customSelectorWithoutDashes");
    }

    @Test
    public void testCustomSelectorWithInvalidTokenAt(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "customSelectorWithInvalidTokenAt");
    }

    @Test
    public void testCustomSelectorWithInvalidTokenSlash(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "customSelectorWithInvalidTokenSlash");
    }

    @Test
    public void testPseudoSelectorWithNesting(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "pseudoSelectorWithNesting");
    }

    @Test
    @Disabled("expects JetBrains' closed CssInvalidPseudoSelectorInspection (pseudo selector descriptors), which consulo-css doesn't have")
    public void testUnknownCustomSelectorName(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "unknownCustomSelectorName");
    }

    @Test
    public void testKnownCustomSelectorName(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "knownCustomSelectorName");
    }

    private static void doTest(CodeInsightTestFixture fixture, String name) throws Exception {
        fixture.enableInspections(PostCssCustomSelectorInspection.class);
        fixture.configureByText(name + ".pcss", PostCssTestUtils.toLocalizeKeyIds(PostCssTestUtils.loadText("inspections/customSelectors/" + name + ".pcss")));
        fixture.checkHighlighting();
    }
}
