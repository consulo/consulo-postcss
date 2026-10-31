package org.intellij.plugins.postcss.settings;

import consulo.annotation.component.ExtensionImpl;
import consulo.language.Language;
import consulo.language.codeStyle.CodeStyleSettings;
import consulo.language.codeStyle.CustomCodeStyleSettings;
import consulo.language.codeStyle.setting.LanguageCodeStyleSettingsProvider;
import org.intellij.plugins.postcss.PostCssLanguage;
import org.jspecify.annotations.Nullable;

/**
 * JetBrains shows the line comment style option (PostCssStylePanel) inside the CSS code style page, which consulo-css doesn't have.
 */
@ExtensionImpl
public class PostCssStyleSettingsProvider extends LanguageCodeStyleSettingsProvider {
    @Override
    public CustomCodeStyleSettings createCustomSettings(CodeStyleSettings settings) {
        return new PostCssCodeStyleSettings(settings);
    }

    @Override
    public @Nullable String getCodeSample(SettingsType settingsType) {
        return null;
    }

    @Override
    public @Nullable String getFileExt() {
        return "pcss";
    }

    @Override
    public Language getLanguage() {
        return PostCssLanguage.INSTANCE;
    }
}
