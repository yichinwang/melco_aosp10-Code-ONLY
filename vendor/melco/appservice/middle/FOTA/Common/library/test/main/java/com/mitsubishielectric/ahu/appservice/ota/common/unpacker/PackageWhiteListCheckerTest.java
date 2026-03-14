package com.mitsubishielectric.ahu.appservice.ota.common.unpacker;

import static org.junit.Assert.*;

import org.junit.Test;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageWhiteListChecker;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;

public class PackageWhiteListCheckerTest {

    @Test
    public void isWhiteListed() {
        assertTrue(PackageWhiteListChecker.isWhiteListed(PackageWhiteListChecker.MCPU_ENC, EEcuType.MCPU));
        assertFalse(PackageWhiteListChecker.isWhiteListed(PackageWhiteListChecker.MCPU_ENC, EEcuType.VCPU));
        assertTrue(PackageWhiteListChecker.isWhiteListed(PackageWhiteListChecker.SIRIUS_XM, EEcuType.MCPU));
        assertFalse(PackageWhiteListChecker.isWhiteListed(PackageWhiteListChecker.SIRIUS_XM, EEcuType.VCPU));

        assertTrue(PackageWhiteListChecker.isWhiteListed(PackageWhiteListChecker.DlVC_UC1_BIN, EEcuType.VCPU));
        assertFalse(PackageWhiteListChecker.isWhiteListed(PackageWhiteListChecker.DlVC_UC1_BIN, EEcuType.MCPU));
        assertTrue(PackageWhiteListChecker.isWhiteListed(SecuritySection.SIGNATURE_MAC, EEcuType.VCPU));
        assertFalse(PackageWhiteListChecker.isWhiteListed(SecuritySection.SIGNATURE_MAC, EEcuType.MCPU));
    }

}