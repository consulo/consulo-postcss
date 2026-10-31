package org.intellij.plugins.postcss;

import consulo.css.lang.CssLanguage;
import consulo.language.Language;

public final class PostCssLanguage extends Language {
    public static final PostCssLanguage INSTANCE = new PostCssLanguage();

    private PostCssLanguage() {
        super(CssLanguage.INSTANCE, "PostCSS", "text/postcss");
    }
}
