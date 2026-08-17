package com.example.quizzleadmin;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class UserActivityAdapter extends RecyclerView.Adapter<UserActivityAdapter.ViewHolder> {

    private List<UserActivityModel> userActivityList;

    public UserActivityAdapter(List<UserActivityModel> userActivityList) {
        this.userActivityList = userActivityList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user_activity, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        UserActivityModel model = userActivityList.get(position);
        User user = model.getUser();

        holder.tvUsername.setText("👤 " + user.getUsername());
        holder.tvEmail.setText("📧 " + user.getEmail());

        if (model.isAttempted()) {
            holder.tvStatus.setText("Quiz Status: ✅ Attempted");
            holder.tvStatus.setTextColor(Color.parseColor("#4CAF50"));
            holder.llStats.setVisibility(View.VISIBLE);
            holder.tvLatestScore.setText("🏆 Latest Score: " + model.getLatestScore() + "/100");
            holder.tvBestScore.setText("⭐ Best Score: " + model.getBestScore() + "/100");
            holder.tvAttempts.setText("🔄 Total Attempts: " + model.getTotalAttempts());
        } else {
            holder.tvStatus.setText("Quiz Status: ❌ Not Attempted");
            holder.tvStatus.setTextColor(Color.parseColor("#F44336"));
            holder.llStats.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return userActivityList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvUsername, tvEmail, tvStatus, tvLatestScore, tvBestScore, tvAttempts;
        LinearLayout llStats;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUsername = itemView.findViewById(R.id.tvUsername);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvLatestScore = itemView.findViewById(R.id.tvLatestScore);
            tvBestScore = itemView.findViewById(R.id.tvBestScore);
            tvAttempts = itemView.findViewById(R.id.tvAttempts);
            llStats = itemView.findViewById(R.id.llStats);
        }
    }
}
