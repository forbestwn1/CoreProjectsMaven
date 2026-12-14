package com.nosliw.tool.brush.definition;

import com.nosliw.common.info.HAPEntityInfo;
import com.nosliw.core.application.common.design.HAPStoryIdElementType;

//access element that attached to entity (command, event, variable, constant, dataexpression)
public abstract class HAPStoryElementAccessory extends HAPStoryElementImpWithEntityInfo{

	public HAPStoryElementAccessory(HAPStoryIdElementType elementType) {
		super(elementType);
	}

	public HAPStoryElementAccessory(HAPStoryIdElementType elementType, HAPEntityInfo entityInfo) {
		super(elementType, entityInfo);
	}

}
