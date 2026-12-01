package com.example.fictuspraediumrealestateapp.adapters;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fictuspraediumrealestateapp.R;
import com.example.fictuspraediumrealestateapp.models.PropertyData;

import java.util.List;

public class PropertyAdapter extends RecyclerView.Adapter<PropertyAdapter.PropertyViewHolder> {

    public interface OnPropertyRemoveListener {
        void onRemove(PropertyData property, int position);
    }

    private final Context context;
    private final List<PropertyData> propertyList;
    private final OnPropertyRemoveListener removeListener;

    public PropertyAdapter(Context context, List<PropertyData> propertyList, OnPropertyRemoveListener removeListener) {
        this.context = context;
        this.propertyList = propertyList;
        this.removeListener = removeListener;
    }

    @NonNull
    @Override
    public PropertyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_property, parent, false);
        return new PropertyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PropertyViewHolder holder, int position) {
        PropertyData property = propertyList.get(position);

        String category = property.getCategory() != null ? property.getCategory() : "Property";
        String type = property.getPropertyType() != null ? property.getPropertyType() : "";
        String suburb = property.getSuburb() != null ? property.getSuburb() : "";
        String price = property.getPriceRange() != null ? property.getPriceRange() : "";
        String notes = property.getNotes() != null ? property.getNotes() : "";

        holder.tvPropertyCategory.setText(category);

        GradientDrawable badgeDrawable = new GradientDrawable();
        badgeDrawable.setShape(GradientDrawable.RECTANGLE);
        badgeDrawable.setCornerRadius(context.getResources().getDisplayMetrics().density * 8);
        int badgeColor;
        if ("Buy".equalsIgnoreCase(category)) {
            badgeColor = Color.parseColor("#1976D2"); // Rich Blue
        } else if ("Sell".equalsIgnoreCase(category)) {
            badgeColor = Color.parseColor("#388E3C"); // Rich Green
        } else if ("Rent".equalsIgnoreCase(category)) {
            badgeColor = Color.parseColor("#F57C00"); // Rich Orange
        } else {
            badgeColor = Color.parseColor("#6200EE"); // Primary
        }
        badgeDrawable.setColor(badgeColor);
        holder.tvPropertyCategory.setBackground(badgeDrawable);
        holder.tvPropertyCategory.setTextColor(Color.WHITE);

        String title = type + (!type.isEmpty() && !suburb.isEmpty() ? " in " : "") + suburb;
        holder.tvPropertyTitle.setText(title);
        holder.tvPropertyPrice.setText(price);

        if (notes.trim().isEmpty()) {
            holder.tvPropertyNotes.setVisibility(View.GONE);
        } else {
            holder.tvPropertyNotes.setVisibility(View.VISIBLE);
            holder.tvPropertyNotes.setText(notes);
        }

        // Image loading
        if (property.getImageUri() != null && !property.getImageUri().isEmpty()) {
            try {
                Uri imageUri = Uri.parse(property.getImageUri());
                holder.ivPropertyPhoto.setImageURI(imageUri);
            } catch (Exception e) {
                holder.ivPropertyPhoto.setImageResource(R.drawable.ic_launcher_foreground);
            }
        } else {
            holder.ivPropertyPhoto.setImageResource(R.drawable.ic_launcher_foreground);
        }

        if (removeListener == null) {
            holder.btnRemoveProperty.setVisibility(View.GONE);
        } else {
            holder.btnRemoveProperty.setVisibility(View.VISIBLE);
            holder.btnRemoveProperty.setOnClickListener(v -> {
                int currentPos = holder.getBindingAdapterPosition();
                if (currentPos != RecyclerView.NO_POSITION) {
                    removeListener.onRemove(property, currentPos);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return propertyList != null ? propertyList.size() : 0;
    }

    public static class PropertyViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPropertyPhoto;
        TextView tvPropertyCategory;
        TextView tvPropertyTitle;
        TextView tvPropertyPrice;
        TextView tvPropertyNotes;
        ImageButton btnRemoveProperty;

        public PropertyViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPropertyPhoto = itemView.findViewById(R.id.ivPropertyPhoto);
            tvPropertyCategory = itemView.findViewById(R.id.tvPropertyCategory);
            tvPropertyTitle = itemView.findViewById(R.id.tvPropertyTitle);
            tvPropertyPrice = itemView.findViewById(R.id.tvPropertyPrice);
            tvPropertyNotes = itemView.findViewById(R.id.tvPropertyNotes);
            btnRemoveProperty = itemView.findViewById(R.id.btnRemoveProperty);
        }
    }
}
