package com.siriusxm.emma.generated;

public class ImageSelector extends Object{
    private transient long swigCPtr;

    public ImageSelector(long cPtr, boolean cMemoryOwn) {
        super(sxmapiJNI.ImageSelector_SWIGUpcast(cPtr), cMemoryOwn);
        this.swigCPtr = cPtr;
    }

    public static long getCPtr(ImageSelector obj) {
        return obj == null ? 0L : obj.swigCPtr;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
        if (this.swigCPtr != 0L) {
            if (this.swigCMemOwn) {
                this.swigCMemOwn = false;
                sxmapiJNI.delete_ImageSelector(this.swigCPtr);
            }

            this.swigCPtr = 0L;
        }

        super.delete();
    }

    public ImageSelector(Image imageType, boolean bNeedDefaultImgOnError) {
        this(sxmapiJNI.new_ImageSelector__SWIG_0(imageType.swigValue(), bNeedDefaultImgOnError), true);
    }

    public ImageSelector(Image imageType) {
        this(sxmapiJNI.new_ImageSelector__SWIG_1(imageType.swigValue()), true);
    }

    public ImageSelector(Image imageType, Size sizeType, boolean bNeedDefaultImgOnError) {
        this(sxmapiJNI.new_ImageSelector__SWIG_2(imageType.swigValue(), sizeType.swigValue(), bNeedDefaultImgOnError), true);
    }

    public ImageSelector(Image imageType, Size sizeType) {
        this(sxmapiJNI.new_ImageSelector__SWIG_3(imageType.swigValue(), sizeType.swigValue()), true);
    }

    public ImageSelector(Image imageType, long width, long height, boolean bNeedDefaultImgOnError) {
        this(sxmapiJNI.new_ImageSelector__SWIG_4(imageType.swigValue(), width, height, bNeedDefaultImgOnError), true);
    }

    public ImageSelector(Image imageType, long width, long height) {
    }

    public ImageSelector(ImageSelector arg0) {
        this(sxmapiJNI.new_ImageSelector__SWIG_6(getCPtr(arg0), arg0), true);
    }

    public ImageType imageType() {
        return new ImageType(sxmapiJNI.ImageSelector_imageType(this.swigCPtr, this), true);
    }

    public SizeType sizeType() {
        return new SizeType(sxmapiJNI.ImageSelector_sizeType(this.swigCPtr, this), true);
    }

    public long width() {
        return sxmapiJNI.ImageSelector_width(this.swigCPtr, this);
    }

    public long height() {
        return sxmapiJNI.ImageSelector_height(this.swigCPtr, this);
    }

    public boolean needsDefaultImageOnError() {
        return sxmapiJNI.ImageSelector_needsDefaultImageOnError(this.swigCPtr, this);
    }

    public boolean isNull() {
        return sxmapiJNI.ImageSelector_isNull(this.swigCPtr, this);
    }

    public static final class Size {
        public static final Size ExplicitDimensions = new Size("ExplicitDimensions", 0);
        public static final Size Thumbnail = new Size("Thumbnail", 1);
        public static final Size Small = new Size("Small", 2);
        public static final Size Medium = new Size("Medium", 3);
        public static final Size Large = new Size("Large", 4);
        public static final Size Unknown = new Size("Unknown", 5);
        private static Size[] swigValues;
        private static int swigNext;
        private final int swigValue;
        private final String swigName;

        public final int swigValue() {
            return this.swigValue;
        }

        public String toString() {
            return this.swigName;
        }

        public static Size swigToEnum(int swigValue) {
            if (swigValue < swigValues.length && swigValue >= 0 && swigValues[swigValue].swigValue == swigValue) {
                return swigValues[swigValue];
            } else {
                for(int i = 0; i < swigValues.length; ++i) {
                    if (swigValues[i].swigValue == swigValue) {
                        return swigValues[i];
                    }
                }

                throw new IllegalArgumentException("No enum " + Size.class + " with value " + swigValue);
            }
        }

        private Size(String swigName) {
            this.swigName = swigName;
            this.swigValue = swigNext++;
        }

        private Size(String swigName, int swigValue) {
            this.swigName = swigName;
            this.swigValue = swigValue;
            swigNext = swigValue + 1;
        }

        private Size(String swigName, Size swigEnum) {
            this.swigName = swigName;
            this.swigValue = swigEnum.swigValue;
            swigNext = this.swigValue + 1;
        }

        static {
            swigValues = new Size[]{ExplicitDimensions, Thumbnail, Small, Medium, Large, Unknown};
            swigNext = 0;
        }
    }

    public static final class Image {
        public static final Image InvalidType = new Image("InvalidType", 0);
        public static final Image AlbumImage = new Image("AlbumImage", 1);
        public static final Image ShowImage = new Image("ShowImage", 2);
        public static final Image ShowLogoOnDark = new Image("ShowLogoOnDark", 3);
        public static final Image ShowLogoOnLight = new Image("ShowLogoOnLight", 4);
        public static final Image ShowLogoWhite = new Image("ShowLogoWhite", 5);
        public static final Image ShowBackground = new Image("ShowBackground", 6);
        public static final Image CategoryBackground = new Image("CategoryBackground", 7);
        public static final Image CategoryIcon = new Image("CategoryIcon", 8);
        public static final Image CategoryIconOnDark = new Image("CategoryIconOnDark", 9);
        public static final Image CategoryIconOnLight = new Image("CategoryIconOnLight", 10);
        public static final Image CategoryIconWithBackground = new Image("CategoryIconWithBackground", 11);
        public static final Image CategoryImage = new Image("CategoryImage", 12);
        public static final Image ChannelColorLogo = new Image("ChannelColorLogo", 13);
        public static final Image ChannelColorChannelLogoOnDark = new Image("ChannelColorChannelLogoOnDark", 14);
        public static final Image ChannelListViewLogo = new Image("ChannelListViewLogo", 15);
        public static final Image ChannelWhiteLogo = new Image("ChannelWhiteLogo", 16);
        public static final Image ChannelWhiteLogoThumbnail = new Image("ChannelWhiteLogoThumbnail", 17);
        public static final Image ChannelBlackLogo = new Image("ChannelBlackLogo", 18);
        public static final Image ChannelBlackLogoThumbnail = new Image("ChannelBlackLogoThumbnail", 19);
        public static final Image ChannelLockScreenLogo = new Image("ChannelLockScreenLogo", 20);
        public static final Image ChannelRadioLogo = new Image("ChannelRadioLogo", 21);
        public static final Image LeagueLogoOnDark = new Image("LeagueLogoOnDark", 22);
        public static final Image LeagueLogoOnLight = new Image("LeagueLogoOnLight", 23);
        public static final Image TeamLogoOnDark = new Image("TeamLogoOnDark", 24);
        public static final Image TeamLogoOnWhite = new Image("TeamLogoOnWhite", 25);
        public static final Image ProfileAvatarImage = new Image("ProfileAvatarImage", 26);
        public static final Image Poster = new Image("Poster", 27);
        public static final Image IvsmLogo = new Image("IvsmLogo", 28);
        public static final Image ArtistChannelImage = new Image("ArtistChannelImage", 29);
        public static final Image LiveVideoImage = new Image("LiveVideoImage", 30);
        public static final Image ArtistChannelBgImage = new Image("ArtistChannelBgImage", 31);
        public static final Image ArtistChannelFallBackImage = new Image("ArtistChannelFallBackImage", 32);
        private static Image[] swigValues;
        private static int swigNext;
        private final int swigValue;
        private final String swigName;

        public final int swigValue() {
            return this.swigValue;
        }

        public String toString() {
            return this.swigName;
        }

        public static Image swigToEnum(int swigValue) {
            if (swigValue < swigValues.length && swigValue >= 0 && swigValues[swigValue].swigValue == swigValue) {
                return swigValues[swigValue];
            } else {
                for(int i = 0; i < swigValues.length; ++i) {
                    if (swigValues[i].swigValue == swigValue) {
                        return swigValues[i];
                    }
                }

                throw new IllegalArgumentException("No enum " + Image.class + " with value " + swigValue);
            }
        }

        private Image(String swigName) {
            this.swigName = swigName;
            this.swigValue = swigNext++;
        }

        private Image(String swigName, int swigValue) {
            this.swigName = swigName;
            this.swigValue = swigValue;
            swigNext = swigValue + 1;
        }

        private Image(String swigName, Image swigEnum) {
            this.swigName = swigName;
            this.swigValue = swigEnum.swigValue;
            swigNext = this.swigValue + 1;
        }

        static {
            swigValues = new Image[]{InvalidType, AlbumImage, ShowImage, ShowLogoOnDark, ShowLogoOnLight, ShowLogoWhite, ShowBackground, CategoryBackground, CategoryIcon, CategoryIconOnDark, CategoryIconOnLight, CategoryIconWithBackground, CategoryImage, ChannelColorLogo, ChannelColorChannelLogoOnDark, ChannelListViewLogo, ChannelWhiteLogo, ChannelWhiteLogoThumbnail, ChannelBlackLogo, ChannelBlackLogoThumbnail, ChannelLockScreenLogo, ChannelRadioLogo, LeagueLogoOnDark, LeagueLogoOnLight, TeamLogoOnDark, TeamLogoOnWhite, ProfileAvatarImage, Poster, IvsmLogo, ArtistChannelImage, LiveVideoImage, ArtistChannelBgImage, ArtistChannelFallBackImage};
            swigNext = 0;
        }
    }
}