package com.yourname.pinit.fragments;

import android.os.Bundle;
import android.view.*;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import com.yourname.pinit.R;
import com.yourname.pinit.adapters.BoardAdapter;
import com.yourname.pinit.models.Board;
import java.util.*;

public class BoardsTabFragment extends Fragment {
    RecyclerView recyclerBoards;
    TextView tvEmpty;
    BoardAdapter boardAdapter;
    List<Board> boardList = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_boards_tab, container, false);
        recyclerBoards = view.findViewById(R.id.recyclerBoards);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        recyclerBoards.setLayoutManager(new GridLayoutManager(getContext(), 2));
        boardAdapter = new BoardAdapter(getContext(), boardList);
        recyclerBoards.setAdapter(boardAdapter);
        loadBoards();
        return view;
    }

    private void loadBoards() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore.getInstance().collection("boards")
            .whereEqualTo("userId", uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener((value, error) -> {
                if (value == null) return;
                boardList.clear();
                for (DocumentSnapshot doc : value.getDocuments()) {
                    Board b = doc.toObject(Board.class);
                    if (b != null) { b.setBoardId(doc.getId()); boardList.add(b); }
                }
                boardAdapter.notifyDataSetChanged();
                tvEmpty.setVisibility(boardList.isEmpty() ? View.VISIBLE : View.GONE);
            });
    }
}
