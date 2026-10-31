package org.intellij.plugins.postcss.fileStructure;

import consulo.application.ReadAction;
import consulo.fileEditor.structureView.StructureViewBuilder;
import consulo.language.editor.structureView.PsiStructureViewFactory;
import consulo.fileEditor.structureView.StructureViewModel;
import consulo.fileEditor.structureView.TreeBasedStructureViewBuilder;
import consulo.fileEditor.structureView.StructureViewTreeElement;
import consulo.fileEditor.structureView.tree.TreeElement;
import consulo.it.CodeInsightTestFixture;
import consulo.it.HeadlessProjectExtension;
import consulo.language.psi.PsiElement;
import consulo.navigation.ItemPresentation;
import org.intellij.plugins.postcss.PostCssTestUtils;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Port of JetBrains' PostCssFileStructureTest. JetBrains checks the file structure popup with the alphabetical sorter
 * and all nodes expanded; here the structure view model is printed the same way (FileStructureTestUtil format: one space
 * of indent per level, '-' before an expandable node).
 */
@ExtendWith(HeadlessProjectExtension.class)
public class PostCssFileStructureTest {
    @Test
    public void testNestAtRules(CodeInsightTestFixture fixture) throws Exception {
        checkTree(fixture, "NestAtRules");
    }

    @Test
    public void testAmpersand(CodeInsightTestFixture fixture) throws Exception {
        checkTree(fixture, "Ampersand");
    }

    @Test
    public void testAtRules(CodeInsightTestFixture fixture) throws Exception {
        checkTree(fixture, "AtRules");
    }

    @Test
    public void testCustomSelectors(CodeInsightTestFixture fixture) throws Exception {
        checkTree(fixture, "CustomSelectors");
    }

    @Test
    public void testCustomSelectorsWithNesting(CodeInsightTestFixture fixture) throws Exception {
        checkTree(fixture, "CustomSelectorsWithNesting");
    }

    @Test
    public void testCustomMedia(CodeInsightTestFixture fixture) throws Exception {
        checkTree(fixture, "CustomMedia");
    }

    @Test
    public void testCustomMediaWithNesting(CodeInsightTestFixture fixture) throws Exception {
        checkTree(fixture, "CustomMediaWithNesting");
    }

    @Test
    public void testApplyAtRule(CodeInsightTestFixture fixture) throws Exception {
        checkTree(fixture, "ApplyAtRule");
    }

    @Test
    public void testApplyAtRuleWithNesting(CodeInsightTestFixture fixture) throws Exception {
        checkTree(fixture, "ApplyAtRuleWithNesting");
    }

    private static void checkTree(CodeInsightTestFixture fixture, String name) throws Exception {
        String text = PostCssTestUtils.loadText("fileStructure/" + name + ".pcss");
        // no <caret> in the file: the editor caret is at the start
        int caret = Math.max(text.indexOf("<caret>"), 0);
        fixture.configureByText(name + ".pcss", text.replace("<caret>", ""));
        String actual = ReadAction.compute(() -> {
            StructureViewBuilder builder = Objects.requireNonNull(PsiStructureViewFactory.createBuilderForFile(fixture.getFile()));
            StructureViewModel model = ((TreeBasedStructureViewBuilder) builder).createStructureViewModel(null);
            try {
                Object selected = findSelected(model.getRoot(), caret);
                StringBuilder result = new StringBuilder();
                print(model.getRoot(), 0, selected, result);
                return result.toString();
            }
            finally {
                model.dispose();
            }
        });
        assertEquals(PostCssTestUtils.loadText("fileStructure/" + name + ".tree").trim(), actual.trim());
    }

    private static void print(TreeElement element, int level, @Nullable Object selected, StringBuilder result) {
        List<TreeElement> children = new ArrayList<>(Arrays.asList(element.getChildren()));
        // the alphabetical sorter of the popup
        children.sort((o1, o2) -> String.CASE_INSENSITIVE_ORDER.compare(text(o1), text(o2)));
        String text = selected != null && element instanceof StructureViewTreeElement treeElement && selected.equals(treeElement.getValue()) ? "[" + text(element) + "]" : text(element);
        result.append(" ".repeat(level)).append(children.isEmpty() ? "" : "-").append(text).append('\n');
        for (TreeElement child : children) {
            print(child, level + 1, selected, result);
        }
    }

    /**
     * The popup selects the deepest node whose element contains the caret (FileStructureTestUtil prints it in brackets).
     * Tree elements are created anew on each getChildren(), so the node is identified by its element.
     */
    private static @Nullable Object findSelected(TreeElement element, int caret) {
        for (TreeElement child : element.getChildren()) {
            if (child instanceof StructureViewTreeElement treeElement && treeElement.getValue() instanceof PsiElement psi
                && psi.getTextRange().containsOffset(caret)) {
                Object deeper = findSelected(child, caret);
                return deeper != null ? deeper : psi;
            }
        }
        return null;
    }

    private static String text(TreeElement element) {
        ItemPresentation presentation = element.getPresentation();
        return presentation.getPresentableText().get();
    }
}
