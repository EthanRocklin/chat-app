package com.example.chat_app.utilities;

import com.example.chat_app.modules.User;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class UserLoader {

    /**
     * This interface reports the result of a user lookup back to the calling activity.
     */
    public interface Callback {
        void onLoaded(List<User> users);
        void onError();
    }

    /**
     * This method retrieves users relative to the logged-in user's conversations.
     * @param currentUserId a String as the logged-in user's unique ID
     * @param chattedOnly true to retrieve only users the logged-in user has already chatted with,
     *                    false to retrieve only users the logged-in user has not chatted with yet
     * @param callback a Callback that receives the resulting list of users or an error
     */
    public static void load(String currentUserId, boolean chattedOnly, Callback callback) {
        FirebaseFirestore database = FirebaseFirestore.getInstance();
        // All the messages sent by the logged-in user
        Task<QuerySnapshot> sent = database.collection(Constants.KEY_COLLECTION_CHAT)
                .whereEqualTo(Constants.KEY_SENDER_ID, currentUserId).get();
        // All the messages sent to the logged-in user
        Task<QuerySnapshot> received = database.collection(Constants.KEY_COLLECTION_CHAT)
                .whereEqualTo(Constants.KEY_RECEIVER_ID, currentUserId).get();

        Tasks.whenAllSuccess(sent, received).addOnSuccessListener(results -> {
            // Collects the IDs of everyone the logged-in user has exchanged messages with
            Set<String> chattedIds = new HashSet<>();
            for (Object result : results) {
                for (DocumentSnapshot doc : (QuerySnapshot) result) {
                    chattedIds.add(doc.getString(Constants.KEY_SENDER_ID));
                    chattedIds.add(doc.getString(Constants.KEY_RECEIVER_ID));
                }
            }
            chattedIds.remove(currentUserId);
            database.collection(Constants.KEY_COLLECTION_USERS).get()
                    .addOnSuccessListener(snapshot -> {
                        List<User> users = new ArrayList<>();
                        for (QueryDocumentSnapshot queryDocumentSnapshot : snapshot) {
                            if (currentUserId.equals(queryDocumentSnapshot.getId())) {
                                continue;
                            }
                            // Skips users that don't match the requested filter
                            if (chattedIds.contains(queryDocumentSnapshot.getId()) != chattedOnly) {
                                continue;
                            }
                            // Constructs and adds to the list of available user
                            User user = new User();
                            user.setName(queryDocumentSnapshot.getString(Constants.KEY_FIRST_NAME));
                            user.setEmail(queryDocumentSnapshot.getString(Constants.KEY_EMAIL));
                            user.setImage(queryDocumentSnapshot.getString(Constants.KEY_IMAGE));
                            user.setId(queryDocumentSnapshot.getId());
                            user.setToken(queryDocumentSnapshot.getString(Constants.KEY_FCM_TOKEN));
                            users.add(user);
                        }
                        callback.onLoaded(users);
                    })
                    .addOnFailureListener(e -> callback.onError());
        }).addOnFailureListener(e -> callback.onError());
    }
}
