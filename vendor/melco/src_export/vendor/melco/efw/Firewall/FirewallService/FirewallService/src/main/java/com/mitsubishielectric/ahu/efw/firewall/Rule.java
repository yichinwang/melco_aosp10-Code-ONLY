/* COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.firewall;

import android.support.annotation.Nullable;
import android.util.Pair;
import java.util.LinkedList;

/** The class represents iptable compatible firewall rule */
final class Rule {
    private static final String DELIMETER = " ";
    private final LinkedList<Pair<String, String>> mRuleList = new LinkedList<>();

    /** Adds option argument pair to the rule */
    void addOptionArgPair(String option, @Nullable String argument, boolean isArgumentRequired) {
        if (isArgumentRequired && argument == null) return;
        Pair<String, String> optionArgPair = new Pair<>(option, argument);
        mRuleList.add(optionArgPair);
    }

    /** Rule gets returned as String */
    @Override
    public String toString() {
        StringBuilder ruleBuilder = new StringBuilder();
        for (Pair<String, String> entry : mRuleList) {
            ruleBuilder = ruleBuilder.append(entry.first);
            ruleBuilder = ruleBuilder.append(DELIMETER);
            if (entry.second != null) {
                ruleBuilder = ruleBuilder.append(entry.second);
                ruleBuilder = ruleBuilder.append(DELIMETER);
            }
        }
        // The rule has whitespace (DELIMETER) at the end. Let's remove it
        String resRule = ruleBuilder.toString();
        return resRule.substring(0, resRule.length() - 1);
    }
}
