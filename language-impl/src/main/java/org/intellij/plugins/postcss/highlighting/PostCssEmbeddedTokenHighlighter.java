package org.intellij.plugins.postcss.highlighting;

import consulo.annotation.component.ExtensionImpl;
import consulo.colorScheme.TextAttributesKey;
import consulo.language.ast.IElementType;
import consulo.util.collection.MultiMap;
import consulo.xml.editor.EmbeddedTokenHighlighter;
import consulo.xml.language.XMLLanguage;
import org.intellij.plugins.postcss.lexer.PostCssTokenTypes;

/**
 * JetBrains registers PostCssSyntaxHighlighter as the embedded token highlighter. The CSS tokens of an embedded PostCSS
 * stylesheet are highlighted by consulo-css' embedded highlighter, so only the PostCSS tokens are mapped here.
 */
@ExtensionImpl
public class PostCssEmbeddedTokenHighlighter implements EmbeddedTokenHighlighter {
    @Override
    public MultiMap<IElementType, TextAttributesKey> getEmbeddedTokenAttributes(XMLLanguage language) {
        PostCssSyntaxHighlighter highlighter = new PostCssSyntaxHighlighter();
        MultiMap<IElementType, TextAttributesKey> result = MultiMap.createLinked();
        IElementType[] postCssTokens = {
            PostCssTokenTypes.POST_CSS_NEST_SYM,
            PostCssTokenTypes.POST_CSS_CUSTOM_SELECTOR_SYM,
            PostCssTokenTypes.POST_CSS_CUSTOM_MEDIA_SYM,
            PostCssTokenTypes.POST_CSS_COMMENT,
            PostCssTokenTypes.POST_CSS_SIMPLE_VARIABLE_TOKEN
        };
        for (IElementType type : postCssTokens) {
            for (TextAttributesKey key : highlighter.getTokenHighlights(type)) {
                result.putValue(type, key);
            }
        }
        return result;
    }
}
