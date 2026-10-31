package org.intellij.plugins.postcss.highlighting;

import consulo.colorScheme.TextAttributesKey;
import consulo.css.lang.CssTokens;
import consulo.language.ast.IElementType;
import consulo.language.ast.TokenSet;
import consulo.codeEditor.DefaultLanguageHighlighterColors;
import consulo.language.editor.highlight.SyntaxHighlighterBase;
import consulo.language.lexer.Lexer;
import consulo.colorScheme.StandardTextAttributesKeys;
import consulo.xstylesheet.highlight.XStyleSheetColors;
import org.intellij.plugins.postcss.lexer.PostCssLexer;
import org.intellij.plugins.postcss.lexer.PostCssTokenTypes;

import java.util.HashMap;
import java.util.Map;

import static consulo.colorScheme.TextAttributesKey.createTextAttributesKey;

/**
 * JetBrains' keys fall back to the closed CssHighlighter keys; here they fall back to {@link XStyleSheetColors}
 * or to the default language colors. The context-sensitive PostCssHighlightingLexer (based on the closed CssHighlighterLexer)
 * is replaced by {@link PostCssLexer}; property, tag, class and id names are colored by the stylesheet annotator.
 */
public class PostCssSyntaxHighlighter extends SyntaxHighlighterBase {
    private static final Map<IElementType, TextAttributesKey> mapping;

    public static final TextAttributesKey KEYWORD = createTextAttributesKey("POST_CSS_KEYWORD", XStyleSheetColors.KEYWORD);
    public static final TextAttributesKey IDENTIFIER = createTextAttributesKey("POST_CSS_IDENT", DefaultLanguageHighlighterColors.IDENTIFIER);
    public static final TextAttributesKey STRING = createTextAttributesKey("POST_CSS_STRING", XStyleSheetColors.STRING);
    public static final TextAttributesKey IMPORTANT = createTextAttributesKey("POST_CSS_IMPORTANT", XStyleSheetColors.KEYWORD);
    public static final TextAttributesKey PROPERTY_NAME = createTextAttributesKey("POST_CSS_PROPERTY_NAME", XStyleSheetColors.PROPERTY_NAME);
    public static final TextAttributesKey PROPERTY_VALUE =
        createTextAttributesKey("POST_CSS_PROPERTY_VALUE", DefaultLanguageHighlighterColors.IDENTIFIER);
    public static final TextAttributesKey UNIT =
        createTextAttributesKey("POST_CSS_UNIT", XStyleSheetColors.NUMBER);
    public static final TextAttributesKey FUNCTION = createTextAttributesKey("POST_CSS_FUNCTION", DefaultLanguageHighlighterColors.FUNCTION_CALL);
    public static final TextAttributesKey URL = createTextAttributesKey("POST_CSS_URL", XStyleSheetColors.STRING);
    public static final TextAttributesKey NUMBER = createTextAttributesKey("POST_CSS_NUMBER", XStyleSheetColors.NUMBER);
    public static final TextAttributesKey COLOR = createTextAttributesKey("POST_CSS_COLOR", XStyleSheetColors.NUMBER);
    public static final TextAttributesKey PSEUDO = createTextAttributesKey("POST_CSS_PSEUDO", XStyleSheetColors.PSEUDO_NAME);
    public static final TextAttributesKey COMMENT = createTextAttributesKey("POST_CSS_COMMENT", XStyleSheetColors.BLOCK_COMMENT);
    public static final TextAttributesKey TAG_NAME = createTextAttributesKey("POST_CSS_TAG_NAME", XStyleSheetColors.SELECTOR_ELEMENT_NAME);
    public static final TextAttributesKey ID_SELECTOR = createTextAttributesKey("POST_CSS_ID_SELECTOR", XStyleSheetColors.SELECTOR_ID_NAME);
    public static final TextAttributesKey CLASS_NAME = createTextAttributesKey("POST_CSS_CLASS_NAME", XStyleSheetColors.SELECTOR_CLASS_NAME);
    public static final TextAttributesKey ATTRIBUTE_NAME = createTextAttributesKey("POST_CSS_ATTRIBUTE_NAME", XStyleSheetColors.ATTRIBUTE_NAME);
    public static final TextAttributesKey UNICODE_RANGE = createTextAttributesKey("POST_CSS_UNICODE_RANGE", XStyleSheetColors.NUMBER);
    public static final TextAttributesKey PARENTHESES = createTextAttributesKey("POST_CSS_PARENTHESES", DefaultLanguageHighlighterColors.PARENTHESES);
    public static final TextAttributesKey BRACKETS = createTextAttributesKey("POST_CSS_BRACKETS", DefaultLanguageHighlighterColors.BRACKETS);
    public static final TextAttributesKey BRACES = createTextAttributesKey("POST_CSS_BRACES", DefaultLanguageHighlighterColors.BRACES);
    public static final TextAttributesKey DOT = createTextAttributesKey("POST_CSS_DOT", DefaultLanguageHighlighterColors.DOT);
    public static final TextAttributesKey SEMICOLON = createTextAttributesKey("POST_CSS_SEMICOLON", DefaultLanguageHighlighterColors.SEMICOLON);
    public static final TextAttributesKey COLON = createTextAttributesKey("POST_CSS_COLON", DefaultLanguageHighlighterColors.OPERATION_SIGN);
    public static final TextAttributesKey COMMA = createTextAttributesKey("POST_CSS_COMMA", DefaultLanguageHighlighterColors.COMMA);
    public static final TextAttributesKey OPERATORS = createTextAttributesKey("POST_CSS_OPERATORS", DefaultLanguageHighlighterColors.OPERATION_SIGN);
    public static final TextAttributesKey BAD_CHARACTER = createTextAttributesKey("POST_CSS_BAD_CHARACTER", StandardTextAttributesKeys.BAD_CHARACTER);
    public static final TextAttributesKey AMPERSAND = createTextAttributesKey("POST_CSS_AMPERSAND", XStyleSheetColors.KEYWORD);

    // JetBrains: CssElementTypes.OPERATORS
    private static final TokenSet OPERATOR_TOKENS = TokenSet.create(
        CssTokens.PLUS, CssTokens.GT, CssTokens.GT_GT_GT, CssTokens.LT, CssTokens.TILDE, CssTokens.ASTERISK, CssTokens.EQ,
        CssTokens.TILDE_EQ, CssTokens.MUL_EQ, CssTokens.OR_EQ, CssTokens.XOR_EQ, CssTokens.DOL_EQ, CssTokens.PIPE, CssTokens.SLASH,
        CssTokens.PERC
    );

    // JetBrains: CSS_KEYWORD (at-rule keywords)
    private static final TokenSet CSS_KEYWORDS = TokenSet.create(
        CssTokens.AT_KEYWORD, CssTokens.MEDIA_KEYWORD, CssTokens.IMPORT_KEYWORD, CssTokens.CHARSET_KEYWORD, CssTokens.NAMESPACE_KEYWORD,
        CssTokens.FONT_FACE_KEYWORD, CssTokens.KEYFRAMES_KEYWORD, CssTokens.PAGE_KEYWORD
    );

    static {
        mapping = new HashMap<>();
        mapping.put(CssTokens.SELECTOR_ID, ID_SELECTOR);
        mapping.put(CssTokens.SELECTOR_CLASS, CLASS_NAME);
        mapping.put(CssTokens.IDENTIFIER, IDENTIFIER);
        mapping.put(CssTokens.STRING, STRING);
        mapping.put(CssTokens.NUMBER, NUMBER);
        mapping.put(CssTokens.IMPORTANT_KEYWORD, IMPORTANT);
        mapping.put(CssTokens.URL_TOKEN, URL);
        mapping.put(CssTokens.LPAR, PARENTHESES);
        mapping.put(CssTokens.RPAR, PARENTHESES);
        mapping.put(CssTokens.LBRACE, BRACES);
        mapping.put(CssTokens.RBRACE, BRACES);
        mapping.put(CssTokens.LBRACKET, BRACKETS);
        mapping.put(CssTokens.RBRACKET, BRACKETS);
        mapping.put(CssTokens.DOT, DOT);
        mapping.put(CssTokens.COLON, COLON);
        mapping.put(CssTokens.COLONCOLON, COLON);
        mapping.put(CssTokens.COMMA, COMMA);
        mapping.put(CssTokens.SEMICOLON, SEMICOLON);
        mapping.put(CssTokens.BAD_CHARACTER, BAD_CHARACTER);
        mapping.put(PostCssTokenTypes.AMPERSAND, AMPERSAND);
        for (IElementType type : CSS_KEYWORDS.getTypes()) {
            mapping.put(type, KEYWORD);
        }
        for (IElementType type : PostCssTokenTypes.POST_CSS_COMMENTS.getTypes()) {
            mapping.put(type, COMMENT);
        }
        for (IElementType type : PostCssTokenTypes.KEYWORDS.getTypes()) {
            mapping.put(type, KEYWORD);
        }
        for (IElementType type : PostCssTokenTypes.IDENTIFIERS.getTypes()) {
            mapping.put(type, IDENTIFIER);
        }
        for (IElementType type : OPERATOR_TOKENS.getTypes()) {
            mapping.put(type, OPERATORS);
        }
    }

    @Override
    public Lexer getHighlightingLexer() {
        return new PostCssLexer();
    }

    @Override
    public TextAttributesKey[] getTokenHighlights(IElementType tokenType) {
        return pack(mapping.get(tokenType));
    }
}
