package org.intellij.plugins.postcss.resolve;

import consulo.application.ReadAction;
import consulo.it.CodeInsightTestFixture;
import consulo.it.HeadlessProjectExtension;
import consulo.language.psi.PsiPolyVariantReference;
import consulo.language.psi.PsiReference;
import consulo.language.psi.ResolveResult;
import org.intellij.plugins.postcss.PostCssTestUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Port of JetBrains' PostCssCustomSelectorResolveTest (and PostCssResolveTest); testInline is in PostCssInlineResolveTest.
 */
@ExtendWith(HeadlessProjectExtension.class)
public class PostCssCustomSelectorResolveTest {
    private static final String DATA = "resolve/customSelectors/";

    @Test
    public void testResolve(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "resolve");
    }

    @Test
    public void testResolveInCustomSelectorAtRule(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "resolveInCustomSelectorAtRule");
    }

    @Test
    public void testResolveWithImport(CodeInsightTestFixture fixture) throws Exception {
        addDefinition(fixture);
        doTest(fixture, "resolveWithImport");
    }

    @Test
    public void testResolveWithoutImport(CodeInsightTestFixture fixture) throws Exception {
        addDefinition(fixture);
        doTest(fixture, "resolveWithoutImport");
    }

    @Test
    public void testResolveMulti(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "resolveMulti", 2);
    }

    @Test
    public void testResolveMultiInDifferentFiles(CodeInsightTestFixture fixture) throws Exception {
        addDefinition(fixture);
        doTest(fixture, "resolveMultiInDifferentFiles", 2);
    }

    private static void addDefinition(CodeInsightTestFixture fixture) throws Exception {
        fixture.addFileToProject(CodeInsightTestFixture.SOURCE_ROOT + "/definition.pcss", PostCssTestUtils.loadText(DATA + "definition.pcss"));
    }

    private static void doTest(CodeInsightTestFixture fixture, String name) throws Exception {
        doTest(fixture, name, 1);
    }

    private static void doTest(CodeInsightTestFixture fixture, String name, int count) throws Exception {
        fixture.configureByText(name + ".pcss", PostCssTestUtils.loadText(DATA + name + ".pcss"));
        PsiReference reference = fixture.getReferenceAtCaretPositionWithAssertion();
        ResolveResult[] results = ReadAction.compute(() -> ((PsiPolyVariantReference) reference).multiResolve(false));
        assertEquals(count, results.length);
        for (int i = 0; i < count; i++) {
            assertTrue(results[i].isValidResult());
        }
    }
}
