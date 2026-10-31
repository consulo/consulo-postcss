package org.intellij.plugins.postcss.inspections.suppress;

import consulo.annotation.component.ExtensionImpl;
import consulo.language.psi.PsiElement;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.xstylesheet.inspection.CssInspectionFilter;
import consulo.xstylesheet.psi.PsiXStyleSheetProperty;
import consulo.xstylesheet.psi.PsiXStyleSheetPropertyValuePart;
import org.intellij.plugins.postcss.lexer.PostCssTokenTypes;
import org.intellij.plugins.postcss.psi.PostCssPsiUtil;
import org.intellij.plugins.postcss.psi.PostCssSimpleVariable;

/**
 * JetBrains also switches off CssInvalidImportInspection and CssInvalidAtRuleInspection, which consulo-css doesn't have.
 */
@ExtensionImpl
public class PostCssInspectionFilter implements CssInspectionFilter {
    @Override
    public boolean isSupported(Class<?> inspectionClass, PsiElement context) {
        // property names built from simple variables: "margin-$(dir): 10px"
        if (context instanceof PsiXStyleSheetProperty property && PostCssPsiUtil.isInsidePostCss(context)) {
            PsiElement nameIdentifier = property.getNameIdentifier();
            PsiElement next = nameIdentifier == null ? null : nameIdentifier.getNextSibling();
            return !(next instanceof PostCssSimpleVariable);
        }
        return true;
    }

    @Override
    public boolean isValueShouldBeValidatedWithCssScheme(PsiXStyleSheetProperty property) {
        if (!PostCssPsiUtil.isInsidePostCss(property)) {
            return true;
        }
        for (PsiXStyleSheetPropertyValuePart term : property.getParts()) {
            PsiElement lastChild = PsiTreeUtil.lastChild(term);
            if (lastChild.getNode().getElementType() == PostCssTokenTypes.POST_CSS_SIMPLE_VARIABLE_TOKEN) {
                return false;
            }
        }
        return true;
    }
}
