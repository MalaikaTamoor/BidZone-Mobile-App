package com.example.bidzoneapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bidzoneapp.R;
import com.example.bidzoneapp.model.Users;
import com.example.bidzoneapp.util.OnUserSelect;
import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;

public class ManageUserAdapter extends FirebaseRecyclerAdapter<Users, ManageUserAdapter.myViewFolder> {
    OnUserSelect onUserSelect;

    public ManageUserAdapter(@NonNull FirebaseRecyclerOptions<Users> options, OnUserSelect onUserSelect) {
        super(options);
        this.onUserSelect = onUserSelect;
    }

    @Override
    protected void onBindViewHolder(@NonNull myViewFolder holder, int position, @NonNull Users model) {
        holder.tvname.setText(model.getName());
        holder.tvemail.setText(model.getEmail());
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onUserSelect.onSelect(model);
            }
        });

    }

    @NonNull
    @Override
    public myViewFolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.manageuser_item_menu, parent, false);

        return new myViewFolder(view);
    }

    class myViewFolder extends RecyclerView.ViewHolder {

        TextView tvname, tvemail;

        public myViewFolder(@NonNull View itemView) {
            super(itemView);
            tvname = (TextView) itemView.findViewById(R.id.textviewuname);
            tvemail = (TextView) itemView.findViewById(R.id.textviewuemail);
        }
    }


}
