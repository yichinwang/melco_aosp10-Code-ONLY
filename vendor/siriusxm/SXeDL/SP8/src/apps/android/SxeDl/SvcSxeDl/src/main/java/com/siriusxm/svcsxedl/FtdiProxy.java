package com.siriusxm.svcsxedl;

import android.content.Context;
import android.os.SystemClock;
import android.util.Log;
import android.util.SparseArray;

import com.ftdi.j2xx.D2xxManager;
import com.ftdi.j2xx.FT_Device;

import java.util.Arrays;

public class FtdiProxy {
    public interface UsbInterfaceInitializer {
        int initializeUsb(String dev);
    }


    private static final String TAG = "FtdiProxy";
    private D2xxManager mFtD2xx;
    private FT_Device mFtDev = null;
    private SparseArray<FT_Device> mFtDevs = new SparseArray<FT_Device>();

    private final Context mContext;
    private final UsbInterfaceInitializer mUsbInitializer;

    public FtdiProxy(Context ctx, UsbInterfaceInitializer initializer) {
        mContext = ctx;
        mUsbInitializer = initializer;
        try
        {
            mFtD2xx = D2xxManager.getInstance(mContext);
        }
        catch (D2xxManager.D2xxException e) {
            Log.e(TAG, "getInstance fail!!");
        }
        if (initJNI() == false) {
            Log.e(TAG, "native init fail!!");
        }
    }

    private int checkDevice(String dev) {
        Log.d(TAG, "checkDevice " + dev);
        int devIdx = mUsbInitializer.initializeUsb(dev);
        if(devIdx == -1) {
            return -1;
        }

        for (int i = 0; i < 20; i++) {
            try {

                int devCount = mFtD2xx.createDeviceInfoList(mContext);
                for(int j = 0; j < devCount; j++) {

                    Log.i(TAG, "Device" + j + ": " + mFtD2xx.getDeviceInfoListDetail(j).location);
                    if(mFtD2xx.getDeviceInfoListDetail(j).location == devIdx) {
                        return devIdx;
                    }
                }
            } catch (Throwable thr) {
                thr.printStackTrace();
            }
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                break;
            }
        }

        return -1;
    }

    public int open(String dev) {
        int devIdx = checkDevice(dev);

        if(devIdx == -1) {
            return -1;
        }

        if(mFtDevs.get(devIdx) != null) {
            return -1;
        }

        for (int i = 0; i < 20; i++) {
            try {
                mFtD2xx.createDeviceInfoList(mContext);
                mFtDev = mFtD2xx.openByLocation(mContext, devIdx);
                if (mFtDev != null) {
                    break;
                }
            } catch (Throwable thr) {
                thr.printStackTrace();
            }

            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                break;
            }
        }

        if(mFtDev == null) {
            return -1;
        }

        mFtDevs.put(devIdx, mFtDev);

        // Make sure we configure FTDI for UARt and no flow control, so DRT/RTS manipulation possible
        setupUart(devIdx, 57600);

        // stop Module if it is already running
        boolean r = mFtDev.setDtr();
        Log.i(TAG, "open: setDtr returned " + r);
        if(r == false) {
            return -1;
        }
        r = mFtDev.setRts();
        Log.i(TAG, "open: setRts returned " + r);
        if(r == false) {
            return -1;
        }

        // if DL was killed, there's a chance that some data still in the buffer
        // For unclear reason this data can't be purged and this data will appear in port
        // after clrRts() is called. This will break SXe link initialization.
        // Read everything to prevent this.
        try {
            Thread.sleep(250);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        r = mFtDev.clrRts();
        Log.i(TAG, "open: crlRts returned " + r);
        if(r == false) {
            return -1;
        }
        
        // experiments show in most cases there're about 4098 bytes in buffer
        byte[] tmp = new byte[4100];
        int sz;
        for(;;) {
            sz = read(devIdx, tmp);
            Log.i(TAG, "open: read " + sz);
            if(sz <= 0) break;
        }

        return devIdx;
    }

    public int close(int devIdx) {
        int result = -1;
        FT_Device ftDevice = mFtDevs.get(devIdx);
        if (ftDevice != null) {
            mFtDevs.delete(devIdx);
            ftDevice.close();
            result = 0;

        }
        return result;

    }

    public int setupUart(int devIdx, int speed) {
        int result = -1;
        FT_Device ftDevice = mFtDevs.get(devIdx);
        do {
            if (ftDevice != null) {
                boolean res;

                res = ftDevice.setBitMode((byte)0, D2xxManager.FT_BITMODE_RESET);
                Log.i(TAG, "setupUart - setBitMode returned " + res);

                res = ftDevice.setBaudRate(speed);
                Log.i(TAG, "setupUart - setBaudRate " + speed + " returned " + res);
                if (res != true) {
                    break;
                }

                res = ftDevice.setDataCharacteristics(D2xxManager.FT_DATA_BITS_8, D2xxManager.FT_STOP_BITS_1, D2xxManager.FT_PARITY_NONE);
                Log.i(TAG, "setupUart - setDataCharacteristics returned " + res);
                if (res != true) {
                    break;
                }

                res = ftDevice.setFlowControl(D2xxManager.FT_FLOW_NONE, (byte) 0x11, (byte) 0x13);
                Log.i(TAG, "setupUart - setFlowControl returned " + res);
                result = 0;

            }
        } while (false);

        return result;
    }


    public int controlRts(int devIdx, int enable) {
        int result = -1;
        FT_Device ftDevice = mFtDevs.get(devIdx);

        if (ftDevice != null) {
            boolean res;
            if (enable == 0) {
                res = ftDevice.clrRts();
                Log.i(TAG, "Clear RTS returned " + res);
            } else {
                res = ftDevice.setRts();
                Log.i(TAG, "setRTS returned " + res);
            }
            result = 0;
        }

        return result;
    }

    public int controlDtr(int devIdx, int enable) {
        int result = -1;
        FT_Device ftDevice = mFtDevs.get(devIdx);

        if (ftDevice != null) {
            boolean res;
            if (enable == 0) {
                res = ftDevice.clrDtr();
                Log.i(TAG, "Clear DTR returned " + res);
            } else {
                res = ftDevice.setDtr();
                Log.i(TAG, "setDTR returned " + res);
            }
            result = 0;
        }

        return result;

    }


    public int readWithTimeout(int devIdx, byte[] buff, long timeoutMs) {
        int result = -1;
        FT_Device ftDevice = mFtDevs.get(devIdx);
        int spentMs = 0;

        if (ftDevice != null) {
            int availBytes;

            long maxSleepTime = SystemClock.uptimeMillis() + timeoutMs;
            while ((availBytes = ftDevice.getQueueStatus()) <= 0 && SystemClock.uptimeMillis() < maxSleepTime)  {
                try {
                    Thread.sleep(10, 0);
                } catch (InterruptedException exc) {
                    return -1;
                }
            }

            // availBytes here - is amount of data to read

            if (availBytes > 0) {
                int bytesToRead = availBytes;
                if (bytesToRead > buff.length) {
                    bytesToRead = buff.length;
                }
                result = ftDevice.read(buff, bytesToRead, timeoutMs);
            } else {
                // No data was available through timeout
                result = 0;
            }
        }

        return result;
    }

    public int selectForRead(int devIdx, long timeoutMs) {
        int result = -1;
        FT_Device ftDevice = mFtDevs.get(devIdx);
        int spentMs = 0;

        if (ftDevice != null) {
            int availBytes;

            long maxSleepTime = SystemClock.uptimeMillis() + timeoutMs;
            while ((availBytes = ftDevice.getQueueStatus()) <= 0 && SystemClock.uptimeMillis() < maxSleepTime)  {
                try {
                    Thread.sleep(10, 0);
                } catch (InterruptedException exc) {
                    return -1;
                }
            }

            // availBytes here - is amount of data to read
            if (availBytes > 0) {
                result = 1;
            } else {
                // No data was available through timeout
                result = 0;
            }
        }

        return result;
    }

    public int read(int devIdx, byte[] buff) {
        int result = -1;
        FT_Device ftDevice = mFtDevs.get(devIdx);

        if (ftDevice != null) {
            int availBytes;

            availBytes = ftDevice.getQueueStatus();
            // availBytes here - is amount of data to read

            if (availBytes > 0) {
                int bytesToRead = availBytes;
                if (bytesToRead > buff.length) {
                    bytesToRead = buff.length;
                }
                result = ftDevice.read(buff, bytesToRead, 0);
            } else {
                // No data was available
                result = 0;
            }
        }

        return result;
    }


    public int write(int devIdx, byte[] buff) {
        int result = -1;
        FT_Device ftDevice = mFtDevs.get(devIdx);

        if (ftDevice != null) {
            result = ftDevice.write(buff, buff.length);
        }

        return result;
    }

    private native boolean initJNI();

}
