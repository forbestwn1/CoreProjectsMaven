package com.nosliw.tool.brush.design;

import org.json.JSONArray;
import org.json.JSONObject;

import com.nosliw.common.serialization.HAPSerializationFormat;
import com.nosliw.common.serialization.HAPServiceParseEntity;
import com.nosliw.core.application.common.brick.HAPIdBrickType;
import com.nosliw.core.application.common.design.HAPChangeItem;
import com.nosliw.core.application.common.design.HAPMetadataStep;
import com.nosliw.core.application.common.design.HAPStep;
import com.nosliw.tool.brush.definition.HAPStoryUtilityStoryParse;
import com.nosliw.tool.brush.design.change.HAPStoryManagerChange;

public class HAPStoryDesignUtilityParse {

	public static HAPBrushDesign parseStoryDesign(String content, HAPServiceParseEntity entityParseService, HAPStoryManagerChange changeMan) {
		HAPBrushDesign out = new HAPBrushDesign(changeMan);
		
		JSONObject designJsonObj = new JSONObject(content);
		
		out.buildEntityInfoByJson(designJsonObj);
		
		Object rootBrickTypeObj = designJsonObj.opt(HAPBrushDesign.ROOTBRICKTYPE);
		if(rootBrickTypeObj!=null) {
			HAPIdBrickType rootBrickType = new HAPIdBrickType();
			rootBrickType.buildObject(rootBrickTypeObj, HAPSerializationFormat.JSON);
			out.setRootBrickType(rootBrickType);
		}

		out.setOwner((String)designJsonObj.opt(HAPBrushDesign.OWNER));

		out.setBuilderId(designJsonObj.getString(HAPBrushDesign.BUILDERID));

		out.setStory(HAPStoryUtilityStoryParse.parseStory(designJsonObj.getJSONObject(HAPBrushDesign.STORY), entityParseService));

		JSONObject initStepJson = designJsonObj.getJSONObject(HAPBrushDesign.INITSTEP);
		HAPStep initStep = parseDesignStep(initStepJson, entityParseService);
		out.setInitStep(initStep);
		
		JSONArray stepJsonArray = designJsonObj.optJSONArray(HAPBrushDesign.STEP);
		if(stepJsonArray!=null) {
			for(int i=0; i<stepJsonArray.length(); i++) {
				HAPStep step = parseDesignStep(stepJsonArray.getJSONObject(i), entityParseService);
				out.addStep(step);
			}
		}
		
		return out;
	}
	
	private static HAPStep parseDesignStep(JSONObject stepJsonObj, HAPServiceParseEntity entityParseService) {
		HAPStep out = new HAPStep();
		
		out.setStepType(stepJsonObj.getString(HAPStep.STEPTYPE));
		
		JSONObject metaDataJsonObj = stepJsonObj.optJSONObject(HAPStep.METADATA);
		if(metaDataJsonObj!=null) {
			out.setMetaData((HAPMetadataStep)entityParseService.parseEntityJSONImplicitAttribute(metaDataJsonObj, HAPMetadataStep.TYPE, HAPMetadataStep.PARSABLEENTITYDOMAIN));
		}
		
		JSONArray requestChangesJsonArray = stepJsonObj.optJSONArray(HAPStep.REQUESTCHANGE);
		if(requestChangesJsonArray!=null) {
			for(int i=0; i<requestChangesJsonArray.length(); i++) {
				out.addRequestChange((HAPChangeItem)entityParseService.parseEntityJSONImplicitAttribute(requestChangesJsonArray.getJSONObject(i), HAPChangeItem.CHANGETYPE, HAPChangeItem.PARSABLEENTITYDOMAIN));
			}
		}
		
		JSONArray allChangesJsonArray = stepJsonObj.optJSONArray(HAPStep.ALLCHANGE);
		if(allChangesJsonArray!=null) {
			for(int i=0; i<allChangesJsonArray.length(); i++) {
				out.addAllChange((HAPChangeItem)entityParseService.parseEntityJSONImplicitAttribute(allChangesJsonArray.getJSONObject(i), HAPChangeItem.CHANGETYPE, HAPChangeItem.PARSABLEENTITYDOMAIN));
			}
		}
		
		return out;
	}
	
}
