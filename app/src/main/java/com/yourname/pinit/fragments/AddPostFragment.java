package com.yourname.pinit.fragments;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.*;
import com.yourname.pinit.R;
import java.util.*;

public class AddPostFragment extends Fragment {
    ImageView ivPreview;
    View layoutPickerHint;
    EditText etTitle, etDescription, etTags, etLink;
    RadioButton rbImage, rbVideo;
    Button btnPublish;
    ProgressBar uploadProgress;
    TextView tvUploadStatus, tvSelectedBoard;
    FrameLayout frameMediaPicker;
    Uri selectedMediaUri;
    FirebaseStorage storage;
    FirebaseFirestore db;
    FirebaseAuth auth;

    ActivityResultLauncher<Intent> mediaLauncher = registerForActivityResult(
        new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                selectedMediaUri = result.getData().getData();
                layoutPickerHint.setVisibility(View.GONE);
                ivPreview.setVisibility(View.VISIBLE);
                Glide.with(this).load(selectedMediaUri).centerCrop().into(ivPreview);
            }
        });

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_post, container, false);
        storage = FirebaseStorage.getInstance();
        db      = FirebaseFirestore.getInstance();
        auth    = FirebaseAuth.getInstance();
        ivPreview       = view.findViewById(R.id.ivPreview);
        layoutPickerHint = view.findViewById(R.id.layoutPickerHint);
        frameMediaPicker = view.findViewById(R.id.frameMediaPicker);
        etTitle         = view.findViewById(R.id.etTitle);
        etDescription   = view.findViewById(R.id.etDescription);
        etTags          = view.findViewById(R.id.etTags);
        etLink          = view.findViewById(R.id.etLink);
        rbImage         = view.findViewById(R.id.rbImage);
        rbVideo         = view.findViewById(R.id.rbVideo);
        btnPublish      = view.findViewById(R.id.btnPublish);
        uploadProgress  = view.findViewById(R.id.uploadProgress);
        tvUploadStatus  = view.findViewById(R.id.tvUploadStatus);
        tvSelectedBoard = view.findViewById(R.id.tvSelectedBoard);
        frameMediaPicker.setOnClickListener(v -> openGallery());
        btnPublish.setOnClickListener(v -> publishPin());
        return view;
    }

    private void openGallery() {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.setType(rbVideo.isChecked() ? "video/*" : "image/*");
        mediaLauncher.launch(i);
    }

    private void publishPin() {
        String title = etTitle.getText().toString().trim();
        if (title.isEmpty()) { etTitle.setError("Title required"); etTitle.requestFocus(); return; }
        if (selectedMediaUri == null) { Toast.makeText(getContext(), "Please pick media", Toast.LENGTH_SHORT).show(); return; }
        String type = rbVideo.isChecked() ? "video" : "image";
        StorageReference ref = storage.getReference().child("pins/" + type + "_" + System.currentTimeMillis());
        btnPublish.setEnabled(false);
        uploadProgress.setVisibility(View.VISIBLE);
        ref.putFile(selectedMediaUri)
            .addOnProgressListener(snap -> {
                int p = (int)(100.0 * snap.getBytesTransferred() / snap.getTotalByteCount());
                uploadProgress.setProgress(p);
                tvUploadStatus.setText("Uploading " + p + "%");
            })
            .addOnSuccessListener(snap -> ref.getDownloadUrl().addOnSuccessListener(uri -> savePin(uri.toString(), type, title)))
            .addOnFailureListener(e -> {
                Toast.makeText(getContext(), "Upload failed", Toast.LENGTH_SHORT).show();
                btnPublish.setEnabled(true);
                uploadProgress.setVisibility(View.GONE);
            });
    }

    private void savePin(String url, String type, String title) {
        String uid = auth.getCurrentUser().getUid();
        db.collection("users").document(uid).get().addOnSuccessListener(userDoc -> {
            String userName = userDoc.getString("name");
            String desc = etDescription.getText().toString().trim();
            String tagsStr = etTags.getText().toString().trim();
            List<String> tags = tagsStr.isEmpty() ? new ArrayList<>()
                : Arrays.asList(tagsStr.toLowerCase().split("\\s*,\\s*"));
            Map<String,Object> pin = new HashMap<>();
            pin.put("title", title); pin.put("description", desc);
            pin.put("type", type); pin.put("userId", uid);
            pin.put("userName", userName != null ? userName : "User");
            pin.put("likes", 0L); pin.put("tags", tags);
            pin.put(type.equals("video") ? "videoUrl" : "imageUrl", url);
            pin.put(type.equals("video") ? "imageUrl" : "videoUrl", "");
            pin.put("createdAt", com.google.firebase.Timestamp.now());
            db.collection("pins").add(pin).addOnSuccessListener(r -> {
                Toast.makeText(getContext(), "Pin published!", Toast.LENGTH_SHORT).show();
                resetForm();
            });
        });
    }

    private void resetForm() {
        btnPublish.setEnabled(true);
        uploadProgress.setVisibility(View.GONE);
        tvUploadStatus.setText("");
        etTitle.setText(""); etDescription.setText(""); etTags.setText("");
        selectedMediaUri = null;
        ivPreview.setVisibility(View.INVISIBLE);
        layoutPickerHint.setVisibility(View.VISIBLE);
    }
}
