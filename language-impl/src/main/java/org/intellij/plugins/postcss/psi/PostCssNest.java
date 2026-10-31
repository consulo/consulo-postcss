package org.intellij.plugins.postcss.psi;

import consulo.css.lang.psi.CssAtRule;
import consulo.xstylesheet.psi.PsiXStyleSheetBlock;
import consulo.xstylesheet.psi.PsiXStyleSheetProperty;
import consulo.xstylesheet.psi.PsiXStyleSheetRule;
import consulo.xstylesheet.psi.XStyleSheetSelector;
import consulo.xstylesheet.psi.XStyleSheetSelectorList;
import org.jspecify.annotations.Nullable;

public interface PostCssNest extends CssAtRule, PsiXStyleSheetRule {
    PostCssNest[] EMPTY_ARRAY = new PostCssNest[0];

    @Override
    XStyleSheetSelector[] getSelectors();

    @Override
    @Nullable
    XStyleSheetSelectorList getSelectorList();

    @Override
    @Nullable
    PsiXStyleSheetBlock getBlock();

    PsiXStyleSheetRule[] getNestedRulesets();

    PsiXStyleSheetProperty[] getNestedDeclarations();

    PostCssNest[] getNestedNests();
}
