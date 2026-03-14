/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED */
package com.mitsubishielectric.ahu.efw.melcocertprovider;

import static org.junit.Assert.assertEquals;
import static org.powermock.api.support.membermodification.MemberMatcher.method;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.CertificateVerificationStatus;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.ConfigType;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MelcoCertProvider.class})
@SuppressStaticInitializationFor({
    "com.mitsubishielectric.ahu.efw.melcocertprovider.MelcoCertProvider"
})
public class MelcoCertProviderTest {
    private MelcoCertProvider melcoCertProvider;

    @Before
    public void init() {
        suppress(method(MelcoCertProvider.class, "nativeInit"));
        suppress(method(MelcoCertProvider.class, "nativeFinalize"));
        suppress(method(MelcoCertProvider.class, "nativeVerifyCert"));
        suppress(method(MelcoCertProvider.class, "nativeAddCertToChain"));
        suppress(method(MelcoCertProvider.class, "nativeSetSubjectName"));
    }

    @Test
    public void initNormalFlow() {
        ConfigType configType = ConfigType.SAM;
        assertEquals(0, melcoCertProvider.init(configType));
    }

    @Test
    public void finishNormalFlow() {
        long handle = 1;
        melcoCertProvider.finish(handle);
    }

    @Test
    public void verifyCertificateNormalFlow() {
        byte[] cert = "test".getBytes();
        long handle = 1;
        assertEquals(
                CertificateVerificationStatus.OK,
                melcoCertProvider.verifyCertificate(handle, cert));
    }

    @Test
    public void addCertToChainNormalFlow() throws Exception {
        byte[] cert = "test".getBytes();
        long handle = 1;
        melcoCertProvider.addCertToChain(handle, cert);
    }

    @Test
    public void setSubjectNameNormalFlow() throws Exception {
        String subjectName = "test";
        long handle = 1;
        melcoCertProvider.setSubjectName(handle, subjectName);
    }
}
