package com.example.ewuease;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.CourseViewHolder> {

    private ArrayList<String> courseDetails;

    public CourseAdapter(ArrayList<String> courseDetails) {
        this.courseDetails = courseDetails;
    }

    @Override
    public CourseViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_1, parent, false);
        return new CourseViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(CourseViewHolder holder, int position) {
        holder.courseTextView.setText(courseDetails.get(position));
    }

    @Override
    public int getItemCount() {
        return courseDetails.size();
    }

    public void updateCourseList(ArrayList<String> newCourseDetails) {
        courseDetails.clear();
        courseDetails.addAll(newCourseDetails);
        notifyDataSetChanged();
    }

    public static class CourseViewHolder extends RecyclerView.ViewHolder {
        public TextView courseTextView;

        public CourseViewHolder(View itemView) {
            super(itemView);
            courseTextView = itemView.findViewById(android.R.id.text1);
        }
    }
}
