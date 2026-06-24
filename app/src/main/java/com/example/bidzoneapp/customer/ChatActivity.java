package com.example.bidzoneapp.customer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.example.bidzoneapp.R;
import com.example.bidzoneapp.adapter.MessageAdapter;
import com.example.bidzoneapp.model.Message;
import com.example.bidzoneapp.util.Constants;
import com.example.bidzoneapp.util.TinyDB;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ChatActivity extends AppCompatActivity {
    String productkey;
    private TextView toolbarUsername;
    private ImageButton btnSend;
    private EditText sendText;
    private String currentUser;
    RecyclerView recyclerViewMessages;
    private MessageAdapter messageAdapter;
    private List<Message> messageList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        productkey = getIntent().getStringExtra("product_key");
        toolbarUsername = findViewById(R.id.toolbar_username);
        btnSend = findViewById(R.id.buttonSend);
        sendText = findViewById(R.id.editTextMessage);
        currentUser = FirebaseAuth.getInstance().getCurrentUser().getUid();
        recyclerViewMessages = findViewById(R.id.recyclerViewMessages);
        recyclerViewMessages.setHasFixedSize(true);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        linearLayoutManager.setStackFromEnd(true); // Scroll to the bottom
        recyclerViewMessages.setLayoutManager(linearLayoutManager);

        // Initialize message list and adapter
        messageList = new ArrayList<>();
        messageAdapter = new MessageAdapter(this, messageList);
        recyclerViewMessages.setAdapter(messageAdapter);

        btnSend.setOnClickListener(v -> {
            String messageText = sendText.getText().toString().trim();
            if (!messageText.isEmpty()) {
                sendMessage(currentUser, Constants.products.getUserid(), messageText);
                sendText.setText("");
            } else {
                Toast.makeText(ChatActivity.this, "You cannot send an empty message", Toast.LENGTH_SHORT).show();
            }
        });

        readMessages();

    }

    private void sendMessage(String sender, String receiver, String message) {
        DatabaseReference chatRef = FirebaseDatabase.getInstance().getReference("Chats").child(Constants.products.getProductKey());
        HashMap<String, Object> chatMap = new HashMap<>();
        chatMap.put("sender", sender);
        chatMap.put("receiver", receiver);
        chatMap.put("message", message);
        chatMap.put("senderName", new TinyDB(ChatActivity.this).getString("USER_NAME"));
        chatRef.push().setValue(chatMap);
    }

    private void readMessages() {
        if (Constants.products.getProductKey() != null) {
            DatabaseReference chatRef = FirebaseDatabase.getInstance().getReference("Chats").child(Constants.products.getProductKey());

            chatRef.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    messageList.clear();
                    for (DataSnapshot data : snapshot.getChildren()) {
                        Message message = data.getValue(Message.class);
                        if (message != null) {
                            // Log the sender and receiver to help debug null values
                            Log.d("MessageActivity", "Receiver: " + message.getReceiver() + ", Sender: " + message.getSender());

                            // Add null checks for sender and receiver before comparing
//                        if (message.getReceiver() != null && message.getSender() != null &&
//                                ((message.getReceiver().equals(myId) && message.getSender().equals(userId)) ||
//                                        (message.getReceiver().equals(userId) && message.getSender().equals(myId)))) {
//                        }
                            messageList.add(message);

                        }
                    }
                    messageAdapter.notifyDataSetChanged();
                    recyclerViewMessages.scrollToPosition(messageList.size() - 1);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(ChatActivity.this, "Failed to load messages", Toast.LENGTH_SHORT).show();
                }
            });

        }
    }


}