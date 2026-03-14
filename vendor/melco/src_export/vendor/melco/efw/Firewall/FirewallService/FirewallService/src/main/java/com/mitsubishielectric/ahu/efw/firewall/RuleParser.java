/* COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.firewall;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class RuleParser {
    private final Map<String, String> mKeyValuePairs = new HashMap<>();
    private static final String KEY_VALUE_PATTERN = "\\s?(\\w+)\\s?=\\s?([^\\s]+)\\s?";

    /**
     * Parses rule data presented in following format key1=value1:key2=value2:...:keyN=valueN
     *
     * @return true if rule parsed successfully false otherwise
     */
    boolean parse(String ruleText) {
        mKeyValuePairs.clear();

        String[] pairs = ruleText.split(":");
        for (String pair : pairs) {
            if (!parseKeyValuePair(pair)) {
                return false;
            }
        }
        return true;
    }

    private boolean parseKeyValuePair(String text) {
        Pattern pattern = Pattern.compile(KEY_VALUE_PATTERN, Pattern.CASE_INSENSITIVE);
        Matcher m = pattern.matcher(text);
        if (!m.matches()) {
            return false;
        }
        String key = m.group(1);
        String val = m.group(2);
        mKeyValuePairs.put(key, val);
        return true;
    }

    /**
     * Returns parsed value by provided key
     *
     * @return value
     */
    String getValue(String key) {
        return mKeyValuePairs.get(key);
    }
}
