/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface Stocks {

    static final String SERVICE_NAME = "stocks";

    /**
     * 
     */
    public static class StockRequestParam extends CObject {
        /** Optional */
        public int[] ids;
        /** Optional */
        public String[] names;
    }

    /**
     * 
     */
    public static class StockObject extends CObject {
        /** Optional */
        public Integer change;
        /** Optional */
        public Integer index;
        /** Optional */
        public Integer price;
        /** Optional */
        public String symbol;
        /** Optional */
        public Boolean symbol_valid;
    }

    /**
     * Stocks extract object
     */
    public static class StocksExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.Stocks.StockObject[] data;
    }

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
     * Calls ::sxm_stocks_begin ::sxm_stocks_extract ::sxm_stocks_end
     * @param output Stocks extract object
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Stocks.SXMError extract(com.sxm.sxedl.Stocks.StockRequestParam input, com.sxm.sxedl.Stocks.StocksExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DebugLevel extends CObject {
        public int level;
    }
    /**
     * Calls ::sxm_stocks_get_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Stocks.SXMError getDebugLevel(com.sxm.sxedl.Stocks.DebugLevel output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class StockNameParam extends CObject {
        public String name;
    }

    /**
     * 
     */
    public static class StockIndexParam extends CObject {
        public int index;
    }
    /**
     * Calls ::sxm_stocks_get_index
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Stocks.SXMError index(com.sxm.sxedl.Stocks.StockNameParam input, com.sxm.sxedl.Stocks.StockIndexParam output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class StockModifyParam extends CObject {
        /** Optional */
        public int[] ids;
        /** Optional */
        public String[] names;
    }
    /**
     * Calls ::sxm_stocks_modify
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Stocks.SXMError modify(com.sxm.sxedl.Stocks.StockModifyParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_stocks_get_symbol
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Stocks.SXMError name(com.sxm.sxedl.Stocks.StockIndexParam input, com.sxm.sxedl.Stocks.StockNameParam output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class StocksProvider extends CObject {
        /** Optional */
        public String info;
    }
    /**
     * Calls ::sxm_stocks_get_provider_info
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Stocks.SXMError provider(com.sxm.sxedl.Stocks.StocksProvider output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_stocks_remove
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Stocks.SXMError remove() throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_stocks_request
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Stocks.SXMError request(com.sxm.sxedl.Stocks.StockRequestParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_stocks_set_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Stocks.SXMError setDebugLevel(com.sxm.sxedl.Stocks.DebugLevel input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Data service start params
     */
    public static class DataServiceStartParams extends CObject {
        /** Optional */
        public Integer dbgLvl;
    }
    /**
     * Calls ::sxm_stocks_start
     * @param input Data service start params
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Stocks.SXMError start(com.sxm.sxedl.Stocks.DataServiceStartParams input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static enum ServiceStatus {
        SXM_SERVICE_OK(0),
        SXM_SERVICE_STOPPED(1),
        SXM_SERVICE_STOPPING(2);

        private int value;

        private ServiceStatus(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ServiceStatus fromValue(int typeCode) {
            for (ServiceStatus c : ServiceStatus.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum ServiceSubStatus {
        SXM_SUBS_NONE(0),
        SXM_SUBS_PARTIAL(1),
        SXM_SUBS_FULL(2),
        SXM_SUBS_UNKNOWN(3);

        private int value;

        private ServiceSubStatus(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ServiceSubStatus fromValue(int typeCode) {
            for (ServiceSubStatus c : ServiceSubStatus.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class Status extends CObject {
        /** Optional */
        public com.sxm.sxedl.Stocks.ServiceStatus service;
        /** Optional */
        public com.sxm.sxedl.Stocks.ServiceSubStatus substate;
    }
    /**
     * Calls ::sxm_stocks_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Stocks.SXMError status(com.sxm.sxedl.Stocks.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_stocks_stop.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Stocks.SXMError stop() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class StockPrefixParam extends CObject {
        /** Optional */
        public String prefix;
    }

    /**
     * 
     */
    public static class StockSymbol extends CObject {
        /** Optional */
        public Integer index;
        /** Optional */
        public String symbol;
    }

    /**
     * Stock symbols extract object
     */
    public static class StockSymbolsExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.Stocks.StockSymbol[] data;
    }
    /**
     * Calls ::sxm_stocks_get_symbols
     * @param output Stock symbols extract object
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Stocks.SXMError symbols(com.sxm.sxedl.Stocks.StockPrefixParam input, com.sxm.sxedl.Stocks.StockSymbolsExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class Version extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_stocks_get_version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Stocks.SXMError version(com.sxm.sxedl.Stocks.Version output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class StockDataEvent extends CObject {
        /** Optional */
        public Integer index;
    }

    /**
     * See ::sxm_stocks_request callback
     */
    public static class EvtDsStocksData implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.stocks.data";
        @Override
        public String getName() { return NAME; }

        public static class Data extends StockDataEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static class DsStatusEvent extends CObject {
        /** Optional */
        public Integer param;
        /** Optional */
        public Integer type;
    }

    /**
     * See ::sxm_stocks_start callback 
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtDsStocksStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.stocks.status";
        @Override
        public String getName() { return NAME; }

        public static class Data extends DsStatusEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * See ::sxm_stocks_start callback for ::SXM_CALLBACK_STOCKS
     */
    public static class EvtDsStocksTable implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.stocks.table";
        @Override
        public String getName() { return NAME; }

        public static class Data extends DsStatusEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtDsStocksData.class,
        EvtDsStocksStatus.class,
        EvtDsStocksTable.class
    };
}
