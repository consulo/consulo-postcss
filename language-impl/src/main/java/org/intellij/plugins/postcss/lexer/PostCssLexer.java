package org.intellij.plugins.postcss.lexer;

import consulo.css.lang.CssTokenSets;
import consulo.css.lang.CssTokens;
import consulo.language.ast.TokenSet;
import consulo.language.lexer.MergingLexerAdapter;

public class PostCssLexer extends MergingLexerAdapter {
    private static final TokenSet TOKEN_SET = TokenSet.orSet(TokenSet.create(CssTokens.STRING), CssTokenSets.COMMENTS);

    public PostCssLexer() {
        super(new _PostCssLexer(), TOKEN_SET);
    }
}
