 package com.mitsubishielectric.ahu.efw.cms;

 import android.bluetooth.BluetoothAdapter;
 import android.os.RemoteException;
 import android.os.ServiceManager;

 import com.mitsubishielectric.ahu.efw.lib.cms.BluetoothOobInfo;

 import org.junit.Assert;

 import static org.junit.jupiter.api.Assertions.assertThrows;

 public class REF_6994_GetBluetoothOobInfo extends BaseOnAppStartIntegrationTest {

    @Override
    protected void setUp() {
        super.setUp();
    }

    public void testGetBluetoothOobInfo() {
        BluetoothOobInfo oob = getCmsBinder().getBluetoothOobInfo();

        Assert.assertEquals(0, oob.getDeviceClass());
        Assert.assertEquals("Bt adapter name", oob.getName());
        Assert.assertEquals("DE:ED:AD:01:55:22", oob.getMacAddress());
    }

    public void testGetBluetoothOobInfoBinderNull() {
        ServiceManager.hideService(BluetoothAdapter.BLUETOOTH_MANAGER_SERVICE);

        BluetoothOobInfo oob = getCmsBinder().getBluetoothOobInfo();

        Assert.assertEquals(0, oob.getDeviceClass());
        Assert.assertEquals("Bt adapter name", oob.getName());
        Assert.assertEquals("DE:ED:AD:01:55:22", oob.getMacAddress());

        ServiceManager.unhideService(BluetoothAdapter.BLUETOOTH_MANAGER_SERVICE);
    }

     public void testGetBluetoothOobRemoteException() throws RemoteException {
         RemoteException remoteException = new RemoteException("BtEx");
         getBluetoothManagerRepr().throwOnRegisterAdapter(remoteException);

         BluetoothOobInfo oob = getCmsBinder().getBluetoothOobInfo();

         RemoteException re = assertThrows(RemoteException.class, () -> {
             getBluetoothManagerRepr().getMock().registerAdapter(null);
         });

         Assert.assertEquals(remoteException.getMessage(), re.getMessage());

         Assert.assertEquals(0, oob.getDeviceClass());
         Assert.assertEquals("Bt adapter name", oob.getName());
         Assert.assertEquals("DE:ED:AD:01:55:22", oob.getMacAddress());
     }

    public void testGetBluetoothOobBluetoothClassNull() throws RemoteException {
        getBluetoothManagerRepr().setIBluetooth(null);

        BluetoothOobInfo oob = getCmsBinder().getBluetoothOobInfo();

        Assert.assertEquals(0, oob.getDeviceClass());
        Assert.assertEquals("Bt adapter name", oob.getName());
        Assert.assertEquals("DE:ED:AD:01:55:22", oob.getMacAddress());
    }
}
