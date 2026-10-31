package org.intellij.plugins.postcss.psi.stubs;

import consulo.annotation.component.ExtensionImpl;
import consulo.css.lang.util.CssUtil;
import consulo.language.psi.PsiElement;
import consulo.language.psi.scope.GlobalSearchScope;
import consulo.language.psi.stub.StringStubIndexExtension;
import consulo.language.psi.stub.StubIndex;
import consulo.language.psi.stub.StubIndexKey;
import org.intellij.plugins.postcss.psi.PostCssCustomSelector;
import org.intellij.plugins.postcss.psi.PostCssPsiUtil;

import java.util.Collection;

@ExtensionImpl
public class PostCssCustomSelectorIndex extends StringStubIndexExtension<PostCssCustomSelector> {
    public static final StubIndexKey<String, PostCssCustomSelector> KEY = StubIndexKey.createIndexKey("postcss.custom.selector");

    @Override
    public StubIndexKey<String, PostCssCustomSelector> getKey() {
        return KEY;
    }

    public static Collection<PostCssCustomSelector> getCustomSelectors(String name, PsiElement context) {
        GlobalSearchScope scope = CssUtil.getCompletionAndResolvingScopeForElement(context);
        Collection<PostCssCustomSelector> indexed = StubIndex.getElements(KEY, name, context.getProject(), scope, PostCssCustomSelector.class);
        return PostCssPsiUtil.addEmbeddedDefinitions(indexed, context, PostCssCustomSelector.class, name);
    }
}
