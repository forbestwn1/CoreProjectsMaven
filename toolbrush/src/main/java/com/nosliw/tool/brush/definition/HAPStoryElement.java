package com.nosliw.tool.brush.definition;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.nosliw.common.constant.HAPEntityWithAttribute;
import com.nosliw.common.path.HAPPath;
import com.nosliw.common.serialization.HAPSerializationFormat;
import com.nosliw.common.utils.HAPConstantShared;
import com.nosliw.common.utils.HAPUtilityBasic;
import com.nosliw.core.application.common.design.HAPElement;
import com.nosliw.core.application.common.design.HAPStoryIdElement;
import com.nosliw.core.application.common.design.HAPStoryIdElementType;

//root class for all element
@HAPEntityWithAttribute
public abstract class HAPStoryElement extends HAPElement{

	public static final String PARSABLEENTITYDOMAIN = "story.definition.element";
	
	public static final String SEG_ELEMENT = "__element__";
	
	public static final String CHILDREN = "children";
	
	private HAPStoryContainerChildrenElementsAttributes m_children;
	
	public HAPStoryElement(HAPStoryIdElementType elementType) {
		super(elementType);
		this.m_children = new HAPStoryContainerChildrenElementsAttributes();
	}
	
	public HAPStoryContainerChildrenElementsAttributes getChildren() {		return this.m_children;	   }
	public void setChildren(HAPStoryContainerChildrenElementsAttributes children) {     this.m_children = children;      }
	
	public HAPPath addChild(HAPStoryChildElement child, String childPath) {
		return this.addChild(child, new HAPPath(childPath));
	}

	public HAPStoryContainerChildrenElementsWrapper removeChild(HAPPath childPath) {
		HAPStoryContainerChildrenElements currentContainer = this.m_children;
		return HAPStoryUtilityContainer.removeChild(currentContainer, childPath);		
	}
	
	public HAPPath addChild(HAPStoryChildElement child, HAPPath childPath) {
		HAPPath out = new HAPPath();
		HAPStoryContainerChildrenElementsWrapper singleContainer = new HAPStoryContainerChildrenElementsWrapper(child);
		HAPStoryContainerChildrenElements currentContainer = this.m_children;
		String[] segs = childPath.getPathSegments();
		for(int i=0; i<segs.length; i++) {
            String seg = segs[i];
			String containerType = currentContainer.getContainerType();

			if(i==segs.length-1) {
				if(seg.startsWith(SEG_ELEMENT)) {
					if(HAPConstantShared.STORYELEMENTCHILDREN_TYPE_COLLECTION.equals(containerType)) {
						String childAlias = null;
						if(!seg.equals(SEG_ELEMENT)) {
							childAlias = seg.substring(SEG_ELEMENT.length()+HAPConstantShared.SEPERATOR_DETAIL.length());
						}
						out.appendSegment(((HAPStoryContainerChildrenElementsCollection)currentContainer).newChildContainer(child, childAlias).getId());
					}
				}
				else if(HAPConstantShared.STORYELEMENTCHILDREN_TYPE_ATTRIBUTES.equals(containerType)) {
					((HAPStoryContainerChildrenElementsAttributes)currentContainer).newChildContainer(seg, singleContainer);
					out.appendSegment(seg);
				}
				else {
					throw new RuntimeException();
				}
			}
			else {
				HAPStoryContainerChildrenElements childContainer = null;
				if(HAPConstantShared.STORYELEMENTCHILDREN_TYPE_ATTRIBUTES.equals(containerType)) {
					HAPStoryContainerChildrenElementsAttributes mapContainer = (HAPStoryContainerChildrenElementsAttributes)currentContainer;
					childContainer = mapContainer.getChildContainer(seg);
					if(childContainer==null) {
						childContainer = mapContainer.newChildContainer(seg, HAPStoryUtilityContainer.newElementsChildrenContainerAccordingToSeg(segs[i+1]));
					}
					out.appendSegment(seg);
				}
				else if(HAPConstantShared.STORYELEMENTCHILDREN_TYPE_COLLECTION.equals(containerType)) {
					HAPStoryContainerChildrenElementsCollection listContainer = (HAPStoryContainerChildrenElementsCollection)currentContainer;
					if(HAPUtilityBasic.isNumber(seg)){
						childContainer = listContainer.getChildContainer(Integer.valueOf(seg));
						out.appendSegment(((HAPStoryContainerChildrenElementsWrapper)childContainer).getId());
					}
					else {
						childContainer = listContainer.getChildContainer(seg);
						out.appendSegment(((HAPStoryContainerChildrenElementsWrapper)childContainer).getId());
					}
					
					if(childContainer==null) {
						throw new RuntimeException();
					}
				}
				currentContainer = childContainer;
			}

		}
		return out;
	}
	
	public HAPStoryChildElement getChildElement(String childPath) {
		HAPStoryResultContainerChild result = HAPStoryUtilityContainer.tryGetChildElement(this.m_children, childPath);
		if(!result.getRemainingPath().isEmpty()) {
			throw new RuntimeException();
		} else {
			return result.getChildContainer()==null?null:((HAPStoryContainerChildrenElementsWrapper)result.getChildContainer()).getChildElement();
		}
	}

	public List<HAPStoryContainerChildrenElementsWrapper> getChildCollection(String childPath) {
		HAPStoryResultContainerChild result = HAPStoryUtilityContainer.tryGetChildCollection(this.m_children, childPath);
		if(!result.getRemainingPath().isEmpty()) {
			throw new RuntimeException();
		} else {
			return result.getChildContainer()==null? new ArrayList<HAPStoryContainerChildrenElementsWrapper>() : ((HAPStoryContainerChildrenElementsCollection)result.getChildContainer()).getChildren();
		}
	}

	protected void cloneToStoryElement(HAPStoryElement storyEle) {
		if(this.getElementId()!=null) {
			storyEle.setElementId((HAPStoryIdElement)this.getElementId().cloneElementReference());
		}
		storyEle.setElementType(this.getElementType());
	}
	
	abstract public HAPStoryElement cloneStoryElement();
	
	protected HAPStoryContainerChildrenElements addChildContainer(String childName, HAPStoryContainerChildrenElements childrenContainer) {
		this.m_children.newChildContainer(childName, childrenContainer);
		return childrenContainer;
	}
	
	@Override
	protected void buildJsonMap(Map<String, String> jsonMap, Map<String, Class<?>> typeJsonMap){
		super.buildJsonMap(jsonMap, typeJsonMap);
		jsonMap.put(CHILDREN, this.m_children.toStringValue(HAPSerializationFormat.JSON));
	}
	
}
