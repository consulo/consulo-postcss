package org.intellij.plugins.postcss.inspections;

import consulo.it.CodeInsightTestFixture;
import consulo.language.editor.impl.internal.inspection.scheme.InspectionProfileImpl;
import consulo.language.editor.inspection.InspectionTool;
import consulo.language.editor.inspection.scheme.InspectionProjectProfileManager;
import consulo.language.editor.intention.IntentionAction;
import consulo.language.editor.rawHighlight.HighlightInfo;
import consulo.language.psi.PsiDocumentManager;
import consulo.project.Project;
import consulo.undoRedo.CommandProcessor;
import org.intellij.plugins.postcss.PostCssTestUtils;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Port of JetBrains' PostCssQuickFixTest: configureByFile, findSingleIntention(message), launchAction,
 * checkResultByFile(..._after.pcss). consulo-it has no editor, so the fixes registered on the highlighting at the caret
 * are invoked directly (inspection fixes are QuickFixWrapper, which doesn't use the editor).
 */
final class PostCssQuickFixTestUtil {
    private PostCssQuickFixTestUtil() {
    }

    static void doTest(CodeInsightTestFixture fixture,
                       Class<? extends InspectionTool> inspection,
                       String dataDir,
                       String name,
                       String message) throws Exception {
        Project project = fixture.getProject();
        fixture.enableInspections(inspection);
        InspectionProfileImpl profile = (InspectionProfileImpl) InspectionProjectProfileManager.getInstance(project).getCurrentProfile();
        profile.enableTool(fixture.getInspectionToolWrapper(inspection).getShortName(), project);

        fixture.configureByText(name + ".pcss", PostCssTestUtils.loadText(dataDir + name + ".pcss"));
        int caret = fixture.getExpectedHighlightingData().getCaretOffset();
        String expectedText = PostCssTestUtils.toLocalizeKeyId(message);

        List<IntentionAction> actions = new ArrayList<>();
        for (HighlightInfo info : fixture.doHighlighting()) {
            if (info.getStartOffset() <= caret && caret <= info.getEndOffset()) {
                info.forEachQuickFix((action, range) -> {
                    if (action.getText().get().equals(expectedText) && !actions.contains(action)) {
                        actions.add(action);
                    }
                });
            }
        }
        assertEquals(1, actions.size(), "intentions '" + message + "' at the caret: " + actions);
        IntentionAction action = actions.get(0);

        project.getUIAccess().giveAndWait(() -> CommandProcessor.getInstance().newCommand().project(project).inWriteAction().run(() -> {
            action.invoke(project, null, fixture.getFile());
            PsiDocumentManager documentManager = PsiDocumentManager.getInstance(project);
            documentManager.doPostponedOperationsAndUnblockDocument(fixture.getDocument());
            documentManager.commitAllDocuments();
        }));

        String expected = PostCssTestUtils.loadText(dataDir + name + "_after.pcss").replace("<caret>", "");
        assertEquals(expected, PostCssTestUtils.getText(fixture));
    }
}
