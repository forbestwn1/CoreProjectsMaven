package com.nosliw.tool.brush.definition;

import org.json.JSONObject;

import com.nosliw.common.serialization.HAPParserEntityImpWithDomain;
import com.nosliw.common.serialization.HAPServiceParseEntity;
import com.nosliw.core.application.common.design.HAPStoryIdElement;

abstract public class HAPStoryParserElement  extends HAPParserEntityImpWithDomain{

	protected void parseToEntity(JSONObject jsonObj, HAPStoryElement element, HAPServiceParseEntity parseService) {
		String eleIdKey = (String)jsonObj.opt(HAPStoryElement.ELEMENTID);
		if(eleIdKey!=null) {
			element.setElementId(new HAPStoryIdElement(eleIdKey));
		}
		
		element.setChildren((HAPStoryContainerChildrenElementsAttributes)HAPStoryContainerChildrenElements.parseChildrenContainer(jsonObj.getJSONObject(HAPStoryElement.CHILDREN), parseService));
	}
	
	@Override
	public String getDomain() {   return HAPStoryElement.PARSABLEENTITYDOMAIN;   }

}

