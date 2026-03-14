/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#ifdef private
#undef private
#endif
#include "gmock/gmock.h"
#include <gtest/gtest.h>
#define private public

#include "SAMClientNotifierLogdog.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::SAMClientNotifierLogdog;

const std::string SAM_TYPE_LOGGING = "LoggingL2";
const std::string SAM_TYPE_DEBUGGING = "DebuggingL2";

TEST(SAMClientNotifierLogdogTest, test)
{
    SAMClientNotifierLogdog* obj = new SAMClientNotifierLogdog();

    std::vector<uint8_t> data1(SAM_TYPE_LOGGING.begin(),
        SAM_TYPE_LOGGING.end());
    std::vector<uint8_t> data2(SAM_TYPE_DEBUGGING.begin(),
        SAM_TYPE_DEBUGGING.end());

    obj->notify(data1, false);
    obj->notify(data2, false);
    obj->notify(data1, true);
    obj->notify(data2, true);

    delete obj;
}

} // namespace
