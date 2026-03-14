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

#include "CollectInfoRequestThread.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::CollectInfoRequestThread;
using mitsubishielectric::ahu::logdogdaemon::
    LDD_COLLECTINFO_REQUEST_KIND_SNAPSHOT;

CollectInfoRequestThread* collect_req_obj = nullptr;

class CollectInfoRequestThreadTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions

        // create thread object for the first call
        if (collect_req_obj == nullptr)
        {
            collect_req_obj = new CollectInfoRequestThread(
                0, LDD_COLLECTINFO_REQUEST_KIND_SNAPSHOT);
        }
    }

    void TearDown() override
    {
        // revert system functions to default
    }
};

TEST_F(CollectInfoRequestThreadTest, test)
{
    std::cerr << "CollectInfoRequestThreadTest_0" << std::endl;
    collect_req_obj->threadStart();
    collect_req_obj->threadAbort();
    collect_req_obj->threadJoin();
    delete collect_req_obj;
    std::cerr << "CollectInfoRequestThreadTest_1" << std::endl;
}

} // namespace
