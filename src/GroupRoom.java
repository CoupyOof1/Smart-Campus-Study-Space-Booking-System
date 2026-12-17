public class GroupRoom extends StudySpace{

    public GroupRoom(String spaceID, String name, int capacity) {
        super(spaceID, name, capacity);
    }

    @Override
    public String getRoomType() {
        return "Group Room";
    }

    @Override
    public String getTypeCode() {                    // GroupRoom version
        return "GROUP";
    }
}
