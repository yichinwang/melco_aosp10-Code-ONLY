/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "dcsd_event_listener.h"
#include "vcpu_informer.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

class DcsdVCpuInformerTest : public ::testing::Test {
public:
    DcsdVCpuInformerTest() { mDcsdVCpuInformer = DcsdVCpuInformer::getInformer(); }

    ~DcsdVCpuInformerTest() {}

protected:
    std::shared_ptr<DcsdVCpuInformer> mDcsdVCpuInformer;
};

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com