package org.intellij.plugins.postcss.actions;

import consulo.css.lang.psi.CssElementFactory;
import consulo.document.util.TextRange;
import consulo.language.editor.inspection.LocalQuickFix;
import consulo.language.editor.inspection.ProblemDescriptor;
import consulo.language.psi.PsiElement;
import consulo.localize.LocalizeValue;
import consulo.postcss.localize.PostCssLocalize;
import consulo.project.Project;
import org.intellij.plugins.postcss.PostCssLanguage;

public class PostCssDeleteAmpersandQuickFix implements LocalQuickFix {
    @Override
    public LocalizeValue getName() {
        return PostCssLocalize.annotatorDeleteAmpersandQuickfixName();
    }

    @Override
    public void applyFix(Project project, ProblemDescriptor descriptor) {
        PsiElement element = descriptor.getStartElement();
        TextRange range = descriptor.getTextRangeInElement();
        if (element != null && range != null) {
            String newText = range.replace(element.getText(), "");
            element.replace(CssElementFactory.getInstance(element.getProject()).createSelectorList(newText, PostCssLanguage.INSTANCE));
        }
    }
}
