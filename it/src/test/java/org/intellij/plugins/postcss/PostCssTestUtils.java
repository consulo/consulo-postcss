package org.intellij.plugins.postcss;

import consulo.application.ReadAction;
import consulo.document.Document;
import consulo.it.CodeInsightTestFixture;
import consulo.undoRedo.CommandProcessor;
import consulo.language.psi.PsiDocumentManager;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiManager;
import consulo.language.psi.PsiNameIdentifierOwner;
import consulo.language.psi.PsiNamedElement;
import consulo.language.psi.PsiPolyVariantReference;
import consulo.language.psi.PsiRecursiveElementWalkingVisitor;
import consulo.language.psi.PsiReference;
import consulo.language.psi.ResolveResult;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.project.Project;
import consulo.virtualFileSystem.VirtualFile;
import consulo.virtualFileSystem.util.VirtualFileVisitor;
import consulo.virtualFileSystem.util.VirtualFileUtil;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.List;
import java.util.Objects;

/**
 * Helpers replacing the parts of JetBrains' light fixture that consulo-it doesn't provide. consulo-it binds no
 * PsiSearchHelper and cannot run RenameProcessor, so find usages counts the references of the project files that point
 * to the element, and rename does what RenameProcessor does: renames the element and every reference to it.
 */
public final class PostCssTestUtils {
    private PostCssTestUtils() {
    }

    private static final String[] LOCALIZE_LIBRARIES = {"consulo.postcss.PostCssLocalize", "consulo.css.CssLocalize"};

    /**
     * consulo-it loads no localize library, so problem descriptions are the ids of their keys
     * ({@code consulo.postcss.PostCssLocalize@annotator.custom.media.name.should.not.be.empty}). JetBrains' test data
     * expects texts; this turns every {@code descr="text"} with a known text into the id of its key.
     */
    public static String toLocalizeKeyIds(String markedUpText) throws IOException {
        Map<String, String> idsByText = localizeKeyIdsByText();
        Matcher matcher = DESCRIPTION.matcher(markedUpText);
        StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            String id = idsByText.get(matcher.group(1));
            matcher.appendReplacement(result, Matcher.quoteReplacement("descr=\"" + (id != null ? id : matcher.group(1)) + "\""));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    /**
     * The id of the localize key whose (English) text is {@code text}, or {@code text} itself when there is none.
     */
    public static String toLocalizeKeyId(String text) throws IOException {
        return localizeKeyIdsByText().getOrDefault(text, text);
    }

    private static Map<String, String> localizeKeyIdsByText() throws IOException {
        Map<String, String> idsByText = new HashMap<>();
        for (String library : LOCALIZE_LIBRARIES) {
            String yaml = loadText("LOCALIZE-LIB/en_US/" + library + ".yaml");
            String key = null;
            for (String line : yaml.split("\n")) {
                if (!line.startsWith(" ") && line.endsWith(":")) {
                    key = line.substring(0, line.length() - 1);
                }
                else if (key != null && line.trim().startsWith("text:")) {
                    String text = line.trim().substring("text:".length()).trim();
                    if (text.length() >= 2 && text.startsWith("\"") && text.endsWith("\"")) {
                        text = text.substring(1, text.length() - 1).replace("\\\"", "\"");
                    }
                    idsByText.putIfAbsent(text, library + "@" + key);
                }
            }
        }
        return idsByText;
    }

    private static final Pattern DESCRIPTION = Pattern.compile("descr=\"([^\"]*)\"");

    public static String loadText(String resourcePath) throws IOException {
        try (InputStream stream = PostCssTestUtils.class.getResourceAsStream("/" + resourcePath)) {
            Objects.requireNonNull(stream, resourcePath);
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    /**
     * JetBrains: TargetElementUtil.findTargetElement(editor, ELEMENT_NAME_ACCEPTED | REFERENCED_ELEMENT_ACCEPTED).
     */
    public static PsiElement findTargetElement(CodeInsightTestFixture fixture) {
        PsiReference reference = findReference(fixture);
        if (reference != null) {
            PsiElement resolved = ReadAction.compute(() -> resolve(reference));
            if (resolved != null) {
                return resolved;
            }
        }
        int offset = fixture.getExpectedHighlightingData().getCaretOffset();
        PsiElement named = ReadAction.compute(() -> {
            PsiElement leaf = fixture.getFile().findElementAt(offset);
            return PsiTreeUtil.getParentOfType(leaf, PsiNameIdentifierOwner.class, false);
        });
        return Objects.requireNonNull(named, "no named element at the caret");
    }

    /**
     * JetBrains: TargetElementUtil.findReference(editor) - the reference at the caret, or right before it ("$foo<caret>").
     */
    public static @Nullable PsiReference findReference(CodeInsightTestFixture fixture) {
        int offset = fixture.getExpectedHighlightingData().getCaretOffset();
        PsiFile file = fixture.getFile();
        return ReadAction.compute(() -> {
            PsiReference reference = file.findReferenceAt(offset);
            return reference != null || offset == 0 ? reference : file.findReferenceAt(offset - 1);
        });
    }

    public static @Nullable PsiElement resolve(PsiReference reference) {
        if (reference instanceof PsiPolyVariantReference polyVariantReference) {
            ResolveResult[] results = polyVariantReference.multiResolve(false);
            return results.length == 0 ? null : results[0].getElement();
        }
        return reference.resolve();
    }

    /**
     * JetBrains: myFixture.findUsages(element)
     */
    public static List<PsiReference> findUsages(Project project, PsiElement target) {
        return ReadAction.compute(() -> {
            List<PsiReference> usages = new ArrayList<>();
            for (PsiFile file : projectFiles(project)) {
                file.accept(new PsiRecursiveElementWalkingVisitor() {
                    @Override
                    public void visitElement(PsiElement element) {
                        for (PsiReference reference : element.getReferences()) {
                            if (reference.isReferenceTo(target)) {
                                usages.add(reference);
                            }
                        }
                        super.visitElement(element);
                    }
                });
            }
            return usages;
        });
    }

    /**
     * JetBrains: myFixture.renameElementAtCaret(newName) / testRename()
     */
    public static void rename(CodeInsightTestFixture fixture, String newName) {
        Project project = fixture.getProject();
        PsiElement target = findTargetElement(fixture);
        List<PsiReference> usages = findUsages(project, target);
        project.getUIAccess().giveAndWait(() -> CommandProcessor.getInstance().newCommand().project(project).inWriteAction().run(() -> {
            for (PsiReference usage : usages) {
                usage.handleElementRename(newName);
            }
            ((PsiNamedElement) target).setName(newName);
            PsiDocumentManager documentManager = PsiDocumentManager.getInstance(project);
            documentManager.doPostponedOperationsAndUnblockDocument(fixture.getDocument());
            documentManager.commitAllDocuments();
        }));
    }

    public static String getText(CodeInsightTestFixture fixture) {
        Document document = fixture.getDocument();
        return ReadAction.compute(document::getText);
    }

    private static List<PsiFile> projectFiles(Project project) {
        List<PsiFile> files = new ArrayList<>();
        VirtualFile root = project.getBaseDir();
        if (root == null) {
            return files;
        }
        VirtualFileUtil.visitChildrenRecursively(root, new VirtualFileVisitor<Object>() {
            @Override
            public boolean visitFile(VirtualFile file) {
                if (!file.isDirectory()) {
                    PsiFile psiFile = PsiManager.getInstance(project).findFile(file);
                    if (psiFile != null) {
                        files.add(psiFile);
                    }
                }
                return true;
            }
        });
        return files;
    }
}
