package com.nosliw.tool.brush.design;

import com.nosliw.common.constant.HAPEntityWithAttribute;
import com.nosliw.core.application.common.brick.HAPIdBrickType;
import com.nosliw.core.application.common.design.HAPConfigureSessionChange;
import com.nosliw.core.application.common.design.HAPDesign;
import com.nosliw.core.application.common.design.HAPSessionChange;
import com.nosliw.tool.brush.definition.HAPStoryStory;
import com.nosliw.tool.brush.design.change.HAPStoryManagerChange;

//dynamic, 
//    store all the information about how story was build
//    support transaction
@HAPEntityWithAttribute
public class HAPBrushDesign extends HAPDesign{

	public HAPBrushDesign(HAPStoryManagerChange changeMan) {
		super(changeMan);
		this.setStory(new HAPStoryStory());
	}
	
	public HAPBrushDesign(String id, HAPIdBrickType rootBrickType, String builderId, HAPStoryManagerChange changeMan) {
		super(id, rootBrickType, builderId, changeMan);
		this.setStory(new HAPStoryStory());
	}

	@Override
	public HAPSessionChange newChangeReqestSession(HAPConfigureSessionChange configure) {
		return new HAPStorySessionChange(this, configure);
	}
	
}
