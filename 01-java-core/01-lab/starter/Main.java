import java.util.*;
public class Main {
    static final class EquipmentKey {
        final String site, equipmentId, displayName;
        EquipmentKey(String site,String equipmentId,String displayName) {
            this.site=Objects.requireNonNull(site);this.equipmentId=Objects.requireNonNull(equipmentId);this.displayName=Objects.requireNonNull(displayName);
        }
        // TODO: 實作 equals/hashCode
    }
    public static void main(String[] args) {
        var a=new EquipmentKey("S1","M1","A");
        var b=new EquipmentKey("S1","M1","B");
        var c=new EquipmentKey("S2","M1","A");
        var d=new EquipmentKey("S1","M2","A");
        if(!a.equals(b)||!b.equals(a)||a.hashCode()!=b.hashCode()||!a.equals(a)||a.equals(c)||a.equals(d)||a.equals(null)||a.equals("M1"))throw new AssertionError("equality");
        var set=new HashSet<EquipmentKey>();set.add(a);set.add(b);
        var map=new HashMap<EquipmentKey,String>();map.put(a,"RUN");
        if(set.size()!=1||!"RUN".equals(map.get(b)))throw new AssertionError("collections");
        try{new EquipmentKey(null,"M1","A");throw new AssertionError("null");}catch(NullPointerException expected){}
        try{new EquipmentKey("S1",null,"A");throw new AssertionError("null id");}catch(NullPointerException expected){}
        try{new EquipmentKey("S1","M1",null);throw new AssertionError("null name");}catch(NullPointerException expected){}
        System.out.println("PASS");
    }
}
