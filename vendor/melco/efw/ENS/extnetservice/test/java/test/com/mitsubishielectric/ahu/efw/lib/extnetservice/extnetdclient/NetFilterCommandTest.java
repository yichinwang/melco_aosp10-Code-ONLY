package com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient;

import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.spy;

import android.os.Parcel;
import junit.framework.TestCase;

public class NetFilterCommandTest extends TestCase {
    private NetFilterCommand testNetFilterCommand = null;

    public void testSetGetTable() {
        NetFilterCommand.Table testTable = NetFilterCommand.Table.NAT;
        if (testNetFilterCommand.getTable() == null) {
            testNetFilterCommand.setTable(testTable);
            assertEquals(testNetFilterCommand.getTable(), testTable);
        } else {
            fail("getTable returns not default value");
        }
    }

    public void testSetGetChain() {
        NetFilterCommand.Chain testChain = NetFilterCommand.Chain.FORWARD;
        if (testNetFilterCommand.getChain() == null) {
            testNetFilterCommand.setChain(testChain);
            assertEquals(testNetFilterCommand.getChain(), testChain);
        } else {
            fail("getChain returns not default value");
        }
    }

    public void testSetGetAction() {
        NetFilterCommand.Action testAction = NetFilterCommand.Action.INSERT;
        if (testNetFilterCommand.getAction() == null) {
            testNetFilterCommand.setAction(testAction);
            assertEquals(testNetFilterCommand.getAction(), testAction);
        } else {
            fail("getAction returns not default value");
        }
    }

    public void testSetGetTarget() {
        NetFilterCommand.Target testTarget = NetFilterCommand.Target.MARK;
        if (testNetFilterCommand.getTarget() == null) {
            testNetFilterCommand.setTarget(testTarget);
            assertEquals(testNetFilterCommand.getTarget(), testTarget);
        } else {
            fail("getTarget returns not default value");
        }
    }

    public void testSetGetTemplate() {
        final String testString = "command";
        NetFilterCommand command = new NetFilterCommand().setTemplate(testString);
        assertEquals(command.getTemplate(), testString);
    }

    public void testToString() {
        NetFilterCommand command = spy(new NetFilterCommand());
        command.setAction(NetFilterCommand.Action.DELETE)
                .setChain(NetFilterCommand.Chain.FORWARD)
                .setTemplate("command")
                .setTarget(NetFilterCommand.Target.DROP);
        assertEquals("1 -D FORWARD command -j DROP", command.toString());
        command.setTarget(NetFilterCommand.Target.ACCEPT);
        assertEquals("1 -D FORWARD command -j ACCEPT", command.toString());
        command.setTable(NetFilterCommand.Table.FILTER)
                .setChain(NetFilterCommand.Chain.OUTPUT)
                .setTemplate("commandBody")
                .setAction(NetFilterCommand.Action.INSERT);
        assertEquals("1 -t filter -I OUTPUT commandBody -j ACCEPT", command.toString());
    }

    public void testDescribeContents() {
        assertEquals(0, new NetFilterCommand().describeContents());
    }

    public void testWriteToParcel() {
        Parcel parcel = mock(Parcel.class);
        NetFilterCommand command = spy(new NetFilterCommand());
        command.setAction(NetFilterCommand.Action.APPEND)
                .setChain(NetFilterCommand.Chain.FORWARD)
                .setTarget(NetFilterCommand.Target.ACCEPT)
                .setTemplate("-o eth0");
        command.writeToParcel(parcel, 0);
    }

    public void testCreateFromParcel() {
        Parcel parcel = mock(Parcel.class);
        doReturn(-1).when(parcel).readInt();
        try {
            NetFilterCommand.CREATOR.createFromParcel(parcel);
        } catch (IllegalArgumentException e) {

        }

        doReturn(NetFilterCommand.Table.FILTER.ordinal())
                .doReturn(NetFilterCommand.Chain.FORWARD.ordinal())
                .doReturn(NetFilterCommand.Action.APPEND.ordinal())
                .doReturn(NetFilterCommand.Target.ACCEPT.ordinal())
                .doReturn(13)
                .when(parcel)
                .readInt();
        doReturn("").when(parcel).readString();
        NetFilterCommand.CREATOR.createFromParcel(parcel);
    }

    public void testNetFilterArray() {
        assertEquals(5, NetFilterCommand.CREATOR.newArray(5).length);
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        testNetFilterCommand = new NetFilterCommand();
    }

    @Override
    protected void tearDown() throws Exception {
        super.tearDown();
    }
}
