package org.intellij.plugins.postcss.psi;

import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiNameIdentifierOwner;

public interface PostCssCustomMedia extends PsiNameIdentifierOwner {
    @Override
    PsiElement getNameIdentifier();
}
