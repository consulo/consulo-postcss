package org.intellij.plugins.postcss.psi.stubs.types;

import consulo.css.lang.psi.stub.CssNamedStub;
import consulo.css.lang.psi.stub.CssSimpleNamedStubElementType;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElement;
import consulo.language.psi.stub.IndexSink;
import org.intellij.plugins.postcss.PostCssLanguage;
import org.intellij.plugins.postcss.psi.PostCssCustomMedia;
import org.intellij.plugins.postcss.psi.impl.PostCssCustomMediaImpl;
import org.intellij.plugins.postcss.psi.stubs.PostCssCustomMediaIndex;

public class PostCssCustomMediaStubElementType extends CssSimpleNamedStubElementType<PostCssCustomMedia> {
    public PostCssCustomMediaStubElementType(String debugName) {
        super(debugName, PostCssLanguage.INSTANCE);
    }

    @Override
    public PsiElement createElement(ASTNode node) {
        return new PostCssCustomMediaImpl(node);
    }

    @Override
    public PostCssCustomMedia createPsi(CssNamedStub<PostCssCustomMedia> stub) {
        return new PostCssCustomMediaImpl(stub, this);
    }

    @Override
    public void indexStub(CssNamedStub<PostCssCustomMedia> stub, IndexSink sink) {
        sink.occurrence(PostCssCustomMediaIndex.KEY, stub.getName());
    }
}
