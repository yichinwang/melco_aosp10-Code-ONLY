/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class PromoRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.Promo {
    public PromoRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.Promo.SXMError extractPromoImage(com.sxm.sxedl.Promo.PromoExtractParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Promo.SXMError.fromValue(doGet("promo/extractPromoImage", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Promo.SXMError extractPromoInfo(com.sxm.sxedl.Promo.PromoExtractParam input, com.sxm.sxedl.Promo.PromoInfo output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Promo.SXMError.fromValue(doGet("promo/extractPromoInfo", input, output, com.sxm.sxedl.Promo.PromoInfo.class));
    }
    @Override
    public com.sxm.sxedl.Promo.SXMError getDebugLevel(com.sxm.sxedl.Promo.DebugLevel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Promo.SXMError.fromValue(doGet("promo/getDebugLevel", input, output, com.sxm.sxedl.Promo.DebugLevel.class));
    }
    @Override
    public com.sxm.sxedl.Promo.SXMError request() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Promo.SXMError.fromValue(doPost("promo/request", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Promo.SXMError setDebugLevel(com.sxm.sxedl.Promo.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Promo.SXMError.fromValue(doPost("promo/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Promo.SXMError start(com.sxm.sxedl.Promo.DataServiceStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Promo.SXMError.fromValue(doPost("promo/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Promo.SXMError status(com.sxm.sxedl.Promo.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Promo.SXMError.fromValue(doGet("promo/status", input, output, com.sxm.sxedl.Promo.Status.class));
    }
    @Override
    public com.sxm.sxedl.Promo.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Promo.SXMError.fromValue(doPost("promo/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Promo.SXMError version(com.sxm.sxedl.Promo.Version output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Promo.SXMError.fromValue(doGet("promo/version", input, output, com.sxm.sxedl.Promo.Version.class));
    }
}
