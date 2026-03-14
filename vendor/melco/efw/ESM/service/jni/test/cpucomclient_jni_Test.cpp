/**
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "cpucomclient_jni.h"

#include <mock/mock_CpuCom.h>

#include <gtest/gtest.h>

#include <memory>

using com::mitsubishielectric::ahu::cpucom::ICpuCom;
using com::mitsubishielectric::ahu::cpucom::mock_ICpuCom;
using ::testing::NiceMock;
using ::testing::Test;
using ::testing::_;

//*****************************************************************************
// This is a solution to mock "ICpuCom" without dependency injection.
//*****************************************************************************
std::unique_ptr<NiceMock<mock_ICpuCom>> g_MockICpuCom {nullptr};
auto setCpuCom() -> void { g_MockICpuCom = std::make_unique<NiceMock<mock_ICpuCom>>(); }
auto setCpuComNullptr() -> void { g_MockICpuCom = nullptr; }
auto getCpuComRawPtr() -> NiceMock<mock_ICpuCom>* { return g_MockICpuCom.get(); }
// This is called implicitly in the code.
auto getCpuCom() -> std::unique_ptr<ICpuCom> { return std::move(g_MockICpuCom); }
//*****************************************************************************

class cpucomclient_jni_Test :  public Test {
public:
    void SetUp() override
    {
        setCpuCom();
        mMockICpuComRaw = getCpuComRawPtr();
    }

    NiceMock<mock_ICpuCom>* mMockICpuComRaw;
};


TEST_F(cpucomclient_jni_Test, notify_vcpu_about_ReRegister_service)
{
    EXPECT_CALL(*mMockICpuComRaw, send(_,_)).Times(1);
    Java_com_mitsubishielectric_ahu_efw_extendedservicemanager_ExtSrvMngService_notifyVcpuAboutReRegisterService();
    testing::Mock::VerifyAndClearExpectations(mMockICpuComRaw);
}

TEST_F(cpucomclient_jni_Test, ICpuComm_Create_Failure)
{
    setCpuComNullptr();
    Java_com_mitsubishielectric_ahu_efw_extendedservicemanager_ExtSrvMngService_notifyVcpuAboutReRegisterService();
}
