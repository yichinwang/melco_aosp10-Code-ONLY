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

#include "SamFunctionController.h"

#include <string.h>
#include <vector>

#include "dlfcn_mock.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::LDD_SAM_FUNCTION_GETALLLOG;
using mitsubishielectric::ahu::logdogdaemon::LDD_SAM_FUNCTION_GETSYSTEMLOG;
using mitsubishielectric::ahu::logdogdaemon::LDD_SAM_FUNCTION_USBMOVE;
using mitsubishielectric::ahu::logdogdaemon::SamFunctionController;

/* ************************* Dlfcn mock ************************************* */

uint8_t dlfcn_dlopen_fail = 1;
FILE dlfcn_dlopen_file;

void* mock_dlfcn_dlopen(const char* file, int mode)
{
    if (!dlfcn_dlopen_fail)
    {
        return &dlfcn_dlopen_file;
    }
    else
    {
        return nullptr;
    }
}

uint8_t dlfcn_dlerror_fail = 1;

char* mock_dlfcn_dlerror(void)
{
    if (!dlfcn_dlerror_fail)
    {
        return nullptr;
    }
    else
    {
        return nullptr;
    }
}

uint8_t dlfcn_dlsym_fail = 1;

int dlfcn_dlsym_getAllLogFiles()
{
    return 0;
}

int dlfcn_dlsym_getSystemLogFiles()
{
    return 0;
}

void dlfcn_dlsym_addIsBackupCancelCallback(std::function<bool(void)> a)
{
    a();
}

void dlfcn_dlsym_addGetSerialNumberCallback(std::function<std::string(void)> a)
{
    a();
}

bool dlfcn_dlsym_exportLogBackupExecute(std::string a, std::string b)
{
    return false;
}

bool dlfcn_dlsym_exportFileExecute(std::string a, std::string b, bool c)
{
    return false;
}

void* mock_dlfcn_dlsym(void* handle, const char* name)
{
    if (!dlfcn_dlsym_fail)
    {
        if (strcmp(name, "getAllLogFiles") == 0)
        {
            return (void*)&dlfcn_dlsym_getAllLogFiles;
        }
        else if (strcmp(name, "getSystemLogFiles") == 0)
        {
            return (void*)&dlfcn_dlsym_getSystemLogFiles;
        }
        else if (strcmp(name, "addIsBackupCancelCallback") == 0)
        {
            return (void*)&dlfcn_dlsym_addIsBackupCancelCallback;
        }
        else if (strcmp(name, "addGetSerialNumberCallback") == 0)
        {
            return (void*)&dlfcn_dlsym_addGetSerialNumberCallback;
        }
        else if (strcmp(name, "exportLogBackupExecute") == 0)
        {
            return (void*)&dlfcn_dlsym_exportLogBackupExecute;
        }
        else if (strcmp(name, "exportFileExecute") == 0)
        {
            return (void*)&dlfcn_dlsym_exportFileExecute;
        }
    }

    return nullptr;
}

uint8_t dlfcn_dlclose_fail = 1;

int mock_dlfcn_dlclose(void* handle)
{
    if (!dlfcn_dlclose_fail)
    {
        return 0;
    }
    else
    {
        return -1;
    }
}

/* ************************************************************************** */

SamFunctionController* obj = nullptr;

class SamFunctionControllerTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
        dlfcn_mock_dlopen_set(&mock_dlfcn_dlopen);
        dlfcn_mock_dlerror_set(&mock_dlfcn_dlerror);
        dlfcn_mock_dlsym_set(&mock_dlfcn_dlsym);
        dlfcn_mock_dlclose_set(&mock_dlfcn_dlclose);

        // create thread object for the first call
        if (obj == nullptr)
        {
            obj = &SamFunctionController::getInstance();
        }
    }

    void TearDown() override
    {
        // revert system functions to default
        dlfcn_mock_dlopen_set(nullptr);
        dlfcn_mock_dlerror_set(nullptr);
        dlfcn_mock_dlsym_set(nullptr);
        dlfcn_mock_dlclose_set(nullptr);
    }
};

TEST_F(SamFunctionControllerTest, initialize)
{
    std::cerr << "SamFunctionControllerTest_0" << std::endl;
    obj->initialize();
}

TEST_F(SamFunctionControllerTest, isSamFunction) { obj->isSamFunction(); }

TEST_F(SamFunctionControllerTest, judgeIncludeAllLog)
{
    obj->judgeIncludeAllLog();
}

TEST_F(SamFunctionControllerTest, extMemExportEnable)
{
    std::vector<int> samFunction;

    obj->extMemExportEnable(samFunction);

    // call functions before setting callbacks
    obj->extMemLogBackupExecute("srcPath", "dstPath", false);
    obj->extMemFileExecute("srcPath", "dstPath", true);

    dlfcn_dlopen_fail = 0;
    dlfcn_dlsym_fail = 0;
    samFunction.push_back(LDD_SAM_FUNCTION_GETSYSTEMLOG);
    obj->extMemExportEnable(samFunction);

    obj->judgeIncludeAllLog();

    samFunction.clear();
    samFunction.push_back(LDD_SAM_FUNCTION_GETALLLOG);
    obj->extMemExportEnable(samFunction);

    obj->judgeIncludeAllLog();

    samFunction.clear();
    samFunction.push_back(LDD_SAM_FUNCTION_USBMOVE);
    obj->extMemExportEnable(samFunction);

    obj->judgeIncludeAllLog();
}

TEST_F(SamFunctionControllerTest, extMemLogBackupExecute)
{
    obj->extMemLogBackupExecute("srcPath", "dstPath", true);
}

TEST_F(SamFunctionControllerTest, extMemFileExecute)
{
    obj->extMemFileExecute("srcPath", "dstPath", true);
}

TEST_F(SamFunctionControllerTest, terminate)
{
    obj->terminate();
    std::cerr << "SamFunctionControllerTest_1" << std::endl;
}

} // namespace
