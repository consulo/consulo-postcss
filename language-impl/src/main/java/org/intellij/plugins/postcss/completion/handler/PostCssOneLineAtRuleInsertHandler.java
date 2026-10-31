package org.intellij.plugins.postcss.completion.handler;

import consulo.codeEditor.Editor;
import consulo.codeEditor.util.EditorModificationUtil;
import consulo.language.editor.completion.lookup.InsertHandler;
import consulo.language.editor.completion.lookup.InsertionContext;
import consulo.language.editor.completion.lookup.LookupElement;

public class PostCssOneLineAtRuleInsertHandler implements InsertHandler<LookupElement> {
    @Override
    public void handleInsert(InsertionContext context, LookupElement item) {
        Editor editor = context.getEditor();
        typeOrMove(editor, ' ');
        int offset = skipWhiteSpaces(editor, editor.getCaretModel().getOffset());
        CharSequence text = editor.getDocument().getCharsSequence();
        if (offset >= text.length() || text.charAt(offset) != ';') {
            EditorModificationUtil.insertStringAtCaret(editor, ";", false, false);
        }
    }

    // JetBrains: CssEditorUtil.typeOrMove()
    private static void typeOrMove(Editor editor, char c) {
        int offset = editor.getCaretModel().getOffset();
        CharSequence text = editor.getDocument().getCharsSequence();
        if (offset < text.length() && text.charAt(offset) == c) {
            editor.getCaretModel().moveToOffset(offset + 1);
        }
        else {
            EditorModificationUtil.insertStringAtCaret(editor, String.valueOf(c));
        }
    }

    // JetBrains: CssEditorUtil.skipWhiteSpaces()
    private static int skipWhiteSpaces(Editor editor, int offset) {
        CharSequence text = editor.getDocument().getCharsSequence();
        int result = offset;
        while (result < text.length() && Character.isWhitespace(text.charAt(result))) {
            result++;
        }
        return result;
    }
}
