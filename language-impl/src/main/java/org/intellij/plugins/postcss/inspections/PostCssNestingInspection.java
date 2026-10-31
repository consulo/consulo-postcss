package org.intellij.plugins.postcss.inspections;

import consulo.annotation.component.ExtensionImpl;
import consulo.document.util.TextRange;
import consulo.language.editor.inspection.LocalInspectionToolSession;
import consulo.language.editor.inspection.ProblemHighlightType;
import consulo.language.editor.inspection.ProblemsHolder;
import consulo.language.editor.rawHighlight.HighlightDisplayLevel;
import consulo.language.psi.PsiElementVisitor;
import consulo.localize.LocalizeValue;
import consulo.postcss.localize.PostCssLocalize;
import consulo.xstylesheet.psi.XStyleSheetSelector;
import consulo.xstylesheet.psi.XStyleSheetSelectorList;
import org.intellij.plugins.postcss.actions.PostCssAddAmpersandToSelectorQuickFix;
import org.intellij.plugins.postcss.actions.PostCssAddAtRuleNestToSelectorQuickFix;
import org.intellij.plugins.postcss.actions.PostCssDeleteAmpersandQuickFix;
import org.intellij.plugins.postcss.actions.PostCssDeleteAtRuleNestQuickFix;
import org.intellij.plugins.postcss.psi.PostCssPsiUtil;
import org.intellij.plugins.postcss.psi.impl.PostCssElementVisitor;
import org.intellij.plugins.postcss.psi.impl.PostCssNestImpl;

import java.util.Arrays;
import java.util.Objects;

@ExtensionImpl
public class PostCssNestingInspection extends PostCssBaseInspection {
    @Override
    public PsiElementVisitor buildVisitor(ProblemsHolder holder, boolean isOnTheFly, LocalInspectionToolSession session, Object state) {
        return new PostCssElementVisitor() {
            @Override
            public void visitCssSelector(XStyleSheetSelector selector) {
                if (PostCssPsiUtil.isEmptyElement(selector) || !PostCssPsiUtil.isInsidePostCss(selector) ||
                    PostCssPsiUtil.isInsideCustomSelector(selector)) {
                    return;
                }
                if (PostCssPsiUtil.isInsideNestedRuleset(selector)) {
                    annotateNestedSelectorsWithoutAmpersand(selector, holder);
                }
            }

            @Override
            public void visitCssSelectorList(XStyleSheetSelectorList selectorList) {
                if (PostCssPsiUtil.isEmptyElement(selectorList) || !PostCssPsiUtil.isInsidePostCss(selectorList) ||
                    PostCssPsiUtil.isInsideCustomSelector(selectorList)) {
                    return;
                }
                if (PostCssPsiUtil.isInsideNestedRuleset(selectorList)) {
                    annotateNestedSelectorsWithoutNest(selectorList, holder);
                }
                else {
                    annotateTopLevelSelectorsWithNestingSigns(selectorList, holder);
                }
            }

            @Override
            public void visitPostCssNest(PostCssNestImpl postCssNest) {
                if (PostCssPsiUtil.isEmptyElement(postCssNest) || !PostCssPsiUtil.isInsidePostCss(postCssNest) ||
                    PostCssPsiUtil.isInsideCustomSelector(postCssNest)) {
                    return;
                }
                XStyleSheetSelectorList selectorList = postCssNest.getSelectorList();
                if (PostCssPsiUtil.isInsideNestedRuleset(selectorList)) {
                    if (PostCssPsiUtil.isEmptyElement(selectorList)) {
                        holder.newProblem(PostCssLocalize.annotatorNestedSelectorDoesntHaveAmpersandError())
                            .range(Objects.requireNonNull(postCssNest.getFirstChild()))
                            .create();
                    }
                }
                else {
                    annotateTopLevelSelectorsWithNest(postCssNest, holder);
                }
            }
        };
    }

    private static void annotateNestedSelectorsWithoutAmpersand(XStyleSheetSelector selector, ProblemsHolder holder) {
        if (PostCssPsiUtil.isInsideNest(selector)) {
            if (!PostCssPsiUtil.containsAmpersand(selector)) {
                holder.newProblem(PostCssLocalize.annotatorNestedSelectorDoesntHaveAmpersandError()).range(selector).create();
            }
        }
        else if (!PostCssPsiUtil.containsAmpersand(selector)) {
            holder.newProblem(PostCssLocalize.annotatorNestedSelectorDoesntStartsWithAmpersandError())
                .range(selector)
                .withFix(new PostCssAddAmpersandToSelectorQuickFix())
                .create();
        }
    }

    private static void annotateTopLevelSelectorsWithNestingSigns(XStyleSheetSelectorList selectorList, ProblemsHolder holder) {
        for (TextRange range : PostCssPsiUtil.findAllAmpersands(selectorList)) {
            holder.newProblem(PostCssLocalize.annotatorNormalSelectorContainsDirectNestingSelector())
                .range(selectorList, range)
                .highlightType(ProblemHighlightType.GENERIC_ERROR_OR_WARNING)
                .withFix(new PostCssDeleteAmpersandQuickFix())
                .create();
        }
    }

    private static void annotateTopLevelSelectorsWithNest(PostCssNestImpl postCssNest, ProblemsHolder holder) {
        holder.newProblem(PostCssLocalize.annotatorNormalSelectorContainsNest())
            .range(Objects.requireNonNull(postCssNest.getFirstChild()))
            .withFix(new PostCssDeleteAtRuleNestQuickFix())
            .create();
    }

    private static void annotateNestedSelectorsWithoutNest(XStyleSheetSelectorList list, ProblemsHolder holder) {
        if (PostCssPsiUtil.isInsideNest(list)) {
            return;
        }
        boolean everySelectorHasAmpersand = Arrays.stream(list.getSelectors()).allMatch(PostCssPsiUtil::containsAmpersand);
        boolean everySelectorStartsWithAmpersand = Arrays.stream(list.getSelectors()).allMatch(PostCssPsiUtil::startsWithAmpersand);
        if (everySelectorHasAmpersand && !everySelectorStartsWithAmpersand) {
            holder.newProblem(PostCssLocalize.annotatorNestedSelectorListDoesntHaveNestAtRuleError())
                .range(list)
                .withFix(new PostCssAddAtRuleNestToSelectorQuickFix())
                .create();
        }
    }

    @Override
    public LocalizeValue getDisplayName() {
        return PostCssLocalize.inspectionsNestingProblemsName();
    }

    @Override
    public HighlightDisplayLevel getDefaultLevel() {
        return HighlightDisplayLevel.WARNING;
    }

    @Override
    public boolean isEnabledByDefault() {
        return false;
    }
}
