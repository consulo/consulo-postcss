package org.intellij.plugins.postcss.psi.impl;

import consulo.css.lang.psi.CssElement;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElementVisitor;
import consulo.language.psi.PsiReference;
import org.intellij.plugins.postcss.psi.PostCssSimpleVariable;
import org.intellij.plugins.postcss.psi.PostCssSimpleVariableDeclaration;
import org.intellij.plugins.postcss.references.PostCssSimpleVariableReference;
import org.jspecify.annotations.Nullable;

public class PostCssSimpleVariableImpl extends CssElement implements PostCssSimpleVariable {
    public PostCssSimpleVariableImpl(ASTNode node) {
        super(node);
    }

    @Override
    public @Nullable PsiReference getReference() {
        if (getParent() instanceof PostCssSimpleVariableDeclaration) {
            return null;
        }
        return new PostCssSimpleVariableReference(this);
    }

    @Override
    public void accept(PsiElementVisitor visitor) {
        if (visitor instanceof PostCssElementVisitor postCssElementVisitor) {
            postCssElementVisitor.visitPostCssSimpleVariable(this);
        }
        else {
            super.accept(visitor);
        }
    }
}
