package org.intellij.plugins.postcss.psi.impl;

import consulo.language.file.FileViewProvider;
import consulo.language.impl.psi.PsiFileBase;
import consulo.virtualFileSystem.fileType.FileType;
import consulo.xstylesheet.psi.XStyleSheetRoot;
import org.intellij.plugins.postcss.PostCssFileType;
import org.intellij.plugins.postcss.PostCssLanguage;
import org.intellij.plugins.postcss.psi.PostCssFile;

import java.util.Objects;

public class PostCssFileImpl extends PsiFileBase implements PostCssFile {
    public PostCssFileImpl(FileViewProvider viewProvider) {
        super(viewProvider, PostCssLanguage.INSTANCE);
    }

    @Override
    public FileType getFileType() {
        return PostCssFileType.POST_CSS;
    }

    @Override
    public XStyleSheetRoot getRoot() {
        return Objects.requireNonNull(findChildByClass(XStyleSheetRoot.class));
    }

    @Override
    public String toString() {
        return "PostCSS File:" + getName();
    }
}
