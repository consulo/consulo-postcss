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

import org.jspecify.annotations.NullMarked;

@NullMarked
module consulo.postcss.language.impl {
    requires consulo.application.api;
    requires consulo.base.icon.library;
    requires consulo.color.scheme.api;
    requires consulo.code.editor.api;
    requires consulo.document.api;
    requires consulo.ide.api;
    requires consulo.file.editor.api;
    requires consulo.language.copyright.api;
    requires consulo.application.content.api;
    requires consulo.language.code.style.api;
    requires consulo.language.api;
    requires consulo.language.impl;
    requires consulo.language.editor.api;
    requires consulo.localize.api;
    requires consulo.navigation.api;
    requires consulo.project.api;
    requires consulo.ui.api;
    requires consulo.usage.api;
    requires consulo.util.lang;
    requires consulo.virtual.file.system.api;

    requires consulo.css.xstylesheet.api;
    requires consulo.css.language.impl;
    requires consulo.css;
    requires com.intellij.xml.api;
    requires com.intellij.xml.editor.api;
    requires com.intellij.xml;

    exports consulo.postcss.icon;
    exports consulo.postcss.localize;
    exports org.intellij.plugins.postcss;
    exports org.intellij.plugins.postcss.completion;
    exports org.intellij.plugins.postcss.copyright;
    exports org.intellij.plugins.postcss.completion.handler;
    exports org.intellij.plugins.postcss.actions;
    exports org.intellij.plugins.postcss.formatter;
    exports org.intellij.plugins.postcss.highlighting;
    exports org.intellij.plugins.postcss.settings;
    exports org.intellij.plugins.postcss.inspections;
    exports org.intellij.plugins.postcss.inspections.suppress;
    exports org.intellij.plugins.postcss.lexer;
    exports org.intellij.plugins.postcss.parser;
    exports org.intellij.plugins.postcss.psi;
    exports org.intellij.plugins.postcss.psi.impl;
    exports org.intellij.plugins.postcss.psi.stubs;
    exports org.intellij.plugins.postcss.psi.stubs.types;
    exports org.intellij.plugins.postcss.references;
    exports org.intellij.plugins.postcss.usages;
}
