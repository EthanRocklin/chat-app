package com.example.chat_app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.chat_app.adapters.UsersAdapter;
import com.example.chat_app.databinding.ActivityUsersBinding;
import com.example.chat_app.listeners.UserListener;
import com.example.chat_app.modules.User;
import com.example.chat_app.utilities.Constants;
import com.example.chat_app.utilities.PreferenceManager;
import com.example.chat_app.utilities.UserLoader;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class UserActivity extends AppCompatActivity implements UserListener {

    private ActivityUsersBinding binding;
    private PreferenceManager preferenceManager;
    private List<User> availableUsers = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUsersBinding.inflate(getLayoutInflater());
        preferenceManager = new PreferenceManager(getApplicationContext());
        setContentView(binding.getRoot());
        setListeners();
        getUsers();
    }

    /**
     * This method sets all UI listeners needed to make the user activity functional, especially
     * for search bar functionality.
     */
    private void setListeners() {
        binding.imageBack.setOnClickListener(v -> onBackPressed());
        binding.inputSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterUsers(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    /**
     * This method retrieves the available users the logged-in user can chat with. Users
     * the logged-in user has already chatted with are excluded, since they appear on the
     * main activity.
     */
    private void getUsers() {
        loading(true);
        String currentUserId = preferenceManager.getString(Constants.KEY_USER_ID);
        UserLoader.load(currentUserId, false, new UserLoader.Callback() {
            @Override
            public void onLoaded(List<User> users) {
                loading(false);
                availableUsers = users;
                // Applies any text already typed in the search bar, otherwise shows everyone
                filterUsers(binding.inputSearch.getText().toString());
            }

            @Override
            public void onError() {
                loading(false);
                showErrorMessage("No users available");
            }
        });
    }

    /**
     * This method filters the available users by name or email and displays the matches.
     * An empty query displays all available users.
     * @param query a String as the text the logged-in user typed into the search bar
     */
    private void filterUsers(String query) {
        String trimmedQuery = query.trim().toLowerCase(Locale.getDefault());
        List<User> matches = new ArrayList<>();
        for (User user : availableUsers) {
            String name = user.getName() == null ? "" : user.getName().toLowerCase(Locale.getDefault());
            String email = user.getEmail() == null ? "" : user.getEmail().toLowerCase(Locale.getDefault());
            // Keeps users whose name or email contains the search text
            if (trimmedQuery.isEmpty() || name.contains(trimmedQuery) || email.contains(trimmedQuery)) {
                matches.add(user);
            }
        }
        // If there are users to add to the list of available users
        if (matches.size() > 0) {
            binding.textErrorMessage.setVisibility(View.GONE);
            UsersAdapter usersAdapater = new UsersAdapter(matches, this);
            binding.usersRecyclerView.setAdapter(usersAdapater);
            binding.usersRecyclerView.setVisibility(View.VISIBLE);
        } else {
            binding.usersRecyclerView.setVisibility(View.GONE);
            showErrorMessage(trimmedQuery.isEmpty() ? "No users available" : "No users found");
        }
    }

    /**
     * This method manages the display of a progress bar when users are loading.
     * @param isLoading a boolean value indicating if the user data is still loading or not
     */
    private void loading(Boolean isLoading) {
        if (isLoading) {
            binding.progressBar.setVisibility(View.VISIBLE);
        } else {
            binding.progressBar.setVisibility(View.INVISIBLE);
        }
    }

    /**
     * This method displays a given String as an error message in place of the user list.
     * @param message a String to display
     */
    private void showErrorMessage(String message) {
        binding.textErrorMessage.setText(String.format("%s", message));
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
        finish();
    }
}