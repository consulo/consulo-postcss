package org.intellij.plugins.postcss.psi.impl;

import consulo.css.lang.psi.CssElement;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElementVisitor;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.navigation.ItemPresentation;
import org.intellij.plugins.postcss.psi.PostCssCustomMedia;
import org.intellij.plugins.postcss.psi.PostCssCustomMediaAtRule;
import org.jspecify.annotations.Nullable;

public class PostCssCustomMediaAtRuleImpl extends CssElement implements PostCssCustomMediaAtRule {
    public PostCssCustomMediaAtRuleImpl(ASTNode node) {
        super(node);
    }

    @Override
    public ItemPresentation getPresentation() {
        PostCssCustomMedia customMedia = getCustomMedia();
        return new PostCssAtRulePresentation(this, customMedia == null ? "custom-media" : "custom-media " + customMedia.getText());
    }

    @Override
    public @Nullable PostCssCustomMedia getCustomMedia() {
        return PsiTreeUtil.getChildOfType(this, PostCssCustomMedia.class);
    }

    @Override
    public void accept(PsiElementVisitor visitor) {
        if (visitor instanceof PostCssElementVisitor postCssElementVisitor) {
            postCssElementVisitor.visitPostCssCustomMediaAtRule(this);
        }
        else {
            visitor.visitElement(this);
        }
    }
}
