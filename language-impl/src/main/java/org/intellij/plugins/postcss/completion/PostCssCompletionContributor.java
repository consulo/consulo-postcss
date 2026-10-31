package org.intellij.plugins.postcss.completion;

import consulo.annotation.component.ExtensionImpl;
import consulo.css.lang.CssTokens;
import consulo.css.lang.util.CssUtil;
import consulo.language.Language;
import consulo.language.editor.completion.CompletionContributor;
import consulo.language.editor.completion.CompletionParameters;
import consulo.language.editor.completion.CompletionResultSet;
import consulo.language.editor.completion.CompletionType;
import consulo.language.editor.completion.lookup.LookupElement;
import consulo.language.editor.completion.lookup.LookupElementBuilder;
import consulo.language.editor.completion.lookup.PrioritizedLookupElement;
import consulo.language.pattern.ElementPattern;
import consulo.language.pattern.PsiElementPattern;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiNamedElement;
import consulo.language.psi.scope.GlobalSearchScope;
import consulo.language.psi.stub.StubIndex;
import consulo.navigation.ItemPresentation;
import consulo.navigation.NavigationItem;
import consulo.postcss.localize.PostCssLocalize;
import consulo.project.Project;
import consulo.virtualFileSystem.VirtualFile;
import org.intellij.plugins.postcss.PostCssLanguage;
import org.intellij.plugins.postcss.psi.PostCssCustomMedia;
import org.intellij.plugins.postcss.psi.PostCssCustomSelector;
import org.intellij.plugins.postcss.psi.PostCssPsiUtil;
import org.intellij.plugins.postcss.psi.stubs.PostCssCustomMediaIndex;
import org.intellij.plugins.postcss.psi.stubs.PostCssCustomSelectorIndex;
import org.intellij.plugins.postcss.references.PostCssCustomMediaReference;
import org.intellij.plugins.postcss.references.PostCssCustomSelectorReference;

import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.Set;

import static consulo.language.pattern.PlatformPatterns.psiElement;

/**
 * JetBrains completes custom selectors through the closed pseudo-selector completion of the CSS plugin, fed by
 * PostCssElementDescriptorProvider; consulo-css has no pseudo-selector completion, so they are added here directly.
 */
@ExtensionImpl
public class PostCssCompletionContributor extends CompletionContributor {
    // JetBrains: CssCompletionUtil.CSS_PSEUDO_SELECTOR_PRIORITY
    private static final int CSS_PSEUDO_SELECTOR_PRIORITY = 10;

    public PostCssCompletionContributor() {
        extend(CompletionType.BASIC, customSelector(), (parameters, context, result) -> addVariantsForCustomSelector(parameters, result));
    }

    private static ElementPattern<? extends PsiElement> customSelector() {
        return psiElement(CssTokens.IDENTIFIER).withReference(PostCssCustomSelectorReference.class);
    }

    @Override
    public void fillCompletionVariants(CompletionParameters parameters, CompletionResultSet result) {
        super.fillCompletionVariants(parameters, result);
        if (result.isStopped()) {
            return;
        }
        PsiElement position = parameters.getPosition();
        if (!PostCssPsiUtil.isInsidePostCss(position)) {
            return;
        }

        PsiElementPattern.Capture<PsiElement> isIdent = psiElement(CssTokens.IDENTIFIER);
        boolean isCustomMedia = isIdent.withReference(PostCssCustomMediaReference.class).accepts(position);
        if (isCustomMedia) {
            addVariantsForCustomMedia(parameters, result);
        }
    }

    private static void addVariantsForCustomMedia(CompletionParameters parameters, CompletionResultSet result) {
        PsiElement position = parameters.getPosition();
        Project project = position.getProject();
        GlobalSearchScope scope = CssUtil.getCompletionAndResolvingScopeForElement(position);
        Set<VirtualFile> importedFiles = CssUtil.getImportedFiles(parameters.getOriginalFile(), position, false);
        for (String name : StubIndex.getInstance().getAllKeys(PostCssCustomMediaIndex.KEY, project)) {
            if (name.isEmpty()) {
                continue;
            }
            for (PostCssCustomMedia element : StubIndex.getElements(PostCssCustomMediaIndex.KEY, name, project, scope, PostCssCustomMedia.class)) {
                result.addElement(createCustomElementLookup(element, "--" + element.getName(), importedFiles, null));
            }
        }
        for (PostCssCustomMedia element : PostCssPsiUtil.addEmbeddedDefinitions(List.of(), position, PostCssCustomMedia.class, null)) {
            result.addElement(createCustomElementLookup(element, "--" + element.getName(), importedFiles, null));
        }
    }

    // JetBrains: PostCssElementDescriptorProvider.getAllPseudoSelectorDescriptors() + PostCssCustomSelectorDescriptor
    private static void addVariantsForCustomSelector(CompletionParameters parameters, CompletionResultSet result) {
        PsiElement position = parameters.getPosition();
        if (!PostCssPsiUtil.isInsidePostCss(position)) {
            return;
        }
        Project project = position.getProject();
        GlobalSearchScope scope = CssUtil.getCompletionAndResolvingScopeForElement(position);
        Set<VirtualFile> importedFiles = CssUtil.getImportedFiles(parameters.getOriginalFile(), position, false);
        for (String name : StubIndex.getInstance().getAllKeys(PostCssCustomSelectorIndex.KEY, project)) {
            if (name.isEmpty()) {
                continue;
            }
            for (PostCssCustomSelector element : StubIndex.getElements(PostCssCustomSelectorIndex.KEY, name, project, scope, PostCssCustomSelector.class)) {
                result.addElement(createCustomElementLookup(element, "--" + element.getName(), importedFiles, ":--" + element.getName()));
            }
        }
        for (PostCssCustomSelector element : PostCssPsiUtil.addEmbeddedDefinitions(List.of(), position, PostCssCustomSelector.class, null)) {
            result.addElement(createCustomElementLookup(element, "--" + element.getName(), importedFiles, ":--" + element.getName()));
        }
    }

    private static LookupElement createCustomElementLookup(PsiNamedElement element,
                                                           String lookupString,
                                                           Set<VirtualFile> importedFiles,
                                                           @Nullable String presentableName) {
        PsiFile file = element.getContainingFile();
        int priority = CSS_PSEUDO_SELECTOR_PRIORITY + (file != null && importedFiles.contains(file.getVirtualFile()) ? 1 : 0);

        ItemPresentation itemPresentation = Objects.requireNonNull(((NavigationItem) element).getPresentation());
        LookupElementBuilder builder = LookupElementBuilder.createWithSmartPointer(lookupString, element)
            .withPresentableText(presentableName != null ? presentableName : itemPresentation.getPresentableText().get())
            .withIcon(itemPresentation.getIcon())
            .withTypeText(presentableName != null ? PostCssLocalize.customSelectorLabel().get() : itemPresentation.getLocationString(), true);
        return PrioritizedLookupElement.withPriority(builder, priority);
    }

    @Override
    public Language getLanguage() {
        return PostCssLanguage.INSTANCE;
    }
}
