package com.nosliw.tool.brush.definition;

import com.nosliw.core.application.common.design.HAPStoryIdElementType;
import com.nosliw.core.application.common.design.HAPStoryReferenceElement;

//connection between event and task
public abstract class HAPStoryElementContextRunnable extends HAPStoryElement{

	//element id to trigure task
	private HAPStoryReferenceElement m_baseElement;
	
	//task element id
	private HAPStoryReferenceElement m_runnable;
	
	public HAPStoryElementContextRunnable(HAPStoryIdElementType elementType) {
		super(elementType);
	}

}
