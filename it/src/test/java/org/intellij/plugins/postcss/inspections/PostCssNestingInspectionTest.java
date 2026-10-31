package org.intellij.plugins.postcss.inspections;

import consulo.it.CodeInsightTestFixture;
import consulo.it.HeadlessProjectExtension;
import consulo.language.editor.impl.internal.inspection.scheme.InspectionProfileImpl;
import consulo.language.editor.inspection.scheme.InspectionProjectProfileManager;
import org.intellij.plugins.postcss.PostCssTestUtils;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Port of JetBrains' PostCssNestingInspectionTest.
 */
@ExtendWith(HeadlessProjectExtension.class)
public class PostCssNestingInspectionTest {

    @Test
    public void testNormalRulesetWithNestingSelectors(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "normalRulesetWithNestingSelectors");
    }

    @Test
    public void testNestedRulesetWithoutAmpersand(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "nestedRulesetWithoutAmpersand");
    }

    @Test
    public void testNestedRulesetWithNestWithoutAmpersand(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "nestedRulesetWithNestWithoutAmpersand");
    }

    @Test
    public void testNestedRulesetWithoutNest(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "nestedRulesetWithoutNest");
    }

    @Test
    public void testEmptyNest(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "emptyNest");
    }

    @Test
    public void testCorrectNesting(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "correctNesting");
    }

    @Test
    public void testRuleInsideMedia(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "ruleInsideMedia");
    }

    @Test
    public void testRuleInsideDocument(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "ruleInsideDocument");
    }

    @Test
    public void testRuleInsideSupports(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "ruleInsideSupports");
    }

    @Test
    public void testNestedRuleInsideMedia(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "nestedRuleInsideMedia");
    }

    @Test
    public void testNestedRuleInsideDocument(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "nestedRuleInsideDocument");
    }

    @Test
    public void testNestedRuleInsideSupports(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "nestedRuleInsideSupports");
    }

    @Test
    public void testNestedRulesetInsideNestAtRule(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "nestedRulesetInsideNestAtRule");
    }

    @Test
    public void testCustomSelectorDefinitionInsideRuleset(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "customSelectorDefinitionInsideRuleset");
    }

    @Test
    public void testCustomSelectorDefinitionInsideAtRule(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "customSelectorDefinitionInsideAtRule");
    }

    @Test
    public void testCustomSelectorWithAmpersand(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "customSelectorWithAmpersand");
    }

    @Test
    public void testCustomSelectorWithNest(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "customSelectorWithNest");
    }

    @Test
    public void testAmpersandInClass(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "ampersandInClass");
    }

    @Test
    public void testAmpersandInId(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "ampersandInId");
    }

    @Test
    public void testAmpersandInSimpleSelector(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "ampersandInSimpleSelector");
    }

    @Test
    public void testAmpersandInPseudoClass(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "ampersandInPseudoClass");
    }

    @Test
    public void testAmpersandInPseudoFunction(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "ampersandInPseudoFunction");
    }

    @Test
    public void testAmpersandInAttributes(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "ampersandInAttributes");
    }

    @Test
    public void testAmpersandWithOperators(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "ampersandWithOperators");
    }

    @Test
    public void testAmpersandInSelectorListMulti(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "ampersandInSelectorListMulti");
    }

    @Test
    public void testPseudoClassStartsWithAmpersand(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "pseudoClassStartsWithAmpersand");
    }

    @Test
    @Disabled("expects JetBrains' closed CssUnknownTargetInspection (unknown HTML element), which consulo-css doesn't have")
    public void testSimpleSelectorWithoutNestedRuleset(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "simpleSelectorWithoutNestedRuleset");
    }

    @Test
    public void testSimpleSelectorWithNestedRuleset(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "simpleSelectorWithNestedRuleset");
    }

    @Test
    public void testSimpleSelectorWithNestedRulesetInsideMedia(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, "simpleSelectorWithNestedRulesetInsideMedia");
    }

    private static void doTest(CodeInsightTestFixture fixture, String name) throws Exception {
        fixture.enableInspections(PostCssNestingInspection.class);
        // the inspection is off by default; enableInspections() only switches on the default state of a tool,
        // the tool itself has to be enabled as well
        InspectionProfileImpl profile = (InspectionProfileImpl) InspectionProjectProfileManager.getInstance(fixture.getProject()).getCurrentProfile();
        profile.enableTool(fixture.getInspectionToolWrapper(PostCssNestingInspection.class).getShortName(), fixture.getProject());
        fixture.configureByText(name + ".pcss", PostCssTestUtils.toLocalizeKeyIds(PostCssTestUtils.loadText("inspections/nesting/" + name + ".pcss")));
        fixture.checkHighlighting();
    }
}
