#include <ft2build.h>
#include FT_FREETYPE_H
#include "MockFreetype.h"

using ::com::mitsubishielectric::ahu::earlyhmi::test::MockFreetype;

MockFreetype* ftMock;

void ::com::mitsubishielectric::ahu::earlyhmi::test::SetGlobalMockFreetype(MockFreetype* mock)
{
    ftMock = mock;
}

FT_Error FT_Init_FreeType(FT_Library* alibrary) { return ftMock->FT_Init_FreeType(alibrary); }

FT_Error FT_Done_FreeType(FT_Library library) { return ftMock->FT_Done_FreeType(library); }

FT_Error FT_Load_Char(FT_Face face, FT_ULong char_code, FT_Int32 load_flags)
{
    return ftMock->FT_Load_Char(face, char_code, load_flags);
}

FT_UInt FT_Get_Char_Index(FT_Face face, FT_ULong char_code)
{
    if (face == NULL)
        return 0x06;
    return (char_code == 'Z') ? 0 : char_code;
}

FT_Error FT_Load_Glyph(FT_Face face, FT_UInt glyph_index, FT_Int32 load_flags)
{
    return ftMock->FT_Load_Glyph(face, glyph_index, load_flags);
}

FT_Error FT_New_Face(FT_Library library,
                     const char* filepathname,
                     FT_Long face_index,
                     FT_Face* aface)
{
    return ftMock->FT_New_Face(library, filepathname, face_index, aface);
}

FT_Error FT_Set_Pixel_Sizes(FT_Face face, FT_UInt pixel_width, FT_UInt pixel_height)
{
    return ftMock->FT_Set_Pixel_Sizes(face, pixel_width, pixel_height);
}

FT_Error FT_Done_Face(FT_Face face) { return ftMock->FT_Done_Face(face); }
