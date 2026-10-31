package org.intellij.plugins.postcss.lexer;

import consulo.css.lang.CssTokenSets;
import consulo.css.lang.CssTokens;
import consulo.language.ast.IElementType;
import consulo.language.ast.TokenSet;
import org.intellij.plugins.postcss.PostCssCommentElementType;
import org.intellij.plugins.postcss.PostCssElementType;

public interface PostCssTokenTypes {
    // "&" and "#" are CSS tokens in consulo-css
    IElementType AMPERSAND = CssTokens.AMPERSAND;
    IElementType HASH_SIGN = CssTokens.SHARP;
    IElementType POST_CSS_NEST_SYM = new PostCssElementType("POST_CSS_NEST_SYM");
    IElementType POST_CSS_CUSTOM_SELECTOR_SYM = new PostCssElementType("POST_CSS_CUSTOM_SELECTOR_SYM");
    IElementType POST_CSS_CUSTOM_MEDIA_SYM = new PostCssElementType("POST_CSS_CUSTOM_MEDIA_SYM");
    IElementType POST_CSS_COMMENT = new PostCssCommentElementType("POST_CSS_LINE_COMMENT");
    IElementType POST_CSS_SIMPLE_VARIABLE_TOKEN = new PostCssElementType("POST_CSS_SIMPLE_VARIABLE_TOKEN");

    TokenSet KEYWORDS = TokenSet.create(POST_CSS_NEST_SYM, POST_CSS_CUSTOM_SELECTOR_SYM, POST_CSS_CUSTOM_MEDIA_SYM);
    TokenSet IDENTIFIERS = TokenSet.create(HASH_SIGN);
    TokenSet POST_CSS_COMMENTS = TokenSet.orSet(CssTokenSets.COMMENTS, TokenSet.create(POST_CSS_COMMENT));
}
