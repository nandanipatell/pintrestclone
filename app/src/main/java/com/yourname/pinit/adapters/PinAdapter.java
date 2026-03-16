package com.yourname.pinit.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.yourname.pinit.R;
import com.yourname.pinit.activities.PinDetailActivity;
import com.yourname.pinit.models.Pin;
import de.hdodenhof.circleimageview.CircleImageView;
import java.util.*;

public class PinAdapter extends RecyclerView.Adapter<PinAdapter.PinViewHolder> {
    Context context;
    List<Pin> pins;
    FirebaseFirestore db;
    String userId;

    public PinAdapter(Context context, List<Pin> pins) {
        this.context = context;
        this.pins    = pins;
        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser() != null
            ? FirebaseAuth.getInstance().getCurrentUser().getUid() : "";
    }

    @NonNull @Override
    public PinViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new PinViewHolder(LayoutInflater.from(context).inflate(R.layout.item_pin, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull PinViewHolder h, int position) {
        Pin pin = pins.get(position);
        h.tvTitle.setText(pin.getTitle());
        h.tvUserName.setText(pin.getUserName() != null ? pin.getUserName() : "");
        h.tvLikes.setText(String.valueOf(pin.getLikes()));
        String imgUrl = (pin.getImageUrl() != null && !pin.getImageUrl().isEmpty())
            ? pin.getImageUrl() : pin.getVideoUrl();
        Glide.with(context).load(imgUrl)
            .placeholder(R.drawable.ic_image_placeholder)
            .into(h.ivPinImage);
        h.layoutVideoTag.setVisibility("video".equals(pin.getType()) ? View.VISIBLE : View.GONE);
        // Load user avatar
        if (pin.getUserId() != null) {
            db.collection("users").document(pin.getUserId()).get()
                .addOnSuccessListener(doc -> {
                    String img = doc.getString("profileImage");
                    if (img != null && !img.isEmpty())
                        Glide.with(context).load(img).into(h.ivUserAvatar);
                });
        }
        h.btnSave.setOnClickListener(v -> {
            Map<String,Object> saved = new HashMap<>();
            saved.put("pinId", pin.getPinId());
            saved.put("savedAt", com.google.firebase.Timestamp.now());
            db.collection("saved").document(userId)
                .collection("pins").document(pin.getPinId()).set(saved)
                .addOnSuccessListener(u -> {
                    h.btnSave.setText("Saved");
                    h.btnSave.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                        context.getResources().getColor(R.color.bg_gray, null)));
                    Toast.makeText(context, "Saved!", Toast.LENGTH_SHORT).show();
                });
        });
        h.btnLike.setOnClickListener(v -> {
            long newLikes = pin.getLikes() + 1;
            db.collection("pins").document(pin.getPinId()).update("likes", newLikes)
                .addOnSuccessListener(u -> {
                    pin.setLikes(newLikes);
                    h.tvLikes.setText(String.valueOf(newLikes));
                    h.btnLike.setImageResource(R.drawable.ic_favorite_filled);
                });
        });
        h.itemView.setOnClickListener(v -> {
            Intent i = new Intent(context, PinDetailActivity.class);
            i.putExtra("pinId", pin.getPinId());
            context.startActivity(i);
        });
    }

    @Override public int getItemCount() { return pins.size(); }

    static class PinViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPinImage;
        ImageButton btnLike;
        TextView tvTitle, tvUserName, tvLikes;
        LinearLayout layoutVideoTag;
        MaterialButton btnSave;
        CircleImageView ivUserAvatar;

        PinViewHolder(@NonNull View v) {
            super(v);
            ivPinImage    = v.findViewById(R.id.ivPinImage);
            tvTitle       = v.findViewById(R.id.tvPinTitle);
            tvUserName    = v.findViewById(R.id.tvUserName);
            tvLikes       = v.findViewById(R.id.tvLikes);
            layoutVideoTag = v.findViewById(R.id.layoutVideoTag);
            btnSave       = v.findViewById(R.id.btnSave);
            btnLike       = v.findViewById(R.id.btnLike);
            ivUserAvatar  = v.findViewById(R.id.ivUserAvatar);
        }
    }
}
