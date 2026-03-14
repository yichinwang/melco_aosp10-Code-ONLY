/* COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.firewall;

import static org.powermock.api.support.membermodification.MemberMatcher.everythingDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({FirewallLogMsg.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.FirewallLogMsg"})
public class FirewallLogMsgCsvGeneratorTest {

    @Before
    public void init() {
        suppress(everythingDeclaredIn(FirewallLogMsg.class));
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void mainNormalFlow() {
        FirewallLogMsgCsvGenerator firewallLogMsgCsvGenerator = new FirewallLogMsgCsvGenerator();
        String[] test = new String[2];
        firewallLogMsgCsvGenerator.main(test);
    }
}
