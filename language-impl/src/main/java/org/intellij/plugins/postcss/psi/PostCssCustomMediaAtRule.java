package org.intellij.plugins.postcss.psi;

import org.jspecify.annotations.Nullable;

public interface PostCssCustomMediaAtRule extends PostCssOneLineAtRule {
    @Nullable
    PostCssCustomMedia getCustomMedia();
}
