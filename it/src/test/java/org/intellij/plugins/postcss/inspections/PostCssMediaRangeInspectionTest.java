package org.intellij.plugins.postcss.inspections;

import consulo.it.CodeInsightTestFixture;
import consulo.it.HeadlessProjectExtension;
import org.intellij.plugins.postcss.PostCssTestUtils;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Port of JetBrains' PostCssMediaRangeInspectionTest.
 */
@ExtendWith(HeadlessProjectExtension.class)
public class PostCssMediaRangeInspectionTest {

    @Test
    @Disabled("expects JetBrains' media feature parsing (Identifier expected inside a range); consulo-css keeps media queries flat")
    public void testIncorrectMediaRange(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "incorrectMediaRange");
    }

    @Test
    public void testIncorrectSignDirection(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "incorrectSignDirection");
    }

    @Test
    public void testIncorrectSignDirectionWithDifferentOperators(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "incorrectSignDirectionWithDifferentOperators");
    }

    @Test
    public void testCorrectSignDirection(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "correctSignDirection");
    }

    @Test
    public void testEqualSigns(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "equalSigns");
    }

    @Test
    public void testOneEqualSignOfTwo(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "oneEqualSignOfTwo");
    }

    @Test
    public void testOneSign(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "oneSign");
    }

    private static void doTest(CodeInsightTestFixture fixture, String name) throws Exception {
        fixture.enableInspections(PostCssMediaRangeInspection.class);
        fixture.configureByText(name + ".pcss", PostCssTestUtils.toLocalizeKeyIds(PostCssTestUtils.loadText("inspections/mediaRanges/" + name + ".pcss")));
        fixture.checkHighlighting();
    }
}
