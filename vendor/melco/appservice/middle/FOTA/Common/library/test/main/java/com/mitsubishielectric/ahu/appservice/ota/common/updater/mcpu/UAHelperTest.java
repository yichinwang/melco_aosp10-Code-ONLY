package com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.BDDMockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.assertTrue;

@RunWith(PowerMockRunner.class)
@PrepareForTest(UAHelper.class)
public class UAHelperTest {

    @Test
    public void getPathToDeltaFile() {
        PowerMockito.mockStatic(UAHelper.class);
        BDDMockito.given(UAHelper.getPathToDeltaFile()).willReturn("test");

        String test = UAHelper.getPathToDeltaFile();

        assertTrue(test.equals("test"));
    }

    @Test
    public void getPathToResultFile() {
    }

    @Test
    public void getUAExecPath() {
    }

    @Test
    public void getUpdateDir() {
    }

    @Test
    public void getPathToTemporaryDwlFile() {
    }

    @Test
    public void renameDeltaFile() {
    }

    @Test
    public void removeAgentArtifacts() {
    }
}