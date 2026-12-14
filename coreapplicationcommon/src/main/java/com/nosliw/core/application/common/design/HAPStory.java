package com.nosliw.core.application.common.design;

import com.nosliw.common.info.HAPEntityInfo;

public interface HAPStory extends HAPEntityInfo{

	HAPElement getElement(HAPStoryReferenceElement eleRef);

	HAPStoryIdElement getElementId(String alias);

	
	HAPStoryAlias getElementAlias(HAPStoryIdElement eleId);
	
	void buildElementId(HAPElement element);	
	
	HAPElement addElement(HAPElement element);
	HAPElement addElement(HAPElement element, HAPStoryAlias alias);
	

	
	HAPElement deleteElement(HAPStoryIdElement eleId);
}
