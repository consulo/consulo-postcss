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
import consulo.util.lang.StringUtil;
import org.intellij.plugins.postcss.psi.PostCssCustomMedia;
import org.intellij.plugins.postcss.psi.PostCssCustomMediaAtRule;
import org.intellij.plugins.postcss.psi.impl.PostCssCustomMediaAtRuleImpl;
import org.intellij.plugins.postcss.psi.impl.PostCssElementVisitor;

@ExtensionImpl
public class PostCssCustomMediaInspection extends PostCssBaseInspection {
    @Override
    public PsiElementVisitor buildVisitor(ProblemsHolder holder, boolean isOnTheFly, LocalInspectionToolSession session, Object state) {
        return new PostCssElementVisitor() {
            @Override
            public void visitPostCssCustomMediaAtRule(PostCssCustomMediaAtRuleImpl postCssCustomMediaAtRule) {
                PostCssCustomMedia customMedia = postCssCustomMediaAtRule.getCustomMedia();
                if (customMedia == null) {
                    return;
                }
                String text = customMedia.getText();
                if (text.equals("--")) {
                    holder.newProblem(PostCssLocalize.annotatorCustomMediaNameShouldNotBeEmpty())
                        .range(customMedia)
                        .create();
                }
                else if (!StringUtil.startsWith(text, "--")) {
                    TextRange textRange = TextRange.from(customMedia.getStartOffsetInParent(), customMedia.getTextLength());
                    holder.newProblem(PostCssLocalize.annotatorCustomMediaNameShouldStartWith())
                        .range(postCssCustomMediaAtRule, textRange)
                        .highlightType(ProblemHighlightType.GENERIC_ERROR_OR_WARNING)
                        .withFix(new CssAddPrefixQuickFix(
                            "--",
                            PostCssCustomMediaAtRule.class,
                            PostCssLocalize.annotatorAddPrefixToCustomMediaQuickfixName()
                        ))
                        .create();
                }
            }
        };
    }

    @Override
    public LocalizeValue getDisplayName() {
        return PostCssLocalize.inspectionsCustomMediaProblemsName();
    }

    @Override
    public HighlightDisplayLevel getDefaultLevel() {
        return HighlightDisplayLevel.ERROR;
    }
}
