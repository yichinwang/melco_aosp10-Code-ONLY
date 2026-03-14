package com.siriusxm.emmademo.adapters;

import android.app.Activity;
import android.graphics.Bitmap;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.Category;
import com.siriusxm.emma.generated.ImageSelector;
import com.siriusxm.emma.generated.ImageSet;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.VectorCategory;
import com.siriusxm.emma.generated.VectorUnsignedChar;
import com.siriusxm.emmademo.R;

import static com.siriusxm.emmademo.AudioPlayerServiceListener.convertToBitmap;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {
    private static final String TAG = CategoryAdapter.class.getSimpleName();

    private VectorCategory mCategories;
    private CategoryRvListener mCategoryRvListener;

    public CategoryAdapter(VectorCategory categories, CategoryRvListener categoryRvListener) {
        mCategories = categories;
        mCategoryRvListener = categoryRvListener;
    }

    @Override
    public CategoryViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View itemView = inflater.inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(CategoryViewHolder holder, int position) {
        Category category = mCategories.at(position);

        ImageSet categoryImageSet = new ImageSet();
        if (category.getImageSet(categoryImageSet) != Status.OK) {
            Log.e(TAG, "Failed to get image set from category");
        }

        ImageSelector selector = new ImageSelector(ImageSelector.Image.CategoryIconOnLight,
                holder.mImage.getWidth(), holder.mImage.getHeight());

        // Retrieving channel logo
        VectorUnsignedChar categoryLogoData = new VectorUnsignedChar() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();

                if (this.status() != AsyncStatus.OK) {
                    Log.d(TAG, "categoryBackground: onResult with status: " + this.status());
                    return;
                }

                Bitmap categoryLogoBitmap = convertToBitmap(this);

                Activity activity = (Activity) holder.mImage.getContext();
                activity.runOnUiThread(() -> holder.mImage.setImageBitmap(categoryLogoBitmap));
            }
        };

        categoryLogoData.swigReleaseOwnership();
        categoryImageSet.getImageDataForSelectorAsync(selector, categoryLogoData);


        Activity activity = (Activity) holder.mImage.getContext();
        activity.runOnUiThread(() -> holder.mTitle.setText(category.name()));

        holder.itemView.setOnClickListener((View view) -> mCategoryRvListener.onCategorySelected(category));
    }

    @Override
    public int getItemCount() {
        // TODO when we upgrade to API 26, we can use toIntExact which is a safer call than this
        return (int) mCategories.size();
    }

    public void setData(VectorCategory categories) {
        this.mCategories = categories;
        notifyDataSetChanged();
    }

    public interface CategoryRvListener {
        void onCategorySelected(Category category);
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        ImageView mImage;
        TextView mTitle;
        CategoryViewHolder(View itemView) {
            super(itemView);
            mImage = itemView.findViewById(R.id.category_selector_image);
            mTitle = itemView.findViewById(R.id.category_selector_title);
        }
    }
}
