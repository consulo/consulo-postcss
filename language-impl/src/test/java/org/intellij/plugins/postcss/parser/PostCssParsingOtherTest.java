package org.intellij.plugins.postcss.parser;

import consulo.language.file.LanguageFileType;
import consulo.test.junit.impl.language.SimpleParsingTest;
import org.intellij.plugins.postcss.PostCssFileType;
import org.junit.jupiter.api.Test;
import org.jspecify.annotations.Nullable;

public class PostCssParsingOtherTest extends SimpleParsingTest<Object> {
    public PostCssParsingOtherTest() {
        super("parser/other", "pcss");
    }

    @Test
    public void testSimpleVars(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testApplyAtRule(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testScopeAtRule(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testStartingStyleAtRule(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testIfFunction(Context context) throws Exception {
        doTest(context, null);
    }

    @Override
    protected LanguageFileType getFileType(Context context, @Nullable Object o) {
        return PostCssFileType.POST_CSS;
    }
}
