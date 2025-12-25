public class Course {
    private String courseCode;
    private String sectionName;
    private String shortName;
    private String roomName;
    private String timeSlotName;

    public Course(String courseCode, String sectionName, String shortName, String roomName, String timeSlotName) {
        this.courseCode = courseCode;
        this.sectionName = sectionName;
        this.shortName = shortName;
        this.roomName = roomName;
        this.timeSlotName = timeSlotName;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getSectionName() {
        return sectionName;
    }

    public String getShortName() {
        return shortName;
    }

    public String getRoomName() {
        return roomName;
    }

    public String getTimeSlotName() {
        return timeSlotName;
    }
}
