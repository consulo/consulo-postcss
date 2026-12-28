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

import consulo.language.codeStyle.localize.CodeStyleLocalize;
import consulo.language.codeStyle.property.CodeStyleProperty;
import consulo.language.codeStyle.property.CodeStylePropertyGroup;
import consulo.postcss.localize.PostCssLocalize;

/**
 * The options of PostCSS which the other languages do not have.
 *
 * @author VISTALL
 * @since 2026-12-28
 */
public final class PostCssCodeStyle {
    public static final CodeStylePropertyGroup GROUP = CodeStylePropertyGroup.create("PostCssCodeStyleSettings");

    /**
     * {@code false} for the block comments of CSS.
     */
    public static final CodeStyleProperty<Boolean> COMMENTS_INLINE_STYLE = GROUP.bool("COMMENTS_INLINE_STYLE")
        .title(PostCssLocalize.codeStyleCommentsInlineStyle())
        .section(CodeStyleLocalize.titleNamingCommentCode())
        .defaultValue(true)
        .build();

    private PostCssCodeStyle() {
    }
}
