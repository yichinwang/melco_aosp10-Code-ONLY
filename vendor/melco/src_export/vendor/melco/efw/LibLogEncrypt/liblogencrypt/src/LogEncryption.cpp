/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LogEncLog.h"
#include "libMelcoCommon.h"

#include "LogEncryption.h"

#include "AsymmetricEncryptorFactory.h"
#include "AsymmetricDecryptorFactory.h"
#include "SymmetricEncryptorFactory.h"
#include "FileReader.h"
#include "FileWriter.h"
#include "LogEncryptionImpl.h"

using namespace com::mitsubishielectric::ahu::common;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace logenc {

static void __attribute__ ((constructor)) lib_construct();
static void __attribute__ ((destructor)) lib_destruct();

static void lib_construct()
{
    common::InitializeCommonLogMessages();
    InitializeLogEncLogMessages();
}

static void lib_destruct() {
    TerminateLogEncLogMessages();
    common::TerminateCommonLogMessages();
}

EncryptError LogEncryption::encryptLogFile(const std::string& plainLogFilename,
                                           const std::string& protectedLogFilename,
                                           const std::string& protectedKeyFilename)
{
    common::InitializeCommonLogMessages();
    InitializeLogEncLogMessages();
    MLOGD(sec_log_enc, EncStart);
    AsymmetricEncryptorFactory asymmetricEncryptorFactory;
    SymmetricEncryptorFactory symmetricEncryptorFactory;
    AsymmetricDecryptorFactory asymmetricDecryptorFactory;

    FileReader plainLogFs(plainLogFilename);
    FileWriter protectedLogFs(protectedLogFilename);
    FileWriter protectedKeyFs(protectedKeyFilename);
    FileReader keyFileFs(protectedKeyFilename);

    LogEncryptionImpl logEncryptionImpl(asymmetricEncryptorFactory,
                                        symmetricEncryptorFactory,
                                        asymmetricDecryptorFactory);
    EncryptError res = logEncryptionImpl.encryptLogFile(plainLogFs, protectedLogFs, protectedKeyFs, keyFileFs);

    if (EncryptError::OK == res)
    {
        MLOGD(sec_log_enc, EncFinish);
    }
    else
    {
        MLOGE(sec_log_enc, EncFailed);
    }
    TerminateLogEncLogMessages();
    common::TerminateCommonLogMessages();

    return res;
}

} /* logenc */
} /* ahu */
} /* mitsubishielectric */
} /* com */
