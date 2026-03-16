package com.yourname.pinit.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.yourname.pinit.R;
import com.yourname.pinit.models.Pin;
import de.hdodenhof.circleimageview.CircleImageView;
import java.util.HashMap;
import java.util.Map;

public class PinDetailActivity extends AppCompatActivity {
    ImageView ivPinImage;
    TextView tvTitle, tvDescription, tvUserName, tvLikeCount;
    CircleImageView ivUserAvatar;
    ImageButton btnBack, btnLike, btnComment, btnSharePin;
    Button btnSave, btnFollow, btnShare, btnMoreOptions;
    LinearLayout layoutLink;
    TextView tvLink;
    FirebaseFirestore db;
    FirebaseAuth auth;
    String pinId;
    boolean isLiked = false;
    long currentLikes = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pin_detail);
        db   = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        ivPinImage     = findViewById(R.id.ivPinImage);
        tvTitle        = findViewById(R.id.tvTitle);
        tvDescription  = findViewById(R.id.tvDescription);
        tvUserName     = findViewById(R.id.tvUserName);
        tvLikeCount    = findViewById(R.id.tvLikeCount);
        tvLink         = findViewById(R.id.tvLink);
        ivUserAvatar   = findViewById(R.id.ivUserAvatar);
        btnBack        = findViewById(R.id.btnBack);
        btnLike        = findViewById(R.id.btnLike);
        btnComment     = findViewById(R.id.btnComment);
        btnSharePin    = findViewById(R.id.btnSharePin);
        btnSave        = findViewById(R.id.btnSave);
        btnFollow      = findViewById(R.id.btnFollow);
        layoutLink     = findViewById(R.id.layoutLink);
        pinId = getIntent().getStringExtra("pinId");
        btnBack.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> savePin());
        btnLike.setOnClickListener(v -> toggleLike());
        btnSharePin.setOnClickListener(v -> sharePin());
        loadPin();
    }

    private void loadPin() {
        db.collection("pins").document(pinId).get().addOnSuccessListener(doc -> {
            if (!doc.exists()) return;
            Pin pin = doc.toObject(Pin.class);
            if (pin == null) return;
            currentLikes = pin.getLikes();
            tvTitle.setText(pin.getTitle());
            tvDescription.setText(pin.getDescription() != null ? pin.getDescription() : "");
            tvUserName.setText(pin.getUserName() != null ? pin.getUserName() : "User");
            tvLikeCount.setText(currentLikes + " likes");
            String imgUrl = (pin.getImageUrl() != null && !pin.getImageUrl().isEmpty())
                ? pin.getImageUrl() : pin.getVideoUrl();
            Glide.with(this).load(imgUrl).placeholder(R.drawable.ic_image_placeholder).into(ivPinImage);
            if (pin.getUserId() != null) {
                db.collection("users").document(pin.getUserId()).get()
                    .addOnSuccessListener(u -> {
                        String img = u.getString("profileImage");
                        if (img != null && !img.isEmpty())
                            Glide.with(this).load(img).into(ivUserAvatar);
                    });
            }
        });
    }

    private void savePin() {
        String uid = auth.getCurrentUser().getUid();
        Map<String,Object> saved = new HashMap<>();
        saved.put("pinId", pinId);
        saved.put("savedAt", com.google.firebase.Timestamp.now());
        db.collection("saved").document(uid).collection("pins").document(pinId).set(saved)
            .addOnSuccessListener(v -> {
                btnSave.setText("Saved ✓");
                btnSave.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                    getResources().getColor(R.color.bg_gray, null)));
                Toast.makeText(this, "Saved!", Toast.LENGTH_SHORT).show();
            });
    }

    private void toggleLike() {
        isLiked = !isLiked;
        long newLikes = isLiked ? currentLikes + 1 : Math.max(0, currentLikes - 1);
        btnLike.setImageResource(isLiked ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border);
        tvLikeCount.setText(newLikes + " likes");
        db.collection("pins").document(pinId).update("likes", newLikes);
        currentLikes = newLikes;
    }

    private void sharePin() {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, "Check out this pin on PinIt!");
        startActivity(Intent.createChooser(i, "Share via"));
    }
}
