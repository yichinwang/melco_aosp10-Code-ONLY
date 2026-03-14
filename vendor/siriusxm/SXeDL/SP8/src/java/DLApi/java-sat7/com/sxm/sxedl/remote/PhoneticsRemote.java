/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class PhoneticsRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.Phonetics {
    public PhoneticsRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.Phonetics.SXMError cleanCfile() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Phonetics.SXMError.fromValue(doPost("phonetics/cleanCfile", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Phonetics.SXMError extractVersion(com.sxm.sxedl.Phonetics.Versions output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Phonetics.SXMError.fromValue(doGet("phonetics/extractVersion", input, output, com.sxm.sxedl.Phonetics.Versions.class));
    }
    @Override
    public com.sxm.sxedl.Phonetics.SXMError extractstring(com.sxm.sxedl.Phonetics.StringExParam input, com.sxm.sxedl.Phonetics.PhnObject output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Phonetics.SXMError.fromValue(doGet("phonetics/extractstring", input, output, com.sxm.sxedl.Phonetics.PhnObject.class));
    }
    @Override
    public com.sxm.sxedl.Phonetics.SXMError extracttable(com.sxm.sxedl.Phonetics.TableExParam input, com.sxm.sxedl.Phonetics.PhoneticsExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Phonetics.SXMError.fromValue(doGet("phonetics/extracttable", input, output, com.sxm.sxedl.Phonetics.PhoneticsExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Phonetics.SXMError getDebugLevel(com.sxm.sxedl.Phonetics.DebugLevel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Phonetics.SXMError.fromValue(doGet("phonetics/getDebugLevel", input, output, com.sxm.sxedl.Phonetics.DebugLevel.class));
    }
    @Override
    public com.sxm.sxedl.Phonetics.SXMError request() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Phonetics.SXMError.fromValue(doPost("phonetics/request", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Phonetics.SXMError setDebugLevel(com.sxm.sxedl.Phonetics.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Phonetics.SXMError.fromValue(doPost("phonetics/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Phonetics.SXMError start(com.sxm.sxedl.Phonetics.DataServiceStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Phonetics.SXMError.fromValue(doPost("phonetics/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Phonetics.SXMError status(com.sxm.sxedl.Phonetics.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Phonetics.SXMError.fromValue(doGet("phonetics/status", input, output, com.sxm.sxedl.Phonetics.Status.class));
    }
    @Override
    public com.sxm.sxedl.Phonetics.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Phonetics.SXMError.fromValue(doPost("phonetics/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Phonetics.SXMError tables(com.sxm.sxedl.Phonetics.PhnTables output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Phonetics.SXMError.fromValue(doGet("phonetics/tables", input, output, com.sxm.sxedl.Phonetics.PhnTables.class));
    }
    @Override
    public com.sxm.sxedl.Phonetics.SXMError version(com.sxm.sxedl.Phonetics.Version output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Phonetics.SXMError.fromValue(doGet("phonetics/version", input, output, com.sxm.sxedl.Phonetics.Version.class));
    }
}
