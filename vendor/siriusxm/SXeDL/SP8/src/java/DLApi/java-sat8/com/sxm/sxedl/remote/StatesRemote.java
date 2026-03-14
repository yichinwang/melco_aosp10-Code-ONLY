/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class StatesRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.States {
    public StatesRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.States.SXMError statesAbbr(com.sxm.sxedl.States.ParamId input, com.sxm.sxedl.States.StateAbbrNameResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.States.SXMError.fromValue(doGet("states/statesAbbr", input, output, com.sxm.sxedl.States.StateAbbrNameResult.class));
    }
    @Override
    public com.sxm.sxedl.States.SXMError statesInside(com.sxm.sxedl.States.StateInsideIn input, com.sxm.sxedl.States.StateInsideResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.States.SXMError.fromValue(doGet("states/statesInside", input, output, com.sxm.sxedl.States.StateInsideResult.class));
    }
    @Override
    public com.sxm.sxedl.States.SXMError statesLookup(com.sxm.sxedl.States.StateLookupIn input, com.sxm.sxedl.States.StateLookupResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.States.SXMError.fromValue(doGet("states/statesLookup", input, output, com.sxm.sxedl.States.StateLookupResult.class));
    }
    @Override
    public com.sxm.sxedl.States.SXMError statesName(com.sxm.sxedl.States.ParamId input, com.sxm.sxedl.States.StateAbbrNameResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.States.SXMError.fromValue(doGet("states/statesName", input, output, com.sxm.sxedl.States.StateAbbrNameResult.class));
    }
}
