package com.nosliw.core.application.common.change;

import org.json.JSONArray;
import org.json.JSONObject;

import com.nosliw.common.serialization.HAPParserEntityImpWithDomain;
import com.nosliw.common.serialization.HAPServiceParseEntity;

public abstract class HAPChangeItem__HAPEntityParsable extends HAPParserEntityImpWithDomain{

	protected void parseToEntity(JSONObject jsonObj, HAPChangeItem changeItem, HAPServiceParseEntity parseService) {
		Object revertableObj = jsonObj.opt(HAPChangeItem.REVERTABLE);
		if(revertableObj!=null) {
			changeItem.setRevertable((Boolean)revertableObj);
		} 

		changeItem.setExtendFrom((String)jsonObj.opt(HAPChangeItem.EXTENDFROM));

		if(jsonObj.opt(HAPChangeItem.EXTENDED)!=null) {
			if(jsonObj.getBoolean(HAPChangeItem.EXTENDED)) {
				changeItem.setExtended();
			}
		}

		JSONArray revertChangesArray = jsonObj.optJSONArray(HAPChangeItem.REVERTCHANGES);
		if(revertChangesArray!=null) {
			for(int i=0; i<revertChangesArray.length(); i++) {
				changeItem.addRevertChange((HAPChangeItem)parseService.parseEntityJSONImplicitAttribute(revertChangesArray.getJSONObject(i), HAPChangeItem.CHANGETYPE, HAPChangeItem.PARSABLEENTITYDOMAIN));
			}
		}
	}
	
	@Override
	public String getDomain() {   return HAPChangeItem.PARSABLEENTITYDOMAIN;   }
}
