public class QuietRoom extends StudySpace {

    public QuietRoom(String spaceID, String name, int capacity) {
        super(spaceID, name, capacity);
    }

    @Override
    public String getRoomType() {
        return "Quiet Room";
    }

    @Override
    public String getTypeCode() {                    // QuietRoom version
        return "QUIET";
    }
}
