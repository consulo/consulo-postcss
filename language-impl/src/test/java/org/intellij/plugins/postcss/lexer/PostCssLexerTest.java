package org.intellij.plugins.postcss.lexer;

import consulo.language.ast.IElementType;
import consulo.language.lexer.Lexer;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Port of JetBrains' PostCssLexerTest. The expected token dumps are Consulo's own (the token types are consulo-css ones):
 * a missing {@code .txt} is written from the current output and the test fails once.
 */
public class PostCssLexerTest {
    private static final Path DATA = Path.of("src/test/resources/lexer");

    @Test
    public void testComments() throws Exception {
        doTest("comments");
    }

    @Test
    public void testAmpersand() throws Exception {
        doTest("ampersand");
    }

    @Test
    public void testNest() throws Exception {
        doTest("nest");
    }

    @Test
    public void testCustomSelector() throws Exception {
        doTest("customSelector");
    }

    @Test
    public void testHashSignInId() throws Exception {
        doTest("hashSignInId");
    }

    @Test
    public void testHashSignInPseudoFunction() throws Exception {
        doTest("hashSignInPseudoFunction");
    }

    @Test
    public void testGreaterOrEqual() throws Exception {
        doTest("greaterOrEqual");
    }

    @Test
    public void testLessAndLessOrEqual() throws Exception {
        doTest("lessAndLessOrEqual");
    }

    @Test
    public void testCustomMedia() throws Exception {
        doTest("customMedia");
    }

    private static void doTest(String name) throws IOException {
        String text = Files.readString(DATA.resolve(name + ".pcss"), StandardCharsets.UTF_8);
        String actual = printTokens(new PostCssLexer(), text);
        Path expectedFile = DATA.resolve(name + ".txt");
        if (!Files.exists(expectedFile)) {
            Files.writeString(expectedFile, actual, StandardCharsets.UTF_8);
            fail("No expected file " + expectedFile + ", created from the current output");
        }
        assertEquals(Files.readString(expectedFile, StandardCharsets.UTF_8), actual);
    }

    /**
     * JetBrains' LexerTestCase.printTokens format: {@code TYPE ('text')} per token.
     */
    private static String printTokens(Lexer lexer, CharSequence text) {
        StringBuilder result = new StringBuilder();
        lexer.start(text);
        IElementType type;
        while ((type = lexer.getTokenType()) != null) {
            String tokenText = text.subSequence(lexer.getTokenStart(), lexer.getTokenEnd()).toString()
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
            result.append(type).append(" ('").append(tokenText).append("')\n");
            lexer.advance();
        }
        return result.toString();
    }
}
