/* COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED */

package com.mitsubishielectric.ahu.efw.firewall;

import static junit.framework.Assert.assertFalse;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

public class RuleParserTest {

    private final String validRule = "ver=v6";
    private final String invalidRuleFormat = "ver=";
    private final String invalidRulePairs = "ver&+=v6";

    @Before
    public void init() {}

    @Test
    public void RuleParserTestParseNormalFlow() {
        RuleParser ruleParser = new RuleParser();
        assertTrue(ruleParser.parse(validRule));
        assertThat("v6", is(ruleParser.getValue("ver")));
        assertThat(null, is(ruleParser.getValue("ver33")));
    }

    @Test
    public void RuleParserTestParseNegativeFormat() {
        RuleParser ruleParser = new RuleParser();
        assertFalse(ruleParser.parse(invalidRuleFormat));
    }

    @Test
    public void RuleParserTestParseNegativePairs() {
        RuleParser ruleParser = new RuleParser();
        assertFalse(ruleParser.parse(invalidRulePairs));
    }
}
