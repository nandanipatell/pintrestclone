package com.yourname.pinit.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.yourname.pinit.R;
import com.yourname.pinit.activities.BoardDetailActivity;
import com.yourname.pinit.models.Board;
import java.util.List;

public class BoardAdapter extends RecyclerView.Adapter<BoardAdapter.BoardViewHolder> {
    Context context;
    List<Board> boards;

    public BoardAdapter(Context context, List<Board> boards) {
        this.context = context; this.boards = boards;
    }

    @NonNull @Override
    public BoardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new BoardViewHolder(LayoutInflater.from(context).inflate(R.layout.item_board, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull BoardViewHolder h, int position) {
        Board board = boards.get(position);
        h.tvBoardName.setText(board.getName());
        long count = board.getPinCount();
        h.tvPinCount.setText(count + (count == 1 ? " pin" : " pins"));
        String cover = board.getCoverImage();
        if (cover != null && !cover.isEmpty())
            Glide.with(context).load(cover).centerCrop().into(h.ivCover);
        else
            h.ivCover.setImageResource(R.drawable.ic_image_placeholder);
        h.itemView.setOnClickListener(v -> {
            Intent i = new Intent(context, BoardDetailActivity.class);
            i.putExtra("boardId", board.getBoardId());
            i.putExtra("boardName", board.getName());
            i.putExtra("userId", FirebaseAuth.getInstance().getCurrentUser().getUid());
            context.startActivity(i);
        });
    }

    @Override public int getItemCount() { return boards.size(); }

    static class BoardViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCover;
        TextView tvBoardName, tvPinCount;
        BoardViewHolder(@NonNull View v) {
            super(v);
            ivCover     = v.findViewById(R.id.ivCover1);
            tvBoardName = v.findViewById(R.id.tvBoardName);
            tvPinCount  = v.findViewById(R.id.tvPinCount);
        }
    }
}
