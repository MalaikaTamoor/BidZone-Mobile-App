package com.example.bidzoneapp.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bidzoneapp.R;
import com.example.bidzoneapp.customer.ComplaintDetailActivity;
import com.example.bidzoneapp.customer.FeedbackDetailActivity;
import com.example.bidzoneapp.model.Feedback;

import java.util.List;

public class FeedbackAdapter extends RecyclerView.Adapter<FeedbackAdapter.FeedbackViewHolder> {

    private Context context;
    private List<Feedback> feedbackList;

    // Constructor
    public FeedbackAdapter(Context context, List<Feedback> feedbackList) {
        this.context = context;
        this.feedbackList = feedbackList;
    }

    @NonNull
    @Override
    public FeedbackViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the layout for each item
        View view = LayoutInflater.from(context).inflate(R.layout.item_feedback, parent, false);
        return new FeedbackViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FeedbackViewHolder holder, int position) {
        // Bind data to the ViewHolder
        Feedback feedback = feedbackList.get(position);
        holder.titleTextView.setText(feedback.getTitle());
        holder.descriptionTextView.setText(feedback.getCurrentDateTime());
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, FeedbackDetailActivity.class);
            intent.putExtra("title", feedback.getTitle());
            intent.putExtra("description", feedback.getDescription());
            context.startActivity(intent);
        });

    }

    @Override
    public int getItemCount() {
        return feedbackList.size();
    }

    // ViewHolder class
    public static class FeedbackViewHolder extends RecyclerView.ViewHolder {
        TextView titleTextView, descriptionTextView, dateTimeTextView;

        public FeedbackViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.textViewtitle);
            descriptionTextView = itemView.findViewById(R.id.datetime);

        }
    }
}
