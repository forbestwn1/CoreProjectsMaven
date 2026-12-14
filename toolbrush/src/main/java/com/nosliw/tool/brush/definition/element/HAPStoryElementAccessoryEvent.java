package com.nosliw.tool.brush.definition.element;

import com.nosliw.common.info.HAPEntityInfo;
import com.nosliw.common.utils.HAPConstantShared;
import com.nosliw.core.application.common.design.HAPStoryIdElementType;
import com.nosliw.tool.brush.definition.HAPStoryElement;
import com.nosliw.tool.brush.definition.HAPStoryElementAccessory;

public class HAPStoryElementAccessoryEvent extends HAPStoryElementAccessory{

	public HAPStoryElementAccessoryEvent(HAPEntityInfo eventInfo) {
		super(new HAPStoryIdElementType(HAPConstantShared.STORYNODE_TYPE_COMMAND), eventInfo);
	}


	
	
	@Override
	public HAPStoryElement cloneStoryElement() {
		// TODO Auto-generated method stub
		return null;
	}
	
	
	
}
