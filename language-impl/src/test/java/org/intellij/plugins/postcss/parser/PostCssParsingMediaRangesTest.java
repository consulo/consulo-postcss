package org.intellij.plugins.postcss.parser;

import consulo.language.file.LanguageFileType;
import consulo.test.junit.impl.language.SimpleParsingTest;
import org.intellij.plugins.postcss.PostCssFileType;
import org.junit.jupiter.api.Test;
import org.jspecify.annotations.Nullable;

public class PostCssParsingMediaRangesTest extends SimpleParsingTest<Object> {
    public PostCssParsingMediaRangesTest() {
        super("parser/mediaRanges", "pcss");
    }

    @Test
    public void testMediaRangeNameValue(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testMediaRangeValueName(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testMediaRangeValueNameValue(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testMediaPlainFeature(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testMediaRangeAndOtherFeatures(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testMediaRangeWithoutUnit(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testMediaRangeWithMinus(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testMediaRangeIncomplete(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testMediaRangeTwoValuesIncomplete(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testMediaRangeValueIncomplete(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testMediaRangeOperatorExpected(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testMediaRangeWithIncorrectRParen(Context context) throws Exception {
        doTest(context, null);
    }

    @Override
    protected LanguageFileType getFileType(Context context, @Nullable Object o) {
        return PostCssFileType.POST_CSS;
    }
}
