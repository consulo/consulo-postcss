package org.intellij.plugins.postcss.resolve;

import consulo.application.ReadAction;
import consulo.application.WriteAction;
import consulo.it.CodeInsightTestFixture;
import consulo.it.HeadlessProjectExtension;
import consulo.language.codeStyle.CodeStyleManager;
import consulo.it.daemon.ExpectedHighlightingData;
import consulo.language.psi.PsiDocumentManager;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiReference;
import org.intellij.plugins.postcss.PostCssTestUtils;
import consulo.it.AllowLogError;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Port of JetBrains' PostCssSimpleVarsTest.
 */
@ExtendWith(HeadlessProjectExtension.class)
public class PostCssSimpleVarsTest {
    /**
     * consulo-it binds no ScratchFileService, which the indent helper asks for when a PSI change saves whitespace info.
     */
    static final String RENAME_HARNESS_ERROR = "consulo.component.extension.ExtensionPoint";

    private static void doResolveTest(CodeInsightTestFixture fixture, String text, String expectedTarget) throws Exception {
        fixture.configureByText("foo.pcss", text);
        PsiReference reference = PostCssTestUtils.findReference(fixture);
        assertNotNull(reference, "reference not found");
        PsiElement resolve = ReadAction.compute(() -> PostCssTestUtils.resolve(reference));
        assertNotNull(resolve, "reference not resolved");
        assertEquals(expectedTarget, ReadAction.compute(resolve::getText));
    }

    private static void doTestFindUsages(CodeInsightTestFixture fixture, String text, int expectedUsageCount) throws Exception {
        fixture.configureByText("foo.pcss", text);
        PsiElement element = PostCssTestUtils.findTargetElement(fixture);
        assertEquals(expectedUsageCount, PostCssTestUtils.findUsages(fixture.getProject(), element).size());
    }

    @Test
    public void testResolvePropertyValue(CodeInsightTestFixture fixture) throws Exception {
        doResolveTest(fixture, """
                $foo: 10px;
                .header {
                    width: calc(4 * $<caret>foo);
                }""",
            "$foo: 10px;"
        );
    }

    @Test
    public void testResolveSelector(CodeInsightTestFixture fixture) throws Exception {
        doResolveTest(fixture, "$foo: 20px;\n" +
                "$foo<caret> { }",
            "$foo: 20px;"
        );
    }

    @Test
    public void testResolvePropertyValueInterpolation(CodeInsightTestFixture fixture) throws Exception {
        doResolveTest(fixture, """
                $foo: 10px;
                .header {
                    width: calc(4 * $(<caret>foo));
                }""",
            "$foo: 10px;"
        );
    }

    @Test
    public void testResolveSelectorInterpolation(CodeInsightTestFixture fixture) throws Exception {
        doResolveTest(fixture, "$foo: 20px;\n" +
                "$(foo<caret>) { }",
            "$foo: 20px;"
        );
    }

    @Test
    public void testFindUsages(CodeInsightTestFixture fixture) throws Exception {
        doTestFindUsages(fixture, """
                $f<caret>oo: 10px;
                $foo $(foo) {
                    width: calc(4 * $foo);
                    height: $foo;
                    width: calc(4 * $(foo));
                    height: $(foo);
                    height: a$(foo);
                    height: $(foo)b;
                }""",
            8
        );
    }

    @Test
    public void testFindUsagesInOtherFiles(CodeInsightTestFixture fixture) throws Exception {
        // 4 usages in one.pcss
        fixture.addFileToProject(CodeInsightTestFixture.SOURCE_ROOT + "/one.pcss",
            """
                $foo: 0;
                .bar {
                  x: $foo $foo $(foo) $(foo);
                }""");
        // 8 usages in two.pcss.
        fixture.addFileToProject(CodeInsightTestFixture.SOURCE_ROOT + "/two.pcss",
            """
                @import 'one.pcss';
                .bar {
                  x: $foo $foo $foo $foo $foo $foo $foo $foo;
                }""");
        // three.pcss doesn't import one.pcss, so no usages here
        fixture.addFileToProject(CodeInsightTestFixture.SOURCE_ROOT + "/three.pcss",
            """
                .bar {
                  x: $foo $foo $foo $foo $(foo) $(foo) $(foo) $(foo);
                  x: $foo $foo $foo $foo $(foo) $(foo) $(foo) $(foo);
                }""");

        // 6 usages in this file
        doTestFindUsages(fixture, """
                @import 'one.pcss';
                .bar {
                  x: $<caret>foo $foo $foo $(foo) $(foo) $(foo);
                }""",
            18
        );
    }

    @Test
    @AllowLogError(RENAME_HARNESS_ERROR)
    public void testRename(CodeInsightTestFixture fixture) throws Exception {
        fixture.configureByText("foo.pcss",
            """
                $foo: 10px;
                $foo, $(foo) {
                    width: calc(4 * $foo);
                    height: $fo<caret>o;
                    width: calc(4 * $(foo));
                    height: $(foo);
                    height: a$(foo);
                    height: $(foo)b;
                }""");
        PostCssTestUtils.rename(fixture, "bar");
        assertEquals(ExpectedHighlightingData.parse("""
            $bar: 10px;
            $bar, $(bar) {
                width: calc(4 * $bar);
                height: $ba<caret>r;
                width: calc(4 * $(bar));
                height: $(bar);
                height: a$(bar);
                height: $(bar)b;
            }""").getText(), PostCssTestUtils.getText(fixture));
    }

    @Test
    @Disabled("consulo-it binds no CodeStyleInternalHelper, so CodeStyleManager.reformat() cannot run headless")
    public void testFormat(CodeInsightTestFixture fixture) throws Exception {
        fixture.configureByText("foo.pcss",
            """
                $dir: top; $blue: #056ef0;
                $column: 200px;
                .menu_link, a-$(dir) {
                    width: calc(4 * $(foo));
                    height: $(foo);
                    margin-$(dir): 0;
                    height: a$(foo);
                    height: $(foo)b;
                }
                """);
        fixture.getProject().getUIAccess().giveAndWait(() -> WriteAction.run(() -> {
            CodeStyleManager.getInstance(fixture.getProject()).reformat(fixture.getFile());
            PsiDocumentManager.getInstance(fixture.getProject()).doPostponedOperationsAndUnblockDocument(fixture.getDocument());
        }));
        assertEquals("""
            $dir: top;
            $blue: #056ef0;
            $column: 200px;

            .menu_link, a-$(dir) {
                width: calc(4 * $(foo));
                height: $(foo);
                margin-$(dir): 0;
                height: a$(foo);
                height: $(foo)b;
            }
            """, PostCssTestUtils.getText(fixture));
    }
}
