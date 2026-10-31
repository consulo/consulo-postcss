package org.intellij.plugins.postcss.highlighting;

import consulo.annotation.component.ExtensionImpl;
import consulo.colorScheme.TextAttributesKey;
import consulo.colorScheme.setting.AttributesDescriptor;
import consulo.language.editor.colorScheme.setting.ColorSettingsPage;
import consulo.language.editor.highlight.SyntaxHighlighter;
import consulo.localize.LocalizeValue;
import consulo.postcss.localize.PostCssLocalize;
import org.jspecify.annotations.Nullable;

import java.util.Map;

@ExtensionImpl
public class PostCssColorsPage implements ColorSettingsPage {
    private static final Map<String, TextAttributesKey> ADDITIONAL_ATTRIBUTES_KEY_MAP = Map.of(
        "tag", PostCssSyntaxHighlighter.TAG_NAME,
        "class", PostCssSyntaxHighlighter.CLASS_NAME,
        "attr", PostCssSyntaxHighlighter.ATTRIBUTE_NAME
    );
    private static final String DEMO_TEXT = """
    @import "manual.css";

    @font-face {
      font-family: DroidSans;
      src: url(DroidSans.ttf);
      unicode-range: U+000-5FF, U+1e00-1fff, U+2000-2300;
    }
    
    :root {
      --primary-color: #FFA500;
    }

    @media (500px < width <= 1200px) and (height >= 400px) {
      color: rgb(255, 0, 0);
    }
    
    <tag>h2</tag>.<class>special-title</class>:lang(en) {
      color: blue; /* comment */

      @nest #hero &, &:hover {
        color: var(--primary-color, red);
      }
    }

    <tag>a</tag>[<attr>type</attr>$=".pdf"]:after {
      content: '(' url(pdf.svg) attr(data-size) ')';
    }

    <tag>div</tag> > <tag>p</tag>,
    <tag>p</tag> ~ <tag>ul</tag>,
    <tag>p</tag> + <tag>blockquote</tag> {
      width: 80% !important;
    }
    
    * {
      box-sizing: border-box;
    }

    !""";

    private static final AttributesDescriptor[] ATTRS = new AttributesDescriptor[]{
        new AttributesDescriptor(PostCssLocalize.cssBadCharacter(), PostCssSyntaxHighlighter.BAD_CHARACTER),
        new AttributesDescriptor(PostCssLocalize.cssBraces(), PostCssSyntaxHighlighter.BRACES),
        new AttributesDescriptor(PostCssLocalize.cssBrackets(), PostCssSyntaxHighlighter.BRACKETS),
        new AttributesDescriptor(PostCssLocalize.cssColon(), PostCssSyntaxHighlighter.COLON),
        new AttributesDescriptor(PostCssLocalize.cssColor(), PostCssSyntaxHighlighter.COLOR),
        new AttributesDescriptor(PostCssLocalize.cssComma(), PostCssSyntaxHighlighter.COMMA),
        new AttributesDescriptor(PostCssLocalize.cssComment(), PostCssSyntaxHighlighter.COMMENT),
        new AttributesDescriptor(PostCssLocalize.cssDot(), PostCssSyntaxHighlighter.DOT),
        new AttributesDescriptor(PostCssLocalize.cssFunction(), PostCssSyntaxHighlighter.FUNCTION),
        new AttributesDescriptor(PostCssLocalize.cssIdentifier(), PostCssSyntaxHighlighter.IDENTIFIER),
        new AttributesDescriptor(PostCssLocalize.cssIdSelector(), PostCssSyntaxHighlighter.ID_SELECTOR),
        new AttributesDescriptor(PostCssLocalize.cssClassName(), PostCssSyntaxHighlighter.CLASS_NAME),
        new AttributesDescriptor(PostCssLocalize.cssAttributeName(), PostCssSyntaxHighlighter.ATTRIBUTE_NAME),
        new AttributesDescriptor(PostCssLocalize.cssImportant(), PostCssSyntaxHighlighter.IMPORTANT),
        new AttributesDescriptor(PostCssLocalize.cssKeyword(), PostCssSyntaxHighlighter.KEYWORD),
        new AttributesDescriptor(PostCssLocalize.cssNumber(), PostCssSyntaxHighlighter.NUMBER),
        new AttributesDescriptor(PostCssLocalize.postcssOperators(), PostCssSyntaxHighlighter.OPERATORS),
        new AttributesDescriptor(PostCssLocalize.cssParenthesis(), PostCssSyntaxHighlighter.PARENTHESES),
        new AttributesDescriptor(PostCssLocalize.cssPropertyName(), PostCssSyntaxHighlighter.PROPERTY_NAME),
        new AttributesDescriptor(PostCssLocalize.cssPropertyValue(), PostCssSyntaxHighlighter.PROPERTY_VALUE),
        new AttributesDescriptor(PostCssLocalize.cssUnit(), PostCssSyntaxHighlighter.UNIT),
        new AttributesDescriptor(PostCssLocalize.cssPseudoSelector(), PostCssSyntaxHighlighter.PSEUDO),
        new AttributesDescriptor(PostCssLocalize.cssSemicolon(), PostCssSyntaxHighlighter.SEMICOLON),
        new AttributesDescriptor(PostCssLocalize.cssString(), PostCssSyntaxHighlighter.STRING),
        new AttributesDescriptor(PostCssLocalize.cssTagName(), PostCssSyntaxHighlighter.TAG_NAME),
        new AttributesDescriptor(PostCssLocalize.cssUnicodeRange(), PostCssSyntaxHighlighter.UNICODE_RANGE),
        new AttributesDescriptor(PostCssLocalize.cssUrl(), PostCssSyntaxHighlighter.URL),
        new AttributesDescriptor(PostCssLocalize.postcssAmpersand(), PostCssSyntaxHighlighter.AMPERSAND),
    };

    @Override
    public @Nullable Map<String, TextAttributesKey> getAdditionalHighlightingTagToDescriptorMap() {
        return ADDITIONAL_ATTRIBUTES_KEY_MAP;
    }

    @Override
    public LocalizeValue getDisplayName() {
        return PostCssLocalize.colorSettingsPostcssName();
    }

    @Override
    public AttributesDescriptor[] getAttributeDescriptors() {
        return ATTRS;
    }

    @Override
    public SyntaxHighlighter getHighlighter() {
        return new PostCssSyntaxHighlighter();
    }

    @Override
    public String getDemoText() {
        return DEMO_TEXT;
    }
}
