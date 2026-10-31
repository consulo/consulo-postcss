package org.intellij.plugins.postcss.references;

import consulo.annotation.component.ExtensionImpl;
import consulo.css.lang.CssLanguage;
import consulo.css.lang.CssTokens;
import consulo.css.lang.psi.CssMediaQueryList;
import consulo.language.Language;
import consulo.language.ast.IElementType;
import consulo.language.pattern.PatternCondition;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiReference;
import consulo.language.psi.PsiReferenceContributor;
import consulo.language.psi.PsiReferenceProvider;
import consulo.language.psi.PsiReferenceRegistrar;
import consulo.language.psi.PsiWhiteSpace;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.language.util.ProcessingContext;
import consulo.xstylesheet.psi.PsiXStyleSheetSelectorPseudoClass;
import org.intellij.plugins.postcss.psi.PostCssPsiUtil;
import org.jspecify.annotations.Nullable;

import static consulo.language.pattern.PlatformPatterns.psiElement;

/**
 * CSS identifiers are CSS-language tokens, so the contributor is registered for CSS and checks for PostCSS files itself.
 */
@ExtensionImpl
public class PostCssReferenceContributor extends PsiReferenceContributor {
    @Override
    public void registerReferenceProviders(PsiReferenceRegistrar registrar) {
        registrar.registerReferenceProvider(psiElement().with(new PostCssReferencePattern()), new PostCssReferenceProvider());
    }

    @Override
    public Language getLanguage() {
        return CssLanguage.INSTANCE;
    }

    private static class PostCssReferenceProvider extends PsiReferenceProvider {
        @Override
        public PsiReference[] getReferencesByElement(PsiElement element, ProcessingContext context) {
            PsiElement parent = element.getParent();
            if (parent instanceof PsiXStyleSheetSelectorPseudoClass && parent.getText().startsWith(":--")) {
                return new PsiReference[]{new PostCssCustomSelectorReference(element)};
            }
            // JetBrains: a CssMediaFeature consisting of the single "--name" token; consulo-css keeps media queries flat,
            // so the token must be the only thing inside its parentheses
            if (parent instanceof CssMediaQueryList
                && element.getText().startsWith("--")
                && isToken(PsiTreeUtil.prevLeaf(element), CssTokens.LPAR)
                && isToken(PsiTreeUtil.nextLeaf(element), CssTokens.RPAR)) {
                return new PsiReference[]{new PostCssCustomMediaReference(element)};
            }
            return PsiReference.EMPTY_ARRAY;
        }

        private static boolean isToken(@Nullable PsiElement leaf, IElementType type) {
            PsiElement current = leaf;
            while (current instanceof PsiWhiteSpace) {
                current = type == CssTokens.LPAR ? PsiTreeUtil.prevLeaf(current) : PsiTreeUtil.nextLeaf(current);
            }
            return current != null && current.getNode().getElementType() == type;
        }
    }

    private static class PostCssReferencePattern extends PatternCondition<PsiElement> {
        PostCssReferencePattern() {
            super("postcss reference");
        }

        @Override
        public boolean accepts(PsiElement element, ProcessingContext context) {
            return element.getNode().getElementType() == CssTokens.IDENTIFIER && PostCssPsiUtil.isInsidePostCss(element);
        }
    }
}
