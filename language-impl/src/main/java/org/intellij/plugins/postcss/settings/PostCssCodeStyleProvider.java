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

import consulo.annotation.component.ExtensionImpl;
import consulo.language.Language;
import consulo.language.codeStyle.property.CodeStyleDescription;
import consulo.language.codeStyle.property.LanguageCodeStyleProvider;
import consulo.language.codeStyle.property.StandardCodeStylePages;
import consulo.language.codeStyle.property.StandardIndents;
import consulo.postcss.localize.PostCssLocalize;
import org.intellij.plugins.postcss.PostCssFileType;
import org.intellij.plugins.postcss.PostCssLanguage;

/**
 * @author VISTALL
 * @since 2026-12-28
 */
@ExtensionImpl
public final class PostCssCodeStyleProvider implements LanguageCodeStyleProvider {
    @Override
    public Language getLanguage() {
        return PostCssLanguage.INSTANCE;
    }

    @Override
    public void describe(CodeStyleDescription description) {
        description.group(PostCssCodeStyle.GROUP);

        description.indents(StandardIndents.BASIC);
        description.page(StandardCodeStylePages.INDENTS)
            .sample(PostCssLocalize.codestyleSample(), PostCssFileType.POST_CSS);

        // no sample: formatting changes no comments
        description.page(StandardCodeStylePages.CODE_GENERATION)
            .add(PostCssCodeStyle.COMMENTS_INLINE_STYLE);
    }
}
