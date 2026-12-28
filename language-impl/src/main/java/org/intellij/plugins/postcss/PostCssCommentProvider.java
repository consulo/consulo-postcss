package org.intellij.plugins.postcss;

import consulo.annotation.component.ExtensionImpl;
import consulo.codeEditor.Editor;
import consulo.css.lang.CssCommenter;
import consulo.language.Commenter;
import consulo.language.Language;
import consulo.language.codeStyle.CodeStyle;
import consulo.language.editor.MultipleLangCommentProvider;
import consulo.language.file.FileViewProvider;
import consulo.language.psi.PsiFile;
import org.intellij.plugins.postcss.settings.PostCssCodeStyle;
import org.jspecify.annotations.Nullable;

@ExtensionImpl
public class PostCssCommentProvider implements MultipleLangCommentProvider {
    private static final Commenter CSS_COMMENTER = new CssCommenter();
    private static final Commenter POST_CSS_COMMENTER = new CssCommenter() {
        @Override
        public String getLineCommentPrefix() {
            return "//";
        }
    };

    @Override
    public @Nullable Commenter getLineCommenter(PsiFile file, Editor editor, Language lineStartLanguage, Language lineEndLanguage) {
        if (CodeStyle.getSettings(file).getValues(PostCssLanguage.INSTANCE).get(PostCssCodeStyle.COMMENTS_INLINE_STYLE)) {
            return POST_CSS_COMMENTER;
        }
        return CSS_COMMENTER;
    }

    @Override
    public boolean canProcess(PsiFile file, FileViewProvider viewProvider) {
        return file.getLanguage() == PostCssLanguage.INSTANCE;
    }
}
