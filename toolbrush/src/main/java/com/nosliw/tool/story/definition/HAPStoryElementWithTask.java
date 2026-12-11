package com.nosliw.tool.story.definition;

import com.nosliw.common.path.HAPPath;

public interface HAPStoryElementWithTask {

	public static final String CHILD_TASK = "task";
	
	public static HAPPath getAddTaskChildPath() {	   return HAPStoryUtilityElement.getAddElementChildPath(new HAPPath(CHILD_TASK));   }

}
