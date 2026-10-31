/*
 * PostCSS lexer: the consulo-css lexer plus the PostCSS tokens of JetBrains' postcss.flex
 * (@nest, @custom-selector, @custom-media, // comments, $simple-variables).
 *
 * Unlike CSS, "$" starts a simple variable and is not part of identifiers, and "&" glued to name characters is part of
 * the identifier ("&-item", ".in&tro", "[&d]"), like JetBrains' PostCssParser.addIdentOrAmpersandOrError() does.
 */
package org.intellij.plugins.postcss.lexer;

import consulo.css.lang.CssTokens;
import org.intellij.plugins.postcss.lexer.PostCssTokenTypes;
import consulo.language.ast.IElementType;
import consulo.language.lexer.LexerBase;

@SuppressWarnings({"ALL"})
@org.jspecify.annotations.NullUnmarked

%%

%public
%class _PostCssLexer
%extends LexerBase
%unicode
%function advanceImpl
%type IElementType

%state URL_BODY, URL_START

LineTerminator = \r|\n|\r\n
InputCharacter = [^\r\n]
WhiteSpace = [ \t]
AnySpace = {LineTerminator} | {WhiteSpace} | [\f]

EscapedCharacter = \\{InputCharacter}

TraditionalComment = ("/*"[^]{CommentContent})|"/*"
CommentContent = ([^"*"]*("*"+[^"*""/"])?)*("*"+"/")?

IdentifierPart = [[:jletter:]&&[^$]]? [[:jletterdigit:]&&[^$]]?
Identifier=("-"? {IdentifierPart}*)*

StringLiteral = \" ( \\\" | [^\"\n\r] )* \"
StringLiteral2 = \' ( \\\' | [^\'\n\r] )* \'
AnyStringLiteral = {StringLiteral} | {StringLiteral2}
NumberLiteral = [0-9]+ | [0-9]*\.[0-9]+
NumberLiteralWithSufixes = "-"? {NumberLiteral} ("in" | "cm" | "mm" | "pt" | "pc" | "px" | "em" | "ex" | "deg" | "%")?
HexNumberLiteral = "#" ([_0-9A-Fa-f])+

// test url part
nonascii      = [^\000-\177]
unicode       = \\{h}{1,6}(\r\n|[ \t\r\n\f])?
escape        = {unicode}|\\[^\r\n\f0-9a-fA-F]
h             = [0-9a-fA-F]

PostCssIdent = ("-"? [[:jletter:]&&[^$]] ([[:jletterdigit:]&&[^$]] | "-")*) | ("--" ([[:jletterdigit:]&&[^$]] | "-")*)
POST_CSS_SIMPLE_VARIABLE_TOKEN = "$"{PostCssIdent} | "$" "(" {PostCssIdent} ")"?
PostCssNameChar = [[:jletterdigit:]&&[^$]] | "-"
POST_CSS_AMPERSAND_IDENT = {PostCssNameChar}+ "&" ({PostCssNameChar} | "&")* | "&" ({PostCssNameChar} | "&")+

URL_PATTERN = ([!#$%&*-~]|{nonascii}|{escape})*
%%

// some idea from https://github.com/flyingsaucerproject/flyingsaucer/blob/master/flying-saucer-core/src/main/java/org/xhtmlrenderer/css/parser/Lexer.flex

<YYINITIAL>
{
    "{"                     { return CssTokens.LBRACE; }
    "}"                     { return CssTokens.RBRACE; }
    "["                     { return CssTokens.LBRACKET; }
    "]"                     { return CssTokens.RBRACKET; }
    "("                     { return CssTokens.LPAR; }
    ")"                     { return CssTokens.RPAR; }
    ":"                     { return CssTokens.COLON; }
    ";"                     { return CssTokens.SEMICOLON; }
    "::"                    { return CssTokens.COLONCOLON; }
    "="                     { return CssTokens.EQ; }
    ">>>"                   { return CssTokens.GT_GT_GT; }
    ">"                     { return CssTokens.GT; }
    "<"                     { return CssTokens.LT; }
    ","                     { return CssTokens.COMMA; }
    "*"                     { return CssTokens.ASTERISK; }
    "#"                     { return CssTokens.SHARP; }
    "~="                    { return CssTokens.TILDE_EQ; }
    "*="                    { return CssTokens.MUL_EQ; }
    "|="                    { return CssTokens.OR_EQ; }
    "|"                     { return CssTokens.PIPE; }
    "^="                    { return CssTokens.XOR_EQ; }
    "$="                    { return CssTokens.DOL_EQ; }
    "."                     { return CssTokens.DOT; }
    "+"                     { return CssTokens.PLUS; }
    "~"                     { return CssTokens.TILDE; }
    "&"                     { return CssTokens.AMPERSAND; }
    "%"                     { return CssTokens.PERC; }
    // PostCSS specific
    "//".*                  { return PostCssTokenTypes.POST_CSS_COMMENT; }
    "/"                     { return CssTokens.SLASH; }
    // PostCSS specific
    "@"[nN][eE][sS][tT]     { return PostCssTokenTypes.POST_CSS_NEST_SYM; }
    "@"[cC][uU][sS][tT][oO][mM]"-"[sS][eE][lL][eE][cC][tT][oO][rR] { return PostCssTokenTypes.POST_CSS_CUSTOM_SELECTOR_SYM; }
    "@"[cC][uU][sS][tT][oO][mM]"-"[mM][eE][dD][iI][aA] { return PostCssTokenTypes.POST_CSS_CUSTOM_MEDIA_SYM; }
    {POST_CSS_SIMPLE_VARIABLE_TOKEN} { return PostCssTokenTypes.POST_CSS_SIMPLE_VARIABLE_TOKEN; }
    {POST_CSS_AMPERSAND_IDENT} { return CssTokens.IDENTIFIER; }

    "@import"               { return CssTokens.IMPORT_KEYWORD;}
    "@page"                 { return CssTokens.PAGE_KEYWORD;}
    "@media"                { return CssTokens.MEDIA_KEYWORD;}
    "@charset"              { return CssTokens.CHARSET_KEYWORD;}
    "@namespace"            { return CssTokens.NAMESPACE_KEYWORD;}
    "@font-face"            { return CssTokens.FONT_FACE_KEYWORD;}
    "@keyframes"            { return CssTokens.KEYFRAMES_KEYWORD;}
    "@-webkit-keyframes"    { return CssTokens.KEYFRAMES_KEYWORD;}
    "@-moz-keyframes"       { return CssTokens.KEYFRAMES_KEYWORD;}
    "@-o-keyframes"         { return CssTokens.KEYFRAMES_KEYWORD;}
    "!"({TraditionalComment}+|{WhiteSpace}+)?"important"   { return CssTokens.IMPORTANT_KEYWORD;  }
    "@" "-"* [:jletter:] ([:jletterdigit:] | "-")* { return CssTokens.AT_KEYWORD; }

    "url("                  { yypushback(yylength()); yybegin(URL_START);}

    {NumberLiteralWithSufixes}  { return CssTokens.NUMBER; }

    // custom property name with a wildcard: "--*", "--font-*" (Tailwind @theme)
    "--" ([:jletterdigit:] | "-")* "*" { return CssTokens.IDENTIFIER; }

    {Identifier}            { return CssTokens.IDENTIFIER; }

    {AnyStringLiteral}      { return CssTokens.STRING; }

    {TraditionalComment}    { return CssTokens.BLOCK_COMMENT; }

    {AnySpace}+             { return CssTokens.WHITE_SPACE; }

    [^]                     { return CssTokens.BAD_CHARACTER; }
}

<URL_START>
{
    // it's 'url' always
    {Identifier}            { return CssTokens.IDENTIFIER; }

    "("                     { yybegin(URL_BODY); return CssTokens.LPAR; }

    [^]                     { return CssTokens.BAD_CHARACTER; }
}


<URL_BODY>
{
    {URL_PATTERN}           { return CssTokens.URL_TOKEN; }

    {AnyStringLiteral}      { return CssTokens.STRING; }

    ","                     { return CssTokens.COMMA; }

    ")"                     { yybegin(YYINITIAL); return CssTokens.RPAR; }

    {AnySpace}+             { return CssTokens.WHITE_SPACE; }

    [^]                     { return CssTokens.BAD_CHARACTER; }
}