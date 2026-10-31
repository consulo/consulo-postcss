package org.intellij.plugins.postcss.inspections;

import consulo.it.CodeInsightTestFixture;
import consulo.it.HeadlessProjectExtension;
import org.intellij.plugins.postcss.PostCssTestUtils;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Port of JetBrains' PostCssCustomMediaInspectionTest.
 */
@ExtendWith(HeadlessProjectExtension.class)
public class PostCssCustomMediaInspectionTest {

    @Test
    public void testIncorrectCustomMediaName(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "incorrectCustomMediaName");
    }

    @Test
    public void testEmptyCustomMediaName(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "emptyCustomMediaName");
    }

    @Test
    public void testEmptyCustomMedia(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "emptyCustomMedia");
    }

    @Test
    public void testCorrectCustomMedia(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "correctCustomMedia");
    }

    @Test
    public void testMediaFeatureCustom(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "mediaFeatureCustom");
    }

    @Test
    @Disabled("expects JetBrains' closed CssUnknownMediaFeatureInspection (media feature descriptors), which consulo-css doesn't have")
    public void testMediaFeatureCustomIncorrect(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "mediaFeatureCustomIncorrect");
    }

    @Test
    @Disabled("expects JetBrains' closed CssUnknownMediaFeatureInspection (media feature descriptors), which consulo-css doesn't have")
    public void testMediaFeatureCustomNotDefined(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "mediaFeatureCustomNotDefined");
    }

    @Test
    public void testMediaFeatureCustomDefinedTwoTimes(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "mediaFeatureCustomDefinedTwoTimes");
    }

    private static void doTest(CodeInsightTestFixture fixture, String name) throws Exception {
        fixture.enableInspections(PostCssCustomMediaInspection.class);
        fixture.configureByText(name + ".pcss", PostCssTestUtils.toLocalizeKeyIds(PostCssTestUtils.loadText("inspections/customMedia/" + name + ".pcss")));
        fixture.checkHighlighting();
    }
}
