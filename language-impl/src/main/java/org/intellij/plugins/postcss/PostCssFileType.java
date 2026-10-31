package org.intellij.plugins.postcss;

import consulo.language.file.LanguageFileType;
import consulo.localize.LocalizeValue;
import consulo.postcss.icon.PostCssIconGroup;
import consulo.postcss.localize.PostCssLocalize;
import consulo.ui.image.Image;

public final class PostCssFileType extends LanguageFileType {
    public static final PostCssFileType POST_CSS = new PostCssFileType();
    public static final String DEFAULT_EXTENSION = "pcss";

    private PostCssFileType() {
        super(PostCssLanguage.INSTANCE);
    }

    @Override
    public String getId() {
        return "PostCSS";
    }

    @Override
    public LocalizeValue getDescription() {
        return PostCssLocalize.filetypePostcssDescription();
    }

    @Override
    public String getDefaultExtension() {
        return DEFAULT_EXTENSION;
    }

    @Override
    public Image getIcon() {
        return PostCssIconGroup.postcss();
    }
}
