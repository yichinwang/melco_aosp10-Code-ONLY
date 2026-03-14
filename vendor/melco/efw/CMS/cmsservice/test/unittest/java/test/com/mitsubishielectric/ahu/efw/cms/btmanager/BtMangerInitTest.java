package com.mitsubishielectric.ahu.efw.cms.btmanager;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.net.wifi.WifiManager;

import com.mitsubishielectric.ahu.efw.cms.cmsdclient.ICmsdClient;
import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContext;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo;

import junit.framework.TestCase;

import org.mockito.Mockito;

public class BtMangerInitTest extends TestCase {

    private BluetoothAdapter mMockBtAdapter;
    private BluetoothAdapter mBackupBtAdapter;
    private CmsContext mContext;
    private IBtManager mBtManager;

    public void testBtManagerSwitchBtMode() {
        WirelessModeInfo info = new WirelessModeInfo();

        IBtManager btManager = getContext().getLocalService(IBtManager.class);
        Mockito.doAnswer(i -> BluetoothAdapter.STATE_OFF).when(mMockBtAdapter).getState();
        boolean result = btManager.switchBtMode(info);

        assertTrue(result);
    }

    public void testBtManagerGetWirelessMode() {
        WirelessModeInfo info = mBtManager.getWirelessMode();

        assertEquals(info.getPermissions(), WirelessModeInfo.WirelessMode.MODE_NONE.getMask());
        assertEquals(info.getEnabled(), WirelessModeInfo.WirelessMode.MODE_NONE.getMask());
    }

    public void testBtManagerGetAddress() {
        String testAddr = "DE:ED:AD:01:99";

        Mockito.doAnswer(i -> testAddr).when(mMockBtAdapter).getAddress();
        String resultAddr = mBtManager.getAddress();

        assertEquals(testAddr, resultAddr);
    }

    public void testBtManagerGetName() {
        String testName = "Bt adapter";

        Mockito.doAnswer(i -> testName).when(mMockBtAdapter).getName();
        String resultName = mBtManager.getName();

        assertEquals(testName, resultName);
    }


    private CmsContext getContext() {
        return mContext;
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();

        mContext = spy(new CmsContext());

        when(mContext.getSystemService(eq(Context.WIFI_SERVICE)))
                .thenReturn(mock(WifiManager.class));
        ICmsdClient client = mock(ICmsdClient.class);
        mContext.initComponents(client);

        mBackupBtAdapter = BluetoothAdapter.getDefaultAdapter();
        mMockBtAdapter = mock(BluetoothAdapter.class);
        BluetoothAdapter.setDefaultAdapter(mMockBtAdapter);
        mBtManager = getContext().getLocalService(IBtManager.class);
    }

    @Override
    protected void tearDown() throws Exception {
        super.tearDown();
        BluetoothAdapter.setDefaultAdapter(mBackupBtAdapter);
    }

}
