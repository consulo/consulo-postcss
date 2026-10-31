package org.intellij.plugins.postcss.html;

import consulo.application.ReadAction;
import consulo.it.AllowLogError;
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
 * The testInline of JetBrains' PostCssCustomMediaResolveTest and PostCssCustomSelectorResolveTest: PostCSS embedded into
 * HTML ({@code <style type="text/postcss">}).
 */
@ExtendWith(HeadlessProjectExtension.class)
// the XML plugin can't load completely headless: XmlReferenceContributor extends a class of consulo.ide.impl, and its
// standard schemas are looked up with a leading '/' through a class loader, which fails on a plain classpath
@AllowLogError({
    "consulo.language.impl.internal.psi.resolve.reference.ReferenceProvidersRegistryImpl",
    "consulo.xml.impl.internal.ExternalResource",
    "consulo.component.internal.NewExtensionPointImpl"
})
public class PostCssInlineResolveTest {
    @Test
    public void testCustomMediaInline(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "resolve/customMedia/inline.html");
    }

    @Test
    public void testCustomSelectorInline(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "resolve/customSelectors/inline.html");
    }

    private static void doTest(CodeInsightTestFixture fixture, String path) throws Exception {
        fixture.configureByText("inline.html", PostCssTestUtils.loadText(path));
        PsiReference reference = fixture.getReferenceAtCaretPositionWithAssertion();
        ResolveResult[] results = ReadAction.compute(() -> ((PsiPolyVariantReference) reference).multiResolve(false));
        assertEquals(1, results.length);
        assertTrue(results[0].isValidResult());
    }
}
