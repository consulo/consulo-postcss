package org.intellij.plugins.postcss.parser;

import consulo.language.file.LanguageFileType;
import consulo.test.junit.impl.language.SimpleParsingTest;
import org.intellij.plugins.postcss.PostCssFileType;
import org.junit.jupiter.api.Test;
import org.jspecify.annotations.Nullable;

public class PostCssParsingNestingTest extends SimpleParsingTest<Object> {
    public PostCssParsingNestingTest() {
        super("parser/nesting", "pcss");
    }

    @Test
    public void testNestingAmpersand(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testNestingNestRule(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testSemicolonsCorrect(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testSemicolonsIncorrect(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testDirectNestingIncorrect(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testTopLevelRulesetNesting(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testNestRulesetInsideAtRule(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testPartOfNestKeywordTopLevel(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testPartOfNestKeywordInsideRuleset(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testPartOfNestKeywordInsideAtRule(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testPartOfNestKeywordInsidePageAtRule(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testPartOfNestInsideApplyFunction(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testNestAtRuleIncorrectSelectorList(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAmpersandInSimpleSelector(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAmpersandInClass(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAmpersandIdSelector(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAmpersandInPseudoClasses(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAmpersandInPseudoFunction(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAmpersandInAttributes(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAmpersandWithOperators(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAmpersandInDeclaration(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAmpersandInPropertyValue(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAmpersandBetweenTwoHashes(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testDeclarationBlockInMedia(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testDeclarationBlockInDocument(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testDeclarationBlockInSupports(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testDeclarationBlockInRegion(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testDeclarationBlockInScope(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testDeclarationBlockInBadAtRule(Context context) throws Exception {
        doTest(context, null);
    }

    @Override
    protected LanguageFileType getFileType(Context context, @Nullable Object o) {
        return PostCssFileType.POST_CSS;
    }
}
