package org.intellij.plugins.postcss.psi.impl;

import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiNamedElement;
import consulo.localize.LocalizeValue;
import consulo.navigation.ItemPresentation;
import consulo.ui.image.Image;
import org.jspecify.annotations.Nullable;

/**
 * Replacement of JetBrains' {@code CssNamedItemPresentation}: name, file and icon of a named element.
 */
final class PostCssNamedItemPresentation implements ItemPresentation {
    private final PsiNamedElement myElement;
    private final @Nullable Image myIcon;

    PostCssNamedItemPresentation(PsiNamedElement element, @Nullable Image icon) {
        myElement = element;
        myIcon = icon;
    }

    @Override
    public LocalizeValue getPresentableText() {
        String name = myElement.getName();
        return name == null ? LocalizeValue.empty() : LocalizeValue.of(name);
    }

    @Override
    public @Nullable String getLocationString() {
        PsiFile file = myElement.getContainingFile();
        return file == null ? null : file.getName();
    }

    @Override
    public @Nullable Image getIcon() {
        return myIcon;
    }
}
