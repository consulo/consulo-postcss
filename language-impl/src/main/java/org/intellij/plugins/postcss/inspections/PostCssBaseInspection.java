package org.intellij.plugins.postcss.inspections;

import consulo.css.lang.CssLanguage;
import consulo.language.Language;
import consulo.language.editor.inspection.LocalInspectionTool;
import consulo.localize.LocalizeValue;
import consulo.postcss.localize.PostCssLocalize;
import org.jspecify.annotations.Nullable;

public abstract class PostCssBaseInspection extends LocalInspectionTool {
    /**
     * JetBrains registers the PostCSS inspections for PostCSS, whose CSS elements carry the dialect language there.
     * consulo-css builds the CSS elements of a PostCSS file with the CSS language, so the inspections are registered for
     * CSS and check for a PostCSS file themselves.
     */
    @Override
    public @Nullable Language getLanguage() {
        return CssLanguage.INSTANCE;
    }

    @Override
    public LocalizeValue getGroupDisplayName() {
        return PostCssLocalize.inspectionsGroupName();
    }
}
