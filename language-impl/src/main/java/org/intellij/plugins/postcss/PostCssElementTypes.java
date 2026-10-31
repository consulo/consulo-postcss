package org.intellij.plugins.postcss;

import consulo.css.html.psi.CssStylesheetLazyElementType;
import consulo.css.lang.parser.CssParser;
import consulo.language.ast.ElementTypeAsPsiFactory;
import consulo.language.ast.IElementType;
import consulo.language.lexer.Lexer;
import consulo.language.psi.stub.IStubFileElementType;
import org.intellij.plugins.postcss.lexer.PostCssLexer;
import org.intellij.plugins.postcss.parser.PostCssParser;
import org.intellij.plugins.postcss.psi.PostCssFileElementType;
import org.intellij.plugins.postcss.psi.impl.PostCssCustomMediaAtRuleImpl;
import org.intellij.plugins.postcss.psi.impl.PostCssCustomSelectorAtRuleImpl;
import org.intellij.plugins.postcss.psi.impl.PostCssNestImpl;
import org.intellij.plugins.postcss.psi.impl.PostCssSimpleVariableDeclarationImpl;
import org.intellij.plugins.postcss.psi.impl.PostCssSimpleVariableImpl;

public interface PostCssElementTypes {
    IStubFileElementType POST_CSS_FILE = new PostCssFileElementType();

    // JetBrains: CssStylesheetLazyElementType - PostCSS embedded into HTML (<style type="text/postcss">)
    CssStylesheetLazyElementType POST_CSS_LAZY_STYLESHEET = new CssStylesheetLazyElementType("POST_CSS_LAZY_STYLESHEET", PostCssLanguage.INSTANCE) {
        @Override
        protected Lexer createLexer() {
            return new PostCssLexer();
        }

        @Override
        protected CssParser createParser() {
            return new PostCssParser();
        }
    };

    IElementType POST_CSS_NEST = new ElementTypeAsPsiFactory("POST_CSS_NEST", PostCssLanguage.INSTANCE, PostCssNestImpl::new);
    IElementType POST_CSS_CUSTOM_SELECTOR_RULE =
        new ElementTypeAsPsiFactory("POST_CSS_CUSTOM_SELECTOR_RULE", PostCssLanguage.INSTANCE, PostCssCustomSelectorAtRuleImpl::new);
    IElementType POST_CSS_CUSTOM_MEDIA_RULE =
        new ElementTypeAsPsiFactory("POST_CSS_CUSTOM_MEDIA_RULE", PostCssLanguage.INSTANCE, PostCssCustomMediaAtRuleImpl::new);

    IElementType POST_CSS_SIMPLE_VARIABLE =
        new ElementTypeAsPsiFactory("POST_CSS_SIMPLE_VARIABLE", PostCssLanguage.INSTANCE, PostCssSimpleVariableImpl::new);
    IElementType POST_CSS_SIMPLE_VARIABLE_DECLARATION = new ElementTypeAsPsiFactory(
        "POST_CSS_SIMPLE_VARIABLE_DECLARATION",
        PostCssLanguage.INSTANCE,
        PostCssSimpleVariableDeclarationImpl::new
    );
}
