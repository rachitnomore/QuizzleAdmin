package com.example.quizzleadmin;

import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ReattemptRequestAdapter extends RecyclerView.Adapter<ReattemptRequestAdapter.ViewHolder> {

    private List<ReattemptRequest> requestList;
    private OnRequestListener listener;

    public interface OnRequestListener {
        void onApprove(ReattemptRequest request);
        void onReject(ReattemptRequest request);
    }

    public ReattemptRequestAdapter(List<ReattemptRequest> requestList, OnRequestListener listener) {
        this.requestList = requestList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reattempt_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ReattemptRequest request = requestList.get(position);
        holder.tvUsername.setText("👤 " + request.getUsername());
        holder.tvEmail.setText("✉ " + request.getEmail());
        
        String scoreText = request.getLastScore() >= 0 ? request.getLastScore() + "/100" : "N/A";
        holder.tvScore.setText("🏆 Previous Score: " + scoreText);
        
        holder.tvQuiz.setText("📝 Quiz: " + request.getQuizId());
        
        if (request.getRequestedAt() != null) {
            String date = DateFormat.format("dd MMM yyyy, hh:mm a", request.getRequestedAt()).toString();
            holder.tvRequestedAt.setText("🕐 Requested At: " + date);
        } else {
            holder.tvRequestedAt.setText("🕐 Requested At: N/A");
        }

        holder.btnApprove.setOnClickListener(v -> listener.onApprove(request));
        holder.btnReject.setOnClickListener(v -> listener.onReject(request));
    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvUsername, tvEmail, tvScore, tvQuiz, tvRequestedAt;
        Button btnApprove, btnReject;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUsername = itemView.findViewById(R.id.tvUsername);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvScore = itemView.findViewById(R.id.tvScore);
            tvQuiz = itemView.findViewById(R.id.tvQuiz);
            tvRequestedAt = itemView.findViewById(R.id.tvRequestedAt);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }
}
