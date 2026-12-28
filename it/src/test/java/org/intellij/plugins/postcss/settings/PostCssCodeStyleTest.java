/*
 * Copyright 2013-2026 consulo.io
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.intellij.plugins.postcss.settings;

import consulo.application.ReadAction;
import consulo.application.WriteAction;
import consulo.application.internal.TransferredWriteActionService;
import consulo.it.CodeInsightTestFixture;
import consulo.it.HeadlessProjectExtension;
import consulo.language.Commenter;
import consulo.language.codeStyle.CodeStyleManager;
import consulo.language.codeStyle.CodeStyleSettings;
import consulo.language.codeStyle.CodeStyleSettingsManager;
import consulo.language.codeStyle.internal.state.CodeStyleSchemeState;
import consulo.language.codeStyle.internal.state.CodeStyleXml;
import consulo.language.codeStyle.property.CodeStyleValues;
import consulo.language.codeStyle.property.StandardCodeStyle;
import consulo.language.psi.PsiDocumentManager;
import consulo.language.psi.PsiFile;
import consulo.project.Project;
import consulo.undoRedo.CommandProcessor;
import consulo.util.jdom.JDOMUtil;
import org.intellij.plugins.postcss.PostCssCommentProvider;
import org.intellij.plugins.postcss.PostCssLanguage;
import org.intellij.plugins.postcss.PostCssTestUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.StringReader;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The code style of PostCSS, from the saved state to its users.
 *
 * @author VISTALL
 * @since 2026-12-28
 */
@ExtendWith(HeadlessProjectExtension.class)
public class PostCssCodeStyleTest {
    /**
     * As the versions before the properties have written it.
     */
    private static final String OLD_XML = """
        <value version="173">
          <PostCssCodeStyleSettings>
            <option name="COMMENTS_INLINE_STYLE" value="false" />
          </PostCssCodeStyleSettings>
          <codeStyleSettings language="PostCSS">
            <option name="KEEP_BLANK_LINES_IN_CODE" value="1" />
          </codeStyleSettings>
        </value>
        """;

    private int myFileCount;

    @Test
    public void oldSettingsAreRead() throws Exception {
        CodeStyleSettings settings = new CodeStyleSettings();
        settings.loadState(CodeStyleXml.readScheme(JDOMUtil.load(new StringReader(OLD_XML))));
        CodeStyleValues values = settings.getValues(PostCssLanguage.INSTANCE);
        assertThat(values.get(PostCssCodeStyle.COMMENTS_INLINE_STYLE)).isFalse();
        assertThat(values.get(StandardCodeStyle.KEEP_BLANK_LINES_IN_CODE)).isEqualTo(1);

        CodeStyleSchemeState state = settings.getState();
        assertThat(state.xml).as("nothing is left as xml").isNull();
        CodeStyleSettings again = new CodeStyleSettings();
        again.loadState(state);
        assertThat(again.getValues(PostCssLanguage.INSTANCE).isSame(settings.getValues(PostCssLanguage.INSTANCE))).isTrue();
    }

    @Test
    public void nothingIsWrittenForDefaults() {
        CodeStyleSchemeState state = new CodeStyleSettings().getState();
        assertThat(state.getGroup("PostCssCodeStyleSettings")).isNull();
        assertThat(state.getLanguage("PostCSS")).isNull();
    }

    @Test
    public void lineCommentsFollowTheOption(CodeInsightTestFixture fixture) throws Exception {
        CodeStyleSettings settings = new CodeStyleSettings();
        PsiFile file = addFile(fixture, "a {\n}\n");
        assertThat(getLineCommentPrefix(file, settings)).isEqualTo("//");

        settings.getValues(PostCssLanguage.INSTANCE).set(PostCssCodeStyle.COMMENTS_INLINE_STYLE, false);
        assertThat(getLineCommentPrefix(file, settings)).as("the block comments of CSS").isNull();
    }

    @Test
    public void indentsAreUsed(CodeInsightTestFixture fixture) throws Exception {
        String sample = PostCssTestUtils.loadText("LOCALIZE-LIB/en_US/consulo.postcss.PostCssLocalize/codeStyle/sample.pcss");
        CodeStyleSettings settings = new CodeStyleSettings();
        assertThat(format(fixture, sample, settings)).as("the sample of the page with the defaults").isEqualTo(sample);

        settings.getValues(PostCssLanguage.INSTANCE).set(StandardCodeStyle.INDENT_SIZE, 2);
        assertThat(format(fixture, sample, settings)).isEqualTo(sample.replace("    ", "  "));
    }

    private static String getLineCommentPrefix(PsiFile file, CodeStyleSettings settings) {
        CodeStyleSettingsManager manager = CodeStyleSettingsManager.getInstance(file.getProject());
        manager.setTemporarySettings(settings);
        try {
            // the editor is not asked
            Commenter commenter = ReadAction.compute(
                () -> new PostCssCommentProvider().getLineCommenter(file, null, PostCssLanguage.INSTANCE, PostCssLanguage.INSTANCE)
            );
            return commenter.getLineCommentPrefix();
        }
        finally {
            manager.dropTemporarySettings();
        }
    }

    private PsiFile addFile(CodeInsightTestFixture fixture, String text) throws Exception {
        return fixture.addFileToProject("src/f" + myFileCount++ + "/dune.pcss", text);
    }

    private String format(CodeInsightTestFixture fixture, String text, CodeStyleSettings settings) throws Exception {
        Project project = fixture.getProject();
        PsiFile file = addFile(fixture, text);
        CodeStyleSettingsManager manager = CodeStyleSettingsManager.getInstance(project);
        manager.setTemporarySettings(settings);
        try {
            WriteAction.run(() -> project.getApplication()
                .getInstance(TransferredWriteActionService.class)
                .runOnEdtWithTransferredWriteActionAndWait(() -> CommandProcessor.getInstance().newCommand().project(project)
                    .run(() -> CodeStyleManager.getInstance(project).reformatText(file, 0, file.getTextLength()))));
        }
        finally {
            manager.dropTemporarySettings();
        }
        return ReadAction.compute(() -> PsiDocumentManager.getInstance(project).getDocument(file).getText());
    }
}
