package org.intellij.plugins.postcss.rename;

import consulo.it.CodeInsightTestFixture;
import consulo.it.AllowLogError;
import consulo.it.HeadlessProjectExtension;
import consulo.it.daemon.ExpectedHighlightingData;
import org.intellij.plugins.postcss.PostCssTestUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Port of JetBrains' PostCssRenameTest.
 */
@ExtendWith(HeadlessProjectExtension.class)
// consulo-it binds no ScratchFileService, which the indent helper asks for (logged by the extension point) when a PSI change saves whitespace info
@AllowLogError("consulo.component.extension.ExtensionPoint")
public class PostCssRenameTest {
    @Test
    public void testCustomSelector(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "customSelector", "new-name");
    }

    @Test
    public void testCustomSelectorWithTwoDashes(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "customSelectorWithTwoDashes", "--new-name");
    }

    @Test
    public void testCustomMedia(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "customMedia", "new-name");
    }

    @Test
    public void testCustomMediaWithTwoDashes(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "customMediaWithTwoDashes", "--new-name");
    }

    private static void doTest(CodeInsightTestFixture fixture, String name, String newName) throws Exception {
        fixture.configureByText(name + ".pcss", PostCssTestUtils.loadText("rename/" + name + "-before.pcss"));
        PostCssTestUtils.rename(fixture, newName);
        String expected = ExpectedHighlightingData.parse(PostCssTestUtils.loadText("rename/" + name + "-after.pcss")).getText();
        assertEquals(expected, PostCssTestUtils.getText(fixture));
    }
}
