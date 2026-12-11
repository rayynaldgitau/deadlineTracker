package com.example.deadlinetracker.repository;

import com.example.deadlinetracker.model.Assignment;
import com.example.deadlinetracker.util.Constants;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

 // Single point of contact for all Cloud Firestore operations.
 // Keeps database queries, listeners, and mutations isolated from Activities and Adapters.
public class AssignmentRepository {

     // Callback for real-time assignment list updates.
    public interface AssignmentsListener {
        void onSuccess(List<Assignment> assignments);
        void onError(Exception exception);
    }

     // Callback for fetching a single assignment document.
    public interface SingleAssignmentCallback {
        void onSuccess(Assignment assignment);
        void onError(Exception exception);
    }

     // Callback for write operations (save, update, delete) that return an optional document ID.
    public interface ActionCallback {
        void onSuccess(String documentId);
        void onError(Exception exception);
    }

    private final FirebaseFirestore firestore;

    public AssignmentRepository() {
        this.firestore = FirebaseFirestore.getInstance();
    }
    // Attaches a real-time snapshot listener for all assignments owned by the given user.
    // Results are sorted by due date in Java to avoid requiring a custom composite index.
    // Caller must remove the returned ListenerRegistration in onDestroy().
    public ListenerRegistration listenToUserAssignments(
            String userId,
            AssignmentsListener listener
    ) {
        return firestore.collection(Constants.COLLECTION_ASSIGNMENTS)
                .whereEqualTo(Constants.FIELD_USER_ID, userId)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        listener.onError(error);
                        return;
                    }
                    List<Assignment> items = new ArrayList<>();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            Assignment assignment = doc.toObject(Assignment.class);
                            if (assignment != null) {
                                assignment.setId(doc.getId());
                                items.add(assignment);
                            }
                        }
                    }
                    Collections.sort(items, Comparator.comparingLong(Assignment::getDueAtMillis));
                    listener.onSuccess(items);
                });
    }

//    Fetches a single assignment document by its Firestore ID.

    public void getAssignmentById(String assignmentId, SingleAssignmentCallback callback) {
        firestore.collection(Constants.COLLECTION_ASSIGNMENTS)
                .document(assignmentId)
                .get()
                .addOnSuccessListener(doc -> {
                    Assignment assignment = doc.toObject(Assignment.class);
                    if (assignment != null) {
                        assignment.setId(doc.getId());
                    }
                    callback.onSuccess(assignment);
                })
                .addOnFailureListener(callback::onError);
    }


//     Adds a new assignment document to Firestore and returns the generated document ID.
    public void addAssignment(Assignment assignment, ActionCallback callback) {
        firestore.collection(Constants.COLLECTION_ASSIGNMENTS)
                .add(assignment)
                .addOnSuccessListener(ref -> callback.onSuccess(ref.getId()))
                .addOnFailureListener(callback::onError);
    }

     // Overwrites an existing assignment document in Firestore.
    public void updateAssignment(Assignment assignment, ActionCallback callback) {
        firestore.collection(Constants.COLLECTION_ASSIGNMENTS)
                .document(assignment.getId())
                .set(assignment)
                .addOnSuccessListener(unused -> callback.onSuccess(assignment.getId()))
                .addOnFailureListener(callback::onError);
    }

     // Updates only the completion flag on an assignment document.
    public void setAssignmentDone(String assignmentId, boolean done, ActionCallback callback) {
        firestore.collection(Constants.COLLECTION_ASSIGNMENTS)
                .document(assignmentId)
                .update(Constants.FIELD_DONE, done)
                .addOnSuccessListener(unused -> callback.onSuccess(assignmentId))
                .addOnFailureListener(callback::onError);
    }

     // Deletes an assignment document from Firestore.
    public void deleteAssignment(String assignmentId, ActionCallback callback) {
        firestore.collection(Constants.COLLECTION_ASSIGNMENTS)
                .document(assignmentId)
                .delete()
                .addOnSuccessListener(unused -> callback.onSuccess(assignmentId))
                .addOnFailureListener(callback::onError);
    }
}
