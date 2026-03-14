package com.siriusxm.emmademo.adapters;

import android.app.Activity;
import android.content.res.Resources;
import android.graphics.Bitmap;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.ImageSelector;
import com.siriusxm.emma.generated.ImageSet;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.VectorLiveChannel;
import com.siriusxm.emma.generated.VectorUnsignedChar;
import com.siriusxm.emmademo.R;

import static com.siriusxm.emmademo.AudioPlayerServiceListener.convertToBitmap;

public class ChannelAdapter extends RecyclerView.Adapter<ChannelAdapter.ChannelViewHolder> {
    private static final String TAG = CategoryAdapter.class.getSimpleName();

    private VectorLiveChannel mChannels;
    private ChannelRvListener mChannelRvListener;

    public ChannelAdapter(VectorLiveChannel categories, ChannelRvListener channelRvListener) {
        mChannels = categories;
        mChannelRvListener = channelRvListener;
    }

    @Override
    public ChannelViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View itemView = inflater.inflate(R.layout.item_channel_category, parent, false);
        return new ChannelViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(ChannelViewHolder holder, int position) {
        LiveChannel channel = mChannels.at(position);

        ImageSet channelImageSet = new ImageSet();
        if (channel.getImageSet(channelImageSet) != Status.OK) {
            Log.e(TAG, "Failed to get image set from channel");
        }

        ImageSelector selector = new ImageSelector(ImageSelector.Image.ChannelColorChannelLogoOnDark,
                holder.mImage.getWidth(), holder.mImage.getHeight());

        // Retrieving channel logo
        VectorUnsignedChar channelLogoData = new VectorUnsignedChar() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();

                if (this.status() != AsyncStatus.OK) {
                    Log.e(TAG, "Could not fetch channel logo");
                    return;
                }

                Bitmap channelLogoBitmap = convertToBitmap(this);

                Activity activity = (Activity) holder.mImage.getContext();
                activity.runOnUiThread(() -> holder.mImage.setImageBitmap(channelLogoBitmap));
            }
        };

        channelLogoData.swigReleaseOwnership();
        channelImageSet.getImageDataForSelectorAsync(selector, channelLogoData);
        Resources resources = holder.mImage.getContext().getResources();

        holder.mTitle.setText(channel.shortName());
        holder.mChannelNumber.setText(resources.getString(R.string.channel_channel_number, channel.channelNumber()));
        holder.mBanner.setText(channel.contextualBanner());

        holder.itemView.setOnClickListener((View view) -> mChannelRvListener.onChannelSelected(channel));
    }

    @Override
    public int getItemCount() {
        // TODO when we upgrade to API 26, we can use toIntExact which is a safer call than this
        return (int) mChannels.size();
    }

    public void setData(VectorLiveChannel channels) {
        this.mChannels = channels;
        notifyDataSetChanged();
    }

    public interface ChannelRvListener {
        void onChannelSelected(LiveChannel channel);
    }

    static class ChannelViewHolder extends RecyclerView.ViewHolder {
        ImageView mImage;
        TextView mTitle;
        TextView mChannelNumber;
        TextView mBanner;
        ChannelViewHolder(View itemView) {
            super(itemView);
            mImage = itemView.findViewById(R.id.channel_selector_image);
            mTitle = itemView.findViewById(R.id.channel_selector_title);
            mChannelNumber = itemView.findViewById(R.id.channel_selector_channel);
            mBanner = itemView.findViewById(R.id.channel_selector_banner);
        }
    }
}
