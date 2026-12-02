package zorklike;

import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.io.Serializable;

public class Connection implements Serializable {
		private static final long serialVersionUID = Zorklike.VERSION;
    private String side;
    private String room;
    private boolean open;
    private List<String> requirements;
    public Connection(String sd, String rm, boolean op, String... req) {
        side=sd;
        room=rm;
        open=op;
        requirements=new ArrayList<String>(Arrays.asList(req));
    }
    public Connection(String sd, String rm, boolean op) {
        side=sd;
        room=rm;
        open=op;
        requirements=null;
    }
    public Connection() {
        side=null;
        room=null;
        open=false;
        requirements=null;
    }
    public String getSide() {
        return side;
    }
    public String getName() {
        return room;
    }
    public boolean isOpen() {
        return open;
    }
    public List<String> getRequirements() {
        return requirements;
    }
    public boolean useItem(String item) {
        if (requirements==null) {
            return false;
        }
        Iterator<String> iterate1 = requirements.iterator();
        while (iterate1.hasNext()) {
            String nextReq = iterate1.next();
            // String require = nextReq;
            if (nextReq==null) {
                return false;
            }
            else if (Zorklike.containsExactWord(item,nextReq)) {
                iterate1.remove();
                if (requirements.size()==0) {
                    open=true;
                }
                return true;
            }
        }
        return false;
    }
}
