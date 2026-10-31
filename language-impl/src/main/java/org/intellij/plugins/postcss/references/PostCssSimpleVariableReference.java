package org.intellij.plugins.postcss.references;

import consulo.css.lang.util.CssUtil;
import consulo.document.util.TextRange;
import consulo.language.editor.completion.lookup.LookupElement;
import consulo.language.editor.completion.lookup.LookupElementBuilder;
import consulo.language.psi.EmptyResolveMessageProvider;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiFileFactory;
import consulo.language.psi.PsiReferenceBase;
import consulo.language.psi.resolve.ResolveCache;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.language.util.IncorrectOperationException;
import consulo.localize.LocalizeValue;
import consulo.platform.base.icon.PlatformIconGroup;
import consulo.postcss.localize.PostCssLocalize;
import consulo.util.lang.ref.SimpleReference;
import consulo.virtualFileSystem.VirtualFile;
import consulo.xstylesheet.psi.PsiXStyleSheetPropertyValuePart;
import consulo.xstylesheet.psi.XStyleSheetFile;
import consulo.xstylesheet.psi.XStyleSheetRoot;
import org.intellij.plugins.postcss.PostCssLanguage;
import org.intellij.plugins.postcss.lexer.PostCssTokenTypes;
import org.intellij.plugins.postcss.psi.PostCssSimpleVariableDeclaration;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;

public class PostCssSimpleVariableReference extends PsiReferenceBase<PsiElement> implements EmptyResolveMessageProvider {
    private static final ResolveCache.AbstractResolver<PostCssSimpleVariableReference, PostCssSimpleVariableDeclaration> RESOLVER =
        (reference, incompleteCode) -> {
            String varName = reference.getValue();
            if (varName.isEmpty()) {
                return null;
            }
            SimpleReference<PostCssSimpleVariableDeclaration> result = SimpleReference.create();
            processSimpleVariableDeclarations(reference.getElement(), element -> {
                if (varName.equals(element.getName())) {
                    result.set(element);
                    return false;
                }
                return true;
            });
            return result.get();
        };

    public PostCssSimpleVariableReference(PsiElement element) {
        super(element);
    }

    @Override
    protected TextRange calculateDefaultRangeInElement() {
        String text = myElement.getText();
        if (text.startsWith("$(")) {
            if (text.endsWith(")")) {
                return TextRange.create(2, myElement.getTextLength() - 1); // interpolation :$(foo)
            }
            else {
                return TextRange.create(2, myElement.getTextLength()); // incomplete interpolation :$(foo
            }
        }
        return TextRange.create(1, myElement.getTextLength()); // skip leading $ in $foo
    }

    @Override
    public LocalizeValue buildUnresolvedMessage(String referenceText) {
        return PostCssLocalize.inspectionsUnresolvedVariable(getCanonicalText());
    }

    @Override
    public @Nullable PsiElement resolve() {
        return ResolveCache.getInstance(myElement.getProject()).resolveWithCaching(this, RESOLVER, false, false);
    }

    @Override
    public Object[] getVariants() {
        List<LookupElement> result = new ArrayList<>();
        processSimpleVariableDeclarations(myElement, element -> {
            LookupElementBuilder lookup = LookupElementBuilder.create(element).withIcon(PlatformIconGroup.nodesVariable());
            PsiXStyleSheetPropertyValuePart[] initializer = element.getInitializer();
            if (initializer.length > 0) {
                lookup = lookup.withTailText(" " + getText(initializer), true);
            }
            result.add(lookup);
            return true;
        });
        return result.toArray();
    }

    @Override
    public PsiElement handleElementRename(String newElementName) throws IncorrectOperationException {
        String text = myElement.getText();
        String newText;
        if (text.startsWith("$(")) {
            newText = "$(" + newElementName + ")";
        }
        else {
            newText = "$" + newElementName;
        }
        PsiFile file = PsiFileFactory.getInstance(myElement.getProject()).createFileFromText("dummy.pcss", PostCssLanguage.INSTANCE, newText);
        PsiElement oldVarToken = myElement.getFirstChild();
        PsiElement newVarToken = PsiTreeUtil.getDeepestFirst(file);
        if (oldVarToken != null &&
            oldVarToken.getNode().getElementType() == PostCssTokenTypes.POST_CSS_SIMPLE_VARIABLE_TOKEN &&
            newVarToken.getNode().getElementType() == PostCssTokenTypes.POST_CSS_SIMPLE_VARIABLE_TOKEN) {
            oldVarToken.replace(newVarToken);
        }
        return myElement;
    }

    private static String getText(PsiXStyleSheetPropertyValuePart[] parts) {
        PsiElement first = parts[0];
        PsiElement last = parts[parts.length - 1];
        CharSequence fileText = Objects.requireNonNull(first.getContainingFile()).getViewProvider().getContents();
        return fileText.subSequence(first.getTextRange().getStartOffset(), last.getTextRange().getEndOffset()).toString();
    }

    private static void processSimpleVariableDeclarations(PsiElement context, Predicate<PostCssSimpleVariableDeclaration> processor) {
        XStyleSheetRoot rulesetList = PsiTreeUtil.getParentOfType(context, XStyleSheetRoot.class);
        if (rulesetList == null) {
            return;
        }
        if (!processSimpleVarsInRulesetList(rulesetList, processor)) {
            return;
        }
        PsiFile contextFile = context.getContainingFile();
        if (contextFile == null) {
            return;
        }
        Set<VirtualFile> otherFiles = CssUtil.getImportedFiles(contextFile, context, true);
        for (VirtualFile otherFile : otherFiles) {
            PsiFile otherPsiFile = contextFile.getManager().findFile(otherFile);
            if (otherPsiFile instanceof XStyleSheetFile otherStylesheet && !otherFile.equals(contextFile.getVirtualFile())) {
                XStyleSheetRoot otherRulesetList = PsiTreeUtil.findChildOfType(otherStylesheet, XStyleSheetRoot.class);
                if (otherRulesetList != null) {
                    if (!processSimpleVarsInRulesetList(otherRulesetList, processor)) {
                        return;
                    }
                }
            }
        }
    }

    private static boolean processSimpleVarsInRulesetList(XStyleSheetRoot rulesetList,
                                                          Predicate<PostCssSimpleVariableDeclaration> processor) {
        PsiElement child = rulesetList.getLastChild();
        while (child != null) {
            if (child instanceof PostCssSimpleVariableDeclaration declaration) {
                if (!processor.test(declaration)) {
                    return false;
                }
            }
            child = child.getPrevSibling();
        }
        return true;
    }
}
