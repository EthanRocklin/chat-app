package com.example.chat_app.adapters;

import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chat_app.databinding.ItemContainerReceivedBinding;
import com.example.chat_app.databinding.ItemContainerSentBinding;
import com.example.chat_app.modules.ChatMessage;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final Bitmap receiverProfileImage;
    private final List<ChatMessage> chatMessages;
    private final String senderID;
    private static final int VIEW_TYPE_RECEIVED = 2;
    private static final int VIEW_TYPE_SENT = 1;

    /**
     * This is the constructor for the chat adapter.
     * @param chatMessages a list of ChatMessage objects, which constitutes the entirety
     *                     of a conversion
     * @param receiverProfileImage a Bitmap as the receiving user's profile image
     * @param senderID a String as the sending user's unique ID
     */
    public ChatAdapter(List<ChatMessage> chatMessages, Bitmap receiverProfileImage, String senderID) {
        this.receiverProfileImage = receiverProfileImage;
        this.chatMessages = chatMessages;
        this.senderID = senderID;
    }

    // Required methods for the class extension RecyclerView.Adapter<RecyclerView.ViewHolder>

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_SENT) {
            return new SendMessageViewHolder(ItemContainerSentBinding
                    .inflate(LayoutInflater.from(parent.getContext()), parent, false));
        } else  {
            return new ReceiverMessageViewHolder(ItemContainerReceivedBinding
                    .inflate(LayoutInflater.from(parent.getContext()), parent, false));
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (getItemViewType(position) == VIEW_TYPE_SENT) {
            ((SendMessageViewHolder)holder).setData(chatMessages.get(position));
        } else {
            ((ReceiverMessageViewHolder)holder)
                    .setData(chatMessages.get(position), receiverProfileImage);
        }
    }

    @Override
    public int getItemCount() {
        return chatMessages.size();
    }

    @Override
    public int getItemViewType(int position) {
        if (chatMessages.get(position).getSenderID().equals(senderID)) {
            return VIEW_TYPE_SENT;
        } else {
            return VIEW_TYPE_RECEIVED;
        }
    }

    /**
     * This inner class is the ViewHolder for the sender's messages. It contains
     * its own view binding, and a setData() method for assigning the text content
     * and timestamp for each message in the UI.
     */
    static class SendMessageViewHolder extends RecyclerView.ViewHolder {

        private final ItemContainerSentBinding binding;

        public SendMessageViewHolder(ItemContainerSentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        /**
         * This method sets the text content and time stamp for a message in
         * the user interface.
         * @param message a ChatMessage object as a single message from the sender.
         */
        void setData(ChatMessage message) {
            binding.textMessage.setText(message.getMessage());
            binding.textTimeStamp.setText(message.getTimeStamp().toString());
        }
    }

    /**
     * This inner class is the ViewHolder for the receiver's messages. It contains
     * its own view binding, and a setData() method for assigning the text content
     * and timestamp for each message in the UI.
     */
    static class ReceiverMessageViewHolder extends RecyclerView.ViewHolder {

        private final ItemContainerReceivedBinding binding;

        public ReceiverMessageViewHolder(ItemContainerReceivedBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        /**
         * This method sets the text content and time stamp for a message in
         * the user interface.
         * @param message a ChatMessage object as a single message from the receiver.
         */
        void setData(ChatMessage message, Bitmap receiverProfileImage) {
            binding.textMessage.setText(message.getMessage());
            binding.textTimeStamp.setText(message.getTimeStamp().toString());
            binding.imageProfile.setImageBitmap(receiverProfileImage);
        }
    }

}
