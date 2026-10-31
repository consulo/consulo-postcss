package org.intellij.plugins.postcss.completion;

import consulo.annotation.component.ExtensionImpl;
import consulo.application.dumb.DumbAware;
import consulo.css.lang.CssTokens;
import consulo.language.Language;
import consulo.language.editor.completion.CompletionContributor;
import consulo.language.editor.completion.CompletionParameters;
import consulo.language.editor.completion.CompletionResultSet;
import consulo.language.editor.completion.lookup.LookupElementBuilder;
import consulo.language.psi.PsiElement;
import org.intellij.plugins.postcss.PostCssLanguage;
import org.intellij.plugins.postcss.completion.handler.PostCssOneLineAtRuleInsertHandler;
import org.intellij.plugins.postcss.psi.PostCssPsiUtil;

/**
 * JetBrains also registers the closed CSS tag and property-name completion providers for PostCSS here;
 * property names come from consulo-css's own completion contributor.
 */
@ExtensionImpl
public final class PostCssDumbAwareCompletionContributor extends CompletionContributor implements DumbAware {
    private static final PostCssOneLineAtRuleInsertHandler ONE_LINE_STATEMENT_HANDLER = new PostCssOneLineAtRuleInsertHandler();

    @Override
    public void fillCompletionVariants(CompletionParameters parameters, CompletionResultSet result) {
        super.fillCompletionVariants(parameters, result);
        if (!result.isStopped()) {
            PsiElement position = parameters.getPosition();
            if (PostCssPsiUtil.isInsidePostCss(position) && position.getNode().getElementType() == CssTokens.AT_KEYWORD) {
                result.addElement(lookupForKeyword("@custom-selector"));
                result.addElement(lookupForKeyword("@custom-media"));
            }
        }
    }

    // JetBrains: CssCompletionUtil.lookupForKeyword()
    private static LookupElementBuilder lookupForKeyword(String keyword) {
        return LookupElementBuilder.create(keyword).withLookupString(keyword.substring(1)).bold().withInsertHandler(ONE_LINE_STATEMENT_HANDLER);
    }

    @Override
    public Language getLanguage() {
        return PostCssLanguage.INSTANCE;
    }
}
