package org.intellij.plugins.postcss.psi.impl;

import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiElementVisitor;
import consulo.xstylesheet.psi.XStyleSheetSelector;
import consulo.xstylesheet.psi.XStyleSheetSelectorList;
import org.intellij.plugins.postcss.psi.PostCssSimpleVariable;
import org.intellij.plugins.postcss.psi.PostCssSimpleVariableDeclaration;

/**
 * JetBrains' visitor extends the closed CssElementVisitor; the CSS visits used by PostCSS inspections are dispatched here.
 */
public abstract class PostCssElementVisitor extends PsiElementVisitor {
    @Override
    public void visitElement(PsiElement element) {
        if (element instanceof XStyleSheetSelector selector) {
            visitCssSelector(selector);
        }
        else if (element instanceof XStyleSheetSelectorList selectorList) {
            visitCssSelectorList(selectorList);
        }
        super.visitElement(element);
    }

    public void visitCssSelector(XStyleSheetSelector selector) {
    }

    public void visitCssSelectorList(XStyleSheetSelectorList selectorList) {
    }

    public void visitPostCssNest(PostCssNestImpl postCssNest) {
        visitElement(postCssNest);
    }

    public void visitPostCssCustomSelectorAtRule(PostCssCustomSelectorAtRuleImpl postCssCustomSelectorAtRule) {
        visitElement(postCssCustomSelectorAtRule);
    }

    public void visitPostCssCustomSelector(PostCssCustomSelectorImpl postCssCustomSelector) {
        visitElement(postCssCustomSelector);
    }

    public void visitPostCssCustomMediaAtRule(PostCssCustomMediaAtRuleImpl postCssCustomMediaAtRule) {
        visitElement(postCssCustomMediaAtRule);
    }

    public void visitPostCssSimpleVariable(PostCssSimpleVariable postCssSimpleVariable) {
        visitElement(postCssSimpleVariable);
    }

    public void visitPostCssSimpleVariableDeclaration(PostCssSimpleVariableDeclaration postCssSimpleVariableDeclaration) {
        visitElement(postCssSimpleVariableDeclaration);
    }
}
