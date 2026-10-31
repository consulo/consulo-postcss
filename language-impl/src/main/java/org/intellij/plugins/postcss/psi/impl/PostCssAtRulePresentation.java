package org.intellij.plugins.postcss.psi.impl;

import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.localize.LocalizeValue;
import consulo.navigation.ItemPresentation;
import consulo.ui.image.Image;
import org.jspecify.annotations.Nullable;

/**
 * Replacement of JetBrains' {@code AtRulePresentation}: "@" + presentable text of an at-rule.
 */
final class PostCssAtRulePresentation implements ItemPresentation {
    private final PsiElement myAtRule;
    private final String myPresentableText;

    PostCssAtRulePresentation(PsiElement atRule, String presentableText) {
        myAtRule = atRule;
        myPresentableText = presentableText;
    }

    @Override
    public LocalizeValue getPresentableText() {
        return LocalizeValue.of(myPresentableText);
    }

    @Override
    public @Nullable String getLocationString() {
        PsiFile file = myAtRule.getContainingFile();
        return file == null ? null : file.getName();
    }

    @Override
    public @Nullable Image getIcon() {
        return null;
    }
}
