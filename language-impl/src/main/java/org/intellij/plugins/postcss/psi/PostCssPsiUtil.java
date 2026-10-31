package org.intellij.plugins.postcss.psi;

import consulo.css.lang.CssLanguage;
import consulo.css.lang.CssTokens;
import consulo.css.lang.util.CssPsiUtilCore;
import consulo.document.util.TextRange;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiNamedElement;
import consulo.language.psi.SyntaxTraverser;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.language.ast.TokenSet;
import consulo.util.lang.StringUtil;
import consulo.xstylesheet.psi.PsiXStyleSheetRule;
import org.intellij.plugins.postcss.PostCssLanguage;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public final class PostCssPsiUtil {
    // consulo-css lexes ">=" / "<=" as two tokens
    private static final TokenSet COMPARISON_OPERATORS = TokenSet.create(CssTokens.LT, CssTokens.GT, CssTokens.EQ);

    private PostCssPsiUtil() {
    }

    /**
     * Consulo: files embedding PostCSS ({@code <style type="text/postcss">} in HTML) aren't stub-based, so the stub
     * indexes miss the definitions of their stylesheets; these are looked up in the file of the context itself.
     */
    public static <T extends PsiNamedElement> Collection<T> addEmbeddedDefinitions(Collection<T> indexed,
                                                                                   PsiElement context,
                                                                                   Class<T> type,
                                                                                   @Nullable String name) {
        PsiFile file = context.getContainingFile();
        if (file == null || file.getLanguage().isKindOf(CssLanguage.INSTANCE)) {
            return indexed;
        }
        List<T> result = new ArrayList<>(indexed);
        for (T element : PsiTreeUtil.findChildrenOfType(file, type)) {
            if ((name == null || name.equals(element.getName())) && !result.contains(element)) {
                result.add(element);
            }
        }
        return result;
    }

    public static boolean isInsidePostCss(@Nullable PsiElement element) {
        return CssPsiUtilCore.getStylesheetLanguage(element) == PostCssLanguage.INSTANCE;
    }

    public static boolean isEmptyElement(@Nullable PsiElement element) {
        return element == null || element.getTextLength() == 0;
    }

    public static boolean isInsideNestedRuleset(@Nullable PsiElement element) {
        PsiXStyleSheetRule parent = PsiTreeUtil.getParentOfType(element, PsiXStyleSheetRule.class);
        return PsiTreeUtil.getParentOfType(parent, PsiXStyleSheetRule.class) != null;
    }

    public static boolean isInsideRulesetWithNestedRulesets(@Nullable PsiElement element) {
        PsiXStyleSheetRule ruleset = PsiTreeUtil.getParentOfType(element, PsiXStyleSheetRule.class);
        return ruleset != null && PsiTreeUtil.findChildOfAnyType(ruleset.getBlock(), false, PsiXStyleSheetRule.class) != null;
    }

    public static boolean isInsideCustomSelector(@Nullable PsiElement element) {
        return PsiTreeUtil.getParentOfType(element, PostCssCustomSelectorAtRule.class) != null;
    }

    public static boolean containsAmpersand(@Nullable PsiElement element) {
        return element != null && element.textContains('&');
    }

    public static List<TextRange> findAllAmpersands(@Nullable PsiElement element) {
        if (element == null) {
            return Collections.emptyList();
        }
        List<TextRange> result = new ArrayList<>();
        int index;
        int offset = 0;
        String text = element.getText();
        do {
            index = text.indexOf('&', offset);
            if (index >= 0) {
                offset = index + 1;
                result.add(TextRange.create(offset - 1, offset));
            }
        }
        while (index >= 0);
        return result;
    }

    /**
     * Comparison operators of a media query (JetBrains: of a {@code CssMediaFeature}).
     */
    public static List<? extends PsiElement> findAllComparisonOperators(@Nullable PsiElement mediaFeature) {
        return SyntaxTraverser.psiTraverser(mediaFeature).filter(PostCssPsiUtil::isComparisonOperator).toList();
    }

    public static boolean startsWithAmpersand(PsiElement element) {
        return StringUtil.startsWithChar(element.getText(), '&');
    }

    public static boolean isInsideNest(@Nullable PsiElement element) {
        return PsiTreeUtil.getParentOfType(element, PostCssNest.class, PsiXStyleSheetRule.class) instanceof PostCssNest;
    }

    public static boolean isComparisonOperator(@Nullable PsiElement element) {
        return element != null && COMPARISON_OPERATORS.contains(element.getNode().getElementType());
    }
}
