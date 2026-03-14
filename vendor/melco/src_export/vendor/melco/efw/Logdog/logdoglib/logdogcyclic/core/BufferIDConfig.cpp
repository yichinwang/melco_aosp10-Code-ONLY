#include "BufferIDTable.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogconfig {

#ifdef __cplusplus
extern "C" {
#endif

int buffIdToFuncId(int buffId)
{
    const int configsNum = sizeof(BufferIDTable::BUFFERID_TABLE) / sizeof(BufferIDTable::BUFFERID_SET);
    for (int i = 0; i < configsNum; i++)
    {
        const BufferIDTable::BUFFERID_SET *config = &BufferIDTable::BUFFERID_TABLE[i];
        if (config->bid == buffId)
        {
            return config->fid;
        }
    }
    return -1;
}

int funcIdToBuffId(int funcId)
{
    const int configsNum = sizeof(BufferIDTable::BUFFERID_TABLE) / sizeof(BufferIDTable::BUFFERID_SET);
    for (int i = 0; i < configsNum; i++)
    {
        const BufferIDTable::BUFFERID_SET *config = &BufferIDTable::BUFFERID_TABLE[i];
        if (config->fid == funcId)
        {
            return config->bid;
        }
    }
    return -1;
}

/**
 * Returns Function ID from first record of the BufferIDTable::BUFFERID_TABLE
 */
int getFirstFid()
{
    const BufferIDTable::BUFFERID_SET *config = &BufferIDTable::BUFFERID_TABLE[0];
    return config->fid;
}

/**
 * Check if config with given buffer ID is present in the BufferIDTable::BUFFERID_TABLE
 * @param[in] buffId Buffer ID
 * @result 1 if buffId found, 0 otherwice
 */
int isBuffIdExist(int buffId)
{
    const int configsNum = sizeof(BufferIDTable::BUFFERID_TABLE) / sizeof(BufferIDTable::BUFFERID_SET);
    for (int i = 0; i < configsNum; i++)
    {
        const BufferIDTable::BUFFERID_SET *config = &BufferIDTable::BUFFERID_TABLE[i];
        if (config->bid == buffId)
        {
            return 1;
        }
    }
    return 0;
}

#ifdef __cplusplus
}
#endif

}
}
}