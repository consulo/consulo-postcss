package org.intellij.plugins.postcss.psi.impl;

import consulo.css.lang.psi.CssElement;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiElementVisitor;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiFileFactory;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.language.util.IncorrectOperationException;
import consulo.util.lang.StringUtil;
import consulo.xstylesheet.psi.PsiXStyleSheetPropertyValuePart;
import org.intellij.plugins.postcss.PostCssLanguage;
import org.intellij.plugins.postcss.lexer.PostCssTokenTypes;
import org.intellij.plugins.postcss.psi.PostCssSimpleVariableDeclaration;

import java.util.Objects;

public class PostCssSimpleVariableDeclarationImpl extends CssElement implements PostCssSimpleVariableDeclaration {
    public PostCssSimpleVariableDeclarationImpl(ASTNode node) {
        super(node);
    }

    @Override
    public String getName() {
        return StringUtil.trimLeading(getNameIdentifier().getText(), '$');
    }

    @Override
    public PsiElement getNameIdentifier() {
        return Objects.requireNonNull(getFirstChild());
    }

    @Override
    public PsiXStyleSheetPropertyValuePart[] getInitializer() {
        return findChildrenByClass(PsiXStyleSheetPropertyValuePart.class);
    }

    @Override
    public PsiElement setName(String name) throws IncorrectOperationException {
        PsiFile file = PsiFileFactory.getInstance(getProject()).createFileFromText("dummy.pcss", PostCssLanguage.INSTANCE, "$" + name);
        PsiElement oldVarToken = getNameIdentifier().getFirstChild();
        PsiElement newVarToken = PsiTreeUtil.getDeepestFirst(file);
        if (oldVarToken != null &&
            oldVarToken.getNode().getElementType() == PostCssTokenTypes.POST_CSS_SIMPLE_VARIABLE_TOKEN &&
            newVarToken.getNode().getElementType() == PostCssTokenTypes.POST_CSS_SIMPLE_VARIABLE_TOKEN) {
            oldVarToken.replace(newVarToken);
        }
        return this;
    }

    @Override
    public void accept(PsiElementVisitor visitor) {
        if (visitor instanceof PostCssElementVisitor postCssElementVisitor) {
            postCssElementVisitor.visitPostCssSimpleVariableDeclaration(this);
        }
        else {
            super.accept(visitor);
        }
    }
}
