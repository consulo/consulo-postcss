package org.intellij.plugins.postcss.inspections;

import consulo.it.CodeInsightTestFixture;
import consulo.it.HighlightFix;
import consulo.language.editor.impl.internal.inspection.scheme.InspectionProfileImpl;
import consulo.language.editor.inspection.InspectionTool;
import consulo.language.editor.inspection.scheme.InspectionProjectProfileManager;
import consulo.language.editor.rawHighlight.HighlightInfo;
import consulo.language.psi.PsiDocumentManager;
import consulo.project.Project;
import consulo.undoRedo.CommandProcessor;
import org.intellij.plugins.postcss.PostCssTestUtils;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Runs a PostCSS quick fix test: configureByFile, findSingleIntention(message), launchAction,
 * checkResultByFile(..._after.pcss). consulo-it has no editor, so the fixes registered on the highlighting at the caret
 * are applied without it.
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

        List<HighlightFix> fixes = new ArrayList<>();
        for (HighlightInfo info : fixture.doHighlighting()) {
            if (info.getStartOffset() <= caret && caret <= info.getEndOffset()) {
                for (HighlightFix fix : fixture.getFixes(info)) {
                    if (fix.getText().get().equals(expectedText) && !fixes.contains(fix)) {
                        fixes.add(fix);
                    }
                }
            }
        }
        assertEquals(1, fixes.size(), "intentions '" + message + "' at the caret: " + fixes);
        HighlightFix fix = fixes.get(0);

        project.getUIAccess().giveAndWait(() -> CommandProcessor.getInstance().newCommand().project(project).inWriteAction().run(() -> {
            fix.apply();
            PsiDocumentManager documentManager = PsiDocumentManager.getInstance(project);
            documentManager.doPostponedOperationsAndUnblockDocument(fixture.getDocument());
            documentManager.commitAllDocuments();
        }));

        String expected = PostCssTestUtils.loadText(dataDir + name + "_after.pcss").replace("<caret>", "");
        assertEquals(expected, PostCssTestUtils.getText(fixture));
    }
}
