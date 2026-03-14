package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser;

import android.net.NetworkPolicyRule;
import android.net.NetworkPolicyType;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.Reader;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.util.PoliciesParser;
import java.util.List;
import junit.framework.TestCase;

public class PoliciesParserTest extends TestCase {

    public void testGetPoliciesList() {
        IReader reader = new Reader("test/res/policies/nativeifconfig.xml");
        List<NetworkPolicyRule> policyRules =
                PoliciesParser.getPoliciesList(reader.getChildElement("Network"));
        assertEquals(5, policyRules.size());

        NetworkPolicyRule policiesItem = policyRules.get(0);
        assertEquals(NetworkPolicyType.PACKAGE_MATCHES, policiesItem.getType());
        assertFalse(policiesItem.isBlocked());
        assertEquals(".foo(.|$)", policiesItem.getValue());

        policiesItem = policyRules.get(1);
        assertEquals(NetworkPolicyType.PACKAGE_BELONGS, policiesItem.getType());
        assertFalse(policiesItem.isBlocked());
        assertEquals("com.package1", policiesItem.getValue());

        policiesItem = policyRules.get(3);
        assertEquals(NetworkPolicyType.AID, policiesItem.getType());
        assertTrue(policiesItem.isBlocked());
        assertEquals("10011", policiesItem.getValue());
    }
}
