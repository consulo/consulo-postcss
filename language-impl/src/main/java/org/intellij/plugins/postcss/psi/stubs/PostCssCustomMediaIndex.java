package org.intellij.plugins.postcss.psi.stubs;

import consulo.annotation.component.ExtensionImpl;
import consulo.css.lang.util.CssUtil;
import consulo.language.psi.PsiElement;
import consulo.language.psi.scope.GlobalSearchScope;
import consulo.language.psi.stub.StringStubIndexExtension;
import consulo.language.psi.stub.StubIndex;
import consulo.language.psi.stub.StubIndexKey;
import org.intellij.plugins.postcss.psi.PostCssCustomMedia;
import org.intellij.plugins.postcss.psi.PostCssPsiUtil;

import java.util.Collection;

@ExtensionImpl
public class PostCssCustomMediaIndex extends StringStubIndexExtension<PostCssCustomMedia> {
    public static final StubIndexKey<String, PostCssCustomMedia> KEY = StubIndexKey.createIndexKey("postcss.custom.media");

    @Override
    public StubIndexKey<String, PostCssCustomMedia> getKey() {
        return KEY;
    }

    public static Collection<PostCssCustomMedia> getCustomMediaFeatures(String name, PsiElement context) {
        GlobalSearchScope scope = CssUtil.getCompletionAndResolvingScopeForElement(context);
        Collection<PostCssCustomMedia> indexed = StubIndex.getElements(KEY, name, context.getProject(), scope, PostCssCustomMedia.class);
        return PostCssPsiUtil.addEmbeddedDefinitions(indexed, context, PostCssCustomMedia.class, name);
    }
}
