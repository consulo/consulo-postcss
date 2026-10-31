package org.intellij.plugins.postcss.usages;

import consulo.annotation.component.ExtensionImpl;
import consulo.application.ReadAction;
import consulo.application.progress.ProgressManager;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiReference;
import consulo.language.psi.search.ReferencesSearch;
import consulo.language.psi.search.ReferencesSearchQueryExecutor;
import consulo.language.psi.search.RequestResultProcessor;
import consulo.language.psi.search.UsageSearchContext;
import consulo.project.util.query.QueryExecutorBase;
import org.intellij.plugins.postcss.psi.PostCssSimpleVariable;
import org.intellij.plugins.postcss.psi.PostCssSimpleVariableDeclaration;
import org.intellij.plugins.postcss.references.PostCssSimpleVariableReference;

import java.util.function.Predicate;

@ExtensionImpl
public class PostCssUsageSearcher extends QueryExecutorBase<PsiReference, ReferencesSearch.SearchParameters>
    implements ReferencesSearchQueryExecutor {
    @Override
    public void processQuery(ReferencesSearch.SearchParameters searchParameters, Predicate<? super PsiReference> processor) {
        PsiElement targetElement = searchParameters.getElementToSearch();
        if (targetElement instanceof PostCssSimpleVariableDeclaration declaration) {
            String nameWithDollar = "$" + ReadAction.compute(declaration::getName);
            searchParameters.getOptimizer().searchWord(
                nameWithDollar,
                searchParameters.getEffectiveSearchScope(),
                UsageSearchContext.IN_CODE,
                true,
                targetElement,
                new RequestResultProcessor() {
                    @Override
                    public boolean processTextOccurrence(PsiElement element, int offsetInElement, Predicate<? super PsiReference> consumer) {
                        if (!targetElement.isValid()) {
                            return false;
                        }
                        ProgressManager.checkCanceled();
                        if (element instanceof PostCssSimpleVariable) {
                            for (PsiReference reference : element.getReferences()) {
                                if (reference instanceof PostCssSimpleVariableReference && reference.isReferenceTo(targetElement)) {
                                    if (!consumer.test(reference)) {
                                        return false;
                                    }
                                }
                            }
                        }
                        return true;
                    }
                }
            );
        }
    }
}
