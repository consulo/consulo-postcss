package org.intellij.plugins.postcss.inspections;

import consulo.annotation.component.ExtensionImpl;
import consulo.css.lang.CssTokens;
import consulo.css.lang.psi.CssMediaQueryList;
import consulo.document.util.TextRange;
import consulo.language.editor.inspection.LocalInspectionToolSession;
import consulo.language.editor.inspection.ProblemsHolder;
import consulo.language.editor.rawHighlight.HighlightDisplayLevel;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiElementVisitor;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.localize.LocalizeValue;
import consulo.postcss.localize.PostCssLocalize;
import org.intellij.plugins.postcss.psi.PostCssPsiUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * JetBrains visits each {@code CssMediaFeature}; consulo-css keeps a media query list flat, so a media feature is a parenthesized
 * group of it, and {@code <=} / {@code >=} are a "&lt;" / "&gt;" token directly followed by "=".
 */
@ExtensionImpl
public final class PostCssMediaRangeInspection extends PostCssBaseInspection {
    @Override
    public PsiElementVisitor buildVisitor(ProblemsHolder holder, boolean isOnTheFly, LocalInspectionToolSession session, Object state) {
        return new PsiElementVisitor() {
            @Override
            public void visitElement(PsiElement element) {
                if (!(element instanceof CssMediaQueryList mediaQueryList)) {
                    return;
                }
                if (!PostCssPsiUtil.isInsidePostCss(mediaQueryList) || PsiTreeUtil.hasErrorElements(mediaQueryList)) {
                    return;
                }
                for (List<ComparisonOperator> comparisonOperators : findMediaFeatureOperators(mediaQueryList)) {
                    visitMediaFeature(holder, mediaQueryList, comparisonOperators);
                }
            }
        };
    }

    private static void visitMediaFeature(ProblemsHolder holder, PsiElement mediaQueryList, List<ComparisonOperator> comparisonOperators) {
        if (comparisonOperators.size() != 2) {
            return;
        }
        boolean hasEqualSign = false;
        for (ComparisonOperator operator : comparisonOperators) {
            if (operator.direction() == 0) {
                holder.newProblem(PostCssLocalize.annotatorEqualOperatorIsNotAllowedInThisContext())
                    .range(mediaQueryList, operator.rangeIn(mediaQueryList))
                    .create();
                hasEqualSign = true;
            }
        }
        if (hasEqualSign) {
            return;
        }
        if (comparisonOperators.get(0).direction() != comparisonOperators.get(1).direction()) {
            holder.newProblem(PostCssLocalize.annotatorMediaQueryRangeOperatorsShouldHaveEqualDirection())
                .range(mediaQueryList, comparisonOperators.get(1).rangeIn(mediaQueryList))
                .create();
        }
    }

    private static List<List<ComparisonOperator>> findMediaFeatureOperators(PsiElement mediaQueryList) {
        List<List<ComparisonOperator>> features = new ArrayList<>();
        List<ComparisonOperator> current = null;
        PsiElement child = mediaQueryList.getFirstChild();
        while (child != null) {
            PsiElement next = child.getNextSibling();
            if (child.getNode().getElementType() == CssTokens.LPAR) {
                current = new ArrayList<>();
                features.add(current);
            }
            else if (child.getNode().getElementType() == CssTokens.RPAR) {
                current = null;
            }
            else if (current != null && PostCssPsiUtil.isComparisonOperator(child)) {
                if (child.getNode().getElementType() != CssTokens.EQ && next != null && next.getNode().getElementType() == CssTokens.EQ) {
                    current.add(new ComparisonOperator(child, next));
                    next = next.getNextSibling();
                }
                else {
                    current.add(new ComparisonOperator(child, child));
                }
            }
            child = next;
        }
        return features;
    }

    private record ComparisonOperator(PsiElement start, PsiElement end) {
        int direction() {
            // JetBrains: getComparisonOperatorDirection()
            if (start.getNode().getElementType() == CssTokens.GT) {
                return 1;
            }
            if (start.getNode().getElementType() == CssTokens.LT) {
                return -1;
            }
            return 0;
        }

        TextRange rangeIn(PsiElement parent) {
            int parentStart = parent.getTextRange().getStartOffset();
            return new TextRange(start.getTextRange().getStartOffset() - parentStart, end.getTextRange().getEndOffset() - parentStart);
        }
    }

    @Override
    public LocalizeValue getDisplayName() {
        return PostCssLocalize.inspectionsMediaQueryRangeProblemsName();
    }

    @Override
    public HighlightDisplayLevel getDefaultLevel() {
        return HighlightDisplayLevel.ERROR;
    }
}
