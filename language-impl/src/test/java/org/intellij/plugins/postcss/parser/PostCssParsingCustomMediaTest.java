package org.intellij.plugins.postcss.parser;

import consulo.language.file.LanguageFileType;
import consulo.test.junit.impl.language.SimpleParsingTest;
import org.intellij.plugins.postcss.PostCssFileType;
import org.junit.jupiter.api.Test;
import org.jspecify.annotations.Nullable;

public class PostCssParsingCustomMediaTest extends SimpleParsingTest<Object> {
    public PostCssParsingCustomMediaTest() {
        super("parser/customMedia", "pcss");
    }

    @Test
    public void testCustomMediaEmpty(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testCustomMediaEmptyWithoutSemicolon(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testCustomMediaEmptyWithSemicolon(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testCustomMediaNested(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testCustomMediaSimple(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testCustomMediaWithAnd(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testCustomMediaWithComma(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testCustomMediaWithFeature(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testCustomMediaWithFeatureRange(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testCustomMediaWithoutSemicolon(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testCustomMediaWithoutSemicolonBeforeBrace(Context context) throws Exception {
        doTest(context, null);
    }

    @Override
    protected LanguageFileType getFileType(Context context, @Nullable Object o) {
        return PostCssFileType.POST_CSS;
    }
}
