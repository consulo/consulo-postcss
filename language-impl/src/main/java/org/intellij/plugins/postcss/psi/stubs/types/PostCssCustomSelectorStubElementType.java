package org.intellij.plugins.postcss.psi.stubs.types;

import consulo.css.lang.psi.stub.CssNamedStub;
import consulo.css.lang.psi.stub.CssSimpleNamedStubElementType;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElement;
import consulo.language.psi.stub.IndexSink;
import org.intellij.plugins.postcss.PostCssLanguage;
import org.intellij.plugins.postcss.psi.PostCssCustomSelector;
import org.intellij.plugins.postcss.psi.impl.PostCssCustomSelectorImpl;
import org.intellij.plugins.postcss.psi.stubs.PostCssCustomSelectorIndex;

public class PostCssCustomSelectorStubElementType extends CssSimpleNamedStubElementType<PostCssCustomSelector> {
    public PostCssCustomSelectorStubElementType(String debugName) {
        super(debugName, PostCssLanguage.INSTANCE);
    }

    @Override
    public PsiElement createElement(ASTNode node) {
        return new PostCssCustomSelectorImpl(node);
    }

    @Override
    public PostCssCustomSelector createPsi(CssNamedStub<PostCssCustomSelector> stub) {
        return new PostCssCustomSelectorImpl(stub, this);
    }

    @Override
    public void indexStub(CssNamedStub<PostCssCustomSelector> stub, IndexSink sink) {
        sink.occurrence(PostCssCustomSelectorIndex.KEY, stub.getName());
    }
}
