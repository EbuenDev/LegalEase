package com.devian.legalease;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.navigation.NavigationView;
import com.google.ai.client.generativeai.GenerativeModel;
import com.google.ai.client.generativeai.java.GenerativeModelFutures;
import com.google.ai.client.generativeai.type.Content;
import com.google.ai.client.generativeai.type.GenerateContentResponse;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private static final String TAG = "MainActivity";

    private RecyclerView recyclerViewChat;
    private EditText editTextMessage;
    private Button buttonSend;
    private RecyclerView recyclerViewCategories;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;

    private ChatAdapter chatAdapter;
    private List<ChatMessage> messageList;
    private CategoryAdapter categoryAdapter;
    private List<Category> categoryList;
    private ConversationAdapter conversationAdapter;
    private List<Conversation> conversationList;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private final String GEMINI_API_KEY = "AIzaSyDO317p8950pRb-c3lxAoZZemjiOnXuK-4";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);

        recyclerViewChat = findViewById(R.id.recyclerViewChat);
        editTextMessage = findViewById(R.id.editTextMessage);
        buttonSend = findViewById(R.id.buttonSend);
        recyclerViewCategories = findViewById(R.id.recyclerViewCategories);

        setupChat();
        setupCategories();
        setupNavDrawerHeader();
        loadConversations();

        buttonSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendMessage();
            }
        });
    }

    private void setupChat() {
        messageList = new ArrayList<>();
        chatAdapter = new ChatAdapter(messageList);
        recyclerViewChat.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewChat.setAdapter(chatAdapter);
    }

    private void setupCategories() {
        categoryList = new ArrayList<>();
        categoryList.add(new Category("Criminal Law", R.drawable.ic_launcher_foreground));
        categoryList.add(new Category("Family Law", R.drawable.ic_launcher_foreground));
        categoryList.add(new Category("Business Law", R.drawable.ic_launcher_foreground));
        categoryList.add(new Category("Real Estate Law", R.drawable.ic_launcher_foreground));
        categoryList.add(new Category("Immigration Law", R.drawable.ic_launcher_foreground));

        categoryAdapter = new CategoryAdapter(categoryList);
        recyclerViewCategories.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerViewCategories.setAdapter(categoryAdapter);
    }

    private void sendMessage() {
        String messageText = editTextMessage.getText().toString().trim();
        if (messageText.isEmpty()) {
            return;
        }

        ChatMessage userMessage = new ChatMessage(messageText, true);
        messageList.add(userMessage);
        chatAdapter.notifyDataSetChanged();
        recyclerViewChat.scrollToPosition(messageList.size() - 1);

        editTextMessage.setText("");

        getGeminiResponse(messageText);
    }

    private void getGeminiResponse(String query) {
        Log.d(TAG, "getGeminiResponse: Sending query: " + query);
        GenerativeModel gm = new GenerativeModel("gemini-1.5-flash", GEMINI_API_KEY);
        GenerativeModelFutures model = GenerativeModelFutures.from(gm);

        Content content = new Content.Builder()
                .addText(query)
                .build();

        ListenableFuture<GenerateContentResponse> response = model.generateContent(content);
        Futures.addCallback(response, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                String resultText = result.getText();
                Log.d(TAG, "onSuccess: Gemini Response: " + resultText);
                ChatMessage aiMessage = new ChatMessage(resultText, false);
                runOnUiThread(() -> {
                    messageList.add(aiMessage);
                    chatAdapter.notifyDataSetChanged();
                    recyclerViewChat.scrollToPosition(messageList.size() - 1);
                });
                saveConversation(query, resultText);
            }

            @Override
            public void onFailure(Throwable t) {
                Log.e(TAG, "onFailure: Gemini API call failed", t);
                t.printStackTrace();
            }
        }, this.getMainExecutor());
    }

    private void saveConversation(String query, String response) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String userId = user.getUid();
            String summary = query.substring(0, Math.min(query.length(), 50)); // Take first 50 chars as summary
            Conversation conversation = new Conversation(null, summary, new Date());

            db.collection("users").document(userId).collection("conversations")
                    .add(conversation)
                    .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                        @Override
                        public void onSuccess(DocumentReference documentReference) {
                            Log.d(TAG, "Conversation saved with ID: " + documentReference.getId());
                            conversation.setId(documentReference.getId());
                            conversationList.add(0, conversation); // Add to top of list
                            conversationAdapter.notifyItemInserted(0);
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Log.w(TAG, "Error adding conversation", e);
                        }
                    });
        }
    }

    private void loadConversations() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String userId = user.getUid();
            db.collection("users").document(userId).collection("conversations")
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .limit(10) // Load last 10 conversations
                    .get()
                    .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                        @Override
                        public void onComplete(@NonNull Task<QuerySnapshot> task) {
                            if (task.isSuccessful()) {
                                conversationList.clear();
                                for (QueryDocumentSnapshot document : task.getResult()) {
                                    Conversation conversation = document.toObject(Conversation.class);
                                    conversation.setId(document.getId());
                                    conversationList.add(conversation);
                                }
                                conversationAdapter.notifyDataSetChanged();
                            } else {
                                Log.w(TAG, "Error getting conversations.", task.getException());
                            }
                        }
                    });
        }
    }

    private void setupNavDrawerHeader() {
        View headerView = navigationView.getHeaderView(0);
        TextView textViewHashedEmail = headerView.findViewById(R.id.textViewHashedEmailNavHeader);
        Button buttonLogout = headerView.findViewById(R.id.buttonLogoutNavHeader);

        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null && user.getEmail() != null) {
            String email = user.getEmail();
            int atIndex = email.indexOf('@');
            if (atIndex > 3) {
                String hashedEmail = email.substring(0, 3) + "***" + email.substring(atIndex);
                textViewHashedEmail.setText(hashedEmail);
            } else {
                textViewHashedEmail.setText(email);
            }
        } else {
            textViewHashedEmail.setText("N/A");
        }

        buttonLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
                drawerLayout.closeDrawer(navigationView);
            }
        });

        RecyclerView recyclerViewConversations = headerView.findViewById(R.id.recyclerViewConversations);
        conversationList = new ArrayList<>();
        conversationAdapter = new ConversationAdapter(conversationList, new ConversationAdapter.OnConversationClickListener() {
            @Override
            public void onConversationClick(Conversation conversation) {
                // TODO: Load selected conversation
                Toast.makeText(MainActivity.this, "Conversation selected: " + conversation.getSummary(), Toast.LENGTH_SHORT).show();
                drawerLayout.closeDrawer(navigationView);
            }
        });
        recyclerViewConversations.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewConversations.setAdapter(conversationAdapter);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_lawyer_directory) {
            startActivity(new Intent(MainActivity.this, LawyerDirectoryActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        // Handle navigation view item clicks here.
        int id = item.getItemId();

        if (id == R.id.nav_lawyer_directory) {
            startActivity(new Intent(MainActivity.this, LawyerDirectoryActivity.class));
        }

        drawerLayout.closeDrawer(navigationView);
        return true;
    }
}