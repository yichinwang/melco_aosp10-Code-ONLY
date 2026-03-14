/* COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED */

package com.mitsubishielectric.ahu.efw.firewall;

import static junit.framework.Assert.assertEquals;

import org.junit.Test;

public class RuleTest {

    @Test
    public void RuleTestAddArgPair() {
        Rule rule = new Rule();
        rule.addOptionArgPair("test_1", "test_2", true);
        String testRule = rule.toString();
        assertEquals("test_1 test_2", testRule);
    }

    @Test
    public void RuleTestAddTwoArgPair() {
        Rule rule = new Rule();
        rule.addOptionArgPair("test_1", "test_2", true);
        rule.addOptionArgPair("test_3", "test_4", true);
        String testRule = rule.toString();
        assertEquals("test_1 test_2 test_3 test_4", testRule);
    }

    @Test
    public void RuleTestAddArgPairWithRightEmptyParam() {
        Rule rule = new Rule();
        rule.addOptionArgPair("test_1", "", true);
        String testRule = rule.toString();
        assertEquals("test_1 ", testRule);
    }

    @Test
    public void RuleTestWithLeftEmptyParam() {
        Rule rule = new Rule();
        rule.addOptionArgPair("", "test_1", true);
        String testRule = rule.toString();
        assertEquals(" test_1", testRule);
    }

    @Test
    public void RuleTestWithRightNullParam() {
        Rule rule = new Rule();
        rule.addOptionArgPair("test_1", null, false);
        String testRule = rule.toString();
        assertEquals("test_1", testRule);
    }
}
