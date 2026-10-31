package org.intellij.plugins.postcss.references;

import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiElementResolveResult;
import consulo.language.psi.PsiPolyVariantReferenceBase;
import consulo.language.psi.ResolveResult;
import consulo.language.util.IncorrectOperationException;
import consulo.util.lang.StringUtil;
import org.intellij.plugins.postcss.psi.PostCssCustomSelector;
import org.intellij.plugins.postcss.psi.stubs.PostCssCustomSelectorIndex;
import org.jspecify.annotations.Nullable;

public class PostCssCustomSelectorReference extends PsiPolyVariantReferenceBase<PsiElement> {
    public PostCssCustomSelectorReference(PsiElement psiElement) {
        super(psiElement);
    }

    @Override
    public ResolveResult[] multiResolve(boolean incompleteCode) {
        String name = getCustomSelectorName();
        return name != null ? PsiElementResolveResult.createResults(PostCssCustomSelectorIndex.getCustomSelectors(name, myElement))
            : ResolveResult.EMPTY_ARRAY;
    }

    @Override
    public PsiElement handleElementRename(String newElementName) throws IncorrectOperationException {
        return super.handleElementRename(StringUtil.startsWith(newElementName, "--") ? newElementName : "--" + newElementName);
    }

    @Override
    public boolean isReferenceTo(PsiElement element) {
        String name = getCustomSelectorName();
        return name != null && element instanceof PostCssCustomSelector customSelector && name.equals(customSelector.getName());
    }

    private @Nullable String getCustomSelectorName() {
        return StringUtil.startsWith(getCanonicalText(), "--") ? getCanonicalText().substring(2) : null;
    }
}
