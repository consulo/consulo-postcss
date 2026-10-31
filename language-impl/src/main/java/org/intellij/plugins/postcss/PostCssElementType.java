package org.intellij.plugins.postcss;

import consulo.language.ast.IElementType;

public class PostCssElementType extends IElementType {
    public PostCssElementType(String debugName) {
        super(debugName, PostCssLanguage.INSTANCE);
    }
}
