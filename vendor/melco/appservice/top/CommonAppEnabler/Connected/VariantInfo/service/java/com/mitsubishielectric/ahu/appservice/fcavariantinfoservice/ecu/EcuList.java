/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.ecu;

public class EcuList {

    private EcuItem[] mItems;

    public static class EcuItemSource {
        public static final int ECU_ITEM_SOURCE_ALWAYS_AVAILABLE = 0;
        public static final int ECU_ITEM_SOURCE_PROXY = 1;
        public static final int ECU_ITEM_SOURCE_CAN = 2;

        private int mSourceType;

        protected EcuItemSource(int sourceType) {
            mSourceType = sourceType;
        }

        public int getSourceType() {
            return mSourceType;
        }
    }

    public static final class EcuItemSourceProxi extends EcuItemSource {
        private String mProxiKey;

        public EcuItemSourceProxi(String proxiKey) {
            super(EcuItemSource.ECU_ITEM_SOURCE_PROXY);
            mProxiKey = proxiKey;
        }

        public String getProxiKey() {
            return mProxiKey;
        }
    }

    public static final class EcuItemSourceCan extends EcuItemSource {
        private String mChannelName;
        private String mFrameName;
        private String mSignalName;

        public EcuItemSourceCan(String channelName, String frameName, String signalName) {
            super(EcuItemSource.ECU_ITEM_SOURCE_CAN);
            mChannelName = channelName;
            mFrameName = frameName;
            mSignalName = signalName;
        }

        public String getChannelName() {
            return mChannelName;
        }

        public String getFrameName() {
            return mFrameName;
        }

        public String getSignalName() {
            return mSignalName;
        }
    }

    public static final class EcuItem {
        private String mEcuName;
        private EcuItemSource mEcuSource;

        public EcuItem(String ecuName) {
            mEcuName = ecuName;
            mEcuSource = null;
        }

        public EcuItem(String ecuName, EcuItemSource ecuSource) {
            mEcuName = ecuName;
            mEcuSource = ecuSource;
        }

        public String getEcuName() {
            return mEcuName;
        }

        public EcuItemSource getEcuSource() {
            return mEcuSource;
        }

        public int getEcuSourceType() {
            if (mEcuSource == null) {
                return EcuItemSource.ECU_ITEM_SOURCE_ALWAYS_AVAILABLE;
            }

            return mEcuSource.getSourceType();
        }
    };

    protected EcuList(EcuItem[] items) {
        mItems = items;
    }

    public int getCount() {
        return mItems.length;
    }

    public EcuItem getItem(int index) {
        return mItems[index];
    }
}
