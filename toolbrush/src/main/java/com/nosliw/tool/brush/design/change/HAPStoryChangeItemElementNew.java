package com.nosliw.tool.brush.design.change;

import java.util.Map;

import org.json.JSONObject;
import org.springframework.stereotype.Component;

import com.nosliw.common.constant.HAPAttribute;
import com.nosliw.common.serialization.HAPEntityParsable;
import com.nosliw.common.serialization.HAPSerializationFormat;
import com.nosliw.common.serialization.HAPServiceParseEntity;
import com.nosliw.common.serialization.HAPUtilityJson;
import com.nosliw.common.utils.HAPConstantShared;
import com.nosliw.core.application.common.design.HAPChangeItem;
import com.nosliw.core.application.common.design.HAPChangeItem__HAPEntityParsable;
import com.nosliw.core.application.common.design.HAPElement;
import com.nosliw.core.application.common.design.HAPStoryAlias;
import com.nosliw.core.application.common.design.HAPStoryIdElement;
import com.nosliw.tool.brush.definition.HAPStoryElement;
import com.nosliw.tool.brush.definition.HAPStoryUtilityStoryParse;

public class HAPStoryChangeItemElementNew extends HAPChangeItem{

	@HAPAttribute
	public static final String ALIAS = "alias";

	@HAPAttribute
	public static final String ELEMENT = "element";

	private HAPStoryAlias m_alias;
	
	private HAPElement m_storyElement;
	
	public HAPStoryChangeItemElementNew() {
		super(HAPConstantShared.STORYDESIGN_CHANGETYPE_ELEMENT_NEW);
	}
	
	public HAPStoryChangeItemElementNew(HAPElement storyElement, HAPStoryAlias alias) {
		this();
		this.m_alias = alias;
		this.m_storyElement = storyElement;
	}
	
	public HAPStoryChangeItemElementNew(HAPStoryElement storyElement) {
		this(storyElement, null);
	}

	public HAPStoryAlias getAlias() {	return this.m_alias;	}
	public void setAlias(HAPStoryAlias alias) {    this.m_alias = alias;     }

	public HAPElement getElement() {  return this.m_storyElement;  }
	
	public HAPStoryIdElement getElementId() {     return this.m_storyElement.getElementId();      } 
	
	public void setElement(HAPElement storyEle) {    this.m_storyElement = storyEle;     }
	
	@Override
	protected void buildJsonMap(Map<String, String> jsonMap, Map<String, Class<?>> typeJsonMap){
		super.buildJsonMap(jsonMap, typeJsonMap);
		jsonMap.put(ELEMENT, this.getElement().toStringValue(HAPSerializationFormat.JSON));
		jsonMap.put(ALIAS, HAPUtilityJson.buildJson(this.m_alias, HAPSerializationFormat.JSON));
	}
}

@Component
class HAPStoryChangeItemNew_HAPEntityParsable extends HAPChangeItem__HAPEntityParsable{

	@Override
	public String getSubName() {    return HAPConstantShared.STORYDESIGN_CHANGETYPE_ELEMENT_NEW;   }

	@Override
	public HAPEntityParsable parseEntityJson(Object obj, HAPServiceParseEntity parseService) {
		HAPStoryChangeItemElementNew out = new HAPStoryChangeItemElementNew();
		this.parseToEntity((JSONObject)obj, out, parseService);
		return out;
	}

	protected void parseToEntity(JSONObject jsonObj, HAPStoryChangeItemElementNew changeItem, HAPServiceParseEntity parseService) {
		super.parseToEntity(jsonObj, changeItem, parseService);
		
		JSONObject aliasObj = jsonObj.optJSONObject(HAPStoryChangeItemElementNew.ALIAS);
		if(aliasObj!=null) {
			HAPStoryAlias alias = new HAPStoryAlias();
			alias.buildObject(aliasObj, HAPSerializationFormat.JSON);
			changeItem.setAlias(alias);
		}
		
		JSONObject eleObj = jsonObj.optJSONObject(HAPStoryChangeItemElementNew.ELEMENT);
		if(eleObj!=null) {
			changeItem.setElement(HAPStoryUtilityStoryParse.parseElement(eleObj, parseService));
		}
	}
	
}

