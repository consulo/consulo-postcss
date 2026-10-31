package org.intellij.plugins.postcss;

import consulo.annotation.component.ExtensionImpl;
import consulo.language.ast.IElementType;
import consulo.xml.lexer.EmbeddedTokenTypesProvider;

@ExtensionImpl
public class PostCssEmbeddedTokenTypesProvider implements EmbeddedTokenTypesProvider {
    @Override
    public String getName() {
        return "postcss";
    }

    @Override
    public IElementType getElementType() {
        return PostCssElementTypes.POST_CSS_LAZY_STYLESHEET;
    }
}
