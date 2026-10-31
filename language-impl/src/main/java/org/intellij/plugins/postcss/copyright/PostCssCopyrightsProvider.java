package org.intellij.plugins.postcss.copyright;

import consulo.annotation.component.ExtensionImpl;
import consulo.css.copyright.UpdateCssCopyrightsProvider;
import consulo.virtualFileSystem.fileType.FileType;
import org.intellij.plugins.postcss.PostCssFileType;

@ExtensionImpl
public final class PostCssCopyrightsProvider extends UpdateCssCopyrightsProvider {
    @Override
    public FileType getFileType() {
        return PostCssFileType.POST_CSS;
    }
}
