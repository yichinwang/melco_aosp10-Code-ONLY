/******************************************************************************/
/*                Copyright (c) 2016 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface SxmEvent {

    String getName();
    Object getData();

    public static class UntypedEvent implements com.sxm.sxedl.SxmEvent {
        public UntypedEvent(String name, String data) {
            mName = name;
            mData = data;
        }

        @Override
        public String getName() {
            return mName;
        }

        @Override
        public String getData() {
            return mData;
        }

        private final String mData;
        private final String mName;
    }

    public static class EvtStreamIdData extends CObject {
        /** Optional */
        public Integer id;
    }

    /**
     * ID of the event stream. Always first event in a stream.
     */
    public static class StreamID implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "streamID";
        @Override
        public String getName() { return NAME; }

        public static class Data extends EvtStreamIdData {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

}
