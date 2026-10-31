package org.intellij.plugins.postcss.inspections;

import consulo.document.Document;
import consulo.document.util.TextRange;
import consulo.language.editor.inspection.LocalQuickFix;
import consulo.language.editor.inspection.ProblemDescriptor;
import consulo.language.psi.PsiDocumentManager;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.localize.LocalizeValue;
import consulo.project.Project;

/**
 * Replacement of JetBrains' closed {@code CssAddPrefixQuickFix}: prefixes the problem range of the parent at-rule,
 * keeping the part of the prefix already typed (":-name" -> ":--name").
 */
public class CssAddPrefixQuickFix implements LocalQuickFix {
    private final String myPrefix;
    private final Class<? extends PsiElement> myParentClass;
    private final LocalizeValue myName;

    public CssAddPrefixQuickFix(String prefix, Class<? extends PsiElement> parentClass, LocalizeValue name) {
        myPrefix = prefix;
        myParentClass = parentClass;
        myName = name;
    }

    @Override
    public LocalizeValue getName() {
        return myName;
    }

    @Override
    public void applyFix(Project project, ProblemDescriptor descriptor) {
        PsiElement element = descriptor.getPsiElement();
        if (element == null) {
            return;
        }
        PsiElement parent = myParentClass.isInstance(element) ? element : PsiTreeUtil.getParentOfType(element, myParentClass);
        TextRange range = descriptor.getTextRangeInElement();
        if (parent == null || range == null) {
            return;
        }
        PsiFile file = parent.getContainingFile();
        Document document = file == null ? null : PsiDocumentManager.getInstance(project).getDocument(file);
        if (document == null) {
            return;
        }
        TextRange absoluteRange = range.shiftRight(element.getTextRange().getStartOffset());
        String text = absoluteRange.substring(document.getText());
        // the part of the prefix already typed: ":-name" -> ":--name"
        String name = text;
        for (int i = myPrefix.length(); i > 0; i--) {
            if (text.startsWith(myPrefix.substring(0, i))) {
                name = text.substring(i);
                break;
            }
        }
        document.replaceString(absoluteRange.getStartOffset(), absoluteRange.getEndOffset(), myPrefix + name);
        PsiDocumentManager.getInstance(project).commitDocument(document);
    }
}
