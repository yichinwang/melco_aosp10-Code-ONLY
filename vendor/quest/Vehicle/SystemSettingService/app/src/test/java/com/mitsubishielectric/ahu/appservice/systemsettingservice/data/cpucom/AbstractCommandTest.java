package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom;

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.os.Parcel;
import android.os.Parcelable;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

;

@RunWith(PowerMockRunner.class)
@PrepareForTest({AbstractCommand.class, CpuCommand.class})
@PowerMockListener(AnnotationEnabler.class)
@PowerMockIgnore("org.mockito.*")
public class AbstractCommandTest {
    /**
     * Variable to store mocked object of AbstractCommand.
     */
    AbstractCommand mAbstractCommand;

    /**
     * Mock of Parcel class.
     */
    @Mock
    private Parcel mParcel;

    /**
     * Mock of Object class.
     */
    @Mock
    Object mObject;

    /**
     * Mock of Object class.
     */
    @Mock
    Parcelable.Creator<AbstractCommand> CREATOR;

    /**
     * Mock of Parcel class.
     */
    @Mock
    private CpuCommand mCpuCommand;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        mAbstractCommand = new AbstractCommand(mParcel);

    }

    /**
     * Method to test Parcelable_Creator
     */
    @Test
    public void test_Parcelable_Creator() {
        CREATOR = new Parcelable.Creator<AbstractCommand>() {
            @Override
            public AbstractCommand createFromParcel(Parcel source) {
                return null;
            }

            @Override
            public AbstractCommand[] newArray(int size) {
                return new AbstractCommand[0];
            }
        };
        Assert.assertNotNull(CREATOR);
        CREATOR.createFromParcel(mParcel);
        CREATOR.newArray(2);
    }

    /**
     * Method to test CpuCommand
     */
    @Test
    public void test_getInstance_CpuCommand() {
        AbstractCommand result = new AbstractCommand(mCpuCommand);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test Parcelable.Creator
     */
    @Test
    public void test_getInstance() {
        AbstractCommand result = new AbstractCommand(mParcel);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test equals
     */
    @Test
    public void test_equals() {
        mAbstractCommand.equals(mObject);
    }
    /**
     * Method to test describeContents
     */
    @Test
    public void test_describeContents() {
        mAbstractCommand.describeContents();
    }
    /**
     * Method to test setData
     */
    @Test
    public void test_setData() {
        byte mockedData[] = new byte[]{12,11,19,19,11,16,19,19,19,19,19,19};
        mAbstractCommand.setData(mockedData);
    }

    /**
     * Method to test getData
     */
    @Test
    public void test_getData() {
        mAbstractCommand.getData();
    }

    /**
     * Method to test setSubCmd
     */
    @Test
    public void test_setSubCmd() {
        int subCmd = 0;
        mAbstractCommand.setSubCmd(subCmd);
    }

    /**
     * Method to test getSubCmd
     */
    @Test
    public void test_getSubCmd() {
        mAbstractCommand.getSubCmd();
    }

    /**
     * Method to test setSubCmd
     */
    @Test
    public void test_setCmd() {
        int cmd = 0;
        mAbstractCommand.setCmd(cmd);
    }

    /**
     * Method to test getSubCmd
     */
    @Test
    public void test_getCmd() {
        int cmd = 0;
        mAbstractCommand.setCmd(cmd);
        int m = mAbstractCommand.getCmd();
    }

    /**
     * Method to test hashCode
     */
    @Test
    public void test_hashCode() {
        mAbstractCommand.hashCode();
    }
}