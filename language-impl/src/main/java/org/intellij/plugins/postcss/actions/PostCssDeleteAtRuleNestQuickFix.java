package org.intellij.plugins.postcss.actions;

import consulo.css.lang.psi.CssElementFactory;
import consulo.language.editor.inspection.LocalQuickFix;
import consulo.language.editor.inspection.ProblemDescriptor;
import consulo.language.psi.PsiElement;
import consulo.localize.LocalizeValue;
import consulo.postcss.localize.PostCssLocalize;
import consulo.project.Project;
import consulo.util.lang.StringUtil;
import org.intellij.plugins.postcss.PostCssLanguage;
import org.intellij.plugins.postcss.lexer.PostCssTokenTypes;

public class PostCssDeleteAtRuleNestQuickFix implements LocalQuickFix {
    @Override
    public LocalizeValue getName() {
        return PostCssLocalize.annotatorDeleteAtRuleNestQuickfixName();
    }

    @Override
    public void applyFix(Project project, ProblemDescriptor descriptor) {
        PsiElement element = descriptor.getStartElement();
        if (element != null && element.getNode().getElementType() == PostCssTokenTypes.POST_CSS_NEST_SYM) {
            PsiElement parent = element.getParent();
            if (parent == null) {
                return;
            }
            String text = StringUtil.trimStart(parent.getText(), "@nest");
            parent.replace(CssElementFactory.getInstance(element.getProject()).createRuleset(text, PostCssLanguage.INSTANCE));
        }
    }
}
