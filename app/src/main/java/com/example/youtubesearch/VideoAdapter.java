package com.example.youtubesearch;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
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

    private final Context mContext;
    private final ArrayList<VideoItem> mVideos;

    public VideoAdapter(Context context, ArrayList<VideoItem> videos) {
        mContext = context;
        mVideos = videos;
    }

    public void updateVideos(ArrayList<VideoItem> newVideos) {
        mVideos.clear();
        mVideos.addAll(newVideos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View cardView = LayoutInflater.from(mContext)
                .inflate(R.layout.item_video, parent, false);
        return new VideoViewHolder(cardView);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        VideoItem currentVideo = mVideos.get(position);
        holder.bindTo(currentVideo);
    }

    @Override
    public int getItemCount() {
        return mVideos.size();
    }

    class VideoViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        private final ImageView mThumbnailImage;
        private final TextView mTitleText;
        private final TextView mChannelText;
        private final TextView mPublishTimeText;
        private final TextView mDescriptionText;

        VideoViewHolder(@NonNull View itemView) {
            super(itemView);
            mThumbnailImage = itemView.findViewById(R.id.video_thumbnail);
            mTitleText = itemView.findViewById(R.id.video_title);
            mChannelText = itemView.findViewById(R.id.video_channel);
            mPublishTimeText = itemView.findViewById(R.id.video_publish_time);
            mDescriptionText = itemView.findViewById(R.id.video_description);
            itemView.setOnClickListener(this);
        }

        void bindTo(VideoItem video) {
            mTitleText.setText(video.getTitle());
            mChannelText.setText(video.getChannelTitle());
            mPublishTimeText.setText(video.getPublishTime());

            if (video.getDescription().isEmpty()) {
                mDescriptionText.setText(R.string.no_description);
            } else {
                mDescriptionText.setText(video.getDescription());
            }

            Glide.with(mContext)
                    .load(video.getThumbnailUrl())
                    .placeholder(android.R.color.darker_gray)
                    .error(android.R.drawable.ic_menu_report_image)
                    .into(mThumbnailImage);
        }

        @Override
        public void onClick(View view) {
            int pos = getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) {
                return;
            }
            String videoId = mVideos.get(pos).getVideoId();
            if (!videoId.isEmpty()) {
                Uri watchUri = Uri.parse("https://www.youtube.com/watch?v=" + videoId);
                mContext.startActivity(new Intent(Intent.ACTION_VIEW, watchUri));
            }
        }
    }
}
