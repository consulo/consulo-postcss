package org.intellij.plugins.postcss.psi;

import consulo.xstylesheet.psi.XStyleSheetSelectorList;
import org.jspecify.annotations.Nullable;

public interface PostCssCustomSelectorAtRule extends PostCssOneLineAtRule {
    @Nullable
    PostCssCustomSelector getCustomSelector();

    @Nullable
    XStyleSheetSelectorList getSelectorList();
}
