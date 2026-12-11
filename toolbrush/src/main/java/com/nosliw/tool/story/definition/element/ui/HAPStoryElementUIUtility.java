package com.nosliw.tool.story.definition.element.ui;

import org.apache.commons.lang3.tuple.Pair;

import com.nosliw.common.info.HAPEntityInfo;
import com.nosliw.common.path.HAPPath;
import com.nosliw.tool.story.definition.HAPStoryReferenceElement;
import com.nosliw.tool.story.definition.element.HAPStoryElementEntityModule;
import com.nosliw.tool.story.design.HAPStoryDesignSessionChange;
import com.nosliw.tool.story.design.change.HAPStoryChangeInfoConnectionContainer;
import com.nosliw.tool.story.design.change.HAPStoryChangeItemElementNew;

public class HAPStoryElementUIUtility {

	public static Pair<HAPStoryChangeItemElementNew, HAPStoryChangeItemElementNew> newUIPage(HAPStoryDesignSessionChange changeSession, HAPStoryReferenceElement parentElement, HAPEntityInfo entityInfo) {
		//add page to module
		HAPStoryChangeItemElementNew newPageChange = changeSession.addChangeItemNew(new HAPStoryElementUIPage(entityInfo));
		changeSession.addChangeConnectionNew(parentElement, newPageChange.getElementId(), new HAPStoryChangeInfoConnectionContainer(HAPStoryElementEntityModule.getAddPageChildPath()));
		
		//add content wrapper to page
		HAPStoryChangeItemElementNew newPageUIWrapperChange = changeSession.addChangeItemNew(new HAPStoryElementUIWrapperContent());
		changeSession.addChangeConnectionNew(newPageChange.getElementId(), newPageUIWrapperChange.getElementId(), new HAPStoryChangeInfoConnectionContainer(new HAPPath(HAPStoryElementUIPage.CHILD_CONTENTWRAPPER)));
		return Pair.of(newPageChange, newPageUIWrapperChange);
	}

	
	
	
}
