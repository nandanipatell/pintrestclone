package com.yourname.pinit.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import com.yourname.pinit.R;
import java.util.*;

public class SavedFragment extends Fragment {
    ViewPager2 viewPager;
    TabLayout tabLayout;
    FloatingActionButton fabCreateBoard;
    FirebaseFirestore db;
    String userId;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_saved, container, false);
        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        viewPager = view.findViewById(R.id.viewPager);
        tabLayout = view.findViewById(R.id.tabLayout);
        fabCreateBoard = view.findViewById(R.id.fabCreateBoard);
        viewPager.setAdapter(new SavedPagerAdapter(requireActivity()));
        new TabLayoutMediator(tabLayout, viewPager, (tab, pos) ->
            tab.setText(pos == 0 ? "Boards" : "Pins")).attach();
        fabCreateBoard.setOnClickListener(v -> showCreateBoardDialog());
        return view;
    }

    private void showCreateBoardDialog() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_create_board, null);
        com.google.android.material.textfield.TextInputEditText etName = dialogView.findViewById(R.id.etBoardName);
        com.google.android.material.textfield.TextInputEditText etDesc = dialogView.findViewById(R.id.etBoardDesc);
        new AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setPositiveButton("Create", (d, w) -> {
                String name = etName.getText().toString().trim();
                String desc = etDesc.getText().toString().trim();
                if (!name.isEmpty()) createBoard(name, desc);
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void createBoard(String name, String desc) {
        Map<String, Object> board = new HashMap<>();
        board.put("name", name); board.put("description", desc);
        board.put("userId", userId); board.put("coverImage", "");
        board.put("pinCount", 0L); board.put("pinIds", new ArrayList<>());
        board.put("createdAt", com.google.firebase.Timestamp.now());
        db.collection("boards").add(board).addOnSuccessListener(ref ->
            Toast.makeText(requireContext(), "Board created!", Toast.LENGTH_SHORT).show());
    }

    static class SavedPagerAdapter extends FragmentStateAdapter {
        SavedPagerAdapter(@NonNull FragmentActivity fa) { super(fa); }
        @NonNull @Override
        public Fragment createFragment(int pos) {
            return pos == 0 ? new BoardsTabFragment() : new SavedPinsTabFragment();
        }
        @Override public int getItemCount() { return 2; }
    }
}
