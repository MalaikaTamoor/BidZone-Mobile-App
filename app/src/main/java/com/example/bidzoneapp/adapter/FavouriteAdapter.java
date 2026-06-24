package com.example.bidzoneapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.bidzoneapp.R;
import com.example.bidzoneapp.model.Products;

import java.util.List;

public class FavouriteAdapter extends RecyclerView.Adapter<FavouriteAdapter.ProductViewHolder> {
    private List<Products> productList;
    private OnProductClickListener onProductClickListener;

    public FavouriteAdapter(List<Products> productList,OnProductClickListener onProductClickListener) {
        this.productList = productList;
        this.onProductClickListener = onProductClickListener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product_menu, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Products product = productList.get(position);
        holder.bindData(product);
        holder.itemView.setOnClickListener(v -> onProductClickListener.onProductClick(product));
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    // ViewHolder class
    public static class ProductViewHolder extends RecyclerView.ViewHolder {

        ImageView imageView;
        TextView tvProductTitle, tvProductPrice;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProductTitle = itemView.findViewById(R.id.item_title);
            tvProductPrice = itemView.findViewById(R.id.item_price);
            imageView = itemView.findViewById(R.id.item_image);
        }

        public void bindData(Products model) {
            tvProductPrice.setText(model.getProductPrice());
            tvProductTitle.setText(model.getProductName());

            Glide.with(imageView.getContext())
                    .load(model.getImageUri())
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.error)
                    .into(imageView);

        }
    }
    public interface OnProductClickListener {
        void onProductClick(Products product);
    }
}