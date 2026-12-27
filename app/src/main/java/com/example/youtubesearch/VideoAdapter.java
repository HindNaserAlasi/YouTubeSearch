package com.example.youtubesearch;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;

public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.VideoViewHolder> {

    private Context mContext;
    private ArrayList<Video> mVideos;

    public VideoAdapter(Context context, ArrayList<Video> videos) {
        mContext = context;
        mVideos = videos;
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(mContext).inflate(R.layout.item_video, parent, false);
        return new VideoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        Video video = mVideos.get(position);

        holder.mTitleText.setText(video.getTitle());
        holder.mChannelText.setText(video.getChannelTitle());
        holder.mDateText.setText(video.getPublishTime());

        // Some videos have no description.
        if (video.getDescription().isEmpty()) {
            holder.mDescriptionText.setVisibility(View.GONE);
        } else {
            holder.mDescriptionText.setVisibility(View.VISIBLE);
            holder.mDescriptionText.setText(video.getDescription());
        }

        // Load the thumbnail.
        Glide.with(mContext)
                .load(video.getThumbnailUrl())
                .placeholder(R.drawable.placeholder)
                .error(R.drawable.placeholder)
                .into(holder.mThumbnailImage);
    }

    @Override
    public int getItemCount() {
        return mVideos.size();
    }

    public static class VideoViewHolder extends RecyclerView.ViewHolder {
        ImageView mThumbnailImage;
        TextView mTitleText, mChannelText, mDateText, mDescriptionText;

        public VideoViewHolder(@NonNull View itemView) {
            super(itemView);
            mThumbnailImage = itemView.findViewById(R.id.imgThumbnail);
            mTitleText = itemView.findViewById(R.id.tvTitle);
            mChannelText = itemView.findViewById(R.id.tvChannel);
            mDateText = itemView.findViewById(R.id.tvDate);
            mDescriptionText = itemView.findViewById(R.id.tvDescription);
        }
    }
}
