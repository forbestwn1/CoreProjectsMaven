package com.nosliw.tool.brush.design;

import com.nosliw.core.application.common.design.HAPConfigureSessionChange;
import com.nosliw.core.application.common.design.HAPDesign;
import com.nosliw.core.application.common.design.HAPElement;
import com.nosliw.core.application.common.design.HAPSessionChange;
import com.nosliw.core.application.common.design.HAPStoryAlias;
import com.nosliw.core.application.common.design.HAPStoryReferenceElement;
import com.nosliw.tool.brush.definition.HAPStoryElement;
import com.nosliw.tool.brush.definition.HAPStoryRunnable;
import com.nosliw.tool.brush.definition.HAPStoryStory;
import com.nosliw.tool.brush.design.change.HAPStoryChangeInfoConnection;
import com.nosliw.tool.brush.design.change.HAPStoryChangeItemConnectionNew;
import com.nosliw.tool.brush.design.change.HAPStoryChangeItemElementNew;
import com.nosliw.tool.brush.design.change.HAPStoryChangeItemRunnableNew;

public class HAPStorySessionChange extends HAPSessionChange{

	public HAPStorySessionChange(HAPDesign storyDesign) {
		super(storyDesign);
	}

	public HAPStorySessionChange(HAPDesign storyDesign, HAPConfigureSessionChange configure) {
		super(storyDesign, configure);
	}
	
	public HAPStoryChangeItemElementNew addChangeItemNew(HAPStoryElement storyElement) {		return this.addChangeItemNew(storyElement, null);	}
	
	public HAPStoryChangeItemElementNew addChangeItemNew(HAPElement storyElement, HAPStoryAlias alias) {
		if(storyElement.getElementId()==null) {
			this.getStory().buildElementId(storyElement);
		}
		HAPStoryChangeItemElementNew out = new HAPStoryChangeItemElementNew(storyElement, alias);
		this.addChangeItem(out);
		return out;
	}

	public HAPStoryChangeItemRunnableNew addChangeItemNew(HAPStoryRunnable storyRunnable) {		return this.addChangeItemNew(storyRunnable, null);	}
	
	public HAPStoryChangeItemRunnableNew addChangeItemNew(HAPStoryRunnable storyRunnable, HAPStoryAlias alias) {
		if(storyRunnable.getId()==null) {
			HAPStoryStory storyStory = (HAPStoryStory)this.getStory();
			storyStory.buildRunnableId(storyRunnable);
		}
		HAPStoryChangeItemRunnableNew out = new HAPStoryChangeItemRunnableNew(storyRunnable, alias);
		this.addChangeItem(out);
		return out;
	}

	
	public HAPStoryChangeItemConnectionNew addChangeConnectionNew(HAPStoryReferenceElement elementIdSource, HAPStoryReferenceElement elementIdTarget, HAPStoryChangeInfoConnection connectionInfo) {
		HAPStoryChangeItemConnectionNew out = new HAPStoryChangeItemConnectionNew(getElementId(elementIdSource), getElementId(elementIdTarget), connectionInfo);
		this.addChangeItem(out);
		return out;
	}

}
