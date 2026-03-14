/**
 * @file       PersonalAccountModuleInfoTest.java
 * @brief      test case for PersonalAccountModuleInfo.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Sandeep CG.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.database;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class PersonalAccountModuleInfoTest {

    @Test
    public void test_setAccountId() {

        PersonalAccountModuleInfo moduleInfo = new PersonalAccountModuleInfo();
        moduleInfo.setAccountId(1);
        int id = moduleInfo.getAccountId();
        Assert.assertSame(1,id);

    }

    @Test
    public void test_setModuleId() {
        PersonalAccountModuleInfo moduleInfo = new PersonalAccountModuleInfo();
        moduleInfo.setModuleId(1);
        int id = moduleInfo.getModuleId();
        Assert.assertSame(1,id);
    }

    @Test
    public void test_setSettingKey() {
        PersonalAccountModuleInfo moduleInfo = new PersonalAccountModuleInfo();
        moduleInfo.setSettingKey("test");
        String id = moduleInfo.getSettingKey();
        Assert.assertSame("test",id);
    }

    @Test
    public void test_setSettingValue() {
        PersonalAccountModuleInfo moduleInfo = new PersonalAccountModuleInfo();
        moduleInfo.setSettingValue("test");
        String id = moduleInfo.getSettingValue();
        Assert.assertSame("test",id);
    }
}
