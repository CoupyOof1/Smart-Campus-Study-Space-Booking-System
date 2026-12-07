public abstract class StudySpace {

    //      VARIABLES
    private final String spaceID;
    private final String name;
    private final int capacity;

    //      STUDY SPACE
    // Storing the relative information.
    public StudySpace(String spaceID, String name, int capacity) {
        this.spaceID = spaceID;
        this.name = name;
        this.capacity = capacity;
    }

    //      FETCHING INFORMATION
    //      (GETTING SPACE ID)
    public String getSpaceID() {
        return spaceID;
    }
    //      (GETTING NAME)
    public String getName() {
        return name;
    }
    //      (GETTING CAPACITY)
    public int getCapacity() {
        return capacity;
    }

    public abstract String getRoomType();

    @Override
    public String toString() {
        return spaceID + " - " + name + " (" + getRoomType() + ", capacity " + capacity + ")";
    }
}
