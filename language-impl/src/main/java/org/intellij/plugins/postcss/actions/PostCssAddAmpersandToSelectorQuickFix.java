package org.intellij.plugins.postcss.actions;

import consulo.language.editor.inspection.LocalQuickFix;
import consulo.language.editor.inspection.ProblemDescriptor;
import consulo.language.psi.PsiElement;
import consulo.localize.LocalizeValue;
import consulo.postcss.localize.PostCssLocalize;
import consulo.project.Project;
import consulo.xstylesheet.psi.XStyleSheetSelector;
import org.intellij.plugins.postcss.psi.PostCssElementGenerator;

public class PostCssAddAmpersandToSelectorQuickFix implements LocalQuickFix {
    @Override
    public LocalizeValue getName() {
        return PostCssLocalize.annotatorAddAmpersandQuickfixName();
    }

    @Override
    public void applyFix(Project project, ProblemDescriptor descriptor) {
        PsiElement startElement = descriptor.getStartElement();
        if (startElement instanceof XStyleSheetSelector selector) {
            if (selector.getSimpleSelectors().length == 0) {
                return;
            }
            selector.addBefore(PostCssElementGenerator.createAmpersandSelector(project), selector.getSimpleSelectors()[0]);
        }
    }
}
