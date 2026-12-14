package com.nosliw.tool.brush.definition.element.ui;

import org.apache.commons.lang3.tuple.Pair;

import com.nosliw.common.info.HAPEntityInfo;
import com.nosliw.common.path.HAPPath;
import com.nosliw.core.application.common.design.HAPSessionChange;
import com.nosliw.core.application.common.design.HAPStoryReferenceElement;
import com.nosliw.tool.brush.definition.element.HAPStoryElementEntityModule;
import com.nosliw.tool.brush.design.HAPStorySessionChange;
import com.nosliw.tool.brush.design.change.HAPStoryChangeInfoConnectionContainer;
import com.nosliw.tool.brush.design.change.HAPStoryChangeItemElementNew;

public class HAPStoryElementUIUtility {

	public static Pair<HAPStoryChangeItemElementNew, HAPStoryChangeItemElementNew> newUIPage(HAPSessionChange changeSession1, HAPStoryReferenceElement parentElement, HAPEntityInfo entityInfo) {
		HAPStorySessionChange changeSession = (HAPStorySessionChange)changeSession1;
		
		//add page to module
		HAPStoryChangeItemElementNew newPageChange = changeSession.addChangeItemNew(new HAPStoryElementUIPage(entityInfo));
		changeSession.addChangeConnectionNew(parentElement, newPageChange.getElementId(), new HAPStoryChangeInfoConnectionContainer(HAPStoryElementEntityModule.getAddPageChildPath()));
		
		//add content wrapper to page
		HAPStoryChangeItemElementNew newPageUIWrapperChange = changeSession.addChangeItemNew(new HAPStoryElementUIWrapperContent());
		changeSession.addChangeConnectionNew(newPageChange.getElementId(), newPageUIWrapperChange.getElementId(), new HAPStoryChangeInfoConnectionContainer(new HAPPath(HAPStoryElementUIPage.CHILD_CONTENTWRAPPER)));
		return Pair.of(newPageChange, newPageUIWrapperChange);
	}

	
	
	
}
