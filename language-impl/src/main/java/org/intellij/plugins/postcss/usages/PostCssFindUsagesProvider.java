package org.intellij.plugins.postcss.usages;

import consulo.annotation.component.ExtensionImpl;
import consulo.css.lang.CssTokens;
import consulo.language.Language;
import consulo.language.ast.TokenSet;
import consulo.language.cacheBuilder.DefaultWordsScanner;
import consulo.language.cacheBuilder.WordsScanner;
import consulo.language.findUsage.FindUsagesProvider;
import consulo.language.psi.ElementDescriptionUtil;
import consulo.language.psi.PsiElement;
import consulo.postcss.localize.PostCssLocalize;
import consulo.usage.UsageViewLongNameLocation;
import consulo.usage.UsageViewShortNameLocation;
import org.intellij.plugins.postcss.PostCssLanguage;
import org.intellij.plugins.postcss.lexer.PostCssLexer;
import org.intellij.plugins.postcss.lexer.PostCssTokenTypes;
import org.intellij.plugins.postcss.psi.PostCssCustomMedia;
import org.intellij.plugins.postcss.psi.PostCssCustomSelector;
import org.intellij.plugins.postcss.psi.PostCssSimpleVariableDeclaration;

/**
 * Its words scanner also builds the id index of PostCSS files (JetBrains: {@code PostCssIdIndexer}).
 */
@ExtensionImpl
public final class PostCssFindUsagesProvider implements FindUsagesProvider {
    @Override
    public WordsScanner getWordsScanner() {
        return new DefaultWordsScanner(
            new PostCssLexer(),
            TokenSet.create(CssTokens.IDENTIFIER),
            PostCssTokenTypes.POST_CSS_COMMENTS,
            TokenSet.create(CssTokens.STRING)
        );
    }

    @Override
    public boolean canFindUsagesFor(PsiElement psiElement) {
        return psiElement instanceof PostCssCustomSelector ||
            psiElement instanceof PostCssCustomMedia ||
            psiElement instanceof PostCssSimpleVariableDeclaration;
    }

    @Override
    public String getType(PsiElement element) {
        if (element instanceof PostCssCustomSelector) {
            return PostCssLocalize.findUsagesElementTypeCustomSelector().get();
        }
        else if (element instanceof PostCssCustomMedia) {
            return PostCssLocalize.findUsagesElementTypeCustomMedia().get();
        }
        else if (element instanceof PostCssSimpleVariableDeclaration) {
            return PostCssLocalize.findUsagesElementTypeSimpleVar().get();
        }
        return "";
    }

    @Override
    public String getDescriptiveName(PsiElement element) {
        return ElementDescriptionUtil.getElementDescription(element, UsageViewLongNameLocation.INSTANCE).get();
    }

    @Override
    public String getNodeText(PsiElement element, boolean useFullName) {
        return ElementDescriptionUtil.getElementDescription(element, UsageViewShortNameLocation.INSTANCE).get();
    }

    @Override
    public Language getLanguage() {
        return PostCssLanguage.INSTANCE;
    }
}
