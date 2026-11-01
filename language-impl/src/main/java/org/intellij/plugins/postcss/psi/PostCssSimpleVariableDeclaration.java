package org.intellij.plugins.postcss.psi;

import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiNameIdentifierOwner;
import consulo.xstylesheet.psi.PsiXStyleSheetPropertyValuePart;

public interface PostCssSimpleVariableDeclaration extends PsiNameIdentifierOwner {
    @Override
    String getName();

    @Override
    PsiElement getNameIdentifier();

    /**
     * Value parts after the colon.
     */
    PsiXStyleSheetPropertyValuePart[] getInitializer();
}
