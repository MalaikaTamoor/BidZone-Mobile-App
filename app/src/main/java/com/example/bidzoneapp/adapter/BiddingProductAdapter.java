package com.example.bidzoneapp.adapter;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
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
import com.example.bidzoneapp.customer.BiddingProductDetailActivity;
import com.example.bidzoneapp.util.Constants;

import java.util.List;

public class BiddingProductAdapter extends RecyclerView.Adapter<BiddingProductAdapter.BiddingProductViewHolder> {
    private List<Products> productList;
    private Context context;

    // Constructor
    public BiddingProductAdapter(List<Products> productList, Context context) {
        this.productList = productList;
        this.context = context;
    }

    @NonNull
    @Override
    public BiddingProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product_menu, parent, false);
        return new BiddingProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BiddingProductViewHolder holder, int position) {
        Products product = productList.get(position);
        holder.bindData(product);

        // Handle click event directly inside the adapter
        holder.itemView.setOnClickListener(v -> {
            Log.d("Adapter", "Item clicked: " + product.getProductName());
            Constants.products = product;
            // Start BiddingProductDetailActivity when an item is clicked
            Intent intent = new Intent(context, BiddingProductDetailActivity.class);
            intent.putExtra("product_key", product.getProductKey());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    // ViewHolder class
    public static class BiddingProductViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView tvProductTitle, tvProductPrice;

        public BiddingProductViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProductTitle = itemView.findViewById(R.id.item_title);
            tvProductPrice = itemView.findViewById(R.id.item_price);
            imageView = itemView.findViewById(R.id.item_image);
        }

        public void bindData(Products model) {
            tvProductTitle.setText(model.getProductName());
            tvProductPrice.setText(model.getProductPrice());

            Glide.with(imageView.getContext())
                    .load(model.getImageUri())
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.error)
                    .into(imageView);
        }
    }
}
