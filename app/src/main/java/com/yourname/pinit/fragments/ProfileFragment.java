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
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import com.bumptech.glide.Glide;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.yourname.pinit.R;
import com.yourname.pinit.activities.LoginActivity;
import de.hdodenhof.circleimageview.CircleImageView;
import androidx.annotation.NonNull;

public class ProfileFragment extends Fragment {
    CircleImageView ivProfile;
    TextView tvName, tvHandle, tvBio, tvPinCount, tvBoardCount, tvFollowers, tvFollowing;
    Button btnEditProfile, btnLogout;
    TabLayout tabLayout;
    ViewPager2 viewPager;
    FirebaseAuth auth;
    FirebaseFirestore db;
    FirebaseStorage storage;
    String userId;

    ActivityResultLauncher<Intent> imageLauncher = registerForActivityResult(
        new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null)
                uploadProfileImage(result.getData().getData());
        });

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        auth    = FirebaseAuth.getInstance();
        db      = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
        userId  = auth.getCurrentUser().getUid();
        ivProfile    = view.findViewById(R.id.ivProfile);
        tvName       = view.findViewById(R.id.tvName);
        tvHandle     = view.findViewById(R.id.tvHandle);
        tvBio        = view.findViewById(R.id.tvBio);
        tvPinCount   = view.findViewById(R.id.tvPinCount);
        tvBoardCount = view.findViewById(R.id.tvBoardCount);
        tvFollowers  = view.findViewById(R.id.tvFollowers);
        tvFollowing  = view.findViewById(R.id.tvFollowing);
        btnEditProfile = view.findViewById(R.id.btnEditProfile);
        btnLogout    = view.findViewById(R.id.btnLogout);
        tabLayout    = view.findViewById(R.id.tabLayout);
        viewPager    = view.findViewById(R.id.viewPager);

        viewPager.setAdapter(new ProfilePagerAdapter(requireActivity()));
        new TabLayoutMediator(tabLayout, viewPager, (tab, pos) ->
            tab.setText(pos == 0 ? "Created" : "Saved")).attach();

        loadProfile();

        ivProfile.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_GET_CONTENT); i.setType("image/*");
            imageLauncher.launch(i);
        });
        btnLogout.setOnClickListener(v -> {
            auth.signOut();
            startActivity(new Intent(getActivity(), LoginActivity.class));
            requireActivity().finish();
        });
        btnEditProfile.setOnClickListener(v ->
            Toast.makeText(getContext(), "Edit profile coming soon!", Toast.LENGTH_SHORT).show());
        return view;
    }

    private void loadProfile() {
        db.collection("users").document(userId).get().addOnSuccessListener(doc -> {
            if (!doc.exists()) return;
            String name = doc.getString("name");
            tvName.setText(name != null ? name : "Your Name");
            tvHandle.setText("@" + (name != null ? name.toLowerCase().replace(" ", "") : "user"));
            String bio = doc.getString("bio");
            tvBio.setText(bio != null && !bio.isEmpty() ? bio : "");
            tvFollowers.setText(doc.getLong("followers") != null ? doc.getLong("followers") + " followers" : "0 followers");
            tvFollowing.setText(doc.getLong("following") != null ? doc.getLong("following") + " following" : "0 following");
            String img = doc.getString("profileImage");
            if (img != null && !img.isEmpty()) Glide.with(this).load(img).into(ivProfile);
        });
        db.collection("pins").whereEqualTo("userId", userId).get()
            .addOnSuccessListener(s -> tvPinCount.setText(String.valueOf(s.size())));
        db.collection("boards").whereEqualTo("userId", userId).get()
            .addOnSuccessListener(s -> tvBoardCount.setText(String.valueOf(s.size())));
    }

    private void uploadProfileImage(Uri imageUri) {
        StorageReference ref = storage.getReference().child("profiles/" + userId + ".jpg");
        ref.putFile(imageUri).addOnSuccessListener(snap ->
            ref.getDownloadUrl().addOnSuccessListener(uri -> {
                db.collection("users").document(userId).update("profileImage", uri.toString());
                Glide.with(this).load(uri).into(ivProfile);
                Toast.makeText(getContext(), "Photo updated!", Toast.LENGTH_SHORT).show();
            }));
    }

    static class ProfilePagerAdapter extends FragmentStateAdapter {
        ProfilePagerAdapter(@NonNull FragmentActivity fa) { super(fa); }
        @NonNull @Override
        public androidx.fragment.app.Fragment createFragment(int pos) {
            return pos == 0 ? new UserPinsTabFragment() : new SavedPinsTabFragment();
        }
        @Override public int getItemCount() { return 2; }
    }
}
