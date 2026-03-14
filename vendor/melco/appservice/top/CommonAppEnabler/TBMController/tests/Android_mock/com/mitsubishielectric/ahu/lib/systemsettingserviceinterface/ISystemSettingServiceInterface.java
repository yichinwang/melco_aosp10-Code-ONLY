package com.mitsubishielectric.ahu.lib.systemsettingserviceinterface;

import android.os.Binder;
import android.os.IBinder;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
//import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;

import java.util.List;

/**
 * @brief ISystemSettingServiceInterface is the interface implementation of System Setting service.
 */
public class ISystemSettingServiceInterface {

    int m_value = 1;

    public static final int TST_RETMODE_TRUE = 1;
    public static final int TST_RETMODE_FALSE = 2;
    public static final int TST_RETMODE_EXCEPTION = 3;

    int m_retmode = TST_RETMODE_TRUE;

    static boolean exceptionMode = false;

    static public void setExceptionMode(boolean mode) {
        exceptionMode = mode;
    }

    public void setRetMode(int val) {
        m_retmode = val;
    }

    public static class Stub implements IBinder {
        /**
         * Mock of asInterface() function of AIDL
         *
         * @param iBinder is not used in this function, it is needed for test environment
         * @return IExtSrvMngService value which will be generated in this function
         */
        public static ISystemSettingServiceInterface asInterface(IBinder iBinder) {
            return new ISystemSettingServiceInterface();
        }
    };

   /**
       * @brief  This interface provides value of the particular kind.
       * @param  kind : Kind constant of SettingsService.
       * @return int : Value of the kind.
       */
      public int getStatus(int kind) throws RemoteException {
          if(m_retmode == TST_RETMODE_EXCEPTION) {
              throw new RemoteException();
          }
          if(m_retmode == TST_RETMODE_TRUE) {
              return m_value;
          }
          return m_value + 1;
      }

      /**
       * @brief This interface uses to set status of setting
       * @param kind : setting type
       * @param value : setting value
       */
      public void setStatus(int kind, int value) throws RemoteException {
          m_value = value;
      }

      /**
       * @brief  This interface subscribes the listener of ISystemSettingServiceListener.
       * @param  listener : Instance of ISystemSettingServiceListener.
       */
      public void subscribe(ISystemSettingServiceListener listener) throws RemoteException {
      }

      /**
       * @brief  This interface subscribes the listener of ISystemSettingServiceListener.
       * @param  listener : Instance of ISystemSettingServiceListener.
       */
      public void unsubscribe(ISystemSettingServiceListener listener) throws RemoteException {
      }

      /**
       * @brief  This interface subscribes the listener of ISystemSettingServiceListener.
       * @param  listener : Instance of ISystemSettingServiceListener.
       * @param  propertyKind : Instance of propertyKind.
       */
      public void subscribeSystemSettingsListener(int propertyKind, ISystemSettingServiceListener
      listener) throws RemoteException {
          if (exceptionMode) {
              throw new RemoteException();
          }
      }

      /**
       * @brief  This interface unsubscribes the listener of ISystemSettingServiceListener.
       * @param  propertyKind : Instance of propertyKind.
       * @param  listener : Instance of ISystemSettingServiceListener.
       */
      public void unsubscribeSystemSettingsListener(int propertyKind, ISystemSettingServiceListener
      listener) throws RemoteException {
      }
}
