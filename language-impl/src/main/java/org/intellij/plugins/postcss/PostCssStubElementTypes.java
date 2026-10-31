package org.intellij.plugins.postcss;

import org.intellij.plugins.postcss.psi.stubs.types.PostCssCustomMediaStubElementType;
import org.intellij.plugins.postcss.psi.stubs.types.PostCssCustomSelectorStubElementType;

public interface PostCssStubElementTypes {
    PostCssCustomSelectorStubElementType POST_CSS_CUSTOM_SELECTOR = new PostCssCustomSelectorStubElementType("POST_CSS_CUSTOM_SELECTOR");
    PostCssCustomMediaStubElementType POST_CSS_CUSTOM_MEDIA = new PostCssCustomMediaStubElementType("POST_CSS_CUSTOM_MEDIA");
}
