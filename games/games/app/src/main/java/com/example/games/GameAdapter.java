package com.example.games;   // ← ИСПРАВЛЕНО!

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class GameAdapter extends RecyclerView.Adapter<GameAdapter.GameViewHolder> {

    private List<GameEntity> games = new ArrayList<>();
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(GameEntity game);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setGames(List<GameEntity> games) {
        this.games = games;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_game, parent, false);
        return new GameViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GameViewHolder holder, int position) {
        GameEntity game = games.get(position);
        holder.tvTitle.setText(game.getTitle());
        holder.tvPlatform.setText(game.getPlatform());
        holder.tvHours.setText(game.getHoursPlayed() + " ч.");
        holder.tvPlatinum.setText(game.isHasPlatinum() ? "🏆 Платина получена" : "⭐ Без платины");
        holder.tvReplay.setText(game.isReplay() ? "🔄 Хочу перепройти" : "✅ Не буду перепроходить");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(game);
            }
        });
    }

    @Override
    public int getItemCount() {
        return games.size();
    }

    static class GameViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvPlatform, tvHours, tvPlatinum, tvReplay;

        public GameViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvGameTitle);
            tvPlatform = itemView.findViewById(R.id.tvPlatform);
            tvHours = itemView.findViewById(R.id.tvHours);
            tvPlatinum = itemView.findViewById(R.id.tvPlatinum);
            tvReplay = itemView.findViewById(R.id.tvReplay);
        }
    }
}