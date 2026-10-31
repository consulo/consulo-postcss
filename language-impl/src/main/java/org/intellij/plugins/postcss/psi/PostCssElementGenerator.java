package org.intellij.plugins.postcss.psi;

import consulo.language.psi.PsiFileFactory;
import consulo.project.Project;
import consulo.xstylesheet.psi.XStyleSheetSimpleSelector;
import org.intellij.plugins.postcss.PostCssFileType;

import java.util.Objects;

import static consulo.language.psi.util.PsiTreeUtil.findChildOfType;

public final class PostCssElementGenerator {
    public static XStyleSheetSimpleSelector createAmpersandSelector(Project project) {
        return Objects.requireNonNull(findChildOfType(createFileFromText(project, "& {\n foo: bar;\n}"), XStyleSheetSimpleSelector.class));
    }

    public static PostCssNest createAtRuleNest(Project project, String text) {
        return Objects.requireNonNull(findChildOfType(createFileFromText(project, "h1 {\n  @nest " + text + "\n}"), PostCssNest.class));
    }

    private static PostCssFile createFileFromText(Project project, String text) {
        return (PostCssFile) PsiFileFactory.getInstance(project).createFileFromText("foo.pcss", PostCssFileType.POST_CSS, text);
    }
}
