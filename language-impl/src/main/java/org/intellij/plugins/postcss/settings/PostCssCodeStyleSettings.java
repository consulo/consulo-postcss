package org.intellij.plugins.postcss.settings;

import consulo.language.codeStyle.CodeStyleSettings;
import consulo.language.codeStyle.CustomCodeStyleSettings;

public class PostCssCodeStyleSettings extends CustomCodeStyleSettings {
    public boolean COMMENTS_INLINE_STYLE = true;

    protected PostCssCodeStyleSettings(CodeStyleSettings settings) {
        super("PostCssCodeStyleSettings", settings);
    }
}
