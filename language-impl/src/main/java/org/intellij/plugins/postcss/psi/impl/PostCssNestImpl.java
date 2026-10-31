package org.intellij.plugins.postcss.psi.impl;

import consulo.css.lang.psi.CssElement;
import consulo.css.lang.util.CssPsiUtilCore;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElementVisitor;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.navigation.ItemPresentation;
import consulo.util.lang.ObjectUtil;
import consulo.xstylesheet.psi.PsiXStyleSheetBlock;
import consulo.xstylesheet.psi.PsiXStyleSheetProperty;
import consulo.xstylesheet.psi.PsiXStyleSheetRule;
import consulo.xstylesheet.psi.XStyleSheetSelector;
import consulo.xstylesheet.psi.XStyleSheetSelectorList;
import org.intellij.plugins.postcss.psi.PostCssNest;
import org.jspecify.annotations.Nullable;

public final class PostCssNestImpl extends CssElement implements PostCssNest {
    private static final PsiXStyleSheetRule[] EMPTY_RULES = new PsiXStyleSheetRule[0];
    private static final PsiXStyleSheetProperty[] EMPTY_PROPERTIES = new PsiXStyleSheetProperty[0];

    public PostCssNestImpl(ASTNode node) {
        super(node);
    }

    @Override
    public ItemPresentation getPresentation() {
        return new PostCssAtRulePresentation(this, getPresentableText());
    }

    @Override
    public XStyleSheetSelector[] getSelectors() {
        XStyleSheetSelectorList selectorList = getSelectorList();
        return selectorList != null ? selectorList.getSelectors() : XStyleSheetSelector.EMPTY_ARRAY;
    }

    @Override
    public @Nullable XStyleSheetSelectorList getSelectorList() {
        return PsiTreeUtil.getChildOfType(this, XStyleSheetSelectorList.class);
    }

    @Override
    public @Nullable PsiXStyleSheetBlock getBlock() {
        return PsiTreeUtil.getChildOfType(this, PsiXStyleSheetBlock.class);
    }

    @Override
    public PsiXStyleSheetProperty[] getProperties() {
        return getNestedDeclarations();
    }

    public String getPresentableText() {
        return ("nest " + CssPsiUtilCore.getTokenText(getSelectorList())).trim();
    }

    @Override
    public PsiXStyleSheetRule[] getNestedRulesets() {
        PsiXStyleSheetRule[] rulesets = PsiTreeUtil.getChildrenOfType(getBlock(), PsiXStyleSheetRule.class);
        return ObjectUtil.notNull(rulesets, EMPTY_RULES);
    }

    @Override
    public PsiXStyleSheetProperty[] getNestedDeclarations() {
        PsiXStyleSheetProperty[] declarations = PsiTreeUtil.getChildrenOfType(getBlock(), PsiXStyleSheetProperty.class);
        return ObjectUtil.notNull(declarations, EMPTY_PROPERTIES);
    }

    @Override
    public PostCssNest[] getNestedNests() {
        PostCssNest[] nests = PsiTreeUtil.getChildrenOfType(getBlock(), PostCssNest.class);
        return ObjectUtil.notNull(nests, PostCssNest.EMPTY_ARRAY);
    }

    @Override
    public void accept(PsiElementVisitor visitor) {
        if (visitor instanceof PostCssElementVisitor postCssElementVisitor) {
            postCssElementVisitor.visitPostCssNest(this);
        }
        else {
            visitor.visitElement(this);
        }
    }
}
