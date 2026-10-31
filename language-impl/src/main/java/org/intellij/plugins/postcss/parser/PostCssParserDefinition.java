package org.intellij.plugins.postcss.parser;

import consulo.annotation.component.ExtensionImpl;
import consulo.css.lang.CssTokenSets;
import consulo.language.Language;
import consulo.language.ast.IFileElementType;
import consulo.language.ast.TokenSet;
import consulo.language.file.FileViewProvider;
import consulo.language.lexer.Lexer;
import consulo.language.parser.ParserDefinition;
import consulo.language.parser.PsiParser;
import consulo.language.psi.PsiFile;
import consulo.language.version.LanguageVersion;
import org.intellij.plugins.postcss.PostCssElementTypes;
import org.intellij.plugins.postcss.PostCssLanguage;
import org.intellij.plugins.postcss.lexer.PostCssLexer;
import org.intellij.plugins.postcss.lexer.PostCssTokenTypes;
import org.intellij.plugins.postcss.psi.impl.PostCssFileImpl;

@ExtensionImpl
public final class PostCssParserDefinition implements ParserDefinition {
    @Override
    public Language getLanguage() {
        return PostCssLanguage.INSTANCE;
    }

    @Override
    public Lexer createLexer(LanguageVersion languageVersion) {
        return new PostCssLexer();
    }

    @Override
    public PsiParser createParser(LanguageVersion languageVersion) {
        return new PostCssParser();
    }

    @Override
    public IFileElementType getFileNodeType() {
        return PostCssElementTypes.POST_CSS_FILE;
    }

    @Override
    public TokenSet getWhitespaceTokens(LanguageVersion languageVersion) {
        return CssTokenSets.WHITE_SPACES;
    }

    @Override
    public TokenSet getCommentTokens(LanguageVersion languageVersion) {
        return PostCssTokenTypes.POST_CSS_COMMENTS;
    }

    @Override
    public TokenSet getStringLiteralElements(LanguageVersion languageVersion) {
        return CssTokenSets.STRINGS;
    }

    @Override
    public PsiFile createFile(FileViewProvider viewProvider) {
        return new PostCssFileImpl(viewProvider);
    }
}
