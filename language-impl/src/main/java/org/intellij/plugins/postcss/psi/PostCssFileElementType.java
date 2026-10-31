package org.intellij.plugins.postcss.psi;

import consulo.language.psi.stub.IStubFileElementType;
import org.intellij.plugins.postcss.PostCssLanguage;

public class PostCssFileElementType extends IStubFileElementType {
    private static final int MY_STUB_VERSION = 3;

    public PostCssFileElementType() {
        super("POST_CSS_FILE", PostCssLanguage.INSTANCE);
    }

    @Override
    public int getStubVersion() {
        return super.getStubVersion() + MY_STUB_VERSION;
    }

    @Override
    public String getExternalId() {
        return "postcss.file";
    }
}
