/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface IPAuth {

    static final String SERVICE_NAME = "ipauth";

    /**
     * See ::SXMResultCode.
     */
    public static enum SXMError {
        SXM_ERR_OK(0),
        SXM_ERR_BUSY(1),
        SXM_ERR_ERROR(2),
        SXM_ERR_FAULT(3),
        SXM_ERR_INVAL(4),
        SXM_ERR_NOENT(5),
        SXM_ERR_NOMEM(6),
        SXM_ERR_PIPE(7),
        SXM_ERR_STATE(8),
        SXM_ERR_THREAD(9),
        SXM_ERR_TIMEOUT(10),
        SXM_ERR_CORRUPT(11),
        SXM_ERR_UNSUPPORTED(12),
        SXM_ERR_RESOURCE(13),
        SXM_ERR_UPDATING(14),
        SXM_ERR_RESET(15),
        SXM_ERR_NO_DB(16),
        SXM_ERR_BAD_DB(17),
        SXM_ERR_NO_LOCS(514),
        SXM_ERR_BAD_LOCS(515),
        SXM_ERR_NO_STATES(516),
        SXM_ERR_BAD_STATES(517),
        SXM_ERR_NO_SUBNOTIFICATION(518),
        SXM_ERR_BAD_CRC(600),
        SXM_ERR_PATHFILE_ERROR(601),
        SXM_ERR_LINK_ESTABLISHED(700),
        SXM_ERR_LINK_PENDING(701),
        SXM_ERR_LINK_LOSS(702),
        SXM_ERR_MOD_TEMP_CRITICAL(703),
        SXM_ERR_MOD_RECONFIGURATION(704),
        SXM_ERR_OTHER(65520),
        SXM_ERR_PARAM(65521);

        private int value;

        private SXMError(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SXMError fromValue(int typeCode) {
            for (SXMError c : SXMError.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }
    /**
     * Calls ::sxm_sxi_auth_state.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.IPAuth.SXMError authState() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Input parameter for IIPAuth::deviceAuth.
     */
    public static class IPDeviceAuthIn extends CObject {
        public int[] challengeRequest;
    }
    /**
     * Calls ::sxm_sxi_ip_device_auth.
     * @param input Input parameter for IIPAuth::deviceAuth.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.IPAuth.SXMError deviceAuth(com.sxm.sxedl.IPAuth.IPDeviceAuthIn input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * See ::SXMIPDeviceAuth.
     */
    public static class IPDeviceAuth extends CObject {
        public int[] challengeResponse;
    }

    /**
     * See SXMAudioCallbacks::id_device_auth callback (type = ::SXM_CALLBACK_IPDEVAUTH, ...).
     */
    public static class EvtIpauthDeviceauth implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ipauth.deviceauth";
        @Override
        public String getName() { return NAME; }

        public static class Data extends IPDeviceAuth {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * See ::SXMAuthState.
     */
    public static class AuthState extends CObject {
        public int[] authStatePellet;
    }

    /**
     * See SXMAudioCallbacks::auth_state callback (type = ::SXM_CALLBACK_AUTHSTATE, ...).
     */
    public static class EvtIpauthState implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ipauth.state";
        @Override
        public String getName() { return NAME; }

        public static class Data extends AuthState {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtIpauthDeviceauth.class,
        EvtIpauthState.class
    };
}
