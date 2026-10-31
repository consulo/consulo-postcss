package org.intellij.plugins.postcss.inspections;

import consulo.annotation.component.ExtensionImpl;
import consulo.document.util.TextRange;
import consulo.language.editor.inspection.LocalInspectionToolSession;
import consulo.language.editor.inspection.ProblemHighlightType;
import consulo.language.editor.inspection.ProblemsHolder;
import consulo.language.editor.rawHighlight.HighlightDisplayLevel;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiElementVisitor;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.localize.LocalizeValue;
import consulo.postcss.localize.PostCssLocalize;
import consulo.util.lang.StringUtil;
import consulo.xstylesheet.psi.XStyleSheetSelectorList;
import org.intellij.plugins.postcss.psi.PostCssCustomSelectorAtRule;
import org.intellij.plugins.postcss.psi.PostCssPsiUtil;
import org.intellij.plugins.postcss.psi.impl.PostCssCustomSelectorAtRuleImpl;
import org.intellij.plugins.postcss.psi.impl.PostCssCustomSelectorImpl;
import org.intellij.plugins.postcss.psi.impl.PostCssElementVisitor;

import java.util.Objects;

@ExtensionImpl
public class PostCssCustomSelectorInspection extends PostCssBaseInspection {
    @Override
    public PsiElementVisitor buildVisitor(ProblemsHolder holder, boolean isOnTheFly, LocalInspectionToolSession session, Object state) {
        return new PostCssElementVisitor() {
            @Override
            public void visitPostCssCustomSelector(PostCssCustomSelectorImpl postCssCustomSelector) {
                if (!PostCssPsiUtil.isInsidePostCss(postCssCustomSelector)) {
                    return;
                }
                PsiElement parent = Objects.requireNonNull(postCssCustomSelector.getParent());
                if (PsiTreeUtil.hasErrorElements(parent)) {
                    return;
                }
                String text = postCssCustomSelector.getText();
                if (StringUtil.isEmpty(text)) {
                    TextRange textRange = TextRange.from(postCssCustomSelector.getStartOffsetInParent(), 1);
                    holder.newProblem(PostCssLocalize.annotatorCustomSelectorNameExpected())
                        .range(parent, textRange)
                        .highlightType(ProblemHighlightType.GENERIC_ERROR_OR_WARNING)
                        .create();
                }
                else if (text.equals(":--")) {
                    holder.newProblem(PostCssLocalize.annotatorCustomSelectorNameShouldNotBeEmpty())
                        .range(postCssCustomSelector)
                        .create();
                }
                else if (!StringUtil.startsWith(text, ":--")) {
                    TextRange textRange = TextRange.from(postCssCustomSelector.getStartOffsetInParent(), postCssCustomSelector.getTextLength());
                    holder.newProblem(PostCssLocalize.annotatorCustomSelectorNameShouldStartWith())
                        .range(parent, textRange)
                        .highlightType(ProblemHighlightType.GENERIC_ERROR_OR_WARNING)
                        .withFix(new CssAddPrefixQuickFix(
                            ":--",
                            PostCssCustomSelectorAtRule.class,
                            PostCssLocalize.annotatorAddPrefixToCustomSelectorQuickfixName()
                        ))
                        .create();
                }
            }

            @Override
            public void visitPostCssCustomSelectorAtRule(PostCssCustomSelectorAtRuleImpl postCssCustomSelectorAtRule) {
                if (PsiTreeUtil.hasErrorElements(postCssCustomSelectorAtRule)) {
                    return;
                }
                XStyleSheetSelectorList selectorList = postCssCustomSelectorAtRule.getSelectorList();
                if (selectorList == null) {
                    return;
                }
                if (selectorList.getText().isEmpty()) {
                    TextRange textRange = TextRange.from(selectorList.getStartOffsetInParent(), 1);
                    holder.newProblem(PostCssLocalize.annotatorCustomSelectorAtRuleShouldContainSelectorList())
                        .range(postCssCustomSelectorAtRule, textRange)
                        .highlightType(ProblemHighlightType.GENERIC_ERROR_OR_WARNING)
                        .create();
                }
            }
        };
    }

    @Override
    public LocalizeValue getDisplayName() {
        return PostCssLocalize.inspectionsCustomSelectorProblemsName();
    }

    @Override
    public HighlightDisplayLevel getDefaultLevel() {
        return HighlightDisplayLevel.ERROR;
    }
}
