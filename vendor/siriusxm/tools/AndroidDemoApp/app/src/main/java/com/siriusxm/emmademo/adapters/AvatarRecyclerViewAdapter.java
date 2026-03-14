package com.siriusxm.emmademo.adapters;

import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.siriusxm.emma.generated.ProfileAvatar;
import com.siriusxm.emmademo.R;
import com.siriusxm.emmademo.util.EmmaConsumer;

import java.util.ArrayList;
import java.util.List;

public class AvatarRecyclerViewAdapter extends RecyclerView.Adapter<AvatarRecyclerViewAdapter.AvatarViewHolder> {
    private static final String TAG = AvatarRecyclerViewAdapter.class.getSimpleName();

    private List<ProfileAvatar> mProfileAvatars = new ArrayList<>();
    private AvatarRvListener mAvatarRvListener;

    public AvatarRecyclerViewAdapter(AvatarRvListener avatarRvListener) {
        mAvatarRvListener = avatarRvListener;
    }

    @Override
    public AvatarViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View itemView = inflater.inflate(R.layout.item_profile_avatar, parent, false);
        return new AvatarViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(AvatarViewHolder holder, int position) {
        ProfileAvatar avatar = mProfileAvatars.get(position);
        final String avatarId = avatar.avatarId();

        holder.avatarName.setText(avatarId);

        // Request a URI to display the avatar image.
        // The accept() method will only be called if the request is successful.
        mAvatarRvListener.onImageUriRequested(avatar, new EmmaConsumer<String>() {
            @Override
            public void accept(String uri) {
                Log.d(TAG, "Display image for avatar: " + avatarId + ". URI: " + uri);

                holder.avatarImage.post(new Runnable() {
                    @Override
                    public void run() {
                        Glide.with(holder.avatarImage)
                                .load(uri)
                                .into(holder.avatarImage);
                    }
                });
            }
        });

        // Pass the avatar ID that the user selects to the interaction listener.
        // The avatar ID is required to create a profile. It is optional when updating a profile.
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mAvatarRvListener.onAvatarSelected(avatarId);
            }
        });
    }

    @Override
    public int getItemCount() {
        return mProfileAvatars.size();
    }

    public void setData(List<ProfileAvatar> profileAvatars) {
        this.mProfileAvatars = profileAvatars;
        notifyDataSetChanged();
    }

    public interface AvatarRvListener {
        void onAvatarSelected(String itemId);
        void onImageUriRequested(ProfileAvatar avatar, EmmaConsumer<String> uriConsumer);
    }

    static class AvatarViewHolder extends RecyclerView.ViewHolder {
        ImageView avatarImage;
        TextView avatarName;
        AvatarViewHolder(View itemView) {
            super(itemView);
            avatarImage = itemView.findViewById(R.id.img_avatar);
            avatarName = itemView.findViewById(R.id.avatar_name);
        }
    }
}
