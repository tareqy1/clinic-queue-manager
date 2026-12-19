public class LoadKey implements Comparable {
    int load;
    String doctorId;

    LoadKey(int load, String doctorId) {
        this.load = load;
        this.doctorId = doctorId;
    }

    public int compareTo(Object o) {
        LoadKey other = (LoadKey) o;
        if (this.load != other.load){
            if (this.load < other.load)
                return -1;
            else
                return 1;
        }
        return this.doctorId.compareTo(other.doctorId);
    }
}
