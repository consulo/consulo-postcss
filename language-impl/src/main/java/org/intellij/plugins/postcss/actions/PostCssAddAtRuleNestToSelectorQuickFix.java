package org.intellij.plugins.postcss.actions;

import consulo.language.editor.inspection.LocalQuickFix;
import consulo.language.editor.inspection.ProblemDescriptor;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.localize.LocalizeValue;
import consulo.postcss.localize.PostCssLocalize;
import consulo.project.Project;
import consulo.xstylesheet.psi.PsiXStyleSheetRule;
import org.intellij.plugins.postcss.psi.PostCssElementGenerator;

public class PostCssAddAtRuleNestToSelectorQuickFix implements LocalQuickFix {
    @Override
    public LocalizeValue getName() {
        return PostCssLocalize.annotatorAddAtRuleNestQuickfixName();
    }

    @Override
    public void applyFix(Project project, ProblemDescriptor descriptor) {
        PsiXStyleSheetRule ruleset = PsiTreeUtil.getParentOfType(descriptor.getStartElement(), PsiXStyleSheetRule.class);
        if (ruleset != null && ruleset.getText() != null) {
            ruleset.replace(PostCssElementGenerator.createAtRuleNest(project, ruleset.getText()));
        }
    }
}
