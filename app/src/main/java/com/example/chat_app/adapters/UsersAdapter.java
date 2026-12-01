package com.example.chat_app.adapters;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chat_app.databinding.ItemContainerUserBinding;
import com.example.chat_app.listeners.UserListener;
import com.example.chat_app.modules.User;

import java.util.List;

public class UsersAdapter extends RecyclerView.Adapter<UsersAdapter.UserViewHolder> {

    private final List<User> users;
    private final UserListener userListener;

    public UsersAdapter(List<User> users, UserListener userListener) {
        this.users = users;
        this.userListener = userListener;
    }

    // Next three methods are required for the class extension RecyclerView.Adapter<UsersAdapter.UserViewHolder>

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemContainerUserBinding itemContainerUserBinding = ItemContainerUserBinding
                .inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new UserViewHolder(itemContainerUserBinding);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        holder.setUserData(users.get(position));
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    /**
     * This class represents the ViewHolder for a row in the Users list, which are
     * the users the logged-in user has an existing chat thread with.
     */
    class UserViewHolder extends RecyclerView.ViewHolder {
        ItemContainerUserBinding binding;

        /**
         * The constructor for the UserViewHolder class.
         * @param itemContainerUserBinding the view binding for the user account's row
         */
        public UserViewHolder(ItemContainerUserBinding itemContainerUserBinding) {
            super(itemContainerUserBinding.getRoot());
            binding = itemContainerUserBinding;
        }

        /**
         * This method sets data for the user row, including the user's name, email,
         * and profile image. It also sets a listener for navigating to the
         * corresponding chat thread.
         * @param user a User object that contains the data for the user row
         */
        void setUserData(User user) {
            binding.textName.setText(user.getName());
            binding.textEmail.setText(user.getEmail());
            binding.profileImage.setImageBitmap(getUserImage(user.getImage()));
            binding.getRoot().setOnClickListener(v -> {userListener.onUserClicked(user);});
        }
    }

    /**
     * This method retrieves a profile image for a user account's row.
     * @param encodedImage the encoded String representation of the user's profile image
     * @return a Bitmap representing a raster image of the user's profile image
     */
    private Bitmap getUserImage(String encodedImage) {
        byte[] bytes = Base64.decode(encodedImage, Base64.DEFAULT);
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
    }

}
