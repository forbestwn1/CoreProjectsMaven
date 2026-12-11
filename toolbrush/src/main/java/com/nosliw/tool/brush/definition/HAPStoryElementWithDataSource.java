package com.nosliw.tool.brush.definition;

import com.nosliw.common.path.HAPPath;

public class HAPStoryElementWithDataSource {

	public static final String CHILD_DATASOURCE = "dataSource";
	
	public static HAPPath getAddDataSourceChildPath() {	   return HAPStoryUtilityElement.getAddElementChildPath(new HAPPath(CHILD_DATASOURCE));   }
	
	
}
