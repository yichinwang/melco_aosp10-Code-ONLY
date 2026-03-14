/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class StocksRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.Stocks {
    public StocksRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.Stocks.SXMError extract(com.sxm.sxedl.Stocks.StockRequestParam input, com.sxm.sxedl.Stocks.StocksExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Stocks.SXMError.fromValue(doGet("stocks/extract", input, output, com.sxm.sxedl.Stocks.StocksExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Stocks.SXMError getDebugLevel(com.sxm.sxedl.Stocks.DebugLevel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Stocks.SXMError.fromValue(doGet("stocks/getDebugLevel", input, output, com.sxm.sxedl.Stocks.DebugLevel.class));
    }
    @Override
    public com.sxm.sxedl.Stocks.SXMError index(com.sxm.sxedl.Stocks.StockNameParam input, com.sxm.sxedl.Stocks.StockIndexParam output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Stocks.SXMError.fromValue(doGet("stocks/index", input, output, com.sxm.sxedl.Stocks.StockIndexParam.class));
    }
    @Override
    public com.sxm.sxedl.Stocks.SXMError modify(com.sxm.sxedl.Stocks.StockModifyParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Stocks.SXMError.fromValue(doPost("stocks/modify", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Stocks.SXMError name(com.sxm.sxedl.Stocks.StockIndexParam input, com.sxm.sxedl.Stocks.StockNameParam output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Stocks.SXMError.fromValue(doGet("stocks/name", input, output, com.sxm.sxedl.Stocks.StockNameParam.class));
    }
    @Override
    public com.sxm.sxedl.Stocks.SXMError provider(com.sxm.sxedl.Stocks.StocksProvider output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Stocks.SXMError.fromValue(doGet("stocks/provider", input, output, com.sxm.sxedl.Stocks.StocksProvider.class));
    }
    @Override
    public com.sxm.sxedl.Stocks.SXMError remove() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Stocks.SXMError.fromValue(doPost("stocks/remove", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Stocks.SXMError request(com.sxm.sxedl.Stocks.StockRequestParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Stocks.SXMError.fromValue(doPost("stocks/request", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Stocks.SXMError setDebugLevel(com.sxm.sxedl.Stocks.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Stocks.SXMError.fromValue(doPost("stocks/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Stocks.SXMError start(com.sxm.sxedl.Stocks.DataServiceStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Stocks.SXMError.fromValue(doPost("stocks/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Stocks.SXMError status(com.sxm.sxedl.Stocks.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Stocks.SXMError.fromValue(doGet("stocks/status", input, output, com.sxm.sxedl.Stocks.Status.class));
    }
    @Override
    public com.sxm.sxedl.Stocks.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Stocks.SXMError.fromValue(doPost("stocks/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Stocks.SXMError symbols(com.sxm.sxedl.Stocks.StockPrefixParam input, com.sxm.sxedl.Stocks.StockSymbolsExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Stocks.SXMError.fromValue(doGet("stocks/symbols", input, output, com.sxm.sxedl.Stocks.StockSymbolsExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Stocks.SXMError version(com.sxm.sxedl.Stocks.Version output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Stocks.SXMError.fromValue(doGet("stocks/version", input, output, com.sxm.sxedl.Stocks.Version.class));
    }
}
