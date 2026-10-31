package org.intellij.plugins.postcss.psi.impl;

import consulo.css.lang.psi.stub.CssNamedStub;
import consulo.css.lang.psi.stub.CssNamedStubElement;
import consulo.css.lang.psi.stub.CssNamedStubElementType;
import consulo.css.lang.util.CssPsiUtilCore;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElement;
import consulo.language.util.IncorrectOperationException;
import consulo.navigation.ItemPresentation;
import consulo.postcss.icon.PostCssIconGroup;
import consulo.util.lang.StringUtil;
import org.intellij.plugins.postcss.psi.PostCssCustomMedia;

import java.util.Objects;

public class PostCssCustomMediaImpl extends CssNamedStubElement<CssNamedStub<PostCssCustomMedia>> implements PostCssCustomMedia {
    public PostCssCustomMediaImpl(CssNamedStub<PostCssCustomMedia> stub, CssNamedStubElementType<?> nodeType) {
        super(stub, nodeType);
    }

    public PostCssCustomMediaImpl(ASTNode node) {
        super(node);
    }

    @Override
    public PsiElement getNameIdentifier() {
        return Objects.requireNonNull(getFirstChild());
    }

    @Override
    public String getName() {
        CssNamedStub<PostCssCustomMedia> stub = getStub();
        if (stub != null) {
            return stub.getName();
        }
        String text = getNameIdentifier().getText();
        return StringUtil.startsWith(text, "--") ? text.substring(2) : "";
    }

    @Override
    public PsiElement setName(String name) throws IncorrectOperationException {
        return CssPsiUtilCore.replaceToken(getNameIdentifier(), StringUtil.startsWith(name, "--") ? name : "--" + name);
    }

    @Override
    public ItemPresentation getPresentation() {
        return new PostCssNamedItemPresentation(this, PostCssIconGroup.custommedia());
    }
}
