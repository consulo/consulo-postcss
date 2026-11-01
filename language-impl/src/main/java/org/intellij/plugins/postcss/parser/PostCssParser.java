/*
 * Copyright 2013-2026 consulo.io
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.intellij.plugins.postcss.parser;

import consulo.css.lang.parser.CssParser;
import consulo.css.localize.CssLocalize;
import consulo.language.ast.IElementType;
import consulo.language.parser.PsiBuilder;
import consulo.language.parser.WhitespacesBinders;
import consulo.util.lang.StringUtil;
import org.intellij.plugins.postcss.PostCssElementTypes;
import org.intellij.plugins.postcss.PostCssStubElementTypes;
import consulo.postcss.localize.PostCssLocalize;
import org.intellij.plugins.postcss.lexer.PostCssTokenTypes;
import org.jspecify.annotations.Nullable;

/**
 * The PostCSS parser on top of the consulo-css parser.
 * <p>
 * The PostCSS constructs are parsed through the {@link CssParser} hooks. Standard CSS nesting ({@code &}, nested
 * rules, relative selectors) and media ranges are handled by {@link CssParser} itself, which also decides between a
 * ruleset and a declaration.
 */
public final class PostCssParser extends CssParser {
    @Override
    protected boolean parseRootItem(PsiBuilder builder) {
        return parseCustomSelectorAtRule(builder)
            || parseCustomMediaAtRule(builder)
            || parseAtRuleNesting(builder)
            || parseVariableDeclaration(builder)
            || super.parseRootItem(builder);
    }

    @Override
    protected boolean parseBlockItem(PsiBuilder builder) {
        // Nesting
        if (parseCustomMediaAtRule(builder) || parseAtRuleNesting(builder) || parseCustomSelectorAtRule(builder)) {
            return true;
        }
        return super.parseBlockItem(builder);
    }

    @Override
    protected boolean parseSimpleSelector(PsiBuilder builder) {
        if (builder.getTokenType() == PostCssTokenTypes.POST_CSS_SIMPLE_VARIABLE_TOKEN) {
            PsiBuilder.Marker simpleSelector = builder.mark();
            parseSimpleVariable(builder);
            simpleSelector.done(SIMPLE_SELECTOR);
            return true;
        }

        // "&" glued to names is part of the identifier, done by _PostCssLexer

        return super.parseSimpleSelector(builder);
    }

    // declarations are accepted in at-rule blocks
    @Override
    protected boolean isDeclarationAllowedInMediaBlock() {
        return true;
    }

    private boolean parseVariableDeclaration(PsiBuilder builder) {
        if (builder.getTokenType() != PostCssTokenTypes.POST_CSS_SIMPLE_VARIABLE_TOKEN || builder.lookAhead(1) != COLON) {
            return false;
        }

        PsiBuilder.Marker variableDeclaration = builder.mark();
        parseSimpleVariable(builder);
        expect(builder, COLON, CssLocalize.expectedColon());
        // the value ends where the next variable declaration starts
        if (builder.getTokenType() == SEMICOLON || builder.eof() || isDialectPropertyValueEnd(builder)) {
            builder.error(PostCssLocalize.parsingErrorTermExpected());
        }
        else {
            parsePropertyValue(builder);
        }
        expect(builder, SEMICOLON, CssLocalize.expectedSemicolon());
        variableDeclaration.done(PostCssElementTypes.POST_CSS_SIMPLE_VARIABLE_DECLARATION);
        return true;
    }

    @Override
    protected boolean isDialectPropertyValueEnd(PsiBuilder builder) {
        return builder.getTokenType() == PostCssTokenTypes.POST_CSS_SIMPLE_VARIABLE_TOKEN && builder.lookAhead(1) == COLON;
    }

    void parseSimpleVariable(PsiBuilder builder) {
        assert builder.getTokenType() == PostCssTokenTypes.POST_CSS_SIMPLE_VARIABLE_TOKEN;
        PsiBuilder.Marker term = builder.mark();
        builder.advanceLexer();
        term.done(PostCssElementTypes.POST_CSS_SIMPLE_VARIABLE);
    }

    @Override
    protected void parsePropertyName(PsiBuilder builder) {
        if (builder.getTokenType() == IDENTIFIER && builder.rawLookup(1) == PostCssTokenTypes.POST_CSS_SIMPLE_VARIABLE_TOKEN) {
            builder.advanceLexer();
            parseSimpleVariable(builder);
        }
        else {
            super.parsePropertyName(builder);
        }
    }

    @Override
    protected boolean parseDialectPropertyValuePart(PsiBuilder builder) {
        // "-" is lexed as an identifier by the consulo-css lexer
        boolean minus = builder.getTokenType() == IDENTIFIER
            && StringUtil.equals(builder.getTokenSequence(), "-")
            && builder.lookAhead(1) == PostCssTokenTypes.POST_CSS_SIMPLE_VARIABLE_TOKEN;
        if (minus || builder.getTokenType() == PostCssTokenTypes.POST_CSS_SIMPLE_VARIABLE_TOKEN) {
            PsiBuilder.Marker term = builder.mark();
            if (minus) {
                builder.advanceLexer();
            }
            parseSimpleVariable(builder);
            term.done(PROPERTY_VALUE_PART);
            return true;
        }
        return super.parseDialectPropertyValuePart(builder);
    }

    // the same terms are allowed in function arguments
    @Override
    protected boolean parseDialectParameterPart(PsiBuilder builder) {
        boolean minus = builder.getTokenType() == IDENTIFIER
            && StringUtil.equals(builder.getTokenSequence(), "-")
            && builder.lookAhead(1) == PostCssTokenTypes.POST_CSS_SIMPLE_VARIABLE_TOKEN;
        if (minus || builder.getTokenType() == PostCssTokenTypes.POST_CSS_SIMPLE_VARIABLE_TOKEN) {
            if (minus) {
                builder.advanceLexer();
            }
            parseSimpleVariable(builder);
            return true;
        }
        return super.parseDialectParameterPart(builder);
    }

    private boolean parseCustomMediaAtRule(PsiBuilder builder) {
        if (builder.getTokenType() != PostCssTokenTypes.POST_CSS_CUSTOM_MEDIA_SYM) {
            return false;
        }
        PsiBuilder.Marker customMediaAtRule = builder.mark();
        builder.advanceLexer();
        if (builder.getTokenType() == IDENTIFIER) {
            PsiBuilder.Marker customMedia = builder.mark();
            builder.advanceLexer();
            customMedia.done(PostCssStubElementTypes.POST_CSS_CUSTOM_MEDIA);
        }
        else {
            PsiBuilder.Marker identifierError = builder.mark();
            identifierError.setCustomEdgeTokenBinders(WhitespacesBinders.GREEDY_LEFT_BINDER, null);
            identifierError.error(CssLocalize.expectedIdentifier());
        }
        parseMediaQueryList(builder);
        if (builder.getTokenType() != RBRACE) {
            addSemicolonOrError(builder);
        }
        customMediaAtRule.done(PostCssElementTypes.POST_CSS_CUSTOM_MEDIA_RULE);
        return true;
    }

    private boolean parseCustomSelectorAtRule(PsiBuilder builder) {
        if (builder.getTokenType() != PostCssTokenTypes.POST_CSS_CUSTOM_SELECTOR_SYM) {
            return false;
        }
        PsiBuilder.Marker customSelectorRule = builder.mark();
        builder.advanceLexer();
        parseCustomSelector(builder);
        parseSelectorList(builder);
        if (builder.getTokenType() != RBRACE) {
            addSemicolonOrError(builder);
        }
        customSelectorRule.done(PostCssElementTypes.POST_CSS_CUSTOM_SELECTOR_RULE);
        return true;
    }

    /**
     * Selectors separated by commas, stops at the first token that can't start a selector (left to the statement end).
     */
    private void parseSelectorList(PsiBuilder builder) {
        PsiBuilder.Marker selectorList = builder.mark();
        if (parseSelector(builder) != null) {
            while (builder.getTokenType() == COMMA) {
                builder.advanceLexer();
                if (parseSelector(builder) == null) {
                    builder.error(CssLocalize.expectedSelector());
                    break;
                }
            }
        }
        selectorList.done(SELECTOR_LIST);
    }

    private void parseCustomSelector(PsiBuilder builder) {
        PsiBuilder.Marker customSelectorName = builder.mark();
        if (builder.getTokenType() == COLON) {
            builder.advanceLexer();
        }
        if (builder.getTokenType() == IDENTIFIER) {
            builder.advanceLexer();
        }
        customSelectorName.done(PostCssStubElementTypes.POST_CSS_CUSTOM_SELECTOR);
    }

    private boolean parseAtRuleNesting(PsiBuilder builder) {
        if (builder.getTokenType() != PostCssTokenTypes.POST_CSS_NEST_SYM) {
            return false;
        }
        PsiBuilder.Marker nest = builder.mark();
        builder.advanceLexer();
        parseSelectorListNew(builder);

        // reports "{ expected" when there is no block
        parsePropertyBlock(builder);

        nest.done(PostCssElementTypes.POST_CSS_NEST);
        return true;
    }

    /**
     * A token that can't continue the statement is reported as unexpected, and the missing semicolon before it unless a
     * semicolon follows it; a missing semicolon before the next statement is reported at the end of the line.
     */
    private void addSemicolonOrError(PsiBuilder builder) {
        if (optional(builder, SEMICOLON)) {
            return;
        }
        IElementType type = builder.getTokenType();
        if (type == null || type == RBRACE || type == LBRACE || isAtRuleStart(type)) {
            PsiBuilder.Marker semicolonError = builder.mark();
            semicolonError.setCustomEdgeTokenBinders(WhitespacesBinders.GREEDY_LEFT_BINDER, null);
            semicolonError.error(CssLocalize.expectedSemicolon());
            return;
        }
        PsiBuilder.Marker unexpected = builder.mark();
        builder.advanceLexer();
        unexpected.error(CssLocalize.unexpectedToken());
        if (!optional(builder, SEMICOLON)) {
            unexpected.precede().errorBefore(CssLocalize.expectedSemicolon(), unexpected);
        }
    }

    @Override
    protected boolean isAtRuleStart(@Nullable IElementType type) {
        return PostCssTokenTypes.KEYWORDS.contains(type) || super.isAtRuleStart(type);
    }
}
