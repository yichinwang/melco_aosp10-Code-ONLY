/**
 * @file PersonalAccountDatabaseTest.java
 * @brief Test class for PersonalAccountDatabase.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Shimly Ramesh.
 */
package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm;

import android.os.Parcel;
import android.os.Parcelable;

import junit.framework.TestCase;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

@RunWith(PowerMockRunner.class)
@PrepareForTest({AbstractCommand.class})
public class AbstractCommandTest extends TestCase {
    @InjectMocks
    AbstractCommand abstractCommand;

    @Mock
    Parcel mPercel;

    /**
     * Method to initialize all objects. It run before the test begins.
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        abstractCommand = new AbstractCommand(mPercel);
    }

    /**
     * @brief Method to test getcmd()
     */
    @Test
    public void test_getcmd() throws Exception {
        abstractCommand.getCmd();
    }

    /**
     * @brief Method to test setCmd()
     */
    @Test
    public void test_setCmd() throws Exception {
        abstractCommand.setCmd(0);
    }

    /**
     * @brief Method to test getSubCmd()
     */
    @Test
    public void test_getSubCmd() throws Exception {
        abstractCommand.getSubCmd();
    }


    /**
     * @brief Method to test getdata()
     */
    @Test
    public void test_getdata() throws Exception {
        abstractCommand.getData();
    }

    /**
     * @brief Method to test setData()
     */
    @Test
    public void test_setdata() throws Exception {
        byte[] a = new byte[1];
        a[0] = 1;
        abstractCommand.setData(a);
    }

    /**
     * @brief Method to test setSubCmd()
     */
    @Test
    public void test_setSubCmd() throws Exception {
        abstractCommand.setSubCmd(0);
    }

    /**
     * @brief Method to test describeContents()
     */
    @Test
    public void test_describeContents() throws Exception {
        abstractCommand.describeContents();
    }

    /**
     * @brief Method to test equals()
     */
    @Test
    public void test_equals() throws Exception {
        abstractCommand.equals(abstractCommand);
    }

    /**
     * @brief Method to test hashCode()
     */
    @Test
    public void test_hashCode() throws Exception {
        abstractCommand.hashCode();
    }

    /**
     * @brief Method to test creator()
     */
    @Test
    public void test_CREATOR() throws Exception {
        Parcelable.Creator<AbstractCommand> CREATOR =
                new Parcelable.Creator<AbstractCommand>() {
                    @Override
                    public AbstractCommand createFromParcel(Parcel source) {
                        return null;
                    }

                    @Override
                    public AbstractCommand[] newArray(int size) {
                        return new AbstractCommand[5];
                    }
                };

        Field privateField = abstractCommand.getClass().getDeclaredField("CREATOR");
        privateField.setAccessible(true);
        privateField.set(abstractCommand, CREATOR);
    }
}
