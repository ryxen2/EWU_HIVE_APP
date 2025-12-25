import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.CourseViewHolder> {

    private List<Course> courseList;

    public CourseAdapter(List<Course> courseList) {
        this.courseList = courseList;
    }

    @Override
    public CourseViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_course, parent, false);
        return new CourseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(CourseViewHolder holder, int position) {
        Course course = courseList.get(position);
        holder.courseCode.setText(course.getCourseCode());
        holder.sectionName.setText(course.getSectionName());
        holder.shortName.setText(course.getShortName());
        holder.roomName.setText(course.getRoomName());
        holder.timeSlotName.setText(course.getTimeSlotName());
    }

    @Override
    public int getItemCount() {
        return courseList.size();
    }

    public class CourseViewHolder extends RecyclerView.ViewHolder {
        TextView courseCode, sectionName, shortName, roomName, timeSlotName;

        public CourseViewHolder(View itemView) {
            super(itemView);
            courseCode = itemView.findViewById(R.id.course_code);
            sectionName = itemView.findViewById(R.id.section_name);
            shortName = itemView.findViewById(R.id.short_name);
            roomName = itemView.findViewById(R.id.room_name);
            timeSlotName = itemView.findViewById(R.id.time_slot_name);
        }
    }
}
