/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LogEncryption.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace logenc {

EncryptError LogEncryption::encryptLogFile(const std::string& plainLogFilename,
                                const std::string& protectedLogFilename,
                                const std::string& protectedKeyFilename) {
    return EncryptError::OK;
}

} /* logenc */
} /* ahu */
} /* mitsubishielectric */
} /* com */
