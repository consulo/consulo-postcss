package org.intellij.plugins.postcss.formatter;

import consulo.annotation.component.ExtensionImpl;
import consulo.css.lang.formatting.CssFormattingBlock;
import consulo.css.lang.formatting.CssFormattingModelBuilder;
import consulo.language.Language;
import consulo.language.ast.ASTNode;
import consulo.language.codeStyle.Block;
import consulo.language.codeStyle.FormattingContext;
import consulo.language.codeStyle.Spacing;
import consulo.language.codeStyle.ASTBlock;
import org.intellij.plugins.postcss.PostCssElementTypes;
import org.intellij.plugins.postcss.PostCssLanguage;
import org.jspecify.annotations.Nullable;

/**
 * JetBrains extends the closed CSS formatter (CssFormattingExtension, CssRootBlock, CssSelectorBlock, CssPropertyBlock).
 * consulo-css has a single block class without spacing rules, so only the PostCSS rule that changes the result is kept:
 * consecutive simple variable declarations are placed on separate lines. The "no forced spaces around simple variables"
 * rules of the selector and property blocks are what consulo-css does anyway (no spacing).
 */
@ExtensionImpl
public class PostCssFormattingModelBuilder extends CssFormattingModelBuilder {
    @Override
    protected Block createRootBlock(FormattingContext formattingContext) {
        int keepBlankLines = formattingContext.getCodeStyleSettings().getCommonSettings(PostCssLanguage.INSTANCE).KEEP_BLANK_LINES_IN_CODE;
        return new PostCssFormattingBlock(formattingContext.getNode(), keepBlankLines);
    }

    @Override
    public Language getLanguage() {
        return PostCssLanguage.INSTANCE;
    }

    // JetBrains: PostCssRootBlock
    private static final class PostCssFormattingBlock extends CssFormattingBlock {
        private final int myKeepBlankLines;

        private PostCssFormattingBlock(ASTNode node, int keepBlankLines) {
            super(node, null, null);
            myKeepBlankLines = keepBlankLines;
        }

        @Override
        protected Block createChildBlock(ASTNode child) {
            return new PostCssFormattingBlock(child, myKeepBlankLines);
        }

        @Override
        public @Nullable Spacing getSpacing(@Nullable Block child1, Block child2) {
            if (child1 instanceof ASTBlock block1 && child2 instanceof ASTBlock block2) {
                ASTNode node1 = block1.getNode();
                ASTNode node2 = block2.getNode();
                if (node1 != null && node2 != null &&
                    node1.getElementType() == PostCssElementTypes.POST_CSS_SIMPLE_VARIABLE_DECLARATION &&
                    node2.getElementType() == PostCssElementTypes.POST_CSS_SIMPLE_VARIABLE_DECLARATION) {
                    return Spacing.createSpacing(0, 0, 1, true, myKeepBlankLines);
                }
            }
            return super.getSpacing(child1, child2);
        }
    }
}
