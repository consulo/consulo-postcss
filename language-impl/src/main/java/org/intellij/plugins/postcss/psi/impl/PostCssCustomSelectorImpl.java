package org.intellij.plugins.postcss.psi.impl;

import consulo.css.lang.CssTokens;
import consulo.css.lang.psi.stub.CssNamedStub;
import consulo.css.lang.psi.stub.CssNamedStubElement;
import consulo.css.lang.psi.stub.CssNamedStubElementType;
import consulo.css.lang.util.CssPsiUtilCore;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiElementVisitor;
import consulo.language.util.IncorrectOperationException;
import consulo.navigation.ItemPresentation;
import consulo.postcss.icon.PostCssIconGroup;
import consulo.util.lang.StringUtil;
import org.intellij.plugins.postcss.psi.PostCssCustomSelector;
import org.jspecify.annotations.Nullable;

public class PostCssCustomSelectorImpl extends CssNamedStubElement<CssNamedStub<PostCssCustomSelector>> implements PostCssCustomSelector {
    public PostCssCustomSelectorImpl(CssNamedStub<PostCssCustomSelector> stub, CssNamedStubElementType<?> nodeType) {
        super(stub, nodeType);
    }

    public PostCssCustomSelectorImpl(ASTNode node) {
        super(node);
    }

    @Override
    public @Nullable PsiElement getNameIdentifier() {
        PsiElement token = getLastChild();
        if (token == null || token.getNode().getElementType() != CssTokens.IDENTIFIER) {
            return null;
        }
        return token;
    }

    @Override
    public String getName() {
        CssNamedStub<PostCssCustomSelector> stub = getStub();
        if (stub != null) {
            return stub.getName();
        }
        PsiElement nameIdentifier = getNameIdentifier();
        if (nameIdentifier == null) {
            return "";
        }
        String text = nameIdentifier.getText();
        return StringUtil.startsWith(text, "--") ? text.substring(2) : "";
    }

    @Override
    public PsiElement setName(String name) throws IncorrectOperationException {
        PsiElement nameIdentifier = getNameIdentifier();
        return nameIdentifier != null
            ? CssPsiUtilCore.replaceToken(nameIdentifier, StringUtil.startsWith(name, "--") ? name : "--" + name)
            : this;
    }

    @Override
    public ItemPresentation getPresentation() {
        return new PostCssNamedItemPresentation(this, PostCssIconGroup.customselectors());
    }

    @Override
    public int getTextOffset() {
        PsiElement identifier = getNameIdentifier();
        return identifier != null ? identifier.getTextRange().getStartOffset() : super.getTextOffset();
    }

    @Override
    public void accept(PsiElementVisitor visitor) {
        if (visitor instanceof PostCssElementVisitor postCssElementVisitor) {
            postCssElementVisitor.visitPostCssCustomSelector(this);
        }
        else {
            visitor.visitElement(this);
        }
    }
}
