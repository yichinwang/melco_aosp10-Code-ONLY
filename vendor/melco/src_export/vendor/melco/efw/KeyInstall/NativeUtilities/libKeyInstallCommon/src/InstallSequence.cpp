/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InstallSequence.h"

#include <functional>
#include <memory>
#include <cerrno>
#include <stdio.h>
#include <unistd.h>

#include "KeyInstallCommonLogDog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace libkeyinstallcommon {


const char* is_filepath = "/mnt/vendor/oemkeys/installstate";


bool InstallSequence::changeState(IS_State ns)
{
    auto retVal = false;
    std::unique_ptr<FILE, std::function<int(FILE*)>> fp(fopen(is_filepath, "wb"), fclose);
    if (fp == nullptr)
    {
        LOGERR(GuardWrapperCommon::getGuard().getLogger(), "failed to fopen");
        return false;
    }
    else
    {
        size_t aw = fwrite(&ns, sizeof(ns), 1, fp.get());
        if (aw != sizeof(ns))
        {
            LOGERR(GuardWrapperCommon::getGuard().getLogger(), "failed to fwrite");
        }
        else
        {
            if (fflush(fp.get()) != 0)
            {
                LOGERR(GuardWrapperCommon::getGuard().getLogger(),
                    "failed to fflush (%d)", static_cast<int>(ferror(fp.get())));
            }
            if (fsync(fileno(fp.get())) != 0)
            {
                LOGERR(GuardWrapperCommon::getGuard().getLogger(),
                    "failed to fsync (%d)", static_cast<int>(errno));
            }
            LOGD(GuardWrapperCommon::getGuard().getLogger(),
                "Install state changed to: %d", static_cast<int>(ns));
            retVal = true;
        }
    }
    return retVal;
}

IS_State InstallSequence::getState() const
{
    auto currentState = IS_State::ERROR;
    std::unique_ptr<FILE, std::function<int(FILE*)>> fp(fopen(is_filepath, "rb"), fclose);
    if (fp == nullptr)
    {
        LOGERR(GuardWrapperCommon::getGuard().getLogger(), "failed to fopen");
    }
    else
    {
        size_t ar = fread(&currentState, sizeof(currentState), 1, fp.get());
        if (ar != sizeof(currentState))
        {
            LOGERR(GuardWrapperCommon::getGuard().getLogger(), "failed to fread");
        }
    }
    return currentState;
}

} // libkeyinstallcommon
} // ahu
} // mitsubishielectric
} // com
