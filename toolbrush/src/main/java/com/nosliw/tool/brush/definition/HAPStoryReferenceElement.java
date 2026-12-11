package com.nosliw.tool.brush.definition;

import com.nosliw.common.interfac.HAPEntityOrReference;
import com.nosliw.common.serialization.HAPSerializable;

public interface HAPStoryReferenceElement extends HAPEntityOrReference, HAPSerializable{

	HAPStoryReferenceElement cloneElementReference();
	
}
