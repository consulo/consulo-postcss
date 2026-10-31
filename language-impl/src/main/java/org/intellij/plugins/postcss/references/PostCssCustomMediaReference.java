package org.intellij.plugins.postcss.references;

import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiElementResolveResult;
import consulo.language.psi.PsiPolyVariantReferenceBase;
import consulo.language.psi.ResolveResult;
import consulo.language.util.IncorrectOperationException;
import consulo.util.lang.StringUtil;
import org.intellij.plugins.postcss.psi.PostCssCustomMedia;
import org.intellij.plugins.postcss.psi.stubs.PostCssCustomMediaIndex;
import org.jspecify.annotations.Nullable;

public class PostCssCustomMediaReference extends PsiPolyVariantReferenceBase<PsiElement> {
    public PostCssCustomMediaReference(PsiElement psiElement) {
        super(psiElement);
    }

    @Override
    public ResolveResult[] multiResolve(boolean incompleteCode) {
        String name = getCustomMediaName();
        return name != null ? PsiElementResolveResult.createResults(PostCssCustomMediaIndex.getCustomMediaFeatures(name, myElement))
            : ResolveResult.EMPTY_ARRAY;
    }

    @Override
    public PsiElement handleElementRename(String newElementName) throws IncorrectOperationException {
        return super.handleElementRename(StringUtil.startsWith(newElementName, "--") ? newElementName : "--" + newElementName);
    }

    @Override
    public boolean isReferenceTo(PsiElement element) {
        String name = getCustomMediaName();
        return name != null && element instanceof PostCssCustomMedia customMedia && name.equals(customMedia.getName());
    }

    private @Nullable String getCustomMediaName() {
        return StringUtil.startsWith(getCanonicalText(), "--") ? getCanonicalText().substring(2) : null;
    }
}
