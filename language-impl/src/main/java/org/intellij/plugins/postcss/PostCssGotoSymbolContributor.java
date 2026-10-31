package org.intellij.plugins.postcss;

import consulo.annotation.component.ExtensionImpl;
import consulo.application.util.function.Processor;
import consulo.content.scope.SearchScope;
import consulo.ide.navigation.GotoSymbolContributor;
import consulo.language.psi.scope.GlobalSearchScope;
import consulo.language.psi.search.FindSymbolParameters;
import consulo.language.psi.stub.IdFilter;
import consulo.language.psi.stub.StubIndex;
import consulo.navigation.NavigationItem;
import consulo.util.lang.StringUtil;
import org.intellij.plugins.postcss.psi.PostCssCustomMedia;
import org.intellij.plugins.postcss.psi.PostCssCustomSelector;
import org.intellij.plugins.postcss.psi.stubs.PostCssCustomMediaIndex;
import org.intellij.plugins.postcss.psi.stubs.PostCssCustomSelectorIndex;
import org.jspecify.annotations.Nullable;

@ExtensionImpl
public class PostCssGotoSymbolContributor implements GotoSymbolContributor {
    @Override
    public void processNames(Processor<String> processor, SearchScope scope, @Nullable IdFilter filter) {
        if (!(scope instanceof GlobalSearchScope globalScope)) {
            return;
        }
        StubIndex.getInstance().processAllKeys(
            PostCssCustomSelectorIndex.KEY,
            s -> processor.process(s) && processor.process("--" + s) && processor.process(":--" + s),
            globalScope,
            filter
        );
        StubIndex.getInstance().processAllKeys(
            PostCssCustomMediaIndex.KEY,
            s -> processor.process(s) && processor.process("--" + s),
            globalScope,
            filter
        );
    }

    @Override
    public void processElementsWithName(String name, Processor<NavigationItem> processor, FindSymbolParameters parameters) {
        if (StringUtil.startsWith(name, ":--")) {
            StubIndex.getInstance().processElements(PostCssCustomSelectorIndex.KEY, name.substring(3), parameters.getProject(),
                parameters.getSearchScope(), PostCssCustomSelector.class, element -> !(element instanceof NavigationItem item) || processor.process(item));
        }
        else if (StringUtil.startsWith(name, "--")) {
            StubIndex.getInstance().processElements(PostCssCustomSelectorIndex.KEY, name.substring(2), parameters.getProject(),
                parameters.getSearchScope(), PostCssCustomSelector.class, element -> !(element instanceof NavigationItem item) || processor.process(item));
            StubIndex.getInstance().processElements(PostCssCustomMediaIndex.KEY, name.substring(2), parameters.getProject(),
                parameters.getSearchScope(), PostCssCustomMedia.class, element -> !(element instanceof NavigationItem item) || processor.process(item));
        }
        else {
            StubIndex.getInstance().processElements(PostCssCustomSelectorIndex.KEY, name, parameters.getProject(),
                parameters.getSearchScope(), PostCssCustomSelector.class, element -> !(element instanceof NavigationItem item) || processor.process(item));
            StubIndex.getInstance().processElements(PostCssCustomMediaIndex.KEY, name, parameters.getProject(),
                parameters.getSearchScope(), PostCssCustomMedia.class, element -> !(element instanceof NavigationItem item) || processor.process(item));
        }
    }
}
