package com.mitsubishielectric.ahu.appservice.ota.common.unpacker;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.Error;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.BDDMockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;

@RunWith(PowerMockRunner.class)
@PrepareForTest(MelcoPL.class)
public class PackageVersionInfoTest {
    private FileSectionMCPU mcpu;
    private FileSectionVCPU vcpu;
    private PackageHeader ph;
    private PackageVersionInfo versionInfo;

    @Before
    public void setup() {
        versionInfo = new PackageVersionInfo();
        mcpu = mock(FileSectionMCPU.class);
        vcpu = mock(FileSectionVCPU.class);
        ph = mock(PackageHeader.class);
    }

    @Test
    public void getMcpuPackageVersion() {
        versionInfo.mcpuPackageVersion = "some version";
        assertEquals(versionInfo.getMcpuPackageVersion(), versionInfo.mcpuPackageVersion);
    }

    @Test
    public void getMcpuSoftware_PN_MCPU() {
        versionInfo.mcpuSoftware_PN_MCPU = "some version";
        assertEquals(versionInfo.getMcpuSoftware_PN_MCPU(), versionInfo.mcpuSoftware_PN_MCPU);
    }

    @Test
    public void getVcpuSoftware_PN_VCPU() {
        versionInfo.mcpuSoftware_PN_VCPU = "some version";
        assertEquals(versionInfo.getVcpuSoftware_PN_VCPU(), versionInfo.mcpuSoftware_PN_VCPU);
    }

    @Test
    public void setCommonPackageVersion() {
        ph.packageVersion = "some version";
        ph.formatVersion = "some version";
        versionInfo.setCommonPackageVersion(ph);
        assertEquals(versionInfo.packageVersion, ph.packageVersion);
    }

    @Test
    public void setMCPUPackageVersion() {
        mcpu.packageVersion = "some version";
        mcpu.software_PN_MCPU = "some version";
        mcpu.software_PN_VCPU = "some version";
        versionInfo.setMCPUPackageVersion(mcpu);
        assertEquals(versionInfo.getMcpuPackageVersion(), mcpu.packageVersion);
        assertEquals(versionInfo.getMcpuSoftware_PN_MCPU(), mcpu.software_PN_MCPU);
        assertEquals(versionInfo.getVcpuSoftware_PN_VCPU(), mcpu.software_PN_VCPU);
    }

    @Test
    public void addVCPUPackageVersion() {
        vcpu.software_PN_VCPU = "some version";
        versionInfo.addVCPUPackageVersion(vcpu);
        assertTrue(versionInfo.vcpuSoftware_PN_VCPU.contains(vcpu.software_PN_VCPU));
    }

    @Test
    public void checkUpdateConsistencyWithForceUpdateEnabled() {
        // Necessary to isMCPUUpdateReady and isMCPUUpdateReady to equal true
        versionInfo.mcpuSoftware_PN_MCPU = "some version";
        versionInfo.mcpuSoftware_PN_VCPU = "some version";
        PowerMockito.mockStatic(MelcoPL.class);
        BDDMockito.given(MelcoPL.isForcedUpdate()).willReturn(true);
        assertEquals("Should be no changes, when force update is enabled", versionInfo, versionInfo.checkUpdateConsistency("blind text", "blind text", "blind text"));
        assertEquals("Should be no errors, when force update is enabled", Error.ERROR_OK, versionInfo.packageError);
        assertTrue(versionInfo.isMCPUUpdateReady);
        assertTrue(versionInfo.isVCPUUpdateReady);
    }

    @Test
    public void checkUpdateConsistencyWithLowerPackageVersion() {
        PowerMockito.mockStatic(MelcoPL.class);
        BDDMockito.given(MelcoPL.isForcedUpdate()).willReturn(false);
        // Necessary to isMCPUUpdateReady and isMCPUUpdateReady to equal true
        versionInfo.mcpuSoftware_PN_MCPU = "some version";
        versionInfo.mcpuSoftware_PN_VCPU = "some version";
        versionInfo.checkUpdateConsistency("blind text", "blind text", "blind text");
        assertEquals(Error.ERROR_ROLLBACK_LOWER_VERSION, versionInfo.packageError);
        assertFalse(versionInfo.isMCPUUpdateReady);
        assertFalse(versionInfo.isVCPUUpdateReady);
    }

    @Test
    public void checkUpdateConsistencyWithLowerMcpuPackageVersion() {
        String currentPackageVersion = "aa.bb.bb";
        versionInfo.packageVersion = "aa.bb.cc";
        versionInfo.mcpuPackageVersion = "aa.aa.aa";
        // Necessary to isMCPUUpdateReady and isMCPUUpdateReady to equal true
        versionInfo.mcpuSoftware_PN_MCPU = "some version";
        versionInfo.mcpuSoftware_PN_VCPU = "some version";
        PowerMockito.mockStatic(MelcoPL.class);
        BDDMockito.given(MelcoPL.isForcedUpdate()).willReturn(false);
        versionInfo.checkUpdateConsistency(currentPackageVersion, "blind text", "blind text");
        assertEquals(Error.ERROR_ROLLBACK_LOWER_VERSION, versionInfo.packageError);
        assertFalse(versionInfo.isMCPUUpdateReady);
        assertFalse(versionInfo.isVCPUUpdateReady);
    }

    @Test
    public void checkUpdateConsistencyWithVcpuSoftware_PN_VCPUIsEmpty() {
        String currentPackageVersion = "aa.bb.bb";
        versionInfo.packageVersion = "aa.bb.cc";
        versionInfo.mcpuPackageVersion = "aa.cc.aa";
        versionInfo.mcpuSoftware_PN_MCPU = "some version";
        versionInfo.mcpuSoftware_PN_VCPU = ""; // empty
        PowerMockito.mockStatic(MelcoPL.class);
        BDDMockito.given(MelcoPL.isForcedUpdate()).willReturn(false);
        versionInfo.checkUpdateConsistency(currentPackageVersion, "blind text", "blind text");
        assertEquals(Error.ERROR_OK, versionInfo.packageError);
        assertFalse(versionInfo.isVCPUUpdateReady);
        assertTrue(versionInfo.isMCPUUpdateReady);
    }

    @Test
    public void checkUpdateConsistencyWithVcpuDataIntegrityOk() {
        String currentPackageVersion = "aa.bb.bb";
        String current_PN_MCPU = "aa.aa.aa";
        String current_PN_VCPU = "aa.aa.aa";
        versionInfo.packageVersion = "aa.bb.cc";
        versionInfo.mcpuPackageVersion = "aa.cc.aa";
        // initialize identical versions
        versionInfo.mcpuSoftware_PN_MCPU = "bb.bb.bb";
        versionInfo.mcpuSoftware_PN_VCPU = versionInfo.mcpuSoftware_PN_MCPU; // should be same
        versionInfo.vcpuSoftware_PN_VCPU.add(versionInfo.mcpuSoftware_PN_VCPU);
        PowerMockito.mockStatic(MelcoPL.class);
        BDDMockito.given(MelcoPL.isForcedUpdate()).willReturn(false);
        versionInfo.checkUpdateConsistency(currentPackageVersion, current_PN_MCPU, current_PN_VCPU);
        assertEquals(Error.ERROR_OK, versionInfo.packageError);
        assertTrue(versionInfo.isVCPUUpdateReady);
        assertTrue(versionInfo.isMCPUUpdateReady);
    }

    @Test
    public void checkUpdateConsistencyWithVcpuDataIntegrityFail() {
        String currentPackageVersion = "aa.bb.bb";
        String current_PN_MCPU = "bb.bb.bb";
        String current_PN_VCPU = "aa.aa.aa";
        versionInfo.packageVersion = "aa.bb.cc";
        versionInfo.mcpuPackageVersion = "aa.cc.aa";
        versionInfo.mcpuSoftware_PN_MCPU = "bb.bb.bb";
        versionInfo.mcpuSoftware_PN_VCPU = "cc.cc.cc";
        versionInfo.vcpuSoftware_PN_VCPU.add("dd.dd.dd");
        PowerMockito.mockStatic(MelcoPL.class);
        BDDMockito.given(MelcoPL.isForcedUpdate()).willReturn(false);
        versionInfo.checkUpdateConsistency(currentPackageVersion, current_PN_MCPU, current_PN_VCPU);
        assertEquals(Error.ERROR_OK, versionInfo.packageError);
        assertFalse(versionInfo.isVCPUUpdateReady);
        assertFalse(versionInfo.isMCPUUpdateReady);
    }

    @Test
    public void compareProducts() {
        assertEquals("Default value of v1 should be always lexicographically less then v2", -1, versionInfo.compareProducts("00.00.00", ""));
        assertEquals("Empty value of v1 should be always lexicographically less then v2", -1, versionInfo.compareProducts("", "blind text"));
        assertEquals("Empty value of v2 should be always lexicographically less then v1", 1, versionInfo.compareProducts("blind text", ""));
        assertEquals("Change of version should return lexicographic difference", 1, versionInfo.compareProducts("aa.aa.bb", "aa.aa.aa"));
        assertEquals("Change of version should return lexicographic difference", 2, versionInfo.compareProducts("aa.aa.cc", "aa.aa.aa"));
    }

    @Test
    public void compareVersions() {
        assertEquals("Empty value of v1 should be always lexicographically less then v2", -1, versionInfo.compareVersions("", "blind text"));
        assertEquals("Empty value of v2 should be always lexicographically less then v1", 1, versionInfo.compareVersions("blind text", ""));
        assertEquals("Default value of v1 should be always lexicographically less then v2", -1, versionInfo.compareVersions("00.00.00", "blind text"));
        assertEquals("First characters [XX.] in versions should be ignored", 0, versionInfo.compareVersions("CC.aa.aa", "aa.aa.aa"));
    }

    @Test
    public void printInfo() {
        try {
            // Some configuration
            String currentPackageVersion = "aa.bb.bb";
            String current_PN_MCPU = "aa.aa.aa";
            String current_PN_VCPU = "aa.aa.aa";
            versionInfo.packageVersion = "aa.bb.cc";
            versionInfo.mcpuPackageVersion = "aa.cc.aa";
            versionInfo.mcpuSoftware_PN_MCPU = "bb.bb.bb";
            versionInfo.mcpuSoftware_PN_VCPU = versionInfo.mcpuSoftware_PN_MCPU; // should be same
            versionInfo.vcpuSoftware_PN_VCPU.add(versionInfo.mcpuSoftware_PN_VCPU);
            PowerMockito.mockStatic(MelcoPL.class);
            BDDMockito.given(MelcoPL.isForcedUpdate()).willReturn(false);
            versionInfo.checkUpdateConsistency(currentPackageVersion, current_PN_MCPU, current_PN_VCPU);
            versionInfo.printInfo();
        } catch (Exception e) {
            fail("The printing must rise no exceptions");
        }
    }
}
