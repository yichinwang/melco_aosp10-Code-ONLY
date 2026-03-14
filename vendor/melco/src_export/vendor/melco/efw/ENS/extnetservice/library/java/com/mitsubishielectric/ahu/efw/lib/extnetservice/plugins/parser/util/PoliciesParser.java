/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.util;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.ATTR_PACKAGE_BLOCK_TYPE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.ATTR_POLICY;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.EMPTY_STRING;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.NETWORK_POLICY_ALLOW;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.PACKAGE_BLOCK_BELONGS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.PACKAGE_BLOCK_MATCHES;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_AID_LIST;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_ITEM;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_RESTRICTION;

import android.net.NetworkPolicyRule;
import android.net.NetworkPolicyType;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import java.util.ArrayList;
import java.util.List;

/** Utility class for network policy rules parsing from XML config. */
public final class PoliciesParser {

    /** Private constructor. */
    private PoliciesParser() {}

    /**
     * Gets list of network policy rules from network agent config. Rules objects are constructed
     * from parsed XML data about config.
     *
     * @param rootNode parsed network agent config
     * @return list of network policy rules
     */
    public static List<NetworkPolicyRule> getPoliciesList(IReader rootNode) {
        List<NetworkPolicyRule> result = new ArrayList<>();
        IReader policy = rootNode.getChildElement(TAG_RESTRICTION);
        for (IReader rule : policy.getAllChildElements()) {
            final boolean isBlocked = isBlockedByDefault(rule.getAttributeValue(ATTR_POLICY));
            List<IReader> items = rule.getChildElements(TAG_ITEM);
            List<String> itemsValues = rule.getTagValues(TAG_ITEM);
            for (int i = 0; i < items.size(); i++) {
                NetworkPolicyType type;
                if (TAG_AID_LIST.equals(rule.getName())) {
                    type = NetworkPolicyType.AID;
                } else {
                    type = getPolicyType(items.get(i).getAttributeValue(ATTR_PACKAGE_BLOCK_TYPE));
                }
                if (type != null) {
                    result.add(
                            new NetworkPolicyRule(
                                    type, itemsValues.get(i).replace("\\", ""), isBlocked));
                }
            }
        }
        return result;
    }

    /**
     * Converts string representation of policy to boolean blocked flag.
     *
     * @param policy string representation of policy attribute (allow/deny)
     * @return true if policy is "deny" and false otherwise
     */
    public static boolean isBlockedByDefault(String policy) {
        return !NETWORK_POLICY_ALLOW.equals(policy);
    }

    /**
     * Converts string representation of policy type to relevant enum value.
     *
     * @param type string representation of policy type attribute
     * @return relevant policy type from {@link NetworkPolicyType} enum or null if attribute has
     *     invalid value
     */
    private static NetworkPolicyType getPolicyType(String type) {
        NetworkPolicyType policyType = null;
        switch (type) {
            case PACKAGE_BLOCK_MATCHES:
                policyType = NetworkPolicyType.PACKAGE_MATCHES;
                break;
            case PACKAGE_BLOCK_BELONGS:
                policyType = NetworkPolicyType.PACKAGE_BELONGS;
                break;
            case EMPTY_STRING:
                policyType = NetworkPolicyType.AID;
                break;
            default:
                break;
        }
        return policyType;
    }
}
