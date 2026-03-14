/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import org.junit.Test;

public class PopupManagerAdapterTest {

    private PopupManager mPopupManagerMock = mock(PopupManager.class);

    private PopupManagerAdapter mPopupManagerAdapter;

    public PopupManagerAdapterTest() {
        mPopupManagerAdapter = new PopupManagerAdapter(mPopupManagerMock);
    }

    @Test(expected = NullPointerException.class)
    public void createInstanceWithNullArg() {
        new PopupManagerAdapter(null);
    }

    @Test
    public void show() throws RemoteException {
        ExtPopupReqInfo popupReqInfo = new ExtPopupReqInfo();
        ExtPopupNotificationListener listener =
                new ExtPopupNotificationListener() {
                    @Override
                    public PopupListItemViewInfo onListViewGetView(
                            int position, int receiptNumber, int resourceId) {
                        return null;
                    }
                };

        mPopupManagerAdapter.show(popupReqInfo, listener);

        verify(mPopupManagerMock, times(1)).show(popupReqInfo, listener);
        verifyNoMoreInteractions(mPopupManagerMock);
    }

    @Test
    public void cancel() throws RemoteException {
        int receiptNumber = 123;
        boolean needReply = true;

        mPopupManagerAdapter.cancel(receiptNumber, needReply);
        verify(mPopupManagerMock, times(1)).cancel(receiptNumber, needReply);
        verifyNoMoreInteractions(mPopupManagerMock);
    }
}
