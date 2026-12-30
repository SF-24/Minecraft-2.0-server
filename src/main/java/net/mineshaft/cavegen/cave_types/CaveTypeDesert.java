package net.mineshaft.cavegen.cave_types;

import net.mineshaft.cavegen.CaveHeight;
import net.mineshaft.cavegen.CaveType;

public class CaveTypeDesert extends CaveType {
    public CaveTypeDesert(CaveHeight height, String name) {
        super(height, name, true, (short) 387 /*Cave sandstone*/);
    }

}
