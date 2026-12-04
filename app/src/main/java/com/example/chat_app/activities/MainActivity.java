package com.example.chat_app.activities;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.chat_app.adapters.UsersAdapter;
import com.example.chat_app.databinding.ActivityMainBinding;
import com.example.chat_app.listeners.UserListener;
import com.example.chat_app.modules.User;
import com.example.chat_app.utilities.Constants;
import com.example.chat_app.utilities.PreferenceManager;
import com.example.chat_app.utilities.UserLoader;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.HashMap;
import java.util.List;

public class MainActivity extends AppCompatActivity implements UserListener {

    private ActivityMainBinding binding;
    private boolean hasLoadedOnce = false;
    private ListenerRegistration receivedListener;
    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        preferenceManager = new PreferenceManager(getApplicationContext());
        // Sends the user to the login screen if no logged-in user is saved
        if (preferenceManager.getString(Constants.KEY_USER_ID) == null) {
            startActivity(new Intent(getApplicationContext(), LoginActivity.class));
            finish();
            return;
        }
        setListeners();
        loadUserDetails();
        getToken();
    }

    /**
     * This method starts listening for incoming messages whenever the main activity
     * comes into view, which also refreshes the list when returning from a chat.
     */
    @Override
    protected void onStart() {
        super.onStart();
        listenForIncomingMessages();
    }

    /**
     * This method stops listening for incoming messages when the main activity is
     * no longer in view.
     */
    @Override
    protected void onStop() {
        super.onStop();
        if (receivedListener != null) {
            receivedListener.remove();
            receivedListener = null;
        }
    }

    /**
     * This method sets all UI listeners needed to make the main activity functional.
     */
    private void setListeners() {
        binding.imageLogout.setOnClickListener(v -> logout());
        binding.btnNewChat.setOnClickListener(v -> {startActivity(new Intent(getApplicationContext(), UserActivity.class));});
    }

    /**
     * This method adds a Firestore listener that refreshes the list of conversations
     * whenever a message is sent to the logged-in user, so a new sender appears
     * without leaving the main activity. The listener also fires once when attached,
     * which serves as the initial load.
     */
    private void listenForIncomingMessages() {
        String currentUserId = preferenceManager.getString(Constants.KEY_USER_ID);
        receivedListener = FirebaseFirestore.getInstance()
                .collection(Constants.KEY_COLLECTION_CHAT)
                .whereEqualTo(Constants.KEY_RECEIVER_ID, currentUserId)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        return;
                    }
                    loadConversations();
                });
    }

    /**
     * This method loads the logged-in user's name and profile image on the main activity page.
     */
    private void loadUserDetails() {
        binding.textName.setText(preferenceManager.getString(Constants.KEY_FIRST_NAME));
        byte[] bytes = Base64.decode(preferenceManager.getString(Constants.KEY_IMAGE), Base64.DEFAULT);
        Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        binding.profileImage.setImageBitmap(bitmap);
    }

    /**
     * This method retrieves only the users the logged-in user has already
     * exchanged messages with and displays them as the current conversations.
     */
    private void loadConversations() {
        if (!hasLoadedOnce) {
            loading(true);
        }
        binding.textErrorMessage.setVisibility(View.GONE);
        String currentUserId = preferenceManager.getString(Constants.KEY_USER_ID);
        UserLoader.load(currentUserId, true, new UserLoader.Callback() {
            @Override
            public void onLoaded(List<User> users) {
                hasLoadedOnce = true;
                loading(false);
                // If there are users to add to the list of conversations
                if (users.size() > 0) {
                    UsersAdapter usersAdapter = new UsersAdapter(users, MainActivity.this);
                    binding.usersRecyclerView.setAdapter(usersAdapter);
                    binding.usersRecyclerView.setVisibility(View.VISIBLE);
                } else {
                    binding.usersRecyclerView.setVisibility(View.GONE);
                    showErrorMessage("No conversations yet. Tap + to start one.");
                }
            }

            @Override
            public void onError() {
                hasLoadedOnce = true;
                loading(false);
                showErrorMessage("Unable to load conversations");
            }
        });
    }

    /**
     * This method manages the display of a progress bar when conversations are loading.
     * @param isLoading a boolean value indicating if the conversation data is still loading or not
     */
    private void loading(Boolean isLoading) {
        if (isLoading) {
            binding.progressBar.setVisibility(View.VISIBLE);
        } else {
            binding.progressBar.setVisibility(View.INVISIBLE);
        }
    }

    /**
     * This method displays a given String as an error message in place of the conversation list.
     * @param message a String to display
     */
    private void showErrorMessage(String message) {
        binding.textErrorMessage.setText(message);
        binding.textErrorMessage.setVisibility(View.VISIBLE);
    }

    /**
     * This method starts a new chat activity when the user clicks on a user
     * in their conversation list to chat with.
     * @param user a User object as the user the logged-in user clicked on
     */
    @Override
    public void onUserClicked(User user) {
        Intent intent = new Intent(getApplicationContext(), ChatActivity.class);
        intent.putExtra(Constants.KEY_USER, user);
        startActivity(intent);
        // No finish() here, so Back returns to the conversation list
    }

    /**
     * This method adds a listener for retrieving a Firestore Cloud Messaging (FCM) token when
     * a connection to FirebaseMessaging is successful.
     */
    private void getToken() {
        FirebaseMessaging.getInstance().getToken().addOnSuccessListener(this::updateToken);
    }

    /**
     * This method handles the logic for logging the user out of the application. It
     * displays an on-screen notification indicating a successful or failed logout.
     */
    private void logout() {
        showToast("Logging out...");
        FirebaseFirestore database = FirebaseFirestore.getInstance();
        DocumentReference documentReference = database.collection(Constants.KEY_COLLECTION_USERS)
                .document(preferenceManager.getString(Constants.KEY_USER_ID));
        HashMap<String, Object> updates = new HashMap<>();
        updates.put(Constants.KEY_FCM_TOKEN, FieldValue.delete());
        documentReference.update(updates)
                .addOnSuccessListener(unused -> {
                    preferenceManager.clear();
                    startActivity(new Intent(getApplicationContext(), LoginActivity.class));
                    finish();
                }).addOnFailureListener(e -> showToast("Unable to logout"));
    }

    /**
     * This method displays a given String as an on-screen notification.
     * @param message a String to display
     */
    private void showToast(String message) {
        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
    }

    /**
     * Updates the device's Firebase Cloud Message (FCM) token when the main activity
     * launches, and considers if the user is logout or not.
     * @param token a String representation of the FCM token
     */
    private void updateToken(String token) {
        String userId = preferenceManager.getString(Constants.KEY_USER_ID);
        // Skips the update if the user has logged out in the meantime
        if (userId == null) {
            return;
        }
        FirebaseFirestore database = FirebaseFirestore.getInstance();
        DocumentReference documentReference = database.collection(Constants.KEY_COLLECTION_USERS)
                .document(userId);
        documentReference.update(Constants.KEY_FCM_TOKEN, token);
    }

}