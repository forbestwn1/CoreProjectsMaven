package com.nosliw.core.application.common.design;

import java.util.ArrayList;
import java.util.List;

import com.nosliw.common.utils.HAPConstantShared;

public class HAPSessionChange {

	private List<HAPChangeItem> m_changeItems;
	
	private HAPDesign m_storyDesign;
	
	private HAPConfigureSessionChange m_configure;
	
	public HAPSessionChange(HAPDesign storyDesign) {
		this(storyDesign, null);
	}
	
	public HAPSessionChange(HAPDesign storyDesign, HAPConfigureSessionChange configure) {
		this.m_storyDesign = storyDesign;
		this.m_configure = configure==null?new HAPConfigureSessionChange() : configure;
		this.m_changeItems = new ArrayList<HAPChangeItem>();
	}

	public void commit() {
		this.m_storyDesign.applyChanges(m_changeItems, m_configure);
	}
	
	public void rollback() {
		//do nothing
	}

	public HAPElement getElement(HAPStoryReferenceElement eleRef) {
		return this.getStory().getElement(eleRef);
	}
	
	public List<HAPChangeItem> getChangeItems(){   return this.m_changeItems;    }
	public void addChangeItem(HAPChangeItem changeItem) {
		this.m_changeItems.add(changeItem);     
	}
	public void addChangeItems(List<HAPChangeItem> changeItems) {
		for(HAPChangeItem changeItem : changeItems) {
			this.addChangeItem(changeItem);
		}
	}
	
	public HAPConfigureSessionChange getConfigure() {    return this.m_configure;       }

	protected HAPStoryIdElement getElementId(HAPStoryReferenceElement eleRef) {
		HAPStory story = this.getStory();
		HAPStoryIdElement out = null;
		String refType = eleRef.getEntityOrReferenceType();
		if(HAPConstantShared.STORY_ELEMENT_REFERENCE_ID.equals(refType)) {
			out = (HAPStoryIdElement)eleRef;
		}
		else if(HAPConstantShared.STORY_ELEMENT_REFERENCE_ALIAS.equals(refType)) {
			out = story.getElement(eleRef).getElementId();
		}
		return out;
	}
	
	protected HAPStory getStory() {    return this.m_storyDesign.getStory();       }

}
