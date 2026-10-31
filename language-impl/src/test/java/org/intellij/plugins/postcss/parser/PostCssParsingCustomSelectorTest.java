package org.intellij.plugins.postcss.parser;

import consulo.language.file.LanguageFileType;
import consulo.test.junit.impl.language.SimpleParsingTest;
import org.intellij.plugins.postcss.PostCssFileType;
import org.junit.jupiter.api.Test;
import org.jspecify.annotations.Nullable;

public class PostCssParsingCustomSelectorTest extends SimpleParsingTest<Object> {
    public PostCssParsingCustomSelectorTest() {
        super("parser/customSelector", "pcss");
    }

    @Test
    public void testCustomSelector(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testCustomSelectorDefinitionWithoutSemicolon(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testCustomSelectorWithoutSemicolonBeforeBrace(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testCustomSelectorDefinitionWithoutColon(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testCustomSelectorDefinitionWithPseudoClasses(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testCustomSelectorUsageWithPseudoClasses(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testCustomSelectorInsideRuleset(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testCustomSelectorInsideAtRule(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testCustomSelectorWithWhitespace(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testCustomSelectorWithoutTwoDashes(Context context) throws Exception {
        doTest(context, null);
    }

    @Override
    protected LanguageFileType getFileType(Context context, @Nullable Object o) {
        return PostCssFileType.POST_CSS;
    }
}
