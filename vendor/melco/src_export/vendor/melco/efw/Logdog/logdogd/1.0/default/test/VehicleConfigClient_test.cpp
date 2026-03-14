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

#include "VehicleConfigClient.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::VehicleConfigClient;

TEST(VehicleConfigClientTest, test)
{
    std::cerr << "VehicleConfigClient_0" << std::endl;

    VehicleConfigClient* obj = &VehicleConfigClient::getInstance();

    obj->initialize();
    obj->isVcdRunning();
    obj->isAllLogCollection();
    obj->getEOLResetFlagStatus();

    std::cerr << "VehicleConfigClient_1" << std::endl;
}

TEST(VehicleConfigClientTest, Destructor)
{
    VehicleConfigClient* obj2 = new VehicleConfigClient;
    delete obj2;
}

} // namespace
