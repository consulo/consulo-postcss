package org.intellij.plugins.postcss.psi.impl;

import consulo.css.lang.psi.CssElement;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElementVisitor;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.navigation.ItemPresentation;
import consulo.xstylesheet.psi.XStyleSheetSelectorList;
import org.intellij.plugins.postcss.psi.PostCssCustomSelector;
import org.intellij.plugins.postcss.psi.PostCssCustomSelectorAtRule;
import org.intellij.plugins.postcss.psi.PostCssPsiUtil;
import org.jspecify.annotations.Nullable;

public final class PostCssCustomSelectorAtRuleImpl extends CssElement implements PostCssCustomSelectorAtRule {
    public PostCssCustomSelectorAtRuleImpl(ASTNode node) {
        super(node);
    }

    @Override
    public ItemPresentation getPresentation() {
        PostCssCustomSelector customSelector = getCustomSelector();
        return new PostCssAtRulePresentation(this, customSelector == null || PostCssPsiUtil.isEmptyElement(customSelector)
            ? "custom-selector" : "custom-selector " + customSelector.getText());
    }

    @Override
    public @Nullable PostCssCustomSelector getCustomSelector() {
        return PsiTreeUtil.getChildOfType(this, PostCssCustomSelector.class);
    }

    @Override
    public @Nullable XStyleSheetSelectorList getSelectorList() {
        return PsiTreeUtil.getChildOfType(this, XStyleSheetSelectorList.class);
    }

    @Override
    public void accept(PsiElementVisitor visitor) {
        if (visitor instanceof PostCssElementVisitor postCssElementVisitor) {
            postCssElementVisitor.visitPostCssCustomSelectorAtRule(this);
        }
        else {
            visitor.visitElement(this);
        }
    }
}
